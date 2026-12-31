package com.spider.browser.engine;

public class WebHistoryItem {
    final int entryId;
    private final String url;
    private final String title;

    WebHistoryItem(int entryId, String url, String title) {
        this.entryId = entryId;
        this.url = url;
        this.title = title;
    }

    public String getUrl() { return url; }

    public String getOriginalUrl() { return url; }

    public String getTitle() { return title; }
}
