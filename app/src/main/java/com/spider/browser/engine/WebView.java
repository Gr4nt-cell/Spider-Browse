package com.spider.browser.engine;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.net.http.SslCertificate;
import android.os.Message;
import android.print.PrintDocumentAdapter;
import android.view.MotionEvent;
import android.webkit.DownloadListener;
import android.webkit.ValueCallback;
import android.widget.FrameLayout;
import java.util.Collections;
import java.util.Map;

/**
 * A web page inside Spider WebView. It offers the part of Android's WebView API the browser is written against.
 * {@link SpiderCore} judges what the page asks for; {@link SystemPage}, a view inside this one, draws it. The class
 * is Java so that Kotlin callers see the same nullability and properties as with the system class.
 */
public class WebView extends FrameLayout {
    public static final int RENDERER_PRIORITY_WAIVED = 0;
    public static final int RENDERER_PRIORITY_BOUND = 1;
    public static final int RENDERER_PRIORITY_IMPORTANT = 2;

    public interface FindListener {
        void onFindResultReceived(int activeMatchOrdinal, int numberOfMatches, boolean isDoneCounting);
    }

    public abstract static class VisualStateCallback { public abstract void onComplete(long requestId); }

    public class WebViewTransport {
        private WebView webView;

        public synchronized void setWebView(WebView value) { webView = value; }

        public synchronized WebView getWebView() { return webView; }
    }

    public static class HitTestResult {
        public static final int UNKNOWN_TYPE = 0;
        public static final int IMAGE_TYPE = 5;
        public static final int SRC_ANCHOR_TYPE = 7;
        public static final int SRC_IMAGE_ANCHOR_TYPE = 8;
        public static final int EDIT_TEXT_TYPE = 9;

        private final int type;
        private final String extra;

        HitTestResult(int type, String extra) {
            this.type = type;
            this.extra = extra;
        }

        public int getType() { return type; }

        public String getExtra() { return extra; }
    }

    final SystemPage page;

