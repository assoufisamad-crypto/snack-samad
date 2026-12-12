package ma.snacksamad.order;
import android.app.Activity;
import java.io.*;
import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.webkit.*;
import android.widget.Toast;
public class MainActivity extends Activity {
 private static final String ROOT="https://appassets.androidplatform.net/";
 private WebView web;
 private volatile byte[] page;
 private File cache;
 private boolean busy,foreground,started,pending;
 private final android.os.Handler timer=new android.os.Handler(android.os.Looper.getMainLooper());
 private final Runnable check=new Runnable(){
  public void run(){
   if(!foreground)return;
   timer.removeCallbacks(this);
   timer.postDelayed(this,300000);
   if(pending)applyWhenIdle();
   if(busy)return;
   busy=true;
   new Thread(()->{
    byte[] previous=page;
    try{
     byte[] next=MenuUpdate.refresh(cache,previous);
     if(next!=previous)page=next;
    }catch(IOException ignored){}
    runOnUiThread(()->{
     busy=false;
     if(isDestroyed()||isFinishing())return;
     if(!started)startPage();
     else if(page!=previous){pending=true;applyWhenIdle();}
    });
   },"menu-refresh").start();
  }
 };
 private void startPage(){
  if(started||!foreground)return;
  started=true;
  web.loadUrl(ROOT+"index.html");
 }
 private void applyWhenIdle(){
  if(!foreground||!pending||!started)return;
  web.evaluateJavascript("(()=>{try{return document.readyState==='complete' && !document.querySelector('dialog[open]') && !cart.size && !el('search').value && !el('phone').value && !el('address').value && !el('customer').value && !el('note').value && !el('email').value && !el('password').value && el('mode').value==='pickup' && !document.querySelector('#checkout input:checked') && window.scrollY<10 && category===0}catch(e){return false}})()",v->{
   if(foreground&&pending&&"true".equals(v)){pending=false;web.reload();}
  });
 }
 protected void onResume(){
  super.onResume();foreground=true;
  if(!started)timer.postDelayed(this::startPage,1200);
  check.run();
 }
 protected void onPause(){
  foreground=false;timer.removeCallbacksAndMessages(null);super.onPause();
 }
 protected void onDestroy(){
  timer.removeCallbacksAndMessages(null);super.onDestroy();
 }
 private ValueCallback<Uri[]> files;
 public void onCreate(Bundle state){
  super.onCreate(state);
  web=new WebView(this);
  setContentView(web);
  web.setBackgroundColor(0xff101010);
  WebSettings settings=web.getSettings();
  settings.setJavaScriptEnabled(true);
  settings.setDomStorageEnabled(true);
  settings.setAllowFileAccess(false);
  settings.setAllowContentAccess(false);
  web.setWebViewClient(new WebViewClient(){
   public WebResourceResponse shouldInterceptRequest(WebView view,WebResourceRequest request){
    String url=request.getUrl().toString();
    if(!url.startsWith(ROOT))return null;
    String path=url.substring(ROOT.length());
    if(path.equals("index.html")){
     WebResourceResponse result=new WebResourceResponse("text/html","UTF-8",new ByteArrayInputStream(page));
     result.setResponseHeaders(java.util.Collections.singletonMap("Cache-Control","no-store"));
     return result;
    }
    if(path.equals("food.webp")||path.equals("supabase.js")){
     try{return new WebResourceResponse(path.endsWith("webp")?"image/webp":path.endsWith("js")?"application/javascript":"text/html","UTF-8",getAssets().open(path));}
     catch(java.io.IOException ignored){}
    }
    return new WebResourceResponse("text/plain","UTF-8",null);
   }
   public boolean shouldOverrideUrlLoading(WebView view,WebResourceRequest request){
    Uri uri=request.getUrl();
    if(request.isForMainFrame() && (ROOT+"share-app").equals(uri.toString())){
     Intent share=new Intent(Intent.ACTION_SEND).setType("text/plain");
     share.putExtra(Intent.EXTRA_TEXT,"SNACK SAMAD · Android https://raw.githubusercontent.com/assoufisamad-crypto/snack-samad/snack-samad-pro/mobile/SnackSamad.apk");
     startActivity(Intent.createChooser(share,"شارك التطبيق"));
     return true;
    }
    if(request.isForMainFrame() && "https".equals(uri.getScheme()) && "wa.me".equals(uri.getHost())){
     try{startActivity(new Intent(Intent.ACTION_VIEW,uri));}
     catch(android.content.ActivityNotFoundException e){Toast.makeText(MainActivity.this,"تعذر فتح واتساب",Toast.LENGTH_LONG).show();}
    }
    return true;
   }
  });
  web.setWebChromeClient(new WebChromeClient(){
   public boolean onShowFileChooser(WebView view,ValueCallback<Uri[]> callback,FileChooserParams params){
    if(files!=null)files.onReceiveValue(null);
    files=callback;
    try{startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("image/*"),1);return true;}
    catch(android.content.ActivityNotFoundException e){files=null;return false;}
   }
  });
  cache=new File(getFilesDir(),"samad-ui-1");
  try{page=MenuUpdate.cached(cache,MenuUpdate.read(getAssets().open("index.html"),MenuUpdate.LIMIT));}
  catch(IOException failure){throw new IllegalStateException(failure);}
 }
 protected void onActivityResult(int code,int result,Intent data){
  super.onActivityResult(code,result,data);
  if(code==1&&files!=null){
   Uri uri=data==null?null:data.getData();
   files.onReceiveValue(result==RESULT_OK&&uri!=null&&"content".equals(uri.getScheme())?new Uri[]{uri}:null);
   files=null;
  }
 }
 public void onBackPressed(){
  web.evaluateJavascript("(()=>{const p=document.querySelector('#customize[open],#sizes[open]')||document.querySelector('dialog[open]');if(p){p.close();return true}return false})()",value->{if(!"true".equals(value))moveTaskToBack(true);});
 }
}
