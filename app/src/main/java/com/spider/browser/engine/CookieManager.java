package com.spider.browser.engine;

import android.webkit.ValueCallback;

/** The cookie jar all tabs, the downloader and the media tools share. */
public class CookieManager {
    private static final CookieManager INSTANCE = new CookieManager();

    public static CookieManager getInstance() { return INSTANCE; }

    private static android.webkit.CookieManager system() { return android.webkit.CookieManager.getInstance(); }

    public String getCookie(String url) { return system().getCookie(url); }

    public void setCookie(String url, String value) { setCookie(url, value, null); }

    public void setCookie(String url, String value, ValueCallback<Boolean> callback) { system().setCookie(url, value, callback); }

    public void removeAllCookies(ValueCallback<Boolean> callback) { system().removeAllCookies(callback); }

    public void flush() { system().flush(); }

    public void setAcceptThirdPartyCookies(WebView view, boolean accept) {
        try {
            jarOf(view).setAcceptThirdPartyCookies(view.page.getView(), accept);
        } catch (RuntimeException ignored) {}
    }

    private static android.webkit.CookieManager jarOf(WebView view) {
        if (androidx.webkit.WebViewFeature.isFeatureSupported(androidx.webkit.WebViewFeature.MULTI_PROFILE)) {
            return androidx.webkit.WebViewCompat.getProfile(view.page.getView()).getCookieManager();
        }
        return android.webkit.CookieManager.getInstance();
    }
}
