package com.noreels.app;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.webkit.CookieManager;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

/**
 * Opens instagram.com inside the app and hides Reels (and optionally all posts)
 * while the "On" switch is enabled. You sign in on instagram.com itself, exactly
 * as in a browser; the app never sees or stores your password.
 */
public class MainActivity extends Activity {

    private static final String HOME = "https://www.instagram.com/";
    private static final String PREFS = "noreels";

    private WebView web;
    private SharedPreferences prefs;
    private String script = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        script = readAsset("noreels.js");

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.WHITE);

        // Top bar: title, On/Off switch, "Hide all posts" checkbox.
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        int pad = dp(12);
        bar.setPadding(pad, dp(8), pad, dp(8));
        bar.setBackgroundColor(0xFFF6F5F2);

        TextView title = new TextView(this);
        title.setText("NoReels");
        title.setTextSize(18);
        title.setTextColor(0xFFD6336C);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        bar.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        CheckBox allPosts = new CheckBox(this);
        allPosts.setText("Hide posts");
        allPosts.setChecked(prefs.getBoolean("hideAll", true));
        bar.addView(allPosts);

        Switch enabled = new Switch(this);
        enabled.setText("On  ");
        enabled.setChecked(prefs.getBoolean("enabled", true));
        bar.addView(enabled);

        root.addView(bar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        web = new WebView(this);
        root.addView(web, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        setContentView(root);

        setupWebView();

        CompoundButton.OnCheckedChangeListener changed = (button, checked) -> {
            prefs.edit()
                    .putBoolean("enabled", enabled.isChecked())
                    .putBoolean("hideAll", allPosts.isChecked())
                    .apply();
            web.reload(); // Reloading clears the hiding when switched off, and re-applies it when on.
        };
        enabled.setOnCheckedChangeListener(changed);
        allPosts.setOnCheckedChangeListener(changed);

        if (savedInstanceState != null) {
            web.restoreState(savedInstanceState);
        } else {
            web.loadUrl(HOME);
        }
    }

    private void setupWebView() {
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setLoadWithOverviewMode(true);
        // Some sign-in pages refuse WebViews, so identify as a normal mobile browser.
        s.setUserAgentString(s.getUserAgentString().replace("; wv", ""));

        CookieManager cm = CookieManager.getInstance();
        cm.setAcceptCookie(true);
        cm.setAcceptThirdPartyCookies(web, true);

        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                String host = request.getUrl().getHost();
                if (host != null && (host.endsWith("instagram.com")
                        || host.endsWith("facebook.com")
                        || host.endsWith("fb.com")
                        || host.endsWith("cdninstagram.com"))) {
                    return false; // stay inside the app
                }
                startActivity(new Intent(Intent.ACTION_VIEW, request.getUrl()));
                return true;
            }

            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                inject(view);
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                inject(view);
                CookieManager.getInstance().flush();
            }
        });
    }

    private void inject(WebView view) {
        if (!prefs.getBoolean("enabled", true) || script.isEmpty()) return;
        boolean hideAll = prefs.getBoolean("hideAll", true);
        view.evaluateJavascript("window.__NR_CFG={hideAll:" + hideAll + "};" + script, null);
    }

    private String readAsset(String name) {
        try (InputStream in = getAssets().open(name)) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            return out.toString("UTF-8");
        } catch (Exception e) {
            return "";
        }
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        web.saveState(outState);
    }

    @Override
    public void onBackPressed() {
        if (web.canGoBack()) web.goBack(); else super.onBackPressed();
    }
}