    public WebView(Context context) {
        super(context);
        page = new SystemPage(this);
        addView(page.getView(), new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
    }

    /** The phone's web engine, or null when it has none that works. */
    public static PackageInfo getCurrentWebViewPackage() { return android.webkit.WebView.getCurrentWebViewPackage(); }

    public WebSettings getSettings() { return page.getSettings(); }

    /** Empty room below the page, in dp, for a toolbar that floats over it. */
    public void setBottomInset(int dp) { page.setBottomInset(dp); }

    /** Keeps this page's cookies and storage apart from the shared profile. Call before the first load. */
    public void setIsolated(boolean isolated) { page.setIsolated(isolated); }

    public WebViewClient getWebViewClient() { return page.getClient(); }

    public void setWebViewClient(WebViewClient client) { page.setClient(client); }

    public WebChromeClient getWebChromeClient() { return page.getChrome(); }

    public void setWebChromeClient(WebChromeClient client) { page.setChrome(client); }

    public void setDownloadListener(DownloadListener listener) { page.setDownloadListener(listener); }

    public void setFindListener(FindListener listener) { page.setFindListener(listener); }

    public void loadUrl(String url) { loadUrl(url, Collections.emptyMap()); }

    public void loadUrl(String url, Map<String, String> headers) { page.load(url, headers); }

    public void loadData(String data, String mimeType, String encoding) {
        loadDataWithBaseURL(null, data, mimeType, encoding, null);
    }

    public void loadDataWithBaseURL(String baseUrl, String data, String mimeType, String encoding, String historyUrl) {
        page.loadData(baseUrl, data, mimeType, encoding, historyUrl);
    }

    public void reload() { page.reload(); }

    public void stopLoading() { page.stopLoading(); }

    public boolean canGoBack() { return page.canGo(-1); }

    public boolean canGoForward() { return page.canGo(1); }

    public boolean canGoBackOrForward(int steps) { return page.canGo(steps); }

    public void goBack() { page.go(-1); }

    public void goForward() { page.go(1); }

    public void goBackOrForward(int steps) { page.go(steps); }

    public WebBackForwardList copyBackForwardList() { return page.historyList(); }

    public String getUrl() { return page.getUrl(); }

    public String getOriginalUrl() { return page.getUrl(); }

    public String getTitle() { return page.getTitle(); }

    public android.graphics.Bitmap getFavicon() { return page.getFavicon(); }

    public int getProgress() { return page.getProgress(); }

    public SslCertificate getCertificate() { return page.getView().getCertificate(); }

    public void evaluateJavascript(String script, ValueCallback<String> callback) { page.evaluate(script, callback); }

    public void addJavascriptInterface(Object object, String name) { page.addInterface(object, name); }

    public void removeJavascriptInterface(String name) { page.removeInterface(name); }

    /** Page pixels per CSS pixel. */
    public float getScale() { return page.getScale(); }

    /** Document height in CSS pixels. */
    public int getContentHeight() { return page.contentHeightCss(); }

    public void setInitialScale(int percent) { page.resetZoom(); }

    public HitTestResult getHitTestResult() { return page.getHit(); }

    public void requestFocusNodeHref(Message message) { page.answerHit(message); }

    public void findAllAsync(String query) { page.find(query); }

    public void findNext(boolean forward) { page.findNext(forward); }

    public void clearMatches() { page.clearFind(); }

    public void postVisualStateCallback(long requestId, VisualStateCallback callback) {
        page.whenDrawn(() -> {
            callback.onComplete(requestId);
            return kotlin.Unit.INSTANCE;
        });
    }

    public PrintDocumentAdapter createPrintDocumentAdapter(String documentName) {
        return page.getView().createPrintDocumentAdapter(documentName);
    }

    public void clearHistory() { page.clearHistory(); }

    public void clearCache(boolean includeDiskFiles) { page.getView().clearCache(includeDiskFiles); }

    public void clearFormData() { page.getView().clearFormData(); }

    public void setRendererPriorityPolicy(int priority, boolean waivedWhenNotVisible) {
        page.getView().setRendererPriorityPolicy(priority, waivedWhenNotVisible);
    }

    public void onPause() { page.setPaused(true); }

    public void onResume() { page.setPaused(false); }

    public void pauseTimers() { page.getView().pauseTimers(); }

    public void resumeTimers() { page.getView().resumeTimers(); }

    public void destroy() { page.destroy(); }

    // The system web view is a child that covers this view. The browser talks to this view only, so what it asks
    // of a view (touches, scroll position, background, visibility) is passed on in both directions. The view's own
    // constructor already calls some of these, before there is a page.

    private OnTouchListener touchListener;
    private int shownVisibility = VISIBLE;
    private boolean shownFocus;

    @Override public void setOnTouchListener(OnTouchListener listener) {
        touchListener = listener;
    }

    boolean touchedFirst(MotionEvent event) { return touchListener != null && touchListener.onTouch(this, event); }

    /** The child scrolled. This view scrolls along and the child is moved back, so scrollY and its listeners are right. */
    void mirrorScroll(int x, int y) {
        page.getView().setTranslationX(x);
        page.getView().setTranslationY(y);
        super.scrollTo(x, y);
    }

    int shownVisibility() { return shownVisibility; }

    boolean shownFocus() { return shownFocus; }

    @Override public void setBackgroundColor(int color) {
        if (page != null) page.getView().setBackgroundColor(color);
    }

    @Override public void setVerticalScrollBarEnabled(boolean enabled) {
        super.setVerticalScrollBarEnabled(enabled);
        if (page != null) page.getView().setVerticalScrollBarEnabled(enabled);
    }

    @Override public void setHorizontalScrollBarEnabled(boolean enabled) {
        super.setHorizontalScrollBarEnabled(enabled);
        if (page != null) page.getView().setHorizontalScrollBarEnabled(enabled);
    }

    @Override public void setOverScrollMode(int mode) {
        super.setOverScrollMode(mode);
        if (page != null) page.getView().setOverScrollMode(mode);
    }

    @Override public boolean canScrollVertically(int direction) {
        return page.getView().canScrollVertically(direction);
    }

    @Override public boolean canScrollHorizontally(int direction) {
        return page.getView().canScrollHorizontally(direction);
    }

    @Override public void scrollTo(int x, int y) {
        page.getView().scrollTo(x, y);
    }

    @Override protected int computeVerticalScrollRange() {
        return page.getView().rangeY();
    }

    @Override protected int computeHorizontalScrollRange() {
        return page.getView().rangeX();
    }

    @Override public void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        shownVisibility = visibility;
        page.getView().showWindow(visibility);
    }

    @Override public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        shownFocus = hasFocus;
        page.getView().focusWindow(hasFocus);
    }
}
