package com.spider.browser.engine

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.net.http.SslError
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.Message
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.webkit.DownloadListener
import android.webkit.GeolocationPermissions
import android.webkit.ValueCallback
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import androidx.annotation.RequiresApi
import androidx.webkit.ProfileStore
import java.util.concurrent.atomic.AtomicInteger
import android.webkit.PermissionRequest as SystemPermission
import android.webkit.WebChromeClient as SystemChrome
import android.webkit.WebView as SystemWebView
import android.webkit.WebViewClient as SystemClient
import androidx.webkit.WebViewCompat as SystemCompat
import androidx.webkit.WebViewFeature as SystemFeature

/** Draws a page and runs its scripts with the web engine that is part of the phone. Every callback reaches the browser with [host] as its view. */
internal class SystemPage(private val host: WebView) {
    val view = PageView(host.context, host)
    val settings: WebSettings = WebSettings(view.settings)
    private val microphone = MicrophoneWatch(host.context.applicationContext)
    @Volatile var client: WebViewClient = WebViewClient()
    @Volatile var chrome: WebChromeClient? = null

    val url: String? get() = view.url
    val title: String? get() = view.title
    val favicon: Bitmap? get() = view.favicon
    val progress: Int get() = view.progress
    val hit: WebView.HitTestResult get() = view.hitTestResult.let { WebView.HitTestResult(it.type, it.extra) }
    @Suppress("DEPRECATION")
    val scale: Float get() = view.scale

    init {
        view.webViewClient = ClientBridge()
        view.webChromeClient = ChromeBridge()
        view.setOnTouchListener { _, event -> watchPinch(event); host.touchedFirst(event) }
        view.setOnLongClickListener { host.isLongClickable && host.performLongClick() }
        android.webkit.CookieManager.getInstance().setAcceptCookie(true)
        if (SystemFeature.isFeatureSupported(SystemFeature.DOCUMENT_START_SCRIPT)) {
            view.addJavascriptInterface(microphone, MicrophoneWatch.NAME)
            runCatching { SystemCompat.addDocumentStartJavaScript(view, MicrophoneWatch.SCRIPT, setOf("*")) }
        }
    }

    private var pinched = false
    private val settleZoom = Runnable {
        view.evaluateJavascript("(function(){var v=window.visualViewport,d=document.documentElement;return v&&d?v.scale+','+d.clientWidth:''})()") { answer ->
            val parts = answer?.trim('"')?.split(',').orEmpty()
            val zoom = parts.getOrNull(0)?.toFloatOrNull() ?: return@evaluateJavascript
            val pageWidth = parts.getOrNull(1)?.toFloatOrNull() ?: return@evaluateJavascript
            val fits = pageWidth <= view.width / view.resources.displayMetrics.density * 1.02f
            if (fits && zoom > 1.004f && zoom < 1.2f) view.zoomBy(1f / zoom)
        }
    }

    /** Two fingers brushing the page leave it a touch too wide, with both sides cut off. A zoom that small goes back to normal. */
    private fun watchPinch(event: android.view.MotionEvent) {
        when (event.actionMasked) {
            android.view.MotionEvent.ACTION_DOWN -> { pinched = false; view.removeCallbacks(settleZoom) }
            android.view.MotionEvent.ACTION_POINTER_DOWN -> pinched = true
            android.view.MotionEvent.ACTION_UP, android.view.MotionEvent.ACTION_CANCEL ->
                if (pinched) { pinched = false; view.postDelayed(settleZoom, 280L) }
        }
    }

    private var isolated = false

    /** Private tabs share a profile of their own, which is emptied when the last of them closes. */
    fun setIsolated(value: Boolean) {
        if (!value || isolated || !SystemFeature.isFeatureSupported(SystemFeature.MULTI_PROFILE)) return
        runCatching {
            SystemCompat.setProfile(view, PRIVATE)
            isolated = true
            privatePages.incrementAndGet()
        }
    }

    private var inset = 0
    private var insetScript: ScriptHandler? = null

