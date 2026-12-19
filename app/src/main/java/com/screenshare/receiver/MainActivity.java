package com.screenshare.receiver;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.content.SharedPreferences;

public class MainActivity extends Activity {
    private WebView webView;
    private LinearLayout root;
    private EditText address;
    private TextView status;
    private TextView heading;
    private Button connect;
    private SharedPreferences prefs;
    private boolean pageLoaded = false;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        enterImmersiveMode();
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        prefs = getSharedPreferences("settings", MODE_PRIVATE);

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(12, 12, 12, 8);
        root.setBackgroundColor(Color.WHITE);

        heading = new TextView(this);
        heading.setText("שיתוף מסך מהמחשב");
        heading.setTextSize(22);
        heading.setTextColor(Color.rgb(25, 55, 90));
        heading.setGravity(Gravity.CENTER);
        heading.setPadding(4, 8, 4, 12);
        root.addView(heading, new LinearLayout.LayoutParams(-1, -2));

        address = new EditText(this);
        address.setSingleLine(true);
        address.setTextSize(16);
        address.setHint("כתובת המחשב, לדוגמה: http://192.168.0.82:8765");
        address.setInputType(android.text.InputType.TYPE_CLASS_TEXT |
                android.text.InputType.TYPE_TEXT_VARIATION_URI);
        String saved = prefs.getString("address", "http://192.168.0.82:8765");
        address.setText(saved);
        root.addView(address, new LinearLayout.LayoutParams(-1, -2));

        connect = new Button(this);
        connect.setText("התחבר למחשב");
        root.addView(connect, new LinearLayout.LayoutParams(-1, -2));

        status = new TextView(this);
        status.setText("יש לוודא שהמחשב והמכשיר מחוברים לאותה רשת Wi‑Fi או לנקודה חמה.");
        status.setTextSize(13);
        status.setTextColor(Color.DKGRAY);
        status.setPadding(4, 6, 4, 8);
        root.addView(status, new LinearLayout.LayoutParams(-1, -2));

        webView = new WebView(this);
        webView.setBackgroundColor(Color.BLACK);
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setLoadsImagesAutomatically(true);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageStarted(WebView view, String url, android.graphics.Bitmap favicon) {
                status.setText("מתחבר...");
            }
            @Override
            public void onPageFinished(WebView view, String url) {
                pageLoaded = true;
                status.setText("הדף נטען.");
                showVideoFullScreen();
            }
            @Override
            public void onReceivedError(WebView view, android.webkit.WebResourceRequest request,
                                        android.webkit.WebResourceError error) {
                if (request.isForMainFrame()) {
                    status.setText("לא ניתן להתחבר. בדוק שהשרת פועל ושהכתובת נכונה.");
                    showConnectionControls();
                }
            }
        });
        webView.setWebChromeClient(new WebChromeClient());
        root.addView(webView, new LinearLayout.LayoutParams(-1, 0, 1));

        connect.setOnClickListener(v -> connect());
        address.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_GO ||
                actionId == EditorInfo.IME_ACTION_DONE) {
                connect();
                return true;
            }
            return false;
        });

        setContentView(root);
        if (savedInstanceState == null) {
            webView.loadUrl(saved);
        } else {
            webView.restoreState(savedInstanceState);
        }
    }

    private void enterImmersiveMode() {
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                | View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        );
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) enterImmersiveMode();
    }

    private void showVideoFullScreen() {
        root.setPadding(0, 0, 0, 0);
        root.setBackgroundColor(Color.BLACK);
        heading.setVisibility(View.GONE);
        address.setVisibility(View.GONE);
        connect.setVisibility(View.GONE);
        status.setVisibility(View.GONE);
        webView.setLayoutParams(new LinearLayout.LayoutParams(-1, -1));
        enterImmersiveMode();
    }

    private void showConnectionControls() {
        root.setPadding(12, 12, 12, 8);
        root.setBackgroundColor(Color.WHITE);
        heading.setVisibility(View.VISIBLE);
        address.setVisibility(View.VISIBLE);
        connect.setVisibility(View.VISIBLE);
        status.setVisibility(View.VISIBLE);
        webView.setLayoutParams(new LinearLayout.LayoutParams(-1, 0, 1));
    }

    private void connect() {
        String url = address.getText().toString().trim();
        if (url.isEmpty()) {
            status.setText("יש להקליד כתובת של המחשב.");
            return;
        }
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            url = "http://" + url;
            address.setText(url);
        }
        pageLoaded = false;
        showConnectionControls();
        prefs.edit().putString("address", url).apply();
        ((android.view.inputmethod.InputMethodManager) getSystemService(INPUT_METHOD_SERVICE))
                .hideSoftInputFromWindow(address.getWindowToken(), 0);
        webView.loadUrl(url);
    }

    @Override
    public void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        webView.saveState(outState);
    }

    @Override
    public void onBackPressed() {
        if (pageLoaded) {
            pageLoaded = false;
            showConnectionControls();
        } else if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onDestroy() {
        if (webView != null) webView.destroy();
        super.onDestroy();
    }
}
