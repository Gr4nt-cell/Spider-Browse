package com.spider.browser.engine;

/** The answer to a page's dialog. The page is paused in the engine until one of these is called. */
public class JsResult {
    private final java.util.function.BiConsumer<Boolean, String> answer;
    private boolean done;

    JsResult(java.util.function.BiConsumer<Boolean, String> answer) { this.answer = answer; }

    public void confirm() { finish(true, null); }

    public void cancel() { finish(false, null); }

    final synchronized void finish(boolean ok, String text) {
        if (done) return;
        done = true;
        answer.accept(ok, text);
    }
}
