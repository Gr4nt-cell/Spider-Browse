package com.spider.browser.engine;

import android.webkit.ValueCallback;
import java.util.Map;

/** Site data (localStorage) of every origin in the shared profile. */
public class WebStorage {
    private static final WebStorage INSTANCE = new WebStorage();

    public static WebStorage getInstance() { return INSTANCE; }

    private static android.webkit.WebStorage system() { return android.webkit.WebStorage.getInstance(); }

    @SuppressWarnings("rawtypes")
    public void getOrigins(ValueCallback<Map> callback) { system().getOrigins(callback); }

    public void deleteOrigin(String origin) { system().deleteOrigin(origin); }

    public void deleteAllData() { system().deleteAllData(); }
}
