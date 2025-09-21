package com.mydotey.aicrawler.service;

import com.mydotey.aicrawler.config.CrawlerConfig;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Service
public class CrawlerService {

    private static final Logger logger = LoggerFactory.getLogger(CrawlerService.class);
    private final PdfService pdfService;

    public CrawlerService(PdfService pdfService) {
        this.pdfService = pdfService;
    }

    public void startCrawling(CrawlerConfig config) {
        final Set<String> visitedUrls = ConcurrentHashMap.newKeySet();
        final AtomicInteger crawledCount = new AtomicInteger(0);
        final ExecutorService executor = Executors.newFixedThreadPool(config.getThreadPoolSize());
        final BlockingQueue<String> urlQueue = new LinkedBlockingQueue<>(config.getStartUrls());
        final long startTime = System.currentTimeMillis();

        logger.info("Starting crawl with maxCount: {}, threadPoolSize: {}", config.getMaxCount(), config.getThreadPoolSize());

        while (crawledCount.get() < config.getMaxCount()) {
            try {
                String url = urlQueue.poll(2, TimeUnit.SECONDS);

                if (url == null) {
                    if (((ThreadPoolExecutor) executor).getActiveCount() == 0) {
                        logger.info("No more URLs in queue and all threads are idle. Finishing crawl.");
                        break;
                    }
                    continue;
                }

                if (crawledCount.get() >= config.getMaxCount()) {
                    break;
                }

                String normalizedUrl = normalizeUrlForEquality(url, config.getParamsToConsider());
                if (!visitedUrls.add(normalizedUrl) || isExcluded(url, config.getExcludeUrls())) {
                    continue;
                }

                final String finalUrl = url;
                executor.submit(() -> {
                    try {
                        if (crawledCount.get() >= config.getMaxCount()) return;

                        Document doc = fetchDocument(finalUrl, config.getCookies(), config.getTimeout());
                        if (doc == null) return;

                        logger.info("Crawling [{} / {}]: {}", crawledCount.get() + 1, config.getMaxCount(), doc.title());

                        String filename = generateFilename(doc.title(), finalUrl);
                        pdfService.generatePdf(finalUrl, doc, config.getOutput() + "/" + filename);

                        crawledCount.incrementAndGet();

                        if (crawledCount.get() < config.getMaxCount()) {
                            doc.select("a[href]").stream()
                                    .map(el -> el.absUrl("href"))
                                    .filter(this::isValidUrl)
                                    .filter(link -> isSameDomain(link, config.getStartUrls()))
                                    .forEach(urlQueue::offer);
                        }
                    } catch (Exception e) {
                        logger.error("Failed to process URL {}: {}", finalUrl, e.getMessage());
                    }
                });

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                logger.warn("Crawler was interrupted.");
                break;
            }
        }

        executor.shutdown();
        try {
            if (!executor.awaitTermination(30, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
        }

        long duration = (System.currentTimeMillis() - startTime) / 1000;
        logger.info("Crawling finished in {}s. Total pages crawled: {}", duration, crawledCount.get());
    }

    private Document fetchDocument(String url, Map<String, String> cookies, int timeout) throws IOException {
        return Jsoup.connect(url).cookies(cookies != null ? cookies : Collections.emptyMap()).timeout(timeout).get();
    }

    private boolean isExcluded(String url, List<String> excludePatterns) {
        if (excludePatterns == null) return false;
        return excludePatterns.stream().anyMatch(url::contains);
    }

    private boolean isSameDomain(String url, List<String> startUrls) {
        try {
            String targetHost = new URI(url).getHost();
            if (targetHost == null) return false;
            final String finalTargetHost = targetHost.toLowerCase();

            return startUrls.stream().anyMatch(startUrl -> {
                try {
                    String startHost = new URI(startUrl).getHost();
                    return startHost != null && (finalTargetHost.equals(startHost.toLowerCase()) || finalTargetHost.endsWith("." + startHost.toLowerCase()));
                } catch (URISyntaxException e) {
                    return false;
                }
            });
        } catch (URISyntaxException e) {
            return false;
        }
    }

    private boolean isValidUrl(String url) {
        return url != null && !url.isBlank() && (url.startsWith("http://") || url.startsWith("https://"));
    }

    private String generateFilename(String title, String url) {
        String name = (title != null && !title.trim().isEmpty()) ? title : url;
        String safeName = name.replaceAll("[^a-zA-Z0-9\u4e00-\u9fff_.-]", "_");
        if (safeName.length() > 150) {
            safeName = safeName.substring(0, 150);
        }
        long hash = url.hashCode();
        return safeName + "_" + Long.toHexString(hash) + ".pdf";
    }

    private String normalizeUrlForEquality(String url, List<String> paramsToConsider) {
        try {
            URI uri = new URI(url);
            String host = uri.getHost();
            String path = uri.getPath();

            if (path != null && path.endsWith("/")) {
                path = path.substring(0, path.length() - 1);
            }

            String query = uri.getQuery();
            String normalizedQuery = "";
            if (query != null && paramsToConsider != null && !paramsToConsider.isEmpty()) {
                Map<String, String> queryParams = Arrays.stream(query.split("&"))
                        .map(p -> p.split("=", 2))
                        .filter(p -> p.length == 2 && paramsToConsider.contains(p[0]))
                        .collect(Collectors.toMap(p -> p[0], p -> p[1], (v1, v2) -> v1, TreeMap::new));

                normalizedQuery = queryParams.entrySet().stream()
                        .map(e -> e.getKey() + "=" + e.getValue())
                        .collect(Collectors.joining("&"));
            }

            return (host != null ? host.toLowerCase() : "") + (path != null ? path : "") + (normalizedQuery.isEmpty() ? "" : "?" + normalizedQuery);
        } catch (URISyntaxException e) {
            return url;
        }
    }
}
