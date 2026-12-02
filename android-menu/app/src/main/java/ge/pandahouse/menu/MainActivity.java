package ge.pandahouse.menu;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.TextView;
import org.json.JSONObject;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class MainActivity extends Activity {
    private WebView web;
    private ValueCallback<Uri[]> fileCallback;
    private static final int FILE_REQUEST = 1001;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        TextView more = new TextView(this);
        more.setText("⋮"); more.setTextSize(26); more.setGravity(Gravity.CENTER_VERTICAL | Gravity.END);
        more.setPadding(16, 4, 24, 4); more.setContentDescription("Menu and administrator options");
        more.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(this, more);
            popup.getMenu().add("Customer menu").setOnMenuItemClickListener(item -> { web.loadUrl(BuildConfig.MENU_URL); return true; });
            popup.getMenu().add("Admin login").setOnMenuItemClickListener(item -> { web.loadUrl(BuildConfig.ADMIN_URL); return true; });
            popup.show();
        });
        root.addView(more, new LinearLayout.LayoutParams(-1, -2));
        web = new WebView(this);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.getSettings().setAllowFileAccess(false);
        web.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                String host = uri.getHost();
                if ("https".equalsIgnoreCase(uri.getScheme()) && (host != null && (host.equals(Uri.parse(BuildConfig.MENU_URL).getHost()) || host.equals(Uri.parse(BuildConfig.ADMIN_URL).getHost())))) return false;
                try { startActivity(new Intent(Intent.ACTION_VIEW, uri)); } catch (Exception ignored) { }
                return true;
            }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback, FileChooserParams params) {
                if (fileCallback != null) fileCallback.onReceiveValue(null);
                fileCallback = callback;
                try { startActivityForResult(params.createIntent(), FILE_REQUEST); return true; }
                catch (Exception e) { fileCallback = null; callback.onReceiveValue(null); return false; }
            }
        });
        root.addView(web, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(root);
        if (state == null) web.loadUrl(BuildConfig.MENU_URL); else web.restoreState(state);
        checkForUpdates();
    }
    @Override protected void onSaveInstanceState(Bundle state) { web.saveState(state); super.onSaveInstanceState(state); }
    @Override public void onBackPressed() { if (web.canGoBack()) web.goBack(); else super.onBackPressed(); }
    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request == FILE_REQUEST && fileCallback != null) { fileCallback.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(result, data)); fileCallback = null; }
    }
    private void checkForUpdates() {
        new Thread(() -> {
            try {
                HttpURLConnection connection = (HttpURLConnection) new URL(BuildConfig.UPDATE_URL).openConnection();
                connection.setConnectTimeout(5000); connection.setReadTimeout(5000);
                if (connection.getResponseCode() != 200) { connection.disconnect(); return; }
                String json = new String(connection.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
                connection.disconnect();
                JSONObject version = new JSONObject(json);
                int latest = version.getInt("versionCode");
                Uri apk = Uri.parse(version.getString("apkUrl"));
                if (latest <= BuildConfig.VERSION_CODE || !"https".equalsIgnoreCase(apk.getScheme()) || !Uri.parse(BuildConfig.UPDATE_URL).getHost().equalsIgnoreCase(apk.getHost())) return;
                runOnUiThread(() -> new AlertDialog.Builder(this).setTitle("Update available").setMessage("A new version of Panda House Menu is available.").setNegativeButton("Later", null).setPositiveButton("Download", (dialog, which) -> { try { startActivity(new Intent(Intent.ACTION_VIEW, apk)); } catch (Exception ignored) {} }).show());
            } catch (Exception ignored) { }
        }).start();
    }
    @Override protected void onDestroy() { if (fileCallback != null) fileCallback.onReceiveValue(null); web.destroy(); super.onDestroy(); }
}
