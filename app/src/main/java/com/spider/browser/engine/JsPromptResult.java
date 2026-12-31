package com.spider.browser.engine;

public class JsPromptResult extends JsResult {
    JsPromptResult(java.util.function.BiConsumer<Boolean, String> answer) { super(answer); }

    public void confirm(String text) { finish(true, text); }
}
