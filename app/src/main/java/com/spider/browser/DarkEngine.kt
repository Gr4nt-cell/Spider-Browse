package com.spider.browser

/** Dark websites: a script in the page recolours it ([DarkPageScript]). */
internal object DarkEngine {
    /**
     * Verified native-dark-supporting hosts that honor `prefers-color-scheme: dark` (or native night class) cleanly.
     * Light/hybrid sites stay outside so they receive Frame-0 scoped pre-paint dark protection with zero delay.
     */
    private val NATIVE_HOSTS = Regex(
        """(^|\.)(youtube|youtu|youtube-nocookie|google|github|gitlab|reddit|x|twitter|duckduckgo|bing|wikipedia|wikimedia|wiktionary|wikibooks|wikiquote|wikisource|chatgpt|openai|claude|stackoverflow|discord|spotify|vimeo|dailymotion|twitch|netflix|primevideo|hotstar|jiocinema|pornhub|xvideos\d*|xnxx\d*|xhamster\d*|spankbang|eporner|redtube|youporn|tube8)\."""
    )

    /** Sites that read `Sec-CH-Prefers-Color-Scheme` on the server or bind theme deeply at load time. */
    private val SERVER_THEME_HOSTS = Regex(
        """(^|\.)(youtube|youtu|youtube-nocookie|google|bing|duckduckgo|search\.brave|github|gitlab|reddit|wikipedia|wikimedia|vimeo|dailymotion|twitch|netflix|primevideo|hotstar|jiocinema|x|twitter|chatgpt|openai|claude|stackoverflow)\."""
    )

    fun isNativeHost(host: String?): Boolean = !host.isNullOrBlank() && NATIVE_HOSTS.containsMatchIn(host.lowercase())

    fun needsReloadOnFlip(host: String?): Boolean = !host.isNullOrBlank() && SERVER_THEME_HOSTS.containsMatchIn(host.lowercase())

    fun hostKey(host: String?): String = host.orEmpty().lowercase().removePrefix("www.")

    fun fastApplyJs(cfgJson: String): String =
        "(function(){if(window.__spiderDark){window.__spiderDark.apply($cfgJson);return 1;}return 0;})()"

    fun applyJs(cfgJson: String): String =
        "(function(){if(!window.__spiderDark){$JS}if(window.__spiderDark){window.__spiderDark.apply($cfgJson);}})();"

    val JS: String get() = DarkPageScript.JS
}
