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
import android.speech.tts.*;
import org.json.*;
import java.util.*;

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
 private TextToSpeech tts;
 private boolean ready=false,paused=false;
 private String narration="";
 private int offset=0, serial=0;
 private float speed=1;
 private void status(String message){if(web!=null&&web.getUrl()!=null&&trusted(Uri.parse(web.getUrl())))web.evaluateJavascript("window.jatNativeStatus&&window.jatNativeStatus("+JSONObject.quote(message)+")",null);}
 private void nextChunk(){
 if(!ready||paused)return;
 if(offset>=narration.length()){status("Reflection finished.");narration="";return;}
 int end=Math.min(narration.length(),offset+700);
 if(end<narration.length()){int space=narration.lastIndexOf(' ',end);if(space>offset)end=space+1;}
 String id=serial+":"+end;
 if(tts.speak(narration.substring(offset,end),TextToSpeech.QUEUE_FLUSH,null,id)==TextToSpeech.ERROR)status("Narration could not start. Check Android text-to-speech settings.");
 }
 private void stopNarration(){serial++;if(tts!=null)tts.stop();narration="";offset=0;paused=false;}
 private void commands(String value){
 try{Object decoded=new JSONTokener(value).nextValue();if(!(decoded instanceof String))return;JSONArray list=new JSONArray((String)decoded);
 for(int i=0;i<list.length();i++){JSONObject c=list.getJSONObject(i);String action=c.optString("action");
 if("stop".equals(action)){stopNarration();status("Playback stopped.");}
 else if("pause".equals(action)&&!narration.isEmpty()){if(paused){paused=false;nextChunk();status("Playing reflection.");}else{paused=true;serial++;tts.stop();status("Paused. Tap Pause again to resume.");}}
 else if("play".equals(action)){if(!ready){status("Android narration unavailable. Check text-to-speech settings.");continue;}String t=c.optString("text").trim();if(t.isEmpty()||t.length()>200000)continue;
 if(paused&&t.equals(narration)){paused=false;nextChunk();status("Playing reflection.");continue;}
 stopNarration();narration=t;speed=(float)Math.max(.5,Math.min(2,c.optDouble("rate",1)));tts.setSpeechRate(speed);status("Playing with Android narration.");nextChunk();}
 }}catch(JSONException ignored){}
 }
 private void activate(){
  if(web.getUrl()==null||!trusted(Uri.parse(web.getUrl())))return;
  web.evaluateJavascript("(function(){var h=document.documentElement;if(!h)return false;h.classList.add('jat-app-mode','jat-ios-standalone');var b=document.body;if(!b)return false;var dark=b.classList.contains('dark-mode');var logo=document.querySelector('.jat-app-header__brand img');if(logo){var src='/img/brand/logos/logo-mark/'+(dark?'dark/just-a-thought-mark-dark-256px.webp':'light/just-a-thought-mark-256px.webp');if(logo.getAttribute('src')!==src)logo.setAttribute('src',src);}var nav=document.querySelector('.jat-app-nav');if(nav&&!nav.dataset.androidOrdered){var saved=nav.querySelector('a[href$=\"/saved/\"]');var listen=nav.querySelector('a[href$=\"/listen/\"]');if(saved&&listen)nav.insertBefore(saved,listen);nav.dataset.androidOrdered='true';}if(!document.getElementById('android-shell-style')){var st=document.createElement('style');st.id='android-shell-style';st.textContent='html.jat-app-mode .jat-app-home__intro{padding:4px 2px 16px} html.jat-app-mode .jat-app-home__intro h1{font-size:clamp(1.65rem,7vw,2.2rem)} html.jat-app-mode .jat-app-home{padding-top:12px} html.jat-app-mode .jat-app-nav__item.is-active{background:var(--jat-surface-emphasis);border-radius:12px} html.jat-app-mode body{padding-top:58px!important;padding-bottom:72px!important}html.jat-app-mode .jat-app-header{top:0!important;min-height:58px!important;height:58px!important;padding:8px 18px!important;align-items:center!important;box-sizing:border-box!important;background:#F6F1E7!important}html.jat-app-mode .jat-app-nav{bottom:0!important;min-height:64px!important;height:64px!important;padding:6px 8px!important;box-sizing:border-box!important;background:#F6F1E7!important;backdrop-filter:none!important}html.jat-app-mode body.dark-mode .jat-app-header,html.jat-app-mode body.dark-mode .jat-app-nav{background:#181914!important}html.jat-app-mode .jat-more-page{padding:16px;max-width:760px;margin:auto}html.jat-app-mode .jat-more-hero__image,html.jat-app-mode .jat-listen-hero-image{display:none!important}html.jat-app-mode .jat-more-hero h1,html.jat-app-mode .jat-listen-hero h1{font-size:1.8rem!important;line-height:1.15}html.jat-app-mode .jat-more-section h2{font-size:1.3rem}html.jat-app-mode .jat-more-links{display:grid;gap:8px}html.jat-app-mode .jat-more-links a{display:grid;grid-template-columns:24px 1fr 16px;align-items:center;gap:12px;padding:14px;border:1px solid var(--jat-border-subtle);border-radius:10px;text-decoration:none}html.jat-app-mode .jat-more-links strong,html.jat-app-mode .jat-more-links small{display:block}html.jat-app-mode .jat-more-links small{font-size:.8rem;color:var(--jat-text-muted)}html.jat-app-mode .jat-more-appearance{display:flex;align-items:center;gap:12px;padding:12px;border:1px solid var(--jat-border-subtle);border-radius:10px}html.jat-app-mode .jat-more-appearance__copy{flex:1}html.jat-app-mode .jat-listen-hero{padding:12px 0!important;margin:0!important}html.jat-app-mode .jat-listen-hero-grid{display:block!important}html.jat-app-mode .jat-listen-hero-copy{padding:16px!important}html.jat-app-mode .jat-listen-hero-copy p{font-size:1rem!important}html.jat-app-mode .jat-listen-hero-copy .jat-button-row{display:none!important}html.jat-app-mode .jat-listen-main{padding-top:12px!important}html.jat-app-mode .jat-listen-podcast-link{display:none!important}';h.appendChild(st);}return dark;})()",value->{if("true".equals(value)||"false".equals(value))theme("true".equals(value));});
  web.evaluateJavascript("(function(){\nif(location.origin!=='https://justathoughtblog.org')return null;\nif(!window.jatNativeSetup){\nwindow.jatNativeSetup=true;window.jatCommands=[];\nconst send=(action,text='',rate=1,voice='')=>window.jatCommands.push({action,text,rate,voice});\nconst status=t=>{let s=document.getElementById('jat-listen-status');if(!s){s=document.createElement('p');s.id='jat-listen-status';s.setAttribute('aria-live','polite');document.getElementById('jat-audio-play')?.parentElement.appendChild(s);}if(s)s.textContent=t;};\nwindow.jatNativeStatus=status;\nlet selected='',generation=0;\ndocument.addEventListener('click',async e=>{\nconst b=e.target.closest('#jat-audio-play,#jat-audio-pause,#jat-audio-stop,.jat-listen-card__play');if(!b)return;\nconst audio=document.getElementById('jat-recorded-audio');\nif(b.dataset.audioFile){generation++;selected='';send('stop');return;}\nif(!b.matches('.jat-listen-card__play')&&audio?.getAttribute('src'))return;\ne.preventDefault();e.stopImmediatePropagation();\nif(b.id==='jat-audio-stop'){generation++;send('stop');return;}\nif(b.id==='jat-audio-pause'){send('pause');return;}\nconst rate=Number(document.getElementById('jat-audio-rate')?.value||1),voice=document.getElementById('jat-audio-voice')?.value||'';\nif(b.matches('.jat-listen-card__play')){\nconst token=++generation;send('stop');status('Loading reflection…');\ntry{const u=new URL(b.dataset.audioUrl,location.href);if(u.origin!==location.origin)throw Error();const res=await fetch(u);if(!res.ok)throw Error();const d=new DOMParser().parseFromString(await res.text(),'text/html');const body=d.getElementById('jat-post-body');if(!body)throw Error();if(token!==generation)return;selected=b.dataset.audioTitle+'. '+body.textContent; if(audio){audio.pause();audio.removeAttribute('src');audio.load();}document.querySelectorAll('.jat-listen-card__play').forEach(x=>{x.textContent=x===b?'Selected':'Listen';x.setAttribute('aria-pressed',String(x===b));});const title=document.getElementById('jat-listen-now-title');if(title)title.textContent=b.dataset.audioTitle;send('play',selected,rate,voice);}catch(err){if(token===generation)status('Unable to load reflection.');}\n}else{const body=document.getElementById('jat-post-body');const t=body?((document.querySelector('.jat-post-intro h1')?.textContent||'')+'. '+body.innerText):selected;if(t)send('play',t,rate,voice);else status('Choose a reflection first.');}\n},true);\n}\ndocument.querySelectorAll('#jat-audio-play,#jat-audio-pause,#jat-audio-stop,#jat-audio-rate,.jat-listen-card__play').forEach(b=>b.disabled=false);\nreturn JSON.stringify(window.jatCommands.splice(0));\n})()",this::commands);
 }
 private final Runnable sync=new Runnable(){public void run(){activate();handler.postDelayed(this,500);}};
 @Override public void onCreate(Bundle state){super.onCreate(state);
 tts=new TextToSpeech(this,result->{ready=result==TextToSpeech.SUCCESS;if(ready){ready=tts.setLanguage(Locale.US)>=TextToSpeech.LANG_AVAILABLE;}});
 tts.setOnUtteranceProgressListener(new UtteranceProgressListener(){
 @Override public void onStart(String id){}
 @Override public void onDone(String id){handler.post(()->{String[] parts=id.split(":");if(parts.length==2&&Integer.parseInt(parts[0])==serial&&!paused){offset=Integer.parseInt(parts[1]);nextChunk();}});}
 @Override public void onError(String id){handler.post(()->{if(id.startsWith(serial+":")){stopNarration();status("Android narration failed. Check installed voices.");}});}
 });
 root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);
 if(android.os.Build.VERSION.SDK_INT>=30)root.setOnApplyWindowInsetsListener((v,i)->{android.graphics.Insets a=i.getInsets(WindowInsets.Type.systemBars());v.setPadding(a.left,a.top,a.right,a.bottom);return i;});
 else root.setOnApplyWindowInsetsListener((v,i)->{v.setPadding(i.getSystemWindowInsetLeft(),i.getSystemWindowInsetTop(),i.getSystemWindowInsetRight(),i.getSystemWindowInsetBottom());return i;});
 web=new WebView(this);WebSettings s=web.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setAllowFileAccess(false);s.setAllowContentAccess(false);s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);s.setMediaPlaybackRequiresUserGesture(true);
 s.setUserAgentString(s.getUserAgentString()+" JustAThoughtAndroid/0.1.0");
 web.setWebViewClient(new WebViewClient(){
 @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest req){if(!req.isForMainFrame())return false;Uri u=req.getUrl();if(trusted(u))return false;external(u);return true;}
 @Override public void onPageStarted(WebView v,String url,android.graphics.Bitmap icon){stopNarration();}
 @Override public void onPageCommitVisible(WebView v,String url){activate();}
 @Override public void onPageFinished(WebView v,String url){activate();}
 });
 web.setWebChromeClient(new WebChromeClient());
 root.addView(web,new LinearLayout.LayoutParams(-1,-1));setContentView(root);theme(false);
 if(state==null||web.restoreState(state)==null)web.loadUrl(HOME+"/");
 }
 @Override protected void onResume(){super.onResume();handler.removeCallbacks(sync);handler.post(sync);}
 @Override protected void onPause(){handler.removeCallbacks(sync);stopNarration();super.onPause();}
 @Override protected void onSaveInstanceState(Bundle out){web.saveState(out);super.onSaveInstanceState(out);}
 @Override protected void onDestroy(){stopNarration();if(tts!=null)tts.shutdown();super.onDestroy();}
 @Override public void onBackPressed(){if(web.canGoBack())web.goBack();else super.onBackPressed();}
}
