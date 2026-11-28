package com.gulpy.game;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

/** Thin WebView wrapper that runs the HTML5 game bundled in assets/. */
public class MainActivity extends Activity {
    private WebView web;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
                | WindowManager.LayoutParams.FLAG_FULLSCREEN);
        web = new WebView(this);
        web.setBackgroundColor(Color.rgb(11, 6, 32));
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setAllowFileAccess(true);
        s.setSupportZoom(false);
        s.setBuiltInZoomControls(false);
        web.setWebViewClient(new WebViewClient());
        web.setWebChromeClient(new WebChromeClient());
        web.setOverScrollMode(View.OVER_SCROLL_NEVER);
        web.setVerticalScrollBarEnabled(false);
        web.setHorizontalScrollBarEnabled(false);
        setContentView(web);
        if (state != null) web.restoreState(state);
        else web.loadUrl("file:///android_asset/index.html");
        hideSystemUi();
        offerHomeShortcut();
    }

    /**
     * Sideloaded apps get no home-screen icon on Android 8+, so on first launch
     * ask the launcher to pin one (the user confirms in a system dialog).
     * Uses reflection because this is compiled against API 23.
     */
    private void offerHomeShortcut() {
        if (Build.VERSION.SDK_INT < 26) return;
        SharedPreferences prefs = getSharedPreferences("gulpy", MODE_PRIVATE);
        if (prefs.getBoolean("shortcutAsked", false)) return;
        prefs.edit().putBoolean("shortcutAsked", true).apply();
        try {
            Class<?> smClass = Class.forName("android.content.pm.ShortcutManager");
            Object sm = getSystemService(smClass);
            if (sm == null || !(Boolean) smClass.getMethod("isRequestPinShortcutSupported").invoke(sm)) return;
            Intent launch = new Intent(this, MainActivity.class).setAction(Intent.ACTION_MAIN);
            Class<?> builderClass = Class.forName("android.content.pm.ShortcutInfo$Builder");
            Object b = builderClass.getConstructor(android.content.Context.class, String.class).newInstance(this, "gulpy-home");
            builderClass.getMethod("setShortLabel", CharSequence.class).invoke(b, "Gulpy");
            builderClass.getMethod("setIcon", Icon.class).invoke(b, Icon.createWithResource(this, R.mipmap.ic_launcher));
            builderClass.getMethod("setIntent", Intent.class).invoke(b, launch);
            Object info = builderClass.getMethod("build").invoke(b);
            smClass.getMethod("requestPinShortcut", Class.forName("android.content.pm.ShortcutInfo"), android.content.IntentSender.class)
                    .invoke(sm, info, null);
        } catch (Throwable ignored) {
            // launcher doesn't support pinning; the app is still in the app drawer
        }
    }

    private void hideSystemUi() {
        web.setSystemUiVisibility(View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                | View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) hideSystemUi();
    }

    @Override
    protected void onPause() {
        super.onPause();
        web.onPause();
        web.pauseTimers();
    }

    @Override
    protected void onResume() {
        super.onResume();
        web.resumeTimers();
        web.onResume();
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        web.saveState(out);
    }

    @Override
    protected void onDestroy() {
        web.destroy();
        super.onDestroy();
    }
}
