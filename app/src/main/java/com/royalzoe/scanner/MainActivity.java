package com.royalzoe.scanner;

import android.annotation.SuppressLint;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "royalzoe_prefs";
    private static final String KEY_TARGET_URL = "target_url";
    private static final String DEFAULT_URL = "http://127.0.0.1:8765";

    private WebView webView;
    private EditText etAppUrl;
    private ProgressBar progressBar;
    private SharedPreferences prefs;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String savedUrl = prefs.getString(KEY_TARGET_URL, DEFAULT_URL);

        etAppUrl = findViewById(R.id.etAppUrl);
        Button btnGoUrl = findViewById(R.id.btnGoUrl);
        Button btnReload = findViewById(R.id.btnReload);
        progressBar = findViewById(R.id.progressBar);
        webView = findViewById(R.id.webView);

        etAppUrl.setText(savedUrl);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
        settings.setUseWideViewPort(true);
        settings.setLoadWithOverviewMode(true);
        settings.setCacheMode(WebSettings.LOAD_DEFAULT);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                view.loadUrl(url);
                return true;
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                if (url != null && !url.isEmpty()) {
                    etAppUrl.setText(url);
                }
            }
        });

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                if (newProgress < 100) {
                    progressBar.setVisibility(View.VISIBLE);
                    progressBar.setProgress(newProgress);
                } else {
                    progressBar.setVisibility(View.GONE);
                }
            }
        });

        btnGoUrl.setOnClickListener(v -> {
            String input = etAppUrl.getText().toString().trim();
            if (input.isEmpty()) {
                input = DEFAULT_URL;
            }
            if (!input.startsWith("http://") && !input.startsWith("https://")) {
                input = "http://" + input;
            }
            prefs.edit().putString(KEY_TARGET_URL, input).apply();
            etAppUrl.setText(input);
            webView.loadUrl(input);
        });

        btnReload.setOnClickListener(v -> webView.reload());

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (webView.canGoBack()) {
                    webView.goBack();
                } else {
                    finish();
                }
            }
        });

        webView.loadUrl(savedUrl);
    }
}