    fun setBottomInset(dp: Int) {
        if (dp == inset) return
        inset = dp
        insetScript?.remove()
        insetScript = if (dp > 0 && WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT)) {
            addStartScript(insetSource(dp), setOf("*"))
        } else null
        if (view.url != null) view.evaluateJavascript(insetSource(dp), null)
    }

    private fun insetSource(dp: Int) = """(function(){try{if(window!==window.top)return;
var i='__axFloatPad',o=document.getElementById(i);if(o)o.remove();if(!$dp)return;
function a(){var h=document.head||document.documentElement;if(!h||document.getElementById(i))return;
var s=document.createElement('style');s.id=i;s.textContent='html{scroll-padding-bottom:${dp + 8}px!important}body::after{content:"";display:block;height:${dp}px;pointer-events:none}@media(display-mode:fullscreen){body::after{height:0!important}}';h.appendChild(s);}
if(document.head)a();else document.addEventListener('DOMContentLoaded',a,{once:true});}catch(e){}})();"""

    fun setDownloadListener(listener: DownloadListener?) = view.setDownloadListener(listener)

    fun setFindListener(listener: WebView.FindListener?) = view.setFindListener(
        listener?.let { SystemWebView.FindListener { active, count, done -> it.onFindResultReceived(active, count, done) } }
    )

    fun addStartScript(source: String, origins: Set<String>): ScriptHandler {
        val handler = SystemCompat.addDocumentStartJavaScript(view, source, origins)
        return ScriptHandler { runCatching { handler.remove() } }
    }

    @SuppressLint("JavascriptInterface")
    fun addInterface(target: Any, name: String) = view.addJavascriptInterface(target, name)
    fun removeInterface(name: String) = view.removeJavascriptInterface(name)

    fun load(target: String, headers: Map<String, String>) =
        if (headers.isEmpty()) view.loadUrl(target) else view.loadUrl(target, headers)

    fun loadData(base: String?, data: String, mimeType: String?, encoding: String?, history: String?) =
        view.loadDataWithBaseURL(base, data, mimeType, encoding, history)

    fun reload() = view.reload()
    fun stopLoading() = view.stopLoading()
    fun canGo(steps: Int) = view.canGoBackOrForward(steps)
    fun go(steps: Int) = view.goBackOrForward(steps)
    fun clearHistory() = view.clearHistory()

    fun historyList(): WebBackForwardList {
        val list = view.copyBackForwardList()
        return WebBackForwardList(
            List(list.size) { i -> list.getItemAtIndex(i).let { WebHistoryItem(i, it.url.orEmpty(), it.title.orEmpty()) } },
            list.currentIndex,
        )
    }

    fun evaluate(source: String, callback: ValueCallback<String>?) = view.evaluateJavascript(source, callback)
    fun contentHeightCss() = view.contentHeight
    fun resetZoom() = view.setInitialScale(0)
    fun answerHit(message: Message) = view.requestFocusNodeHref(message)
    fun find(query: String) = view.findAllAsync(query)
    fun findNext(forward: Boolean) = view.findNext(forward)
    fun clearFind() = view.clearMatches()

    fun whenDrawn(block: () -> Unit) = view.postVisualStateCallback(0, object : SystemWebView.VisualStateCallback() {
        override fun onComplete(requestId: Long) = block()
    })

    fun setPaused(value: Boolean) = if (value) view.onPause() else view.onResume()

    private var destroyed = false

    fun destroy() {
        if (destroyed) return
        destroyed = true
        microphone.stop()
        (view.parent as? ViewGroup)?.removeView(view)
        view.destroy()
        if (isolated && privatePages.decrementAndGet() == 0) clearPrivate()
    }

    companion object {
        private const val PRIVATE = "private"
        private val privatePages = AtomicInteger()

        private fun clearPrivate() {
            runCatching {
                val profile = ProfileStore.getInstance().getProfile(PRIVATE) ?: return
                profile.cookieManager.removeAllCookies(null)
                profile.webStorage.deleteAllData()
                profile.geolocationPermissions.clearAll()
            }
        }

        /** What a private tab left behind when the app was closed with one open. Before the first page is made. */
        fun forgetPrivate() {
            runCatching {
                if (SystemFeature.isFeatureSupported(SystemFeature.MULTI_PROFILE)) ProfileStore.getInstance().deleteProfile(PRIVATE)
            }
        }
    }

    /**
     * The system web view. Whether the window counts as shown and focused is decided by [host], which keeps a
     * playing video or a call running while the app is in the background.
     */
    class PageView(context: Context, private val host: WebView) : SystemWebView(context) {
        fun rangeX() = computeHorizontalScrollRange()
        fun rangeY() = computeVerticalScrollRange()
        fun showWindow(visibility: Int) { if (isAttachedToWindow) super.onWindowVisibilityChanged(visibility) }
        fun focusWindow(focused: Boolean) { if (isAttachedToWindow) super.onWindowFocusChanged(focused) }

        override fun onWindowVisibilityChanged(visibility: Int) = super.onWindowVisibilityChanged(host.shownVisibility())
        override fun onWindowFocusChanged(hasWindowFocus: Boolean) = super.onWindowFocusChanged(host.shownFocus())

        override fun onScrollChanged(l: Int, t: Int, oldl: Int, oldt: Int) {
            super.onScrollChanged(l, t, oldl, oldt)
            host.mirrorScroll(l, t)
        }
    }

    private inner class ClientBridge : SystemClient() {
        override fun shouldOverrideUrlLoading(view: SystemWebView, request: WebResourceRequest) =
            client.shouldOverrideUrlLoading(host, request)

        override fun onPageStarted(view: SystemWebView, url: String?, favicon: Bitmap?) {
            microphone.stop()
            client.onPageStarted(host, url.orEmpty(), favicon)
        }
        override fun onPageFinished(view: SystemWebView, url: String?) {
            client.onPageFinished(host, url.orEmpty())
            view.removeCallbacks(settleZoom)
            view.postDelayed(settleZoom, 500L)
        }
        override fun onLoadResource(view: SystemWebView, url: String?) = client.onLoadResource(host, url.orEmpty())
        override fun onPageCommitVisible(view: SystemWebView, url: String?) = client.onPageCommitVisible(host, url.orEmpty())
        override fun shouldInterceptRequest(view: SystemWebView, request: WebResourceRequest): WebResourceResponse? =
            client.shouldInterceptRequest(host, request)

        override fun onReceivedError(view: SystemWebView, request: WebResourceRequest, error: android.webkit.WebResourceError) =
            client.onReceivedError(host, request, WebResourceError(error.errorCode, error.description ?: ""))

        override fun onReceivedHttpError(view: SystemWebView, request: WebResourceRequest, response: WebResourceResponse) =
            client.onReceivedHttpError(host, request, response)

        override fun onFormResubmission(view: SystemWebView, dontResend: Message, resend: Message) =
            client.onFormResubmission(host, dontResend, resend)

        override fun doUpdateVisitedHistory(view: SystemWebView, url: String?, isReload: Boolean) =
            client.doUpdateVisitedHistory(host, url.orEmpty(), isReload)

        override fun onReceivedSslError(view: SystemWebView, handler: android.webkit.SslErrorHandler, error: SslError) =
            client.onReceivedSslError(host, object : SslErrorHandler() {
                override fun proceed() = handler.proceed()
                override fun cancel() = handler.cancel()
            }, error)

        override fun onReceivedClientCertRequest(view: SystemWebView, request: android.webkit.ClientCertRequest) =
            client.onReceivedClientCertRequest(host, object : ClientCertRequest() {
                override fun ignore() = request.ignore()
                override fun cancel() = request.cancel()
            })

        override fun onReceivedHttpAuthRequest(view: SystemWebView, handler: android.webkit.HttpAuthHandler, site: String?, realm: String?) =
            client.onReceivedHttpAuthRequest(host, object : HttpAuthHandler() {
                override fun useHttpAuthUsernamePassword() = handler.useHttpAuthUsernamePassword()
                override fun proceed(username: String?, password: String?) = handler.proceed(username, password)
                override fun cancel() = handler.cancel()
            }, site.orEmpty(), realm.orEmpty())

        override fun shouldOverrideKeyEvent(view: SystemWebView, event: KeyEvent) = client.shouldOverrideKeyEvent(host, event)
        override fun onUnhandledKeyEvent(view: SystemWebView, event: KeyEvent) {
            super.onUnhandledKeyEvent(view, event)
            client.onUnhandledKeyEvent(host, event)
        }
        override fun onScaleChanged(view: SystemWebView, oldScale: Float, newScale: Float) = client.onScaleChanged(host, oldScale, newScale)
        override fun onReceivedLoginRequest(view: SystemWebView, realm: String, account: String?, args: String) =
            client.onReceivedLoginRequest(host, realm, account, args)

        @RequiresApi(26)
        override fun onRenderProcessGone(view: SystemWebView, detail: android.webkit.RenderProcessGoneDetail) =
            client.onRenderProcessGone(host, RenderProcessGoneDetail(detail.didCrash()))

        @RequiresApi(27)
        override fun onSafeBrowsingHit(
            view: SystemWebView, request: WebResourceRequest, threatType: Int, callback: android.webkit.SafeBrowsingResponse,
        ) = client.onSafeBrowsingHit(host, request, threatType, object : SafeBrowsingResponse() {
            override fun showInterstitial(allowReporting: Boolean) = callback.showInterstitial(allowReporting)
            override fun proceed(report: Boolean) = callback.proceed(report)
            override fun backToSafety(report: Boolean) = callback.backToSafety(report)
        })
    }

    private inner class ChromeBridge : SystemChrome() {
        override fun getDefaultVideoPoster(): Bitmap? = chrome?.defaultVideoPoster
        override fun onProgressChanged(view: SystemWebView, newProgress: Int) { chrome?.onProgressChanged(host, newProgress) }
        override fun onReceivedTitle(view: SystemWebView, title: String?) { chrome?.onReceivedTitle(host, title.orEmpty()) }
        override fun onReceivedIcon(view: SystemWebView, icon: Bitmap?) { icon?.let { chrome?.onReceivedIcon(host, it) } }

        /** The browser answers with one of its own pages; the engine is given the system view inside it. */
        override fun onCreateWindow(view: SystemWebView, isDialog: Boolean, isUserGesture: Boolean, resultMsg: Message): Boolean {
            val browser = chrome ?: return false
            val wanted = host.WebViewTransport()
            val answer = Handler(Looper.getMainLooper()) {
                (resultMsg.obj as SystemWebView.WebViewTransport).webView = wanted.webView?.page?.view
                resultMsg.sendToTarget()
                true
            }.obtainMessage(0, wanted)
            return browser.onCreateWindow(host, isDialog, isUserGesture, answer)
        }

        override fun onCloseWindow(window: SystemWebView) { chrome?.onCloseWindow(host) }

        override fun onShowFileChooser(view: SystemWebView, callback: ValueCallback<Array<Uri>>, params: FileChooserParams): Boolean =
            chrome?.onShowFileChooser(
                host, callback,
                WebChromeClient.FileChooserParams(
                    params.acceptTypes.orEmpty().filter { it.isNotBlank() }.toTypedArray(),
                    params.mode == FileChooserParams.MODE_OPEN_MULTIPLE, params.isCaptureEnabled,
                ),
            ) == true

        override fun onPermissionRequest(request: android.webkit.PermissionRequest) {
            val browser = chrome ?: return request.deny()
            browser.onPermissionRequest(object : PermissionRequest() {
                override fun getOrigin(): Uri = request.origin
                override fun getResources(): Array<String> = request.resources
                override fun grant(resources: Array<String>) {
                    if (SystemPermission.RESOURCE_AUDIO_CAPTURE in resources) microphone.allowed = true
                    request.grant(resources)
                }
                override fun deny() = request.deny()
            })
        }

        override fun onGeolocationPermissionsShowPrompt(origin: String, callback: GeolocationPermissions.Callback) {
            chrome?.onGeolocationPermissionsShowPrompt(origin, callback)
        }

        override fun onShowCustomView(view: View, callback: CustomViewCallback) {
            chrome?.onShowCustomView(view) { callback.onCustomViewHidden() }
        }

        override fun onHideCustomView() { chrome?.onHideCustomView() }

        private fun answer(result: android.webkit.JsResult) = JsResult { ok, _ -> if (ok) result.confirm() else result.cancel() }

        override fun onJsBeforeUnload(view: SystemWebView, url: String?, message: String?, result: android.webkit.JsResult) =
            chrome?.onJsBeforeUnload(host, url.orEmpty(), message.orEmpty(), answer(result)) == true

        override fun onJsAlert(view: SystemWebView, url: String?, message: String?, result: android.webkit.JsResult) =
            chrome?.onJsAlert(host, url.orEmpty(), message.orEmpty(), answer(result)) == true

        override fun onJsConfirm(view: SystemWebView, url: String?, message: String?, result: android.webkit.JsResult) =
            chrome?.onJsConfirm(host, url.orEmpty(), message.orEmpty(), answer(result)) == true

        override fun onJsPrompt(view: SystemWebView, url: String?, message: String?, value: String?, result: android.webkit.JsPromptResult) =
            chrome?.onJsPrompt(host, url.orEmpty(), message.orEmpty(), value, JsPromptResult { ok, text ->
                if (ok) result.confirm(text ?: value.orEmpty()) else result.cancel()
            }) == true
    }
}

/** Removes what private tabs left behind when the app was closed with one open. Only before a private page is made. */
fun forgetPrivatePages() = SystemPage.forgetPrivate()
