package local.reader.comx;

import android.app.*;
import android.content.*;
import android.net.Uri;
import android.os.Bundle;
import android.view.*;
import android.webkit.*;
import android.widget.*;
import android.graphics.Insets;

public class Reader extends Activity {
    static final String HOME = "https://ru.com-x.life/";
    private static final String[] AD_DOMAINS={
        "digitalcaramel.com","egotisticexcavateplywood.com","miqompwhaaxl.in",
        "an.yandex.ru","an.yandex.net","adfox.ru","adfox.yandex.ru","ads.yandex.ru",
        "doubleclick.net","googlesyndication.com","googleadservices.com","adservice.google.com",
        "popads.net","popcash.net","adsterra.com","propellerads.com","adnxs.com"
    };
    private static WebResourceResponse empty(){
        return new WebResourceResponse("text/plain","UTF-8",204,"No Content",
            java.util.Collections.emptyMap(),new java.io.ByteArrayInputStream(new byte[0]));
    }
    private static void filter(WebView w){
        w.evaluateJavascript("(()=>{ if (!document.head || !location.hostname.endsWith('.com-x.life') || window.__cxFast) return; window.__cxFast=true; const connect=host=>{ const link=document.createElement('link'); link.rel='preconnect'; link.href='https://'+host; document.head.appendChild(link); }; connect('rus.com-x.life'); if(location.pathname!='/') connect('img.com-x.life'); let covers=0; const tune=i=>{ if(i.dataset.cxTuned || !i.src || i.srcset) return; if(i.src.startsWith('https://rus.com-x.life/uploads/mini')){ i.dataset.cxTuned='1'; i.decoding='async'; if(++covers<=3) i.fetchPriority='high'; else if(covers>6 && i.loading!='eager') i.loading='lazy'; } else if(i.src.startsWith('https://img.com-x.life/') && i.closest('.reader-root')){ i.decoding='async'; } }; Array.from(document.images).forEach(tune); if(document.readyState=='loading'){ const observer=new MutationObserver(records=>{ for(const record of records) for(const node of record.addedNodes){ if(node.nodeType!==1)continue; if(node.tagName==='IMG') tune(node); else if(node.childElementCount) node.querySelectorAll('img').forEach(tune); } }); observer.observe(document.documentElement,{childList:true,subtree:true}); document.addEventListener('DOMContentLoaded',()=>observer.disconnect(),{once:true}); } })();",null);
        w.evaluateJavascript("(function(){if(!document.head||document.getElementById('cxClean'))return;"
            +"var s=document.createElement('style');s.id='cxClean';"
            +"s.textContent='.reader-ads,.reader-ad,.steam-promo,.side-block:has(.steam-promo),"
            +".adsbygoogle,.ad-banner,.ad-slot,.advertisement,[id^=yandex_rtb],[id^=adfox_],"
            +"iframe[src*=digitalcaramel],iframe[src*=miqompwhaaxl],iframe[src*=doubleclick]"
            +"{display:none!important}';document.head.appendChild(s);})();",null);
    }

    int hintStage;
    WebView web;
    LinearLayout error;
    ProgressBar progress;
    String retry = HOME;

