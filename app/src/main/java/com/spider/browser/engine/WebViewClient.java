package com.spider.browser.engine;

import android.graphics.Bitmap;
import android.net.http.SslError;
import android.os.Message;
import android.view.KeyEvent;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;

/** Page callbacks, with the names and order the browser's UI was written for. */
public class WebViewClient {
    public static final int ERROR_UNKNOWN = -1;
    public static final int ERROR_HOST_LOOKUP = -2;
    public static final int ERROR_UNSUPPORTED_AUTH_SCHEME = -3;
    public static final int ERROR_AUTHENTICATION = -4;
    public static final int ERROR_PROXY_AUTHENTICATION = -5;
    public static final int ERROR_CONNECT = -6;
    public static final int ERROR_IO = -7;
    public static final int ERROR_TIMEOUT = -8;
    public static final int ERROR_REDIRECT_LOOP = -9;
    public static final int ERROR_UNSUPPORTED_SCHEME = -10;
    public static final int ERROR_FAILED_SSL_HANDSHAKE = -11;
    public static final int ERROR_BAD_URL = -12;
    public static final int SAFE_BROWSING_THREAT_UNKNOWN = 0;
    public static final int SAFE_BROWSING_THREAT_MALWARE = 1;
    public static final int SAFE_BROWSING_THREAT_PHISHING = 2;
    public static final int SAFE_BROWSING_THREAT_UNWANTED_SOFTWARE = 3;
    public static final int SAFE_BROWSING_THREAT_BILLING = 4;

    public boolean shouldOverrideUrlLoading(WebView view, String url) { return false; }

    public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
        return shouldOverrideUrlLoading(view, request.getUrl().toString());
    }

    public void onPageStarted(WebView view, String url, Bitmap favicon) {}

    public void onPageFinished(WebView view, String url) {}

    public void onLoadResource(WebView view, String url) {}

    public void onPageCommitVisible(WebView view, String url) {}

    public WebResourceResponse shouldInterceptRequest(WebView view, String url) { return null; }

    /** Called off the main thread for every request. A non-null answer stops the request. */
    public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
        return shouldInterceptRequest(view, request.getUrl().toString());
    }

    public void onReceivedError(WebView view, int errorCode, String description, String failingUrl) {}

    public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
        if (request.isForMainFrame()) {
            onReceivedError(view, error.getErrorCode(), error.getDescription().toString(), request.getUrl().toString());
        }
    }

    public void onReceivedHttpError(WebView view, WebResourceRequest request, WebResourceResponse errorResponse) {}

    public void onFormResubmission(WebView view, Message dontResend, Message resend) { dontResend.sendToTarget(); }

    public void doUpdateVisitedHistory(WebView view, String url, boolean isReload) {}

    public void onReceivedSslError(WebView view, SslErrorHandler handler, SslError error) { handler.cancel(); }

    public void onReceivedClientCertRequest(WebView view, ClientCertRequest request) { request.cancel(); }

    public void onReceivedHttpAuthRequest(WebView view, HttpAuthHandler handler, String host, String realm) { handler.cancel(); }

    public boolean shouldOverrideKeyEvent(WebView view, KeyEvent event) { return false; }

    public void onUnhandledKeyEvent(WebView view, KeyEvent event) {}

    public void onScaleChanged(WebView view, float oldScale, float newScale) {}

    public void onReceivedLoginRequest(WebView view, String realm, String account, String args) {}

    public boolean onRenderProcessGone(WebView view, RenderProcessGoneDetail detail) { return false; }

    public void onSafeBrowsingHit(WebView view, WebResourceRequest request, int threatType, SafeBrowsingResponse callback) {
        callback.showInterstitial(true);
    }
}
