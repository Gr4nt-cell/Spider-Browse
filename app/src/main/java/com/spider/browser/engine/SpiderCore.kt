package com.spider.browser.engine

import android.util.Log
import java.io.Closeable
import java.util.concurrent.locks.ReentrantReadWriteLock
import kotlin.concurrent.read
import kotlin.concurrent.write

/**
 * Spider WebView's own core, written in Blood (see spiderwebview/): it reads the filter lists, judges every request
 * a page makes, writes the styles that hide advertising and cleans links. One core holds one set of lists.
 *
 * The library serves one call at a time per core, so calls take turns. A call takes a few microseconds.
 */
class SpiderCore(lowMemory: Boolean) : Closeable {
    enum class ListKind { FILTERS, HOSTS, DANGEROUS }

    private var handle = if (loaded) create(lowMemory) else 0L
    private val life = ReentrantReadWriteLock()
    private val turn = Any()

    private inline fun <T> use(none: T, block: (Long) -> T): T = life.read {
        if (handle == 0L) none else synchronized(turn) { block(handle) }
    }

    /** Adds a list. Gives the number of filter rules, or for the other kinds the number of hosts, known now. */
    fun add(kind: ListKind, list: ByteArray): Int = use(0) { add(it, kind.ordinal, list).toInt().coerceAtLeast(0) }

    /** What was found out about a request: a set of the FOUND bits. [kind] is one of FilterEngine's types or 0. */
    fun judge(address: String, page: String, kind: Int, flags: Int): Int =
        use(0) { judge(it, kind, flags, address.toByteArray(), page.toByteArray()) }.coerceAtLeast(0)

    fun isDangerous(address: String): Boolean = use(false) { dangerous(it, address.toByteArray()) == 1 }

    /** The script that hides advertising on every page. */
    fun genericScript(): String = use("") { text(it, TEXT_GENERIC, NOTHING).decode() }

    /** The styles that hide advertising on one site. */
    fun siteStyle(host: String): String = use("") { text(it, TEXT_SITE, host.toByteArray()).decode() }

    override fun close() = life.write {
        if (handle != 0L) free(handle)
        handle = 0L
    }

    protected fun finalize() = close()

    companion object {
        const val ASK_MAIN = 1
        const val ASK_THIRD = 2
        const val ASK_HOSTS_ONLY = 4

        const val FOUND_BLOCKED = 1
        const val FOUND_ALLOWED = 2
        const val FOUND_HOST = 4
        const val FOUND_KNOWN = 8

        private const val TEXT_GENERIC = 0
        private const val TEXT_SITE = 1
        private const val TEXT_CLEAN_LINK = 2
        private val NOTHING = ByteArray(0)

        val loaded: Boolean = try {
            System.loadLibrary("spiderwebview")
            System.loadLibrary("spiderbridge")
            true
        } catch (e: UnsatisfiedLinkError) {
            Log.e("SpiderCore", "The core is missing: requests are not checked", e)
            false
        }

        /** The address without tracking parameters, or null when there are none. */
        fun cleanLink(address: String): String? =
            if (loaded) text(0, TEXT_CLEAN_LINK, address.toByteArray()).decode().ifEmpty { null } else null

        private fun ByteArray?.decode() = this?.toString(Charsets.UTF_8).orEmpty()

        @JvmStatic private external fun create(low: Boolean): Long
        @JvmStatic private external fun free(core: Long)
        @JvmStatic private external fun add(core: Long, kind: Int, list: ByteArray): Long
        @JvmStatic private external fun judge(core: Long, kind: Int, flags: Int, address: ByteArray, page: ByteArray): Int
        @JvmStatic private external fun dangerous(core: Long, address: ByteArray): Int
        @JvmStatic private external fun text(core: Long, kind: Int, input: ByteArray): ByteArray?
    }
}
