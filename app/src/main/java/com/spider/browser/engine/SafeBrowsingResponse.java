package com.spider.browser.engine;

public abstract class SafeBrowsingResponse {
    public abstract void showInterstitial(boolean allowReporting);

    public abstract void proceed(boolean report);

    public abstract void backToSafety(boolean report);
}
