package com.sohelvai.browser;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.graphics.Color;
import android.view.View;
import android.view.KeyEvent;
import android.view.inputmethod.EditorInfo;
import android.webkit.*;
import android.widget.*;
import android.text.InputType;
import android.content.Intent;
import android.net.Uri;
import android.view.ViewGroup;
import android.graphics.Typeface;
import java.net.URI;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class MainActivity extends Activity {
  private static final String API="https://sohel-vai-unified-api.mk5188308.workers.dev";
  private static final Set<String> ALLOWED=new HashSet<>(Arrays.asList("dkwin9.com","18bdwin24.com","bdwin24.one","www.hgzy36.com"));
  private WebView web; private EditText address; private TextView status; private LinearLayout root; private boolean adminPage=false;

  @Override public void onCreate(Bundle b){ super.onCreate(b); buildUi(); showHome(); }
  private int dp(float n){return (int)(n*getResources().getDisplayMetrics().density+0.5f);}
  private TextView button(String label){ TextView t=new TextView(this); t.setText(label); t.setTextColor(Color.WHITE); t.setTextSize(14); t.setGravity(17); t.setPadding(dp(12),dp(10),dp(12),dp(10)); t.setBackgroundColor(Color.rgb(24,42,70)); return t; }
  private void buildUi(){
    root=new LinearLayout(this); root.setOrientation(1); root.setBackgroundColor(Color.rgb(7,13,28));
    LinearLayout bar=new LinearLayout(this); bar.setPadding(dp(6),dp(6),dp(6),dp(6)); bar.setGravity(16); bar.setBackgroundColor(Color.rgb(13,24,46));
    TextView back=button("‹"); back.setOnClickListener(v->{if(web!=null&&web.canGoBack())web.goBack();else showHome();}); bar.addView(back,new LinearLayout.LayoutParams(dp(40),dp(42)));
    address=new EditText(this); address.setSingleLine(true); address.setTextColor(Color.WHITE); address.setHintTextColor(Color.LTGRAY); address.setHint("Search or enter website"); address.setTextSize(14); address.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_URI); address.setImeOptions(EditorInfo.IME_ACTION_GO); address.setPadding(dp(10),0,dp(10),0); address.setBackgroundColor(Color.rgb(30,43,66)); bar.addView(address,new LinearLayout.LayoutParams(0,dp(42),1));
    address.setOnEditorActionListener((v,a,e)->{if(a==EditorInfo.IME_ACTION_GO||(e!=null&&e.getKeyCode()==KeyEvent.KEYCODE_ENTER)){navigate(address.getText().toString());return true;}return false;});
    TextView reload=button("↻"); reload.setOnClickListener(v->{if(web!=null)web.reload();}); bar.addView(reload,new LinearLayout.LayoutParams(dp(42),dp(42)));
    root.addView(bar); status=new TextView(this); status.setText("SOHEL VAI BROWSER • Ready"); status.setTextColor(Color.rgb(112,207,255)); status.setTextSize(11); status.setPadding(dp(10),dp(3),dp(10),dp(3)); root.addView(status);
    web=new WebView(this); WebSettings s=web.getSettings(); s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true); s.setDatabaseEnabled(true); s.setSupportMultipleWindows(false); s.setJavaScriptCanOpenWindowsAutomatically(false); s.setAllowFileAccess(true); s.setAllowContentAccess(false); s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW); if (android.os.Build.VERSION.SDK_INT >= 26) s.setSafeBrowsingEnabled(true); s.setUserAgentString(s.getUserAgentString()+" SOHELVAIBrowser/1.0");
    WebView.setWebContentsDebuggingEnabled(false);
    web.setWebViewClient(new WebViewClient(){
      @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest req){Uri u=req.getUrl(); String scheme=u.getScheme()==null?"":u.getScheme(); if(scheme.equals("http")||scheme.equals("https")){ if(scheme.equals("http")){view.loadUrl("https://"+u.getHost()+u.getPath());return true;} return false;} try{startActivity(new Intent(Intent.ACTION_VIEW,u));}catch(Exception ignored){} return true; }
      @Override public void onPageStarted(WebView v,String url,android.graphics.Bitmap icon){address.setText(url);status.setText("Loading • "+url);adminPage=url.startsWith("file:///android_asset/admin.html");}
      @Override public void onPageFinished(WebView v,String url){address.setText(url);status.setText("Ready • Script checks supported sites automatically"); if(!adminPage) bootstrap(url);}
    });
    root.addView(web,new LinearLayout.LayoutParams(-1,0,1));
    LinearLayout nav=new LinearLayout(this); nav.setBackgroundColor(Color.rgb(13,24,46));
    TextView home=button("⌂ Home"); home.setOnClickListener(v->showHome()); nav.addView(home,new LinearLayout.LayoutParams(0,dp(46),1));
    TextView admin=button("⚙ Admin"); admin.setOnClickListener(v->{adminPage=true;web.loadUrl("file:///android_asset/admin.html");}); nav.addView(admin,new LinearLayout.LayoutParams(0,dp(46),1));
    TextView tabs=button("▢ Tabs"); tabs.setOnClickListener(v->new AlertDialog.Builder(this).setTitle("SOHEL VAI BROWSER").setItems(new String[]{"New Home","Admin Panel","Reload page"},(d,w)->{if(w==0)showHome();else if(w==1){adminPage=true;web.loadUrl("file:///android_asset/admin.html");}else web.reload();}).show()); nav.addView(tabs,new LinearLayout.LayoutParams(0,dp(46),1));
    root.addView(nav); setContentView(root);
  }
  private void showHome(){adminPage=false;web.loadDataWithBaseURL("https://sohelvai.local/",homeHtml(),"text/html","UTF-8",null);address.setText("SOHEL VAI BROWSER");status.setText("Home • Secure browsing");}
  private String homeHtml(){return "<!doctype html><html><meta name='viewport' content='width=device-width,initial-scale=1'><style>body{margin:0;background:#07101f;color:#f4f8ff;font:16px Arial;padding:26px}h1{color:#4edcff}p{color:#a8bad0}.tile{display:block;background:#132743;border:1px solid #23517a;border-radius:15px;padding:17px;margin:12px 0;color:white;text-decoration:none}.small{font-size:12px;color:#9fb3ce}</style><h1>SOHEL VAI BROWSER</h1><p>Fast • Secure • Panel-enabled browser</p><a class='tile' href='https://dkwin9.com/'>DK-WIN <span class='small'>Open supported site</span></a><a class='tile' href='https://18bdwin24.com/'>BD-WIN24</a><a class='tile' href='https://www.hgzy36.com/'>HGZY</a><a class='tile' href='https://bdwin24.one/'>BD-WIN24 One</a><a class='tile' href='file:///android_asset/admin.html'>⚙ Open Admin Panel</a><p class='small'>User Panel is injected only on the supported HTTPS host list configured in the app.</p></html>";}
  private void navigate(String raw){String u=raw.trim();if(u.isEmpty())return;if(!u.matches("(?i)^https?://.*")){if(u.contains(".")&&!u.contains(" "))u="https://"+u;else u="https://www.google.com/search?q="+Uri.encode(u);}adminPage=false;web.loadUrl(u);}
  private void bootstrap(String url){
    Uri u=Uri.parse(url); String host=u.getHost(); if(host==null||!ALLOWED.contains(host.toLowerCase()))return; if(!"https".equalsIgnoreCase(u.getScheme()))return;
    String js="(async()=>{try{const r=await fetch('"+API+"/v1/panel/bootstrap',{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify({host:"+JSONObjectQuote(host.toLowerCase())+",pageUrl:location.href}) ,cache:'no-store'});const d=await r.json();if(d&&d.allowed&&typeof d.bootstrapJs==='string'&&d.bootstrapJs.length){(0,eval)(d.bootstrapJs);}}catch(e){console.warn('SOHEL VAI bootstrap failed',e);}})();";
    web.evaluateJavascript(js,null);
  }
  private String JSONObjectQuote(String s){return "'"+s.replace("\\","\\\\").replace("'","\\'")+"'";}
  @Override public void onBackPressed(){if(web!=null&&web.canGoBack())web.goBack();else showHome();}
}
