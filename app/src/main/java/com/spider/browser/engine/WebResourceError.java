package com.spider.browser.engine;

public class WebResourceError {
    private final int code;
    private final CharSequence description;

    WebResourceError(int code, CharSequence description) {
        this.code = code;
        this.description = description;
    }

    public int getErrorCode() { return code; }

    public CharSequence getDescription() { return description; }
}
