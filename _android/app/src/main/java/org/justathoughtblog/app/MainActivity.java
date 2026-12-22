package org.justathoughtblog.app;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.content.Intent;
import android.net.Uri;
import android.webkit.*;
import android.widget.*;
import android.view.*;

public class MainActivity extends Activity {
 private static final String HOME="https://justathoughtblog.org";
 private WebView web;
 private LinearLayout root;
 private final Handler handler=new Handler(Looper.getMainLooper());
 private boolean trusted(Uri u){return "https".equals(u.getScheme()) && "justathoughtblog.org".equals(u.getHost()) && (u.getPort()==-1 || u.getPort()==443);}
 private void external(Uri u){String s=u.getScheme(); if(!("https".equals(s)||"http".equals(s)||"mailto".equals(s)||"tel".equals(s)))return; try{startActivity(new Intent(Intent.ACTION_VIEW,u));}catch(Exception e){Toast.makeText(this,"No compatible app found",Toast.LENGTH_SHORT).show();}}
 private void theme(boolean dark){
  int color=dark?0xff181914:0xffF6F1E7;
  root.setBackgroundColor(color); web.setBackgroundColor(color);
  getWindow().setStatusBarColor(color);getWindow().setNavigationBarColor(color);
  getWindow().getDecorView().setSystemUiVisibility(dark?0:View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
 }
 private void activate(){
  if(web.getUrl()==null||!trusted(Uri.parse(web.getUrl())))return;
  web.evaluateJavascript("(function(){var h=document.documentElement;if(!h)return false;h.classList.add('jat-app-mode','jat-ios-standalone');var b=document.body;if(!b)return false;var dark=b.classList.contains('dark-mode');var logo=document.querySelector('.jat-app-header__brand img');if(logo){var src='/img/brand/logos/logo-mark/'+(dark?'dark':'light')+'/just-a-thought-mark-256px.webp';if(logo.getAttribute('src')!==src)logo.setAttribute('src',src);}var nav=document.querySelector('.jat-app-nav');if(nav&&!nav.dataset.androidOrdered){var saved=nav.querySelector('a[href$=\"/saved/\"]');var listen=nav.querySelector('a[href$=\"/listen/\"]');if(saved&&listen)nav.insertBefore(saved,listen);nav.dataset.androidOrdered='true';}if(!document.getElementById('android-shell-style')){var st=document.createElement('style');st.id='android-shell-style';st.textContent='html.jat-app-mode .jat-app-home__intro{padding:4px 2px 16px} html.jat-app-mode .jat-app-home__intro h1{font-size:clamp(1.65rem,7vw,2.2rem)} html.jat-app-mode .jat-app-home{padding-top:12px} html.jat-app-mode .jat-app-nav__item.is-active{background:var(--jat-surface-emphasis);border-radius:12px}';h.appendChild(st);}return dark;})()",value->{if("true".equals(value)||"false".equals(value))theme("true".equals(value));});
 }
 private final Runnable sync=new Runnable(){public void run(){activate();handler.postDelayed(this,500);}};
 @Override public void onCreate(Bundle state){super.onCreate(state);
 root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);
 if(android.os.Build.VERSION.SDK_INT>=30)root.setOnApplyWindowInsetsListener((v,i)->{android.graphics.Insets a=i.getInsets(WindowInsets.Type.systemBars());v.setPadding(a.left,a.top,a.right,a.bottom);return i;});
 else root.setOnApplyWindowInsetsListener((v,i)->{v.setPadding(i.getSystemWindowInsetLeft(),i.getSystemWindowInsetTop(),i.getSystemWindowInsetRight(),i.getSystemWindowInsetBottom());return i;});
 web=new WebView(this);WebSettings s=web.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setAllowFileAccess(false);s.setAllowContentAccess(false);s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);s.setMediaPlaybackRequiresUserGesture(true);
 s.setUserAgentString(s.getUserAgentString()+" JustAThoughtAndroid/0.1.0");
 web.setWebViewClient(new WebViewClient(){
 @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest req){if(!req.isForMainFrame())return false;Uri u=req.getUrl();if(trusted(u))return false;external(u);return true;}
 @Override public void onPageCommitVisible(WebView v,String url){activate();}
 @Override public void onPageFinished(WebView v,String url){activate();}
 });
 web.setWebChromeClient(new WebChromeClient());
 root.addView(web,new LinearLayout.LayoutParams(-1,-1));setContentView(root);theme(false);
 if(state==null||web.restoreState(state)==null)web.loadUrl(HOME+"/");
 }
 @Override protected void onResume(){super.onResume();handler.removeCallbacks(sync);handler.post(sync);}
 @Override protected void onPause(){handler.removeCallbacks(sync);super.onPause();}
 @Override protected void onSaveInstanceState(Bundle out){web.saveState(out);super.onSaveInstanceState(out);}
 @Override public void onBackPressed(){if(web.canGoBack())web.goBack();else super.onBackPressed();}
}
