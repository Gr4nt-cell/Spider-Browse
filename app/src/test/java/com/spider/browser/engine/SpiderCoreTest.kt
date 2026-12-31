package com.spider.browser.engine

import com.spider.browser.FilterEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

/** The core seen from Kotlin. The rules themselves are tested in spiderwebview (blood test). */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class)
class SpiderCoreTest {
    @Before fun library() = assumeTrue("run spiderwebview/build.sh host first", SpiderCore.loaded)

    private fun filters(vararg lines: String) = FilterEngine().apply {
        rebuild(listOf(SpiderCore.ListKind.FILTERS to { lines.joinToString("\n").byteInputStream() }))
    }

    @Test fun judgesRequests() {
        val f = filters("||ads.test^\$script", "@@||ads.test/ok^", "a.test##.ad")
        assertEquals(3, f.ruleCount)
        assertEquals(SpiderCore.FOUND_BLOCKED, f.judge("https://ads.test/x.js", "a.test", FilterEngine.T_SCRIPT))
        assertEquals(SpiderCore.FOUND_ALLOWED, f.judge("https://ads.test/ok/x.js", "a.test", FilterEngine.T_SCRIPT))
        assertEquals(0, f.judge("https://ads.test/x.png", "a.test", FilterEngine.T_IMAGE))
        assertEquals(".ad{display:none!important}\n", f.hostCss("www.a.test"))
        assertTrue(f.genericScript().isEmpty())
    }

    @Test fun textThatIsNotAscii() {
        val f = filters("a.test##.pub-é[title=\"広告\"]")
        assertEquals(".pub-é[title=\"広告\"]{display:none!important}\n", f.hostCss("a.test"))
        assertEquals("https://a.test/ü?q=ß", SpiderCore.cleanLink("https://a.test/ü?q=ß&fbclid=1"))
        assertNull(SpiderCore.cleanLink("https://a.test/?q=1"))
    }

    @Test fun longInputs() {
        val f = filters("a.test##.ad", *Array(4000) { "a.test##.ad-$it" })
        assertTrue(f.hostCss("a.test").length > 100_000)
        assertEquals(0, f.judge("https://a.test/" + "x".repeat(200_000), "a.test", 0))
        assertEquals(0, f.judge("", "", 0))
    }

    @Test fun newListsWhileRequestsAreJudged() {
        val f = filters("||ads.test^")
        val wrong = AtomicInteger()
        val pool = Executors.newFixedThreadPool(6)
        repeat(6) {
            pool.execute { repeat(20_000) { if (f.judge("https://ads.test/$it", "a.test", 0) != SpiderCore.FOUND_BLOCKED) wrong.incrementAndGet() } }
        }
        repeat(40) { f.rebuild(listOf(SpiderCore.ListKind.FILTERS to { "||ads.test^\n||b.test^".byteInputStream() })) }
        pool.shutdown()
        assertTrue(pool.awaitTermination(60, TimeUnit.SECONDS))
        assertEquals(0, wrong.get())
    }

    @Test fun aClosedCoreFindsNothing() {
        val core = SpiderCore(false)
        core.add(SpiderCore.ListKind.DANGEROUS, "||evil.test^".toByteArray())
        assertTrue(core.isDangerous("www.evil.test"))
        core.close()
        core.close()
        assertFalse(core.isDangerous("www.evil.test"))
        assertEquals(0, core.judge("https://a.test/ads/", "", 0, 0))
    }
}
