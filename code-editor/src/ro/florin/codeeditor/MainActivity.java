package ro.florin.codeeditor;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;

public class MainActivity extends Activity {
    private static final int REQ_OPEN = 1001;
    private static final int REQ_SAVE = 1002;
    private String pendingSaveName;
    private String pendingSaveContent;
    private WebView webView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        webView = findViewById(R.id.webview);
        WebSettings s = webView.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(true);
        s.setAllowContentAccess(true);
        s.setBuiltInZoomControls(false);
        webView.setWebViewClient(new WebViewClient());
        webView.setWebChromeClient(new WebChromeClient());
        webView.addJavascriptInterface(new EditorBridge(), "AndroidBridge");
        webView.loadUrl("file:///android_asset/editor.html");
    }

    @Override
    public void onBackPressed() {
        if (webView.canGoBack()) { webView.goBack(); return; }
        super.onBackPressed();
    }

    public class EditorBridge {
        @JavascriptInterface
        public void save(String filename, String content) {
            // Save via the system picker so the user can choose the
            // Download folder (scoped storage: the app cannot write
            // directly to Downloads on Android 10+).
            pendingSaveName = (filename == null || filename.isEmpty()) ? "untitled.txt" : filename;
            pendingSaveContent = (content == null) ? "" : content;
            runOnUiThread(() -> {
                Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT);
                i.addCategory(Intent.CATEGORY_OPENABLE);
                i.setType("text/*");
                i.putExtra(Intent.EXTRA_TITLE, pendingSaveName);
                startActivityForResult(i, REQ_SAVE);
            });
        }

        @JavascriptInterface
        public void openFile() {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("text/*");
            startActivityForResult(i, REQ_OPEN);
        }

        @JavascriptInterface
        public void toast(String msg) {
            runOnUiThread(() -> Toast.makeText(MainActivity.this, msg, Toast.LENGTH_SHORT).show());
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_SAVE && resultCode == RESULT_OK && data != null) {
            Uri uri = data.getData();
            if (uri == null) return;
            try {
                java.io.OutputStream out = getContentResolver().openOutputStream(uri);
                OutputStreamWriter w = new OutputStreamWriter(out, StandardCharsets.UTF_8);
                w.write(pendingSaveContent == null ? "" : pendingSaveContent);
                w.close();
                final String name = pendingSaveName;
                runOnUiThread(() -> {
                    webView.evaluateJavascript("window.setStatus && window.setStatus('Saved ' + " + jsString(name) + " + ' in Downloads');", null);
                    Toast.makeText(MainActivity.this, "Saved: " + name, Toast.LENGTH_LONG).show();
                });
            } catch (Exception e) {
                Toast.makeText(this, "Save failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
            return;
        }
        if (requestCode == REQ_OPEN && resultCode == RESULT_OK && data != null) {
            Uri uri = data.getData();
            if (uri == null) return;
            try {
                InputStream in = getContentResolver().openInputStream(uri);
                BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = r.readLine()) != null) sb.append(line).append('\n');
                r.close();
                String name = uri.getLastPathSegment();
                if (name != null && name.contains("/")) name = name.substring(name.lastIndexOf('/') + 1);
                final String js = "window.loadExternalFile(" + jsString(name) + ", " + jsString(sb.toString()) + ");";
                runOnUiThread(() -> webView.evaluateJavascript(js, null));
            } catch (Exception e) {
                Toast.makeText(this, "Open failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        }
    }

    private static String jsString(String s) {
        if (s == null) s = "";
        return "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r") + "\"";
    }
}
