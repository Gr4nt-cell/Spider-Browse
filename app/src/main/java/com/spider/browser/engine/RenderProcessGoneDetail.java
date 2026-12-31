package com.spider.browser.engine;

public class RenderProcessGoneDetail {
    private final boolean crashed;

    RenderProcessGoneDetail(boolean crashed) { this.crashed = crashed; }

    public boolean didCrash() { return crashed; }
}
