package com.spider.browser.engine;

import android.content.Context;
import androidx.webkit.UserAgentMetadata;
import androidx.webkit.WebSettingsCompat;
import androidx.webkit.WebViewFeature;
import java.util.ArrayList;
import java.util.List;

/** The settings of a page. */
public final class WebSettings {
    public static final int LOAD_DEFAULT = -1;
    public static final int LOAD_CACHE_ELSE_NETWORK = 1;
    public static final int LOAD_NO_CACHE = 2;
    public static final int LOAD_CACHE_ONLY = 3;
    public static final int MIXED_CONTENT_ALWAYS_ALLOW = 0;
    public static final int MIXED_CONTENT_NEVER_ALLOW = 1;
    public static final int MIXED_CONTENT_COMPATIBILITY_MODE = 2;

    /** The Chrome release to name when the phone does not say which one it has. */
    public static final int CHROME_MAJOR = 145;

    public static String getDefaultUserAgent(Context context) { return android.webkit.WebSettings.getDefaultUserAgent(context); }

    private final android.webkit.WebSettings real;
    private final UserAgentMetadata phoneHints;

    WebSettings(android.webkit.WebSettings real) {
        this.real = real;
        UserAgentMetadata hints = null;
        try {
            if (WebViewFeature.isFeatureSupported(WebViewFeature.USER_AGENT_METADATA)) hints = WebSettingsCompat.getUserAgentMetadata(real);
            // Dark pages are the browser's own work; the engine must not darken them a second time.
            if (WebViewFeature.isFeatureSupported(WebViewFeature.ALGORITHMIC_DARKENING)) WebSettingsCompat.setAlgorithmicDarkeningAllowed(real, false);
            // Without this every request names this app in an X-Requested-With header.
            if (WebViewFeature.isFeatureSupported(WebViewFeature.REQUESTED_WITH_HEADER_ALLOW_LIST)) {
                WebSettingsCompat.setRequestedWithHeaderOriginAllowList(real, java.util.Collections.emptySet());
            }
            // Passkeys go through the phone's password manager.
            if (WebViewFeature.isFeatureSupported(WebViewFeature.WEB_AUTHENTICATION)) {
                WebSettingsCompat.setWebAuthenticationSupport(real, WebSettingsCompat.WEB_AUTHENTICATION_SUPPORT_FOR_BROWSER);
            }
        } catch (Throwable ignored) {}
        phoneHints = hints;
        real.setGeolocationEnabled(true);
    }

    /** Sites compare the client hints with the user agent, so both change together. */
    private void sendHints(boolean desktop) {
        if (phoneHints == null) return;
        try {
            List<UserAgentMetadata.BrandVersion> brands = new ArrayList<>();
            for (UserAgentMetadata.BrandVersion brand : phoneHints.getBrandVersionList()) {
                brands.add(!brand.getBrand().contains("WebView") ? brand : new UserAgentMetadata.BrandVersion.Builder()
                        .setBrand("Google Chrome").setMajorVersion(brand.getMajorVersion()).setFullVersion(brand.getFullVersion()).build());
            }
            UserAgentMetadata.Builder hints = new UserAgentMetadata.Builder(phoneHints);
            if (!brands.isEmpty()) hints.setBrandVersionList(brands);
            if (desktop) {
                hints.setMobile(false).setPlatform("Linux").setPlatformVersion("6.6.0").setArchitecture("x86_64")
                        .setModel("").setBitness(64).setWow64(false);
            }
            WebSettingsCompat.setUserAgentMetadata(real, hints.build());
        } catch (Throwable ignored) {}
    }

