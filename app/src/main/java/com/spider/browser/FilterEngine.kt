package com.spider.browser

import com.spider.browser.engine.SpiderCore
import java.io.InputStream

/**
 * The filter lists in use. The work is done by Spider WebView's core ([SpiderCore]); this class loads the lists
 * into a new core and puts it in place of the old one when it is complete.
 */
class FilterEngine {
    /** A core without lists knows the usual advertising addresses, so the first page is covered too. */
    @Volatile private var core = SpiderCore(PerfTier.low)
    @Volatile private var genericJs = ""

    @Volatile var ruleCount = 0
        private set
    @Volatile var hostCount = 0
        private set

    /** Hosts to know before the lists are loaded. */
    fun start(hosts: String) { hostCount = core.add(SpiderCore.ListKind.HOSTS, hosts.toByteArray()) }

    /** Reads every list and publishes the result in one step. Call from a background thread. */
    fun rebuild(lists: List<Pair<SpiderCore.ListKind, () -> InputStream?>>) {
        val next = SpiderCore(PerfTier.low)
        var rules = 0
        var hosts = 0
        for ((kind, open) in lists) {
            val bytes = runCatching { open()?.use { it.readBytes() } }.getOrNull() ?: continue
            val count = next.add(kind, bytes)
            when (kind) {
                SpiderCore.ListKind.FILTERS -> rules = count
                SpiderCore.ListKind.HOSTS -> hosts = count
                SpiderCore.ListKind.DANGEROUS -> {}
            }
        }
        genericJs = next.genericScript()
        val old = core
        core = next
        ruleCount = rules
        hostCount = hosts
        old.close()
    }

    /** What the core found: see the FOUND values of [SpiderCore]. */
    fun judge(url: String, pageHost: String, type: Int, flags: Int = 0): Int = core.judge(url, pageHost, type, flags)

    fun isDangerous(host: String): Boolean = core.isDangerous(host)

    /** Document-start script: hides generic ad selectors (skipped on hosts that opted out). */
    fun genericScript(): String = genericJs

    /** CSS for one host: the host's own selectors plus its parents' (example.com rules cover sub.example.com). */
    fun hostCss(host: String): String = core.siteStyle(host)

    companion object {
        const val T_SCRIPT = 1
        const val T_IMAGE = 2
        const val T_CSS = 4
        const val T_XHR = 8
        const val T_SUBDOC = 16
        const val T_MEDIA = 32
        const val T_FONT = 64
        const val T_OTHER = 128
    }
}
