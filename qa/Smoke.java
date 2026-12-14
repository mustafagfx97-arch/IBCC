package org.personal.ibcclibrary;
import android.app.*;
import android.content.*;
import android.os.*;
import android.graphics.*;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.util.*;
import java.util.zip.*;
import org.json.*;
public class Smoke extends Instrumentation {
 MainActivity a;
 Throwable failure;
 public void onCreate(Bundle b){super.onCreate(b);start();}
 void ui(Runnable r)throws Exception{
  runOnMainSync(()->{try{r.run();}catch(Throwable e){failure=e;}});
  waitForIdleSync();if(failure!=null)throw new Exception(failure);
 }
 void check(boolean ok,String s){if(!ok)throw new AssertionError(s);}
 void entry(ZipOutputStream z,String name,byte[] b)throws Exception{z.putNextEntry(new ZipEntry(name));z.write(b);z.closeEntry();}
 void load(String value,boolean missing)throws Exception{
  ByteArrayOutputStream out=new ByteArrayOutputStream();
  Bitmap.createBitmap(24,24,Bitmap.Config.ARGB_8888).compress(Bitmap.CompressFormat.PNG,100,out);
  String hash=Pack.hash(out.toByteArray());
  JSONArray blocks=new JSONArray().put(new JSONObject().put("type","heading").put("text","Heading").put("id","start"))
   .put(new JSONObject().put("type","text").put("text",value).put("id","t").put("links",new JSONArray().put(new JSONObject().put("href","#start").put("label","Top"))))
   .put(new JSONObject().put("type","table").put("id","tab").put("rows",new JSONArray().put(new JSONArray().put("cell").put("0.001 µg"))))
   .put(new JSONObject().put("id","pic").put("type","image").put("asset",missing?Pack.hash(new byte[]{1}):hash).put("text","Synthetic"));
  for(int n=0;n<45;n++)blocks.put(new JSONObject().put("id","p"+n).put("type","text").put("text","Placeholder "+n));
  byte[] data=blocks.toString().getBytes("UTF-8");
  JSONObject m=new JSONObject().put("id","qa").put("author","Test").put("title","QA").put("url","https://example.org/").put("specialty","Cardiology").put("sha256",Pack.hash(data));
  File f=File.createTempFile("test",".zip",a.getCacheDir());
  try(ZipOutputStream z=new ZipOutputStream(new FileOutputStream(f))){entry(z,"qa.json",data);entry(z,"images/"+hash,out.toByteArray());}
  a.install(f,Collections.singletonList(m),new boolean[]{true});waitForIdleSync();
 }
 public void onStart(){
  Bundle result=new Bundle();
  try{
   a=(MainActivity)startActivitySync(new Intent(getTargetContext(),MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
   waitForIdleSync();check(a.one("SELECT count(*) FROM chapters").equals("0"),"first launch");
   load("Noradrenaline test",false);
   ui(()->{a.screen(1);a.category("Cardiology");check(a.body.getChildCount()==3,"specialty");a.read("qa","t");});
   a.worker.submit(()->{}).get();waitForIdleSync();
   ui(()->{
    check(a.anchors.size()==49,"anchors");check(a.anchors.get("tab") instanceof HorizontalScrollView,"table");
    boolean image=false;
    for(int i=0;i<a.body.getChildCount();i++){View v=a.body.getChildAt(i);if(v instanceof ImageView&&((ImageView)v).getDrawable()!=null)image=true;}
    check(image,"image");a.go("start");a.ensure("t");a.sql("UPDATE study SET fav=1,note='QA' WHERE bid='t'");
   });
   ui(()->{a.scroll.scrollTo(0,320);a.screen(4);a.read("qa","");});
   ui(()->{check(a.scroll.getScrollY()==320,"position "+a.scroll.getScrollY());a.screen(3);});
   check(a.one("SELECT snippet(idx,'[',']','...',2,24) FROM idx WHERE idx MATCH ?",Pack.query("Norepinephrine")).contains("[Noradrenaline]"),"FTS");
   load("Updated",false);
   check(a.one("SELECT note FROM study WHERE fav=1").equals("QA"),"study");
   try{load("Broken",true);throw new AssertionError("accepted missing image");}catch(IOException expected){}
   check(a.one("SELECT count(*) FROM idx WHERE idx MATCH 'updated'").equals("1"),"rollback");
   ui(()->{a.read("qa","start");a.setRequestedOrientation(0);});
   SystemClock.sleep(1200);waitForIdleSync();
   check(a.getResources().getConfiguration().orientation==2,"landscape");
   result.putString("result","IBCC_SMOKE_PASSED");finish(-1,result);
  }catch(Throwable e){result.putString("failure",android.util.Log.getStackTraceString(e));finish(0,result);}
 }
}