
package com.nishapurplus.app;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Toast;
import android.os.Handler;
import android.os.Looper;

import java.net.HttpURLConnection;
import java.net.URL;

public class MainActivity extends Activity {

    private WebView webView;
    private Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN,
            WindowManager.LayoutParams.FLAG_FULLSCREEN
        );

        webView = new WebView(this);
        setContentView(webView);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);

        webView.setWebViewClient(new WebViewClient());
        webView.setWebChromeClient(new WebChromeClient());

        webView.loadUrl("file:///android_asset/index.html");

        checkServer();
    }

    private void checkServer() {
        new Thread(() -> {
            boolean online = false;

            try {
                URL url = new URL(
                    "https://nishapur-plus-backend1.onrender.com/health"
                );

                HttpURLConnection connection =
                    (HttpURLConnection) url.openConnection();

                connection.setConnectTimeout(60000);
                connection.setReadTimeout(60000);

                online = connection.getResponseCode() == 200;
                connection.disconnect();

            } catch (Exception e) {
                online = false;
            }

            final boolean result = online;

            handler.post(() -> {
                Toast.makeText(
                    MainActivity.this,
                    result ? "سرور آنلاین است" : "اتصال با سرور برقرار نشد",
                    Toast.LENGTH_LONG
                ).show();
            });

        }).start();
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
}
