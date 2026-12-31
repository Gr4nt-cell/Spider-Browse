package com.spider.browser.engine

/** Counterparts of the androidx.webkit entry points the browser uses. */
object WebViewFeature {
    const val DOCUMENT_START_SCRIPT = "DOCUMENT_START_SCRIPT"

    fun isFeatureSupported(feature: String): Boolean = feature == DOCUMENT_START_SCRIPT &&
        androidx.webkit.WebViewFeature.isFeatureSupported(androidx.webkit.WebViewFeature.DOCUMENT_START_SCRIPT)
}

fun interface ScriptHandler {
    fun remove()
}

object WebViewCompat {
    /** Runs [script] in every new document of this page before the page's own scripts. */
    fun addDocumentStartJavaScript(view: WebView, script: String, allowedOriginRules: Set<String>): ScriptHandler =
        view.page.addStartScript(script, allowedOriginRules)
}
