package com.spider.browser.engine

import java.io.Closeable

/**
 * The interface's own mind, written in Blood (spiderwebview/ui_*.blood): what is open, where everything sits, what a
 * touch does. It is told about the browser, answers with pictures to paint and with orders to carry out.
 * Used from the main thread only.
 */
class SpiderUi : Closeable {
    private var handle = if (SpiderCore.loaded) create() else 0L

    fun tell(what: Int, a: Int = 0, b: Int = 0, message: String = "") {
        if (handle != 0L) tell(handle, what, a, b, message.toByteArray(), now())
    }

    fun tap(id: Int) = touch(0, id)
    fun hold(id: Int) = touch(1, id)
    fun flick(id: Int) = touch(3, id)

    /** True when back closed something of the interface. */
    fun back(): Boolean = touch(2, 0) == 1

    private fun touch(kind: Int, id: Int): Int = if (handle == 0L) -1 else touch(handle, kind, id, now())

    fun picture(screen: Int): ByteArray? = if (handle == 0L) null else read(handle, screen, now())

    /** The next order as its name and what it is about, null when there is none. */
    fun order(): Pair<String, String>? {
        val text = if (handle == 0L) "" else read(handle, -1, 0)?.toString(Charsets.UTF_8).orEmpty()
        return if (text.isEmpty()) null else text.substringBefore('\u001f') to text.substringAfter('\u001f', "")
    }

    override fun close() {
        if (handle != 0L) free(handle)
        handle = 0L
    }

    companion object {
        const val SIZE = 1
        const val EDGES = 2
        const val KEYBOARD = 3
        const val LOOK = 4
        const val DOCK = 5
        const val PAGE = 6
        const val TABS = 7
        const val BOOKMARKS = 8
        const val HISTORY = 9
        const val PAST = 10
        const val WEB = 11
        const val MENU = 12
        const val CONTROLS = 13
        const val COUNTS = 14
        const val CLOCK = 15
        const val TYPED = 16
        const val ENTER = 17
        const val OPEN = 18
        const val NOTICE = 19
        const val SWIPE = 20
        const val START = 21
        const val COPIED = 22
        const val UNLOCKED = 23

        const val SCREEN_START = 0
        const val SCREEN_START_PRIVATE = 1
        const val SCREEN_FRONT = 2
        const val SCREEN_NOTICE = 3

        const val OPEN_NOTHING = 0
        const val OPEN_SEARCH = 1
        const val OPEN_TABS = 2
        const val OPEN_MENU = 3

        /** One row of a message; control characters would break the rows apart. */
        fun row(vararg fields: Any): String = buildString {
            for (f in fields) {
                for (c in f.toString()) append(if (c < ' ') ' ' else c)
                append('\u001f')
            }
            append('\u001e')
        }

        private fun now() = System.currentTimeMillis()

        @JvmStatic private external fun create(): Long
        @JvmStatic private external fun free(ui: Long)
        @JvmStatic private external fun tell(ui: Long, what: Int, a: Int, b: Int, message: ByteArray, now: Long): Int
        @JvmStatic private external fun touch(ui: Long, kind: Int, id: Int, now: Long): Int
        @JvmStatic private external fun read(ui: Long, screen: Int, now: Long): ByteArray?
    }
}
