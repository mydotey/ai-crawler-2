package com.mydotey.aicrawler.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import java.util.Map;

public class CrawlerConfig {
    @JsonProperty("cookies")
    private Map<String, String> cookies;

    @JsonProperty("startUrls")
    private List<String> startUrls;

    @JsonProperty("excludeUrls")
    private List<String> excludeUrls;

    @JsonProperty("depth")
    private int depth = 1;

    @JsonProperty("maxCount")
    private int maxCount = 100;

    @JsonProperty("output")
    private String output = "./output";

    @JsonProperty("timeout")
    private int timeout = 30000; // 30 seconds default

    @JsonProperty("threadPoolSize")
    private int threadPoolSize = 10;

    @JsonProperty("paramsToConsider")
    private List<String> paramsToConsider;

    // Getters and setters
    public Map<String, String> getCookies() {
        return cookies;
    }

    public void setCookies(Map<String, String> cookies) {
        this.cookies = cookies;
    }

    public List<String> getStartUrls() {
        return startUrls;
    }

    public void setStartUrls(List<String> startUrls) {
        this.startUrls = startUrls;
    }

    public List<String> getExcludeUrls() {
        return excludeUrls;
    }

    public void setExcludeUrls(List<String> excludeUrls) {
        this.excludeUrls = excludeUrls;
    }

    public int getDepth() {
        return depth;
    }

    public void setDepth(int depth) {
        this.depth = depth;
    }

    public int getMaxCount() {
        return maxCount;
    }

    public void setMaxCount(int maxCount) {
        this.maxCount = maxCount;
    }

    public String getOutput() {
        return output;
    }

    public void setOutput(String output) {
        this.output = output;
    }

    public int getTimeout() {
        return timeout;
    }

    public void setTimeout(int timeout) {
        this.timeout = timeout;
    }

    public int getThreadPoolSize() {
        return threadPoolSize;
    }

    public void setThreadPoolSize(int threadPoolSize) {
        this.threadPoolSize = threadPoolSize;
    }

    public List<String> getParamsToConsider() {
        return paramsToConsider;
    }

    public void setParamsToConsider(List<String> paramsToConsider) {
        this.paramsToConsider = paramsToConsider;
    }
}