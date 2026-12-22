package org.justathoughtblog.app;

import android.app.*;
import android.os.*;
import android.content.*;
import android.content.res.Configuration;
import android.graphics.Typeface;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.view.*;
import android.widget.*;
import android.text.Html;
import android.text.TextUtils;
import org.xmlpull.v1.XmlPullParser;
import android.util.Xml;
import java.net.*;
import java.io.*;
import java.util.*;

public class NativeActivity extends Activity {
 private static final String SITE="https://justathoughtblog.org";
 private final ArrayList<Entry> entries=new ArrayList<>();
 private LinearLayout root,body,nav;
 private android.content.SharedPreferences prefs;
 private String tab="Home", query="";
 private int bg,fg,accent,surface;
 private boolean loading=false,failed=false;
 private static class Entry {String title="",url="",summary="";}
 private int dp(float n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
 @Override public void onCreate(Bundle state){super.onCreate(state);prefs=getSharedPreferences("native",MODE_PRIVATE);render();load();}
 private void colors(){String mode=prefs.getString("appearance","System");boolean dark=mode.equals("Dark")||(mode.equals("System")&&(getResources().getConfiguration().uiMode&Configuration.UI_MODE_NIGHT_MASK)==Configuration.UI_MODE_NIGHT_YES);bg=dark?0xff181914:0xffF6F1E7;fg=dark?0xffF6F1E7:0xff292C23;accent=dark?0xffB5C29A:0xff4F5D3A;surface=dark?0xff292D23:0xffEFE4D3;}
 private TextView label(String s,int size,boolean serif){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(fg);if(serif)t.setTypeface(Typeface.SERIF);return t;}
 private GradientDrawable shape(int color){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(12));return d;}
 private TextView action(String s,Runnable run){TextView t=label(s,16,false);t.setTextColor(accent);t.setGravity(Gravity.CENTER_VERTICAL);t.setMinHeight(dp(48));t.setPadding(dp(12),dp(8),dp(12),dp(8));t.setBackground(shape(surface));t.setOnClickListener(v->run.run());return t;}
 private void add(View v){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=dp(10);body.addView(v,p);}
 private void render(){colors();root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setBackgroundColor(bg);
 root.setOnApplyWindowInsetsListener((v,i)->{if(Build.VERSION.SDK_INT>=30){android.graphics.Insets a=i.getInsets(WindowInsets.Type.systemBars());v.setPadding(a.left,a.top,a.right,a.bottom);}else v.setPadding(i.getSystemWindowInsetLeft(),i.getSystemWindowInsetTop(),i.getSystemWindowInsetRight(),i.getSystemWindowInsetBottom());return i;});
 TextView header=label(tab.equals("Home")?"Just A Thought":tab,26,true);header.setPadding(dp(16),dp(12),dp(16),dp(12));root.addView(header);
 ScrollView scroll=new ScrollView(this);body=new LinearLayout(this);body.setOrientation(LinearLayout.VERTICAL);body.setPadding(dp(16),dp(8),dp(16),dp(8));scroll.addView(body);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
 nav=new LinearLayout(this);nav.setOrientation(LinearLayout.HORIZONTAL);nav.setBackgroundColor(bg);
 for(String name:new String[]{"Home","Explore","Saved","Listen","More"}){TextView item=label(name,12,false);item.setGravity(Gravity.CENTER);item.setMinHeight(dp(64));item.setTextColor(accent);if(name.equals(tab)){item.setBackground(shape(surface));item.setTypeface(Typeface.DEFAULT,Typeface.BOLD);}item.setContentDescription(name+(name.equals(tab)?", selected":""));item.setOnClickListener(v->{tab=name;render();});nav.addView(item,new LinearLayout.LayoutParams(0,-2,1));}
 root.addView(nav);setContentView(root);root.requestApplyInsets();getWindow().getDecorView().setSystemUiVisibility(bg==0xff181914?0:View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
 if(tab.equals("More")){add(label("Appearance",20,true));for(String mode:new String[]{"System","Light","Dark"})add(action((prefs.getString("appearance","System").equals(mode)?"Selected: ":"")+mode,()->{prefs.edit().putString("appearance",mode).apply();render();}));add(action("Open previous app experience",()->legacy()));add(action("Visit website",()->openSite(SITE)));return;}
 if(tab.equals("Listen")){add(label("Listen to reflections",24,true));add(label("Narration is available in the previous app experience while the native player is developed.",16,false));add(action("Open narration library",()->legacy()));return;}
 if(tab.equals("Explore")){EditText search=new EditText(this);search.setSingleLine(true);search.setHint("Search recent reflections");search.setTextColor(fg);search.setHintTextColor(accent);search.setText(query);add(search);add(action("Search",()->{query=search.getText().toString();render();}));}
 if(tab.equals("Home")){add(label("Latest reflections",22,true));add(action("Refresh articles",()->load()));}
 if(loading&&entries.isEmpty())add(label("Loading reflections…",16,false));
 if(failed)add(action("Could not refresh. Try again",()->load()));
 int count=0;for(Entry e:entries){if(tab.equals("Saved")&&!saved(e))continue;if(tab.equals("Explore")&&!e.title.toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT)))continue;if(tab.equals("Home")&&count>=3)break;card(e);count++;}
 if(tab.equals("Saved")&&count==0)add(label("No native bookmarks yet. Long press a reflection to save it.",16,false));
 if(tab.equals("Home"))add(action("Explore reflections",()->{tab="Explore";render();}));
 }
 private boolean saved(Entry e){return prefs.getStringSet("saved",Collections.emptySet()).contains(e.url);}
 private void toggle(Entry e){Set<String> s=new HashSet<>(prefs.getStringSet("saved",Collections.emptySet()));if(!s.add(e.url))s.remove(e.url);prefs.edit().putStringSet("saved",s).apply();render();}
 private void card(Entry e){LinearLayout c=new LinearLayout(this);c.setOrientation(LinearLayout.VERTICAL);c.setPadding(dp(16),dp(12),dp(16),dp(12));c.setBackground(shape(surface));TextView title=label(e.title,22,true);c.addView(title);TextView summary=label(e.summary,15,false);summary.setMaxLines(3);summary.setEllipsize(TextUtils.TruncateAt.END);c.addView(summary);c.setOnClickListener(v->openSite(e.url));c.setOnLongClickListener(v->{new AlertDialog.Builder(this).setTitle(e.title).setItems(new String[]{saved(e)?"Remove bookmark":"Save reflection","Share","Open article"},(d,i)->{if(i==0)toggle(e);else if(i==1){Intent send=new Intent(Intent.ACTION_SEND);send.setType("text/plain");send.putExtra(Intent.EXTRA_TEXT,e.title+" "+e.url);startActivity(Intent.createChooser(send,"Share reflection"));}else openSite(e.url);}).show();return true;});add(c);}
 private void legacy(){startActivity(new Intent(this,MainActivity.class));}
 private void openSite(String url){Uri u=Uri.parse(url);if(!"https".equals(u.getScheme())||!"justathoughtblog.org".equals(u.getHost()))return;startActivity(new Intent(Intent.ACTION_VIEW,u));}
 private void load(){if(loading)return;loading=true;failed=false;render();new Thread(()->{ArrayList<Entry> list=new ArrayList<>();boolean ok=false;try{HttpURLConnection c=(HttpURLConnection)new URL(SITE+"/feed.xml").openConnection();c.setConnectTimeout(10000);c.setReadTimeout(15000);c.setInstanceFollowRedirects(false);try(InputStream in=c.getInputStream()){XmlPullParser p=Xml.newPullParser();p.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES,true);p.setInput(in,null);Entry e=null;for(int event=p.getEventType();event!=XmlPullParser.END_DOCUMENT;event=p.next()){if(event==XmlPullParser.START_TAG){String n=p.getName();if(n.equals("entry"))e=new Entry();else if(e!=null){if(n.equals("title"))e.title=Html.fromHtml(p.nextText(),Html.FROM_HTML_MODE_LEGACY).toString();else if(n.equals("summary"))e.summary=Html.fromHtml(p.nextText(),Html.FROM_HTML_MODE_LEGACY).toString();else if(n.equals("link")){String rel=p.getAttributeValue(null,"rel");if(rel==null||rel.equals("alternate")){String href=p.getAttributeValue(null,"href");if(href!=null)e.url=href;}}}}else if(event==XmlPullParser.END_TAG&&p.getName().equals("entry")&&e!=null){if(!e.title.isEmpty()&&e.url.startsWith(SITE+"/"))list.add(e);e=null;}}ok=true;}finally{c.disconnect();}}catch(Exception ignored){}final boolean success=ok;runOnUiThread(()->{if(isFinishing()||isDestroyed())return;loading=false;failed=!success;if(success){entries.clear();entries.addAll(list);}render();});}).start();}
 @Override public void onBackPressed(){if(!tab.equals("Home")){tab="Home";render();}else super.onBackPressed();}
}
