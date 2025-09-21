package com.mydotey.aicrawler;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mydotey.aicrawler.config.CrawlerConfig;
import com.mydotey.aicrawler.service.CrawlerService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.File;

@SpringBootApplication
public class AiCrawlerApplication implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(AiCrawlerApplication.class);
    private final CrawlerService crawlerService;

    public AiCrawlerApplication(CrawlerService crawlerService) {
        this.crawlerService = crawlerService;
    }

    public static void main(String[] args) {
        // Configure Spring to not start web server
        SpringApplication app = new SpringApplication(AiCrawlerApplication.class);
        app.setWebApplicationType(WebApplicationType.NONE);
        app.run(args);
    }

    @Override
    public void run(String... args) throws Exception {
        if (args.length < 1) {
            System.err.println("Usage: java -jar ai-crawler-2.jar <config-file.json>");
            System.exit(1);
        }

        String configFile = args[0];
        ObjectMapper objectMapper = new ObjectMapper();
        CrawlerConfig config = objectMapper.readValue(new File(configFile), CrawlerConfig.class);

        logger.info("Starting web crawler with config: {}", configFile);
        logger.info("Output directory: {}", config.getOutput());

        crawlerService.startCrawling(config);
    }

}