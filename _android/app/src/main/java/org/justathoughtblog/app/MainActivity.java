package org.justathoughtblog.app;
import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.webkit.*;
import android.widget.*;
import android.view.*;
public class MainActivity extends Activity {
 private static final String HOME="https://justathoughtblog.org";
 private WebView web;
 private boolean trusted(Uri u){return "https".equals(u.getScheme()) && "justathoughtblog.org".equals(u.getHost());}
 private void external(Uri u){String s=u.getScheme(); if(!("https".equals(s)||"http".equals(s)||"mailto".equals(s)||"tel".equals(s)))return; try{startActivity(new Intent(Intent.ACTION_VIEW,u));}catch(Exception e){Toast.makeText(this,"No compatible app found",Toast.LENGTH_SHORT).show();}}
 @Override public void onCreate(Bundle state){super.onCreate(state);
 LinearLayout root=new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setBackgroundColor(0xffF6F1E7);
 if(android.os.Build.VERSION.SDK_INT>=30)root.setOnApplyWindowInsetsListener((v,i)->{android.graphics.Insets a=i.getInsets(WindowInsets.Type.systemBars());v.setPadding(a.left,a.top,a.right,a.bottom);return i;});
 if(android.os.Build.VERSION.SDK_INT<30)root.setOnApplyWindowInsetsListener((v,i)->{v.setPadding(i.getSystemWindowInsetLeft(),i.getSystemWindowInsetTop(),i.getSystemWindowInsetRight(),i.getSystemWindowInsetBottom());return i;});
 web=new WebView(this); WebSettings s=web.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setAllowFileAccess(false);s.setAllowContentAccess(false);s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);s.setMediaPlaybackRequiresUserGesture(true);
 web.setWebViewClient(new WebViewClient(){@Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest req){if(!req.isForMainFrame())return false;Uri u=req.getUrl();if(trusted(u))return false;external(u);return true;}});
 web.setWebChromeClient(new WebChromeClient());
 root.addView(web,new LinearLayout.LayoutParams(-1,0,1));
 LinearLayout bar=new LinearLayout(this); bar.setOrientation(LinearLayout.HORIZONTAL); String[] labels={"Home","Explore","Saved","Listen","Share"};String[] paths={"/","/explore/","/saved/","/listen/"};
 for(int j=0;j<labels.length;j++){final int n=j;Button b=new Button(this);b.setText(labels[j]);b.setAllCaps(false);b.setTextSize(12);b.setPadding(0,0,0,0);bar.addView(b,new LinearLayout.LayoutParams(0,-2,1));b.setOnClickListener(v->{if(n<4)web.loadUrl(HOME+paths[n]);else {String url=web.getUrl();if(url!=null&&trusted(Uri.parse(url)))startActivity(Intent.createChooser(new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT,url),"Share article"));}});}
 root.addView(bar);setContentView(root);if(state==null||web.restoreState(state)==null)web.loadUrl(HOME+"/");
 }
 @Override protected void onSaveInstanceState(Bundle out){web.saveState(out);super.onSaveInstanceState(out);}
 @Override public void onBackPressed(){if(web.canGoBack())web.goBack();else super.onBackPressed();}
}
