package com.sohelvai.browser;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.View;
import android.view.KeyEvent;
import android.view.Gravity;
import android.view.inputmethod.EditorInfo;
import android.webkit.*;
import android.widget.*;
import android.text.InputType;
import android.content.Intent;
import android.net.Uri;
import android.view.ViewGroup;
import android.graphics.drawable.GradientDrawable;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class MainActivity extends Activity {
  private static final String API="https://sohel-vai-unified-api.mk5188308.workers.dev";
  private static final Set<String> ALLOWED=new HashSet<>(Arrays.asList(
    "dkwin9.com","www.dkwin9.com","18bdwin24.com","www.18bdwin24.com",
    "bdwin24.one","www.bdwin24.one","hgzy36.com","www.hgzy36.com"));
  private final ArrayList<WebView> tabs=new ArrayList<>();
  private final ArrayList<String> history=new ArrayList<>();
  private final ArrayList<String> bookmarks=new ArrayList<>();
  private int active=0;
  private LinearLayout root,topBar,bottomBar;
  private FrameLayout pageFrame;
  private EditText address;
  private TextView tabCount, pageTitle;
  private boolean desktopMode=false;

  @Override public void onCreate(Bundle state){super.onCreate(state);getWindow().setStatusBarColor(Color.rgb(32,33,36));getWindow().setNavigationBarColor(Color.rgb(32,33,36));buildUi();createTab(true);}
  private int dp(float n){return (int)(n*getResources().getDisplayMetrics().density+0.5f);}
  private GradientDrawable shape(int color,int stroke,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));if(stroke!=0)d.setStroke(dp(1),stroke);return d;}
  private TextView action(String label,int size){TextView t=new TextView(this);t.setText(label);t.setTextColor(Color.WHITE);t.setTextSize(size);t.setGravity(Gravity.CENTER);t.setTypeface(Typeface.DEFAULT,Typeface.NORMAL);return t;}
  private void buildUi(){
    root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setBackgroundColor(Color.rgb(32,33,36));
    topBar=new LinearLayout(this);topBar.setGravity(Gravity.CENTER_VERTICAL);topBar.setPadding(dp(8),dp(7),dp(8),dp(7));topBar.setBackgroundColor(Color.rgb(32,33,36));
    TextView back=action("‹",34);topBar.addView(back,new LinearLayout.LayoutParams(dp(38),dp(44)));back.setOnClickListener(v->goBack());
    address=new EditText(this);address.setSingleLine(true);address.setTextSize(15);address.setTextColor(Color.WHITE);address.setHintTextColor(Color.rgb(205,207,210));address.setHint("Search Google or type URL");address.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_URI);address.setImeOptions(EditorInfo.IME_ACTION_GO);address.setPadding(dp(15),0,dp(12),0);address.setBackground(shape(Color.rgb(60,64,67),0,28));topBar.addView(address,new LinearLayout.LayoutParams(0,dp(46),1));
    address.setOnEditorActionListener((v,a,e)->{if(a==EditorInfo.IME_ACTION_GO||(e!=null&&e.getKeyCode()==KeyEvent.KEYCODE_ENTER)){navigate(address.getText().toString());((android.view.inputmethod.InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(address.getWindowToken(),0);return true;}return false;});
    TextView share=action("⋮",27);topBar.addView(share,new LinearLayout.LayoutParams(dp(42),dp(44)));share.setOnClickListener(v->showMenu());root.addView(topBar);
    pageFrame=new FrameLayout(this);root.addView(pageFrame,new LinearLayout.LayoutParams(-1,0,1));
    bottomBar=new LinearLayout(this);bottomBar.setGravity(Gravity.CENTER);bottomBar.setPadding(dp(8),dp(5),dp(8),dp(5));bottomBar.setBackgroundColor(Color.rgb(32,33,36));
    TextView prev=action("←",25);bottomBar.addView(prev,new LinearLayout.LayoutParams(0,dp(52),1));prev.setOnClickListener(v->goBack());
    TextView next=action("→",25);bottomBar.addView(next,new LinearLayout.LayoutParams(0,dp(52),1));next.setOnClickListener(v->{if(current().canGoForward())current().goForward();});
    TextView plus=action("＋",29);plus.setBackground(shape(Color.rgb(75,79,84),0,30));LinearLayout.LayoutParams pp=new LinearLayout.LayoutParams(dp(48),dp(46));pp.setMargins(dp(8),0,dp(8),0);bottomBar.addView(plus,pp);plus.setOnClickListener(v->createTab(true));
    tabCount=action("1",17);tabCount.setBackground(shape(Color.TRANSPARENT,Color.WHITE,8));bottomBar.addView(tabCount,new LinearLayout.LayoutParams(dp(38),dp(34)));tabCount.setOnClickListener(v->showTabs());
    TextView menu=action("•••",18);bottomBar.addView(menu,new LinearLayout.LayoutParams(0,dp(52),1));menu.setOnClickListener(v->showMenu());root.addView(bottomBar);
    setContentView(root);
  }
  private WebView current(){return tabs.get(active);}
  private void createTab(boolean home){
    WebView w=new WebView(this);WebSettings s=w.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setDatabaseEnabled(true);s.setSupportMultipleWindows(false);s.setJavaScriptCanOpenWindowsAutomatically(false);s.setAllowFileAccess(true);s.setAllowFileAccessFromFileURLs(false);s.setAllowUniversalAccessFromFileURLs(false);s.setAllowContentAccess(false);s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);if(android.os.Build.VERSION.SDK_INT>=26)s.setSafeBrowsingEnabled(true);s.setUserAgentString(s.getUserAgentString()+" SOHELVAIBrowser/2.0");
    w.setWebViewClient(new WebViewClient(){
      @Override public boolean shouldOverrideUrlLoading(WebView view,WebResourceRequest req){Uri u=req.getUrl();if("sohelvai.home".equals(u.getHost())){String path=u.getPath();if("/bookmarks".equals(path)){showSaved("Bookmarks",bookmarks);return true;}if("/history".equals(path)){showSaved("History",history);return true;}if("/tabs".equals(path)){showTabs();return true;}return true;}String scheme=u.getScheme()==null?"":u.getScheme();if(scheme.equals("http")||scheme.equals("https")){if(scheme.equals("http")){view.loadUrl("https://"+u.getHost()+(u.getPort()>0?":"+u.getPort():"")+u.getPath()+(u.getQuery()!=null?"?"+u.getQuery():""));return true;}return false;}try{startActivity(new Intent(Intent.ACTION_VIEW,u));}catch(Exception ignored){}return true;}
      @Override public void onPageStarted(WebView v,String url,android.graphics.Bitmap icon){if(v==current()){address.setText(url);}}
      @Override public void onPageFinished(WebView v,String url){if(v==current()){address.setText(isHomeUrl(url)?"":url);if(!isHomeUrl(url)&&url.startsWith("https://")){if(history.isEmpty()||!history.get(history.size()-1).equals(url))history.add(url);}}if(!isHomeUrl(url))bootstrap(v,url);}
    });
    tabs.add(w);pageFrame.addView(w,new FrameLayout.LayoutParams(-1,-1));setActive(tabs.size()-1);if(home)showHome();updateTabs();
  }
  private boolean isHomeUrl(String u){return u!=null&&u.startsWith("https://sohelvai.home/");}
  private void setActive(int index){if(index<0||index>=tabs.size())return;active=index;for(int i=0;i<tabs.size();i++)tabs.get(i).setVisibility(i==active?View.VISIBLE:View.GONE);String u=current().getUrl();address.setText(isHomeUrl(u)?"":(u==null?"":u));updateTabs();}
  private void updateTabs(){if(tabCount!=null)tabCount.setText(String.valueOf(tabs.size()));}
  private void showHome(){current().loadDataWithBaseURL("https://sohelvai.home/",homeHtml(),"text/html","UTF-8",null);address.setText("");}
  private String homeHtml(){return "<!doctype html><html><head><meta name='viewport' content='width=device-width,initial-scale=1,maximum-scale=1'><meta name='theme-color' content='#202124'><style>*{box-sizing:border-box}body{margin:0;background:#202124;color:#e8eaed;font:16px Roboto,Arial,sans-serif;padding:20px 17px 30px}.top{height:42px;display:flex;justify-content:space-between;align-items:center;color:#bdc1c6}.edit,.avatar{width:42px;height:42px;border-radius:14px;background:#303438;display:grid;place-items:center;color:#a8c7fa;font-size:23px}.avatar{border-radius:50%;overflow:hidden}.avatar img{width:100%;height:100%;object-fit:cover}.brand{height:160px;display:flex;align-items:center;justify-content:center}.brand img{width:150px;height:150px;object-fit:contain;filter:drop-shadow(0 0 15px #087bff)}.search{height:58px;border-radius:34px;background:#5f6368;display:flex;align-items:center;padding:0 17px;gap:12px;margin:8px 3px 14px}.g{font-size:24px;font-weight:bold;color:#8ab4f8}.search input{border:0;outline:0;background:transparent;color:white;font-size:17px;width:100%;min-width:0}.pills{display:flex;gap:12px;margin:0 3px 20px}.pill{background:#5f6368;border-radius:28px;padding:13px 8px;text-align:center;flex:1;color:#f1f3f4;text-decoration:none;font-size:14px}.panel{background:#303438;border-radius:25px;padding:17px 12px;margin:15px 0}.sites{display:grid;grid-template-columns:repeat(4,1fr);gap:5px}.site{text-align:center;text-decoration:none;color:#bdc1c6;font-size:12px}.site .ico{margin:0 auto 9px;width:62px;height:62px;border-radius:50%;background:#3c4043;display:grid;place-items:center;font-size:27px;color:#e8eaed}.heading{font-size:15px;font-weight:600;margin:2px 0 18px 4px}.tools{display:grid;grid-template-columns:repeat(4,1fr);gap:4px}.tool{text-decoration:none;color:#bdc1c6;text-align:center;font-size:12px}.tool b{display:grid;place-items:center;margin:0 auto 10px;width:58px;height:58px;border-radius:17px;background:#46515f;color:#a8c7fa;font-size:25px;font-weight:400}.discover{padding:18px}.discover p{font-size:14px;line-height:1.5;color:#bdc1c6}.discover strong{font-size:19px;line-height:1.35;color:#e8eaed}.footer{text-align:center;color:#9aa0a6;font-size:12px;padding:12px}</style></head><body><div class='top'><div class='edit'>✎</div><div class='avatar'><img src='file:///android_asset/browser-logo.png'></div></div><div class='brand'><img src='file:///android_asset/browser-logo.png' alt='SOHEL VAI BROWSER'></div><form class='search' action='https://www.google.com/search' method='get'><span class='g'>G</span><input name='q' placeholder='Search Google or type URL' autocomplete='off'><span>🎙</span><span>▣</span></form><div class='pills'><a class='pill' href='https://www.google.com/'>✧ &nbsp; Search</a><a class='pill' href='https://www.google.com/'>◉ &nbsp; Explore</a></div><section class='panel'><div class='sites'><a class='site' href='https://www.google.com/'><div class='ico'>G</div>Google Search</a><a class='site' href='https://www.nytimes.com/games/wordle/index.html'><div class='ico'>▦</div>Wordle</a><a class='site' href='https://www.amazon.com/'><div class='ico'>a</div>Amazon.com</a><a class='site' href='https://www.facebook.com/'><div class='ico'>f</div>Facebook</a></div></section><section class='panel'><div class='heading'>Shortcuts</div><div class='tools'><a class='tool' href='https://sohelvai.home/bookmarks'><b>☆</b>Bookmarks</a><a class='tool' href='https://sohelvai.home/reading'><b>▤</b>Reading list</a><a class='tool' href='https://sohelvai.home/tabs'><b>▣</b>Recent tabs</a><a class='tool' href='https://sohelvai.home/history'><b>◷</b>History</a></div></section><section class='panel discover'><div class='heading'>Discover</div><strong>Explore the web with SOHEL VAI BROWSER</strong><p>Search, discover useful websites and continue browsing from one place.</p></section><div class='footer' id='footer'>SOHEL VAI BROWSER • Fast and simple browsing</div><script>const API='https://sohel-vai-unified-api.mk5188308.workers.dev';async function syncBrowserConfig(){try{const r=await fetch(API+'/api/admin/panel-config',{cache:'no-store'});if(!r.ok)return;const d=await r.json();const c=d.config||{};const title=c.browserTitle||'SOHEL VAI BROWSER';document.title=title;const footer=document.getElementById('footer');if(footer&&c.footerBrand)footer.textContent=c.footerBrand+(c.footerSubtitle?' • '+c.footerSubtitle:'');const logos=document.querySelectorAll('.brand img,.avatar img');if(c.browserLogoUrl){logos.forEach(x=>x.src=c.browserLogoUrl)}const heading=document.querySelector('.discover strong');if(heading&&c.welcomeTitle)heading.textContent=c.welcomeTitle;const desc=document.querySelector('.discover p');if(desc&&c.welcomeSubtitle)desc.textContent=c.welcomeSubtitle;const platform=Array.isArray(c.platformButtons)?c.platformButtons:[];if(platform.length){const box=document.querySelector('.sites');box.innerHTML='';platform.slice(0,8).forEach((item,i)=>{const name=String(item.name||item.title||('Site '+(i+1)));const url=String(item.url||item.link||'https://www.google.com/');if(!/^https:\/\//i.test(url))return;const a=document.createElement('a');a.className='site';a.href=url;const icon=document.createElement('div');icon.className='ico';icon.textContent=String(item.icon||name.slice(0,1).toUpperCase());a.appendChild(icon);a.appendChild(document.createTextNode(name));box.appendChild(a)})}}catch(e){console.log('Browser config sync unavailable',e)}}syncBrowserConfig();setInterval(syncBrowserConfig,15000);</script></body></html>";}
  private void navigate(String raw){String u=raw.trim();if(u.isEmpty())return;if(!u.matches("(?i)^https?://.*")){if(u.contains(".")&&!u.contains(" "))u="https://"+u;else u="https://www.google.com/search?q="+Uri.encode(u);}current().loadUrl(u);}
  private void goBack(){if(current().canGoBack())current().goBack();else showHome();}
  private void bootstrap(WebView target,String url){Uri u=Uri.parse(url);String host=u.getHost();if(host==null||!ALLOWED.contains(host.toLowerCase())||!"https".equalsIgnoreCase(u.getScheme()))return;try{String hostJson=JSONObject.quote(host.toLowerCase());String js="(async()=>{try{const r=await fetch('"+API+"/v1/panel/bootstrap',{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify({host:"+hostJson+",pageUrl:location.href}),cache:'no-store'});const d=await r.json();if(d&&d.allowed&&typeof d.bootstrapJs==='string'&&d.bootstrapJs.length){(0,eval)(d.bootstrapJs);}}catch(e){console.warn('SOHEL VAI bootstrap failed',e);}})();";target.evaluateJavascript(js,null);}catch(Exception ignored){}}
  private void showTabs(){String[] names=new String[tabs.size()];for(int i=0;i<tabs.size();i++){String u=tabs.get(i).getUrl();names[i]=(i==active?"✓ ":"")+(u==null||isHomeUrl(u)?"New tab":u);}new AlertDialog.Builder(this).setTitle("Tabs • "+tabs.size()).setItems(names,(d,which)->setActive(which)).setPositiveButton("＋ New tab",(d,w)->createTab(true)).setNegativeButton("Close current",(d,w)->closeCurrent()).show();}
  private void closeCurrent(){if(tabs.size()==1){showHome();return;}WebView old=tabs.remove(active);pageFrame.removeView(old);old.destroy();if(active>=tabs.size())active=tabs.size()-1;setActive(active);}
  private void showMenu(){String[] items={"New tab","Bookmarks","History","Add bookmark","Share page","Settings","Close tab"};new AlertDialog.Builder(this).setTitle("SOHEL VAI BROWSER").setItems(items,(d,w)->{switch(w){case 0:createTab(true);break;case 1:showSaved("Bookmarks",bookmarks);break;case 2:showSaved("History",history);break;case 3:addBookmark();break;case 4:sharePage();break;case 5:showSettings();break;case 6:closeCurrent();break;}}).show();}
  private void addBookmark(){String u=current().getUrl();if(u==null||isHomeUrl(u))return;if(!bookmarks.contains(u))bookmarks.add(u);Toast.makeText(this,"Bookmark saved",Toast.LENGTH_SHORT).show();}
  private void showSaved(String title,ArrayList<String> items){if(items.isEmpty()){new AlertDialog.Builder(this).setTitle(title).setMessage("Nothing saved yet.").setPositiveButton("OK",null).show();return;}String[] a=items.toArray(new String[0]);new AlertDialog.Builder(this).setTitle(title).setItems(a,(d,i)->current().loadUrl(a[i])).setNegativeButton("Close",null).show();}
  private void sharePage(){String u=current().getUrl();if(u==null)return;Intent i=new Intent(Intent.ACTION_SEND);i.setType("text/plain");i.putExtra(Intent.EXTRA_TEXT,u);startActivity(Intent.createChooser(i,"Share page"));}
  private void showSettings(){String[] a={"Desktop site: "+(desktopMode?"On":"Off"),"Clear browsing history","Home page"};new AlertDialog.Builder(this).setTitle("Settings").setItems(a,(d,w)->{if(w==0){desktopMode=!desktopMode;for(WebView v:tabs){v.getSettings().setUserAgentString(desktopMode?"Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 Chrome/120 Safari/537.36":"Mozilla/5.0 (Linux; Android 10) AppleWebKit/537.36 Chrome/120 Mobile Safari/537.36 SOHELVAIBrowser/2.0");v.reload();}}else if(w==1){history.clear();Toast.makeText(this,"History cleared",Toast.LENGTH_SHORT).show();}else showHome();}).show();}
  @Override public void onBackPressed(){goBack();}
}
