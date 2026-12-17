package dev.nidhish.signalduel;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.*;
import android.view.*;
import android.widget.FrameLayout;
import android.content.pm.PackageManager;
import java.io.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;
import org.json.JSONObject;

public class MainActivity extends Activity {
    static final String URL="https://appassets.androidplatform.net/index.html";
    WebView web;
    PermissionRequest pending;
    final Duel duel=new Duel();
    final ExecutorService worker=Executors.newSingleThreadExecutor();

    @Override public void onCreate(Bundle saved){
        super.onCreate(saved);
        FrameLayout frame=new FrameLayout(this);
        web=new WebView(this);
        frame.addView(web);
        frame.setOnApplyWindowInsetsListener((v,i)->{
            v.setPadding(i.getSystemWindowInsetLeft(),i.getSystemWindowInsetTop(),
                i.getSystemWindowInsetRight(),i.getSystemWindowInsetBottom());
            return i;
        });
        setContentView(frame);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setAllowFileAccess(false);
        web.getSettings().setAllowContentAccess(false);
        web.getSettings().setMediaPlaybackRequiresUserGesture(false);
        web.setWebViewClient(new WebViewClient(){
            public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest req){return true;}
            public WebResourceResponse shouldInterceptRequest(WebView v,WebResourceRequest req){
                try{
                    if(URL.equals(req.getUrl().toString()))
                        return new WebResourceResponse("text/html","UTF-8",getAssets().open("index.html"));
                }catch(IOException ignored){}
                return new WebResourceResponse("text/plain","UTF-8",new ByteArrayInputStream(new byte[0]));
            }
        });
        web.setWebChromeClient(new WebChromeClient(){
            public void onPermissionRequest(PermissionRequest p){
                if(!"appassets.androidplatform.net".equals(p.getOrigin().getHost()) ||
                   !java.util.Arrays.asList(p.getResources()).contains(PermissionRequest.RESOURCE_VIDEO_CAPTURE)){
                    p.deny();return;
                }
                if(checkSelfPermission(android.Manifest.permission.CAMERA)==PackageManager.PERMISSION_GRANTED)
                    p.grant(new String[]{PermissionRequest.RESOURCE_VIDEO_CAPTURE});
                else {
                    pending=p;
                    requestPermissions(new String[]{android.Manifest.permission.CAMERA},1);
                }
            }
            public void onPermissionRequestCanceled(PermissionRequest p){if(pending==p)pending=null;}
        });
        web.addJavascriptInterface(new Bridge(),"Arena");
        web.loadUrl(URL);
    }
    public void onRequestPermissionsResult(int code,String[] names,int[] results){
        super.onRequestPermissionsResult(code,names,results);
        if(pending!=null){
            if(results.length>0&&results[0]==PackageManager.PERMISSION_GRANTED)
                pending.grant(new String[]{PermissionRequest.RESOURCE_VIDEO_CAPTURE});
            else pending.deny();
            pending=null;
        }
    }
    public class Bridge {
        @JavascriptInterface public void send(int id,String json){
            worker.execute(()->{
                String response;
                try{response=duel.exchange(new JSONObject(json)).toString();}
                catch(Exception e){response="{\"error\":\"Check Wi-Fi, host address and room code.\"}";}
                String call="receive("+id+","+JSONObject.quote(response)+")";
                runOnUiThread(()->{if(!isDestroyed())web.evaluateJavascript(call,null);});
            });
        }
        @JavascriptInterface public void leave(){worker.execute(duel::close);}
    }
    protected void onStop(){
        web.evaluateJavascript("if(mode)finish('Match ended when app went into background.')",null);
        worker.execute(duel::close);
        super.onStop();
    }
    protected void onDestroy(){
        worker.shutdown();web.destroy();super.onDestroy();
    }
}
