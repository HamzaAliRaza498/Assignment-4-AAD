package com.hamzaaliraza.assignment4.activities;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ProgressBar;

import androidx.appcompat.app.AppCompatActivity;

import com.hamzaaliraza.assignment4.R;
import com.hamzaaliraza.assignment4.utils.PreferenceManager;
import com.hamzaaliraza.assignment4.utils.ThemeManager;

/**
 * WebViewActivity - Display web content inside app
 * Section 7: WebView Integration
 */
public class WebViewActivity extends AppCompatActivity {

    private WebView webView;
    private ProgressBar progressBar;
    private String url;
    private String pageTitle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        PreferenceManager preferenceManager = new PreferenceManager(this);
        ThemeManager.applyTheme(this, preferenceManager.getTheme());

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_webview);

        // Enable back button
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        initViews();
        setupWebView();
        loadUrl();
    }

    private void initViews() {
        webView = findViewById(R.id.webView);
        progressBar = findViewById(R.id.webViewProgressBar);
    }

    /**
     * Section 7: Configure WebView settings
     */
    private void setupWebView() {
        WebSettings webSettings = webView.getSettings();

        // Enable JavaScript
        webSettings.setJavaScriptEnabled(true);

        // Enable DOM storage
        webSettings.setDomStorageEnabled(true);

        // Enable zoom
        webSettings.setBuiltInZoomControls(true);
        webSettings.setDisplayZoomControls(false);

        // Set cache mode
        webSettings.setCacheMode(WebSettings.LOAD_DEFAULT);

        // Set user agent
        webSettings.setUserAgentString(webSettings.getUserAgentString());

        // WebViewClient - Handle page loading
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                super.onPageStarted(view, url, favicon);
                progressBar.setVisibility(View.VISIBLE);
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                progressBar.setVisibility(View.GONE);

                // Update title
                if (getSupportActionBar() != null) {
                    String title = view.getTitle();
                    if (title != null && !title.isEmpty()) {
                        getSupportActionBar().setTitle(title);
                    }
                }
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                // Load URL in WebView instead of external browser
                view.loadUrl(url);
                return true;
            }
        });

        // WebChromeClient - Handle progress
        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                super.onProgressChanged(view, newProgress);
                progressBar.setProgress(newProgress);

                if (newProgress == 100) {
                    progressBar.setVisibility(View.GONE);
                }
            }

            @Override
            public void onReceivedTitle(WebView view, String title) {
                super.onReceivedTitle(view, title);
                if (getSupportActionBar() != null && title != null) {
                    getSupportActionBar().setTitle(title);
                }
            }
        });
    }

    private void loadUrl() {
        // Get URL from intent
        url = getIntent().getStringExtra("url");
        pageTitle = getIntent().getStringExtra("title");

        if (pageTitle != null && getSupportActionBar() != null) {
            getSupportActionBar().setTitle(pageTitle);
        }

        if (url != null && !url.isEmpty()) {
            webView.loadUrl(url);
        } else {
            // Default URL if none provided
            webView.loadUrl("https://dummyjson.com");
        }
    }

    /**
     * Handle back button in WebView
     */
    @Override
    public void onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /**
     * Section 9: Save WebView state
     */
    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        webView.saveState(outState);
    }

    @Override
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        webView.restoreState(savedInstanceState);
    }

    @Override
    protected void onPause() {
        super.onPause();
        webView.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        webView.onResume();
    }

    @Override
    protected void onDestroy() {
        if (webView != null) {
            webView.destroy();
        }
        super.onDestroy();
    }
}
