package com.pdoviewer.offline;

import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.webkit.*;
import android.widget.Toast;
import java.io.*;
import java.util.*;

/** Offline-only host. No JavaScript bridge, network permission, or filesystem access. */
public final class MainActivity extends Activity {
    private static final String HOME = "https://pdo.local/index.html";
    private static final int PICK = 100;
    private static final long MAX_BYTES = 128L * 1024 * 1024;
    private WebView web;
    private ValueCallback<Uri[]> pending;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        web = new WebView(this);
        setContentView(web);
        // Android 15 enforces edge-to-edge for target 35: keep HTML below system bars.
        web.setOnApplyWindowInsetsListener((view, insets) -> {
            if (android.os.Build.VERSION.SDK_INT >= 30) {
                android.graphics.Insets safe = insets.getInsets(android.view.WindowInsets.Type.systemBars() | android.view.WindowInsets.Type.displayCutout());
                view.setPadding(safe.left, safe.top, safe.right, safe.bottom);
            } else {
                view.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(), insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
            }
            return insets;
        });
        WebSettings settings = web.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(false);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(true); // Only the user-selected document can be uploaded.
        settings.setAllowFileAccessFromFileURLs(false);
        settings.setAllowUniversalAccessFromFileURLs(false);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        settings.setMediaPlaybackRequiresUserGesture(true);
        settings.setSupportMultipleWindows(false);
        settings.setJavaScriptCanOpenWindowsAutomatically(false);
        settings.setCacheMode(WebSettings.LOAD_NO_CACHE);
        web.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest req) { return true; }
            @Override public boolean shouldOverrideUrlLoading(WebView view, String url) { return true; }
            @Override public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest req) {
                if (HOME.equals(req.getUrl().toString()) && "GET".equals(req.getMethod())) {
                    try {
                        Map<String,String> headers = new HashMap<>();
                        headers.put("Cache-Control", "no-store");
                        headers.put("X-Content-Type-Options", "nosniff");
                        headers.put("Content-Security-Policy", "default-src 'none'; script-src 'unsafe-inline' 'unsafe-eval' blob:; style-src 'unsafe-inline'; img-src data: blob:; worker-src blob:; child-src blob:; connect-src 'none'; object-src 'none'; base-uri 'none'; form-action 'none'");
                        return new WebResourceResponse("text/html", "UTF-8", 200, "OK", headers, getAssets().open("index.html"));
                    } catch (IOException error) { return denied(); }
                }
                return denied();
            }
            @Override public void onReceivedSslError(WebView view, android.webkit.SslErrorHandler handler, android.net.http.SslError error) { handler.cancel(); }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback, FileChooserParams params) {
                if (pending != null) { callback.onReceiveValue(null); return true; }
                pending = callback;
                Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                // PDO has no registered MIME type; extension is checked after selection.
                intent.setType("*/*");
                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                try { startActivityForResult(intent, PICK); }
                catch (android.content.ActivityNotFoundException error) {
                    finishPick(null);
                    toast("未找到系统文件选择器");
                }
                return true;
            }
        });
        web.setDownloadListener((url, ua, disposition, mime, length) -> toast("离线查看器不允许下载或打开外部链接"));
        web.loadUrl(HOME);
    }

    private static WebResourceResponse denied() {
        return new WebResourceResponse("text/plain", "UTF-8", 403, "Forbidden", Collections.emptyMap(), new ByteArrayInputStream(new byte[0]));
    }
    private void toast(String text) { Toast.makeText(this, text, Toast.LENGTH_LONG).show(); }
    private void finishPick(Uri[] result) {
        if (pending != null) { pending.onReceiveValue(result); pending = null; }
    }
    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request != PICK) return;
        if (result != RESULT_OK || data == null || data.getData() == null) { finishPick(null); return; }
        Uri uri = data.getData();
        if (!"content".equals(uri.getScheme())) { toast("请选择系统文件中的 PDO 文档"); finishPick(null); return; }
        final ValueCallback<Uri[]> selection = pending;
        new Thread(() -> {
        try {
            String name = "";
            long size = -1;
            try (Cursor cursor = getContentResolver().query(uri, new String[]{OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE}, null, null, null)) {
                if (cursor != null && cursor.moveToFirst()) {
                    name = cursor.getString(0);
                    if (!cursor.isNull(1)) size = cursor.getLong(1);
                }
            }
            if (name == null || !name.toLowerCase(Locale.ROOT).endsWith(".pdo")) throw new IOException("请选择 .pdo 文件");
            if (size > MAX_BYTES) throw new IOException("文件超过 128 MiB，手机上暂不支持");
            // Providers may omit size. Enforce the bound before passing the URI to Chromium.
            try (InputStream stream = getContentResolver().openInputStream(uri)) {
                if (stream == null) throw new IOException("无法读取文件");
                byte[] chunk = new byte[65536]; long count = 0; int n;
                while ((n = stream.read(chunk)) != -1) {
                    count += n;
                    if (count > MAX_BYTES) throw new IOException("文件超过 128 MiB，手机上暂不支持");
                }
            }
            runOnUiThread(() -> { if (!isDestroyed() && pending == selection) finishPick(new Uri[]{uri}); });
        } catch (Exception error) {
            runOnUiThread(() -> {
                if (!isDestroyed() && pending == selection) {
                    toast(error.getMessage() == null ? "无法读取所选文件" : error.getMessage());
                    finishPick(null);
                }
            });
        }
        }, "pdo-file-check").start();
    }
    @Override protected void onPause() { web.onPause(); super.onPause(); }
    @Override protected void onResume() { super.onResume(); if (web != null) web.onResume(); }
    @Override public void onBackPressed() { super.onBackPressed(); }
    @Override protected void onDestroy() {
        finishPick(null);
        if (web != null) { web.stopLoading(); web.setWebChromeClient(null); web.destroy(); web = null; }
        super.onDestroy();
    }
}