    public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setDecorFitsSystemWindows(false);
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(0xff161326);
        root.setOnApplyWindowInsetsListener((v,i)->{
            Insets a=i.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout() | WindowInsets.Type.ime());
            v.setPadding(a.left,a.top,a.right,a.bottom);
            return WindowInsets.CONSUMED;
        });
        web = new WebView(this);
        web.setBackgroundColor(0xff161326);
        root.addView(web);
        progress = new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);
        progress.setProgressTintList(android.content.res.ColorStateList.valueOf(0xfffc405c));
        root.addView(progress,-1,(int)(6*getResources().getDisplayMetrics().density));
        error = new LinearLayout(this);
        error.setOrientation(LinearLayout.VERTICAL);
        error.setGravity(Gravity.CENTER);
        error.setBackgroundColor(0xff161326);
        TextView message = new TextView(this);
        message.setGravity(Gravity.CENTER);
        message.setTextSize(18);
        message.setText("Не удалось открыть страницу.\nПроверьте подключение к сети.\n");
        error.addView(message);
        Button again = new Button(this);
        again.setText("Повторить");
        again.setOnClickListener(v->web.loadUrl(retry));
        error.addView(again);
        Button home = new Button(this);
        home.setText("На главную");
        home.setOnClickListener(v->web.loadUrl(HOME));
        error.addView(home);
        error.setVisibility(View.GONE);
        root.addView(error);
        setContentView(root);
        WebSettings s=web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(false);
        s.setUseWideViewPort(true);
        s.setBuiltInZoomControls(true);
        s.setDisplayZoomControls(false);
        web.setWebChromeClient(new WebChromeClient(){
            public void onProgressChanged(WebView w,int p){
                if(p>=20 && p<100 && hintStage<2 && (hintStage==0 || p>=55)){
                    hintStage=p>=55?2:1;
                    filter(w);
                }
                progress.setProgress(p);
                progress.setVisibility(p==100?View.GONE:View.VISIBLE);
            }
        });
        web.setWebViewClient(new WebViewClient(){
            public boolean shouldOverrideUrlLoading(WebView w,WebResourceRequest r){
                if(!r.isForMainFrame()) return false;
                Uri u=r.getUrl();
                if(!"https".equals(u.getScheme())) return true;
                String h=u.getHost();
                if(h!=null && (h.equals("com-x.life") || h.endsWith(".com-x.life"))) return false;
                if(r.hasGesture() && h!=null)
                    new AlertDialog.Builder(Reader.this).setMessage("Открыть "+h+" во внешнем браузере?")
                    .setNegativeButton("Отмена",null).setPositiveButton("Открыть",(d,n)->{
                        try { startActivity(new Intent(Intent.ACTION_VIEW,u)); }
                        catch(ActivityNotFoundException e){Toast.makeText(Reader.this,"Браузер не найден",Toast.LENGTH_SHORT).show();}
                    }).show();
                return true;
            }
            public WebResourceResponse shouldInterceptRequest(WebView w,WebResourceRequest r){
                if(r.isForMainFrame()) return null;
                Uri u=r.getUrl();
                String h=u.getHost();
                if(h==null) return null;
                h=h.toLowerCase(java.util.Locale.ROOT);
                if(h.equals("com-x.life") || h.endsWith(".com-x.life")) return null;
                if(h.equals("counter.yadro.ru")) return empty();
                for(String domain:AD_DOMAINS)
                    if(h.equals(domain)||h.endsWith("."+domain)) return empty();
                String path=u.getPath();
                if(path!=null && (h.equals("yandex.ru")||h.equals("yandex.net")||h.equals("yandex.com"))
                     && (path.startsWith("/ads/")||path.startsWith("/an/")||path.startsWith("/clck/ads"))) return empty();
                return null;
            }
            public void onPageCommitVisible(WebView w,String url){filter(w);}
            public void onPageFinished(WebView w,String url){filter(w);}

            public void onPageStarted(WebView w,String url,android.graphics.Bitmap icon){
                hintStage=0;
                error.setVisibility(View.GONE);
            }
            public void onReceivedError(WebView w,WebResourceRequest r,WebResourceError e){
                if(r.isForMainFrame()){
                    retry=r.getUrl().toString();
                    error.setVisibility(View.VISIBLE);
                }
            }
        });
        if(state==null || web.restoreState(state)==null) web.loadUrl(HOME);
    }
    public void onSaveInstanceState(Bundle b){super.onSaveInstanceState(b);web.saveState(b);}
    public void onPause(){web.onPause();java.util.concurrent.ForkJoinPool.commonPool().execute(()->CookieManager.getInstance().flush());super.onPause();}
    public void onResume(){super.onResume();web.onResume();}
    public void onBackPressed(){if(web.canGoBack()) web.goBack(); else if(!moveTaskToBack(true)) super.onBackPressed();}
    public void onDestroy(){web.destroy();super.onDestroy();}
}

