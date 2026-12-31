package com.spider.browser.engine;

import android.app.Activity;
import android.content.ClipData;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Message;
import android.view.View;
import android.webkit.GeolocationPermissions;
import android.webkit.MimeTypeMap;
import android.webkit.ValueCallback;
import java.util.ArrayList;
import java.util.List;

public class WebChromeClient {
    public interface CustomViewCallback { void onCustomViewHidden(); }

    public static class FileChooserParams {
        public static final int MODE_OPEN = 0;
        public static final int MODE_OPEN_MULTIPLE = 1;

        private final String[] acceptTypes;
        private final boolean multiple;

        private final boolean capture;

        FileChooserParams(String[] acceptTypes, boolean multiple, boolean capture) {
            this.capture = capture;
            this.acceptTypes = acceptTypes;
            this.multiple = multiple;
        }

        public static Uri[] parseResult(int resultCode, Intent data) {
            if (resultCode != Activity.RESULT_OK || data == null) return null;
            ClipData clip = data.getClipData();
            if (clip != null && clip.getItemCount() > 0) {
                Uri[] uris = new Uri[clip.getItemCount()];
                for (int i = 0; i < uris.length; i++) uris[i] = clip.getItemAt(i).getUri();
                return uris;
            }
            return data.getData() == null ? null : new Uri[] {data.getData()};
        }

        public int getMode() { return multiple ? MODE_OPEN_MULTIPLE : MODE_OPEN; }

        public String[] getAcceptTypes() { return acceptTypes; }

        public boolean isCaptureEnabled() { return capture; }

        public CharSequence getTitle() { return null; }

        public String getFilenameHint() { return null; }

        public Intent createIntent() {
            List<String> types = new ArrayList<>();
            for (String accept : acceptTypes) {
                String type = accept.trim().toLowerCase(java.util.Locale.ROOT);
                if (type.startsWith(".")) type = MimeTypeMap.getSingleton().getMimeTypeFromExtension(type.substring(1));
                if (type != null && type.indexOf('/') > 0) types.add(type);
            }
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT).addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType(types.size() == 1 ? types.get(0) : "*/*");
            if (types.size() > 1) intent.putExtra(Intent.EXTRA_MIME_TYPES, types.toArray(new String[0]));
            intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, multiple);
            return intent;
        }
    }

    public Bitmap getDefaultVideoPoster() { return null; }

    public void onProgressChanged(WebView view, int newProgress) {}

    public void onReceivedTitle(WebView view, String title) {}

    public void onReceivedIcon(WebView view, Bitmap icon) {}

    public boolean onCreateWindow(WebView view, boolean isDialog, boolean isUserGesture, Message resultMsg) { return false; }

    public void onCloseWindow(WebView window) {}

    public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback, FileChooserParams params) { return false; }

    public void onPermissionRequest(PermissionRequest request) { request.deny(); }

    public void onGeolocationPermissionsShowPrompt(String origin, GeolocationPermissions.Callback callback) {}

    public void onShowCustomView(View view, CustomViewCallback callback) {}

    public void onHideCustomView() {}

    public boolean onJsBeforeUnload(WebView view, String url, String message, JsResult result) { return false; }

    public boolean onJsAlert(WebView view, String url, String message, JsResult result) { return false; }

    public boolean onJsConfirm(WebView view, String url, String message, JsResult result) { return false; }

    public boolean onJsPrompt(WebView view, String url, String message, String value, JsPromptResult result) { return false; }
}