    public String getUserAgentString() { return real.getUserAgentString(); }
    public void setUserAgentString(String value) {
        if (value != null && value.equals(real.getUserAgentString())) return;
        real.setUserAgentString(value);
        sendHints(value != null && !value.contains("Mobile") && !value.contains("Android"));
    }
    public int getTextZoom() { return real.getTextZoom(); }
    public void setTextZoom(int value) { if (value > 0 && value != real.getTextZoom()) real.setTextZoom(value); }
    public boolean getJavaScriptEnabled() { return real.getJavaScriptEnabled(); }
    public void setJavaScriptEnabled(boolean value) { real.setJavaScriptEnabled(value); }
    public boolean getBlockNetworkImage() { return real.getBlockNetworkImage(); }
    public void setBlockNetworkImage(boolean value) { real.setBlockNetworkImage(value); }
    public boolean getBlockNetworkLoads() { return real.getBlockNetworkLoads(); }
    public void setBlockNetworkLoads(boolean value) { real.setBlockNetworkLoads(value); }
    public boolean getLoadsImagesAutomatically() { return real.getLoadsImagesAutomatically(); }
    public void setLoadsImagesAutomatically(boolean value) { real.setLoadsImagesAutomatically(value); }
    public boolean getDomStorageEnabled() { return real.getDomStorageEnabled(); }
    public void setDomStorageEnabled(boolean value) { real.setDomStorageEnabled(value); }
    public boolean getDatabaseEnabled() { return real.getDatabaseEnabled(); }
    public void setDatabaseEnabled(boolean value) { real.setDatabaseEnabled(value); }
    public boolean getAllowFileAccess() { return real.getAllowFileAccess(); }
    public void setAllowFileAccess(boolean value) { real.setAllowFileAccess(value); }
    public boolean getAllowContentAccess() { return real.getAllowContentAccess(); }
    public void setAllowContentAccess(boolean value) { real.setAllowContentAccess(value); }
    public boolean getAllowFileAccessFromFileURLs() { return real.getAllowFileAccessFromFileURLs(); }
    public void setAllowFileAccessFromFileURLs(boolean value) { real.setAllowFileAccessFromFileURLs(value); }
    public boolean getAllowUniversalAccessFromFileURLs() { return real.getAllowUniversalAccessFromFileURLs(); }
    public void setAllowUniversalAccessFromFileURLs(boolean value) { real.setAllowUniversalAccessFromFileURLs(value); }
    public void setSupportMultipleWindows(boolean value) { real.setSupportMultipleWindows(value); }
    public boolean supportMultipleWindows() { return real.supportMultipleWindows(); }
    public boolean getJavaScriptCanOpenWindowsAutomatically() { return real.getJavaScriptCanOpenWindowsAutomatically(); }
    public void setJavaScriptCanOpenWindowsAutomatically(boolean value) { real.setJavaScriptCanOpenWindowsAutomatically(value); }
    public boolean getMediaPlaybackRequiresUserGesture() { return real.getMediaPlaybackRequiresUserGesture(); }
    public void setMediaPlaybackRequiresUserGesture(boolean value) { real.setMediaPlaybackRequiresUserGesture(value); }
    public boolean getBuiltInZoomControls() { return real.getBuiltInZoomControls(); }
    public void setBuiltInZoomControls(boolean value) { real.setBuiltInZoomControls(value); }
    public boolean getDisplayZoomControls() { return real.getDisplayZoomControls(); }
    public void setDisplayZoomControls(boolean value) { real.setDisplayZoomControls(value); }
    public void setSupportZoom(boolean value) { real.setSupportZoom(value); }
    public boolean supportZoom() { return real.supportZoom(); }
    public boolean getLoadWithOverviewMode() { return real.getLoadWithOverviewMode(); }
    public void setLoadWithOverviewMode(boolean value) { real.setLoadWithOverviewMode(value); }
    public boolean getUseWideViewPort() { return real.getUseWideViewPort(); }
    public void setUseWideViewPort(boolean value) { real.setUseWideViewPort(value); }
    public boolean getOffscreenPreRaster() { return real.getOffscreenPreRaster(); }
    public void setOffscreenPreRaster(boolean value) { real.setOffscreenPreRaster(value); }
    public boolean getSafeBrowsingEnabled() { return real.getSafeBrowsingEnabled(); }
    public void setSafeBrowsingEnabled(boolean value) { real.setSafeBrowsingEnabled(value); }
    public void setGeolocationEnabled(boolean value) { real.setGeolocationEnabled(value); }
    public int getMixedContentMode() { return real.getMixedContentMode(); }
    public void setMixedContentMode(int value) { real.setMixedContentMode(value); }
    public int getCacheMode() { return real.getCacheMode(); }
    public void setCacheMode(int value) { real.setCacheMode(value); }
}
