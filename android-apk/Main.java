package app.kapian.garden;
import android.app.Activity;
import android.os.Bundle;
import android.webkit.*;
import android.speech.tts.TextToSpeech;
import java.util.Locale;
import java.io.*;
public class Main extends Activity {
 WebView web; TextToSpeech tts; volatile boolean ready; PermissionRequest pending;
 static final String URL="https://localhost/index.html";
 public class Voice {
 @JavascriptInterface public void takePhoto(){runOnUiThread(()->{
 try{startActivityForResult(new android.content.Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE),92);}
 catch(android.content.ActivityNotFoundException e){web.evaluateJavascript("document.querySelector('#files5')?.click()",null);}
 });}
 @JavascriptInterface public void stopVoice(){if(ready)tts.stop();}
 @JavascriptInterface public boolean ttsOk(){return ready;}
 @JavascriptInterface public void speak(String s,String speed){runOnUiThread(()->{if(ready){try{tts.setSpeechRate(Float.parseFloat(speed));}catch(Exception e){}tts.speak(s,TextToSpeech.QUEUE_FLUSH,null,"kapian");}});}
 }
 public void onCreate(Bundle b){
 super.onCreate(b);
 tts=new TextToSpeech(this,status->{if(status==0)ready=tts.setLanguage(Locale.CHINA)>=0;});
 web=new WebView(this);setContentView(web);
 web.setOnApplyWindowInsetsListener((v,i)->{v.setPadding(i.getSystemWindowInsetLeft(),i.getSystemWindowInsetTop(),i.getSystemWindowInsetRight(),i.getSystemWindowInsetBottom());return i.consumeSystemWindowInsets();});
 WebSettings s=web.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setAllowFileAccess(false);s.setAllowContentAccess(true);
 web.addJavascriptInterface(new Voice(),"Android");
 web.setWebViewClient(new WebViewClient(){
 public boolean shouldOverrideUrlLoading(WebView w,WebResourceRequest r){return !URL.equals(r.getUrl().toString());}
 public WebResourceResponse shouldInterceptRequest(WebView w,WebResourceRequest r){
 android.net.Uri uri=r.getUrl();
 if(!"https".equals(uri.getScheme())||!"localhost".equals(uri.getHost()))return null;
 String p=uri.getPath();
 if(p!=null&&p.matches("/[a-zA-Z0-9._-]+"))try{
 String name=p.substring(1);
 String mime=name.endsWith(".html")?"text/html":name.endsWith(".js")?"application/javascript":name.endsWith(".wasm")?"application/wasm":name.endsWith(".jpg")?"image/jpeg":name.endsWith(".png")?"image/png":"application/octet-stream";
 return new WebResourceResponse(mime,null,getAssets().open(name));
 }catch(IOException e){}
 return new WebResourceResponse("text/plain","utf-8",new ByteArrayInputStream(new byte[0]));}
 });
 web.setWebChromeClient(new WebChromeClient(){
 public boolean onShowFileChooser(WebView v,ValueCallback<android.net.Uri[]> cb,FileChooserParams params){
 if(files!=null)files.onReceiveValue(null);files=cb;
 android.content.Intent i=new android.content.Intent(android.content.Intent.ACTION_OPEN_DOCUMENT);i.addCategory(android.content.Intent.CATEGORY_OPENABLE);i.setType(java.util.Arrays.asList(params.getAcceptTypes()).toString().contains("image")?"image/*":"*/*");i.putExtra(android.content.Intent.EXTRA_ALLOW_MULTIPLE,params.getMode()==FileChooserParams.MODE_OPEN_MULTIPLE);
 try{startActivityForResult(i,91);}catch(Exception e){files=null;cb.onReceiveValue(null);}return true;}
 public void onPermissionRequest(PermissionRequest p){
 if(!"https://localhost".equals(p.getOrigin().toString().replaceAll("/$",""))||!java.util.Arrays.asList(p.getResources()).contains(PermissionRequest.RESOURCE_AUDIO_CAPTURE)||pending!=null){p.deny();return;}
 if(checkSelfPermission("android.permission.RECORD_AUDIO")==0)p.grant(new String[]{PermissionRequest.RESOURCE_AUDIO_CAPTURE});
 else{pending=p;requestPermissions(new String[]{"android.permission.RECORD_AUDIO"},17);}
 }
 public void onPermissionRequestCanceled(PermissionRequest p){if(p==pending)pending=null;}
 });web.loadUrl(URL);
 }
 public void onRequestPermissionsResult(int code,String[] perms,int[] result){super.onRequestPermissionsResult(code,perms,result);if(code==17&&pending!=null){if(result.length>0&&result[0]==0)pending.grant(new String[]{PermissionRequest.RESOURCE_AUDIO_CAPTURE});else pending.deny();pending=null;}}
 ValueCallback<android.net.Uri[]> files;
 protected void onActivityResult(int code,int status,android.content.Intent data){super.onActivityResult(code,status,data);if(code==92&&status==RESULT_OK&&data!=null&&data.getExtras()!=null){
 Object image=data.getExtras().get("data");
 if(image instanceof android.graphics.Bitmap){
 ByteArrayOutputStream bytes=new ByteArrayOutputStream();
 ((android.graphics.Bitmap)image).compress(android.graphics.Bitmap.CompressFormat.JPEG,92,bytes);
 String encoded=android.util.Base64.encodeToString(bytes.toByteArray(),android.util.Base64.NO_WRAP);
 web.evaluateJavascript("window.kapianCameraPhoto?.('"+encoded+"')",null);
 }
 }
 if(code==91&&files!=null){android.net.Uri u=status==RESULT_OK&&data!=null?data.getData():null;java.util.ArrayList<android.net.Uri> selected=new java.util.ArrayList<>();if(status==RESULT_OK&&data!=null&&data.getClipData()!=null){for(int i=0;i<data.getClipData().getItemCount();i++){android.net.Uri item=data.getClipData().getItemAt(i).getUri();if(item!=null&&"content".equals(item.getScheme()))selected.add(item);}}else if(u!=null&&"content".equals(u.getScheme()))selected.add(u);files.onReceiveValue(selected.isEmpty()?null:selected.toArray(new android.net.Uri[0]));files=null;}}
 public void onDestroy(){ready=false;if(tts!=null)tts.shutdown();web.destroy();super.onDestroy();}
}

