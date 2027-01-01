package com.fahim.iptv;

import android.app.Activity;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.WindowManager;
import android.webkit.*;

public class MainActivity extends Activity {
    // এখানে আপনার GitHub Pages এর link বসান
    private static final String URL = "https://YOUR-USERNAME.github.io/YOUR-REPO/";
    private WebView web;
    private boolean full = false;

    // remote এর জন্য: focus, channel বদল, পুরো screen
    private static final String TV_JS =
        "window.tv=function(c){var r=[].slice.call(document.querySelectorAll('#list .server-btn:not([hidden])'));if(!r.length)return;" +
        "var a=r.findIndex(function(x){return x.classList.contains('active')});var f=r.indexOf(document.activeElement);if(f<0)f=Math.max(a,0);" +
        "if(c=='up'||c=='down'){f=(f+(c=='down'?1:-1)+r.length)%r.length;r[f].focus();r[f].scrollIntoView({block:'nearest'});}" +
        "if(c=='prev'||c=='next'){r[(Math.max(a,0)+(c=='next'?1:-1)+r.length)%r.length].click();}" +
        "if(c=='ok'){if(f==a)return 'full';r[f].click();}};" +
        "var s=document.createElement('style');s.textContent='.server-btn:focus{outline:3px solid #a78bfa}" +
        "body.tvfull #side{display:none!important}body.tvfull #vjs-wrapper{left:0!important;top:0!important;width:100%!important;height:100%!important;border:0;border-radius:0}" +
        "body.tvfull .vjs-control-bar{display:none!important}body.tvfull .vjs-tech{height:100%!important}';document.head.appendChild(s);";

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
        s.setCacheMode(WebSettings.LOAD_NO_CACHE);
        web.setWebChromeClient(new WebChromeClient());
        web.setWebViewClient(new WebViewClient() {
            @Override public void onPageFinished(WebView v, String u) {
                v.evaluateJavascript(TV_JS + (full ? "document.body.classList.add('tvfull');" : ""), null);
            }
        });
        setContentView(web);
        web.loadUrl(URL);
    }

    private void setFull(boolean v) {
        full = v;
        web.evaluateJavascript("document.body.classList.toggle('tvfull'," + v + ")", null);
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent e) {
        String c;
        switch (e.getKeyCode()) {
            case KeyEvent.KEYCODE_DPAD_UP: c = full ? "next" : "up"; break;
            case KeyEvent.KEYCODE_DPAD_DOWN: c = full ? "prev" : "down"; break;
            case KeyEvent.KEYCODE_DPAD_LEFT: case KeyEvent.KEYCODE_CHANNEL_DOWN: c = "prev"; break;
            case KeyEvent.KEYCODE_DPAD_RIGHT: case KeyEvent.KEYCODE_CHANNEL_UP: c = "next"; break;
            case KeyEvent.KEYCODE_DPAD_CENTER: case KeyEvent.KEYCODE_ENTER: c = "ok"; break;
            default: return super.dispatchKeyEvent(e);
        }
        if (e.getAction() == KeyEvent.ACTION_DOWN && e.getRepeatCount() == 0) {
            if (full && c.equals("ok")) setFull(false);
            else web.evaluateJavascript("window.tv&&tv('" + c + "')", r -> { if ("\"full\"".equals(r)) setFull(true); });
        }
        return true;
    }

    @Override public void onBackPressed() { if (full) setFull(false); else super.onBackPressed(); }
    @Override protected void onRestart() { super.onRestart(); web.reload(); }
    @Override protected void onPause() { super.onPause(); web.onPause(); }
    @Override protected void onResume() { super.onResume(); web.onResume(); }
}
