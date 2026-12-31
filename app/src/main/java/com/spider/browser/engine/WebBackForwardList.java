package com.spider.browser.engine;

import java.util.List;

public class WebBackForwardList {
    private final List<WebHistoryItem> items;
    private final int index;

    WebBackForwardList(List<WebHistoryItem> items, int index) {
        this.items = items;
        this.index = index;
    }

    public WebHistoryItem getCurrentItem() { return getItemAtIndex(index); }

    public int getCurrentIndex() { return index; }

    public WebHistoryItem getItemAtIndex(int i) { return i >= 0 && i < items.size() ? items.get(i) : null; }

    public int getSize() { return items.size(); }
}
