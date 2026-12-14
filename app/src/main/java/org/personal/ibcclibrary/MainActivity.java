package org.personal.ibcclibrary;
import android.app.*;
import android.content.*;
import android.database.*;
import android.database.sqlite.*;
import android.graphics.*;
import android.net.Uri;
import android.os.*;
import android.text.*;
import android.text.style.*;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.zip.*;
import org.json.*;

public class MainActivity extends Activity {
 SQLiteDatabase db;
 SharedPreferences prefs;
 LinearLayout root,body,nav;
 ScrollView scroll;
 ExecutorService worker=Executors.newSingleThreadExecutor();
 Handler handler=new Handler(Looper.getMainLooper());
 String[] tabs={"Home","Specialties","Search","Medications","Favorites","Study","Settings"};
 String[] specs={"Intro","Cardiology","Endocrinology","Gastroenterology","Hematology and Oncology","Infectious Diseases","Nephrology","Neurology","Obstetrics","Pharmacology","Pulmonology","Radiology","Rheumatology","Toxicology and Addiction Medicine"};
 int bg,fg,card,accent,font,tab,epoch;
 boolean full;
 String current="",source="",title="",lastQuery="",specialty="";
 File pending;
 HashMap<String,View> anchors=new HashMap<>();
 static final String TOC="https://emcrit.org/ibcc/toc/";
 void sql(String q,Object... args){db.execSQL(q,args);}
 ArrayList<String[]> rows(String q,String...args){
  ArrayList<String[]> result=new ArrayList<>();
  try(Cursor c=db.rawQuery(q,args)){while(c.moveToNext()){String[] r=new String[c.getColumnCount()];for(int i=0;i<r.length;i++)r[i]=c.isNull(i)?"":c.getString(i);result.add(r);}}return result;
 }
 String one(String q,String...args){List<String[]> r=rows(q,args);return r.isEmpty()?"":r.get(0)[0];}
 public void onCreate(Bundle b){
  super.onCreate(b);prefs=getSharedPreferences("reader",0);
  db=openOrCreateDatabase("companion.db",0,null);db.enableWriteAheadLogging();
  sql("CREATE TABLE IF NOT EXISTS chapters(id TEXT PRIMARY KEY,title TEXT,spec TEXT,url TEXT,author TEXT,published TEXT,revision TEXT,digest TEXT)");
  sql("CREATE TABLE IF NOT EXISTS blocks(ch TEXT,bid TEXT,section TEXT,data TEXT,PRIMARY KEY(ch,bid))");
  sql("CREATE VIRTUAL TABLE IF NOT EXISTS idx USING fts4(title,section,body,tokenize=unicode61)");
  sql("CREATE TABLE IF NOT EXISTS study(ch TEXT,bid TEXT,fav INTEGER DEFAULT 0,mark INTEGER DEFAULT 0,note TEXT DEFAULT '',folder TEXT DEFAULT '',pos INTEGER DEFAULT 0,done INTEGER DEFAULT 0,seen INTEGER DEFAULT 0,PRIMARY KEY(ch,bid))");
  root=column();setContentView(root);
  root.setOnApplyWindowInsetsListener((v,i)->{v.setPadding(i.getSystemWindowInsetLeft(),i.getSystemWindowInsetTop(),i.getSystemWindowInsetRight(),i.getSystemWindowInsetBottom());return i;});
  screen(0);
 }
 int dp(int x){return Math.round(x*getResources().getDisplayMetrics().density);}
 LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
 TextView label(String s,int size,int color){
  TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setPadding(dp(14),dp(11),dp(14),dp(11));t.setLineSpacing(0,1.17f);return t;
 }
 TextView line(String s,int size){TextView t=label(s,size,fg);body.addView(t);return t;}
 void head(String s){TextView t=line(s,24);t.setTypeface(Typeface.DEFAULT_BOLD);}
 void small(String s){line(s,15).setTextColor(accent);}
 TextView button(ViewGroup p,String s,Runnable r){
  TextView t=label(s,17,accent);t.setBackgroundColor(card);t.setMinHeight(dp(48));t.setGravity(Gravity.CENTER_VERTICAL);t.setOnClickListener(v->r.run());
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(p==body?-1:-2,-2);lp.bottomMargin=dp(4);p.addView(t,lp);return t;
 }
 TextView action(String s,Runnable r){return button(body,s,r);}
 LinearLayout strip(LinearLayout parent){HorizontalScrollView h=new HorizontalScrollView(this);LinearLayout l=new LinearLayout(this);h.addView(l);parent.addView(h);return l;}
 void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
 void open(String s){if(s.startsWith("https://"))try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(s)));}catch(Exception e){toast("No browser found");}}
 void save(){if(!current.isEmpty())sql("UPDATE study SET pos=? WHERE ch=? AND bid=''",scroll.getScrollY(),current);}
 protected void onPause(){save();super.onPause();}
 protected void onDestroy(){worker.shutdown();super.onDestroy();}
 void layout(){
  epoch++;anchors.clear();root.removeAllViews();
  boolean light=prefs.getBoolean("light",false);font=prefs.getInt("font",19);
  bg=light?0xfff4f8f8:0xff101619;card=light?0xffdfefee:0xff1c282d;fg=light?0xff142127:0xffedf5f6;accent=light?0xff00665e:0xff74e0ce;
  root.setBackgroundColor(bg);
  getWindow().getDecorView().setSystemUiVisibility(full?5894:0);
  scroll=new ScrollView(this);body=column();body.setPadding(dp(10),dp(12),dp(10),dp(30));scroll.addView(body);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
  if(!full){nav=strip(root);for(int i=0;i<tabs.length;i++){int n=i;TextView t=button(nav,tabs[i],()->screen(n));if(n==tab){t.setBackgroundColor(accent);t.setTextColor(bg);t.post(()->{if(t.getParent()!=null&&t.getRight()>root.getWidth())((HorizontalScrollView)nav.getParent()).scrollTo(t.getLeft()-dp(64),0);});}}}
 }
 void screen(int n){
  save();current="";full=false;tab=n;layout();head(n==0?"Critical Care Library":tabs[n]);
  if(n==0){
   small("IBCC COMPANION    /    UNOFFICIAL");
   int count=Integer.parseInt(one("SELECT count(*) FROM chapters"));
   line(count+" chapters on device",22);
   if(count==0)line("No IBCC text or images included. Full-text search requires a publisher-authorized package. No official package is currently verified.",17);
   else{small("Continue reading");cards("SELECT c.id,title,spec FROM chapters c JOIN study s ON s.ch=c.id WHERE bid='' ORDER BY seen DESC LIMIT 5");}
   action("Import authorized ZIP",()->pick(1));action("Browse specialties",()->screen(1));
   action("Official contents  ↗  Online",()->open(TOC));
   line("IBCC by Josh Farkas · © Farkas Medical LLC. Author commentary is distinct from official guidelines. Check current sources before clinical use.",16);
  }else if(n==1){
   Set<String> all=new LinkedHashSet<>(Arrays.asList(specs));for(String[] r:rows("SELECT DISTINCT spec FROM chapters"))all.add(r[0]);
   for(String s:all)action(s+"   ·   "+one("SELECT count(*) FROM chapters WHERE spec=?",s)+" local",()->category(s));
  }else if(n==2||n==3)search(n);
  else if(n==4||n==5){
   if(n==5){
    small("Completed / imported");
    for(String[] r:rows("SELECT spec,sum(coalesce(done,0)),count(*) FROM chapters c LEFT JOIN study s ON s.ch=c.id AND bid='' GROUP BY spec"))line(r[0]+"   "+r[1]+" / "+r[2],17);
    small("Reading history");cards("SELECT id,title,spec FROM chapters JOIN study ON id=ch WHERE bid='' ORDER BY seen DESC");
   }
   small(n==4?"Saved passages and chapters":"Collections · highlights · personal notes");
   for(String[] r:rows("SELECT ch,bid,title,folder,note,mark FROM study LEFT JOIN chapters ON ch=id WHERE "+(n==4?"fav=1":"folder<>'' OR note<>'' OR mark=1")+" ORDER BY folder,title"))
    action((r[3].isEmpty()?"":r[3]+"  /  ")+(r[2].isEmpty()?r[0]:r[2])+"  "+r[1]+"\n"+r[4],()->read(r[0],r[1]));
   if(body.getChildCount()==2)line("Long press a passage to save it.",17);
  }else{
   action("Switch light / dark",()->{prefs.edit().putBoolean("light",!prefs.getBoolean("light",false)).apply();screen(6);});
   action("Import or update chapters",()->pick(1));action("Export study backup",()->pick(2));action("Restore study backup",()->pick(3));
   line("Backup contains notes, highlights, collections, favorites and progress in plain JSON. Keep it private. Content packages are separate. Restore replaces matching study entries.",16);
   action("EMCrit permissions  ↗",()->open("https://emcrit.org/contact/"));
   action("Terms of service  ↗",()->open("https://emcrit.org/policy/tos/"));
  }
 }
 void category(String s){specialty=s;layout();head(s);cards("SELECT id,title,revision FROM chapters WHERE spec=? ORDER BY title",s);if(body.getChildCount()==1)line("Unavailable offline. No authorized chapters imported.",18);action("Official contents  ↗",()->open(TOC));}
 void cards(String q,String...args){for(String[] r:rows(q,args))action(r[1]+"\n"+r[2],()->read(r[0],""));}
 public void onBackPressed(){if(!current.isEmpty()||tab!=0)screen(current.isEmpty()?0:tab);else super.onBackPressed();}
 void search(int n){
  small(n==3?"Search medication mentions in all local passages":"Titles, sections and passages · local only");
  EditText box=new EditText(this);box.setTextColor(fg);box.setHintTextColor(accent);box.setHint(n==3?"Medication name":"Search by term or abbreviation");box.setSingleLine();body.addView(box);
  if(n==3){LinearLayout l=strip(body);for(String s:new String[]{"Norepinephrine","Amiodarone","Heparin","Epinephrine","Paracetamol","Enoxaparin","Vancomycin"})button(l,s,()->box.setText(s));}
  LinearLayout results=column();body.addView(results);int token=epoch;
  Runnable run=()->{
   lastQuery=box.getText().toString();String q=Pack.query(lastQuery);results.removeAllViews();
   if(q.isEmpty()||q.length()>180){results.addView(label("Enter a short term to search",17,fg));return;}
   worker.execute(()->{
    try{
     List<String[]> hits=rows("SELECT ch,bid,c.title,c.spec,b.section,snippet(idx,'⟦','⟧',' … ',2,24) FROM idx JOIN blocks b ON idx.docid=b.rowid JOIN chapters c ON c.id=b.ch WHERE idx MATCH ? ORDER BY c.title,b.rowid",q);
     runOnUiThread(()->{if(epoch==token&&q.equals(Pack.query(box.getText().toString()))){results.removeAllViews();results.addView(label(hits.size()+" matching passages",16,fg));page(results,hits,0);}});
    }catch(Exception e){runOnUiThread(()->toast("Search failed. Try a shorter term."));}
   });
  };
  box.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int b,int c){}public void onTextChanged(CharSequence s,int a,int b,int c){}public void afterTextChanged(Editable e){handler.removeCallbacks(run);handler.postDelayed(run,220);}});
  box.setText(lastQuery);
 }
 void page(LinearLayout p,List<String[]> hits,int start){
  for(int i=start;i<Math.min(start+40,hits.size());i++){
   String[] r=hits.get(i);TextView t=button(p,r[3]+"  /  "+r[2]+"\n"+r[4]+"\n"+r[5],()->read(r[0],r[1]));
   SpannableString s=new SpannableString(t.getText());int j=0,k;while((j=s.toString().indexOf('⟦',j))>=0&&(k=s.toString().indexOf('⟧',j))>j){s.setSpan(new BackgroundColorSpan(0x66969a00),j,k+1,33);j=k+1;}t.setText(s);
  }
  if(start+40<hits.size()){TextView more=button(p,"More results",()->{});more.setOnClickListener(v->{p.removeView(more);page(p,hits,start+40);});}
 }
 void ensure(String id){sql("INSERT OR IGNORE INTO study(ch,bid) VALUES(?,?)",current,id);}
 void go(String id){
  View v=anchors.get(id);if(v==null){toast("Passage unavailable in this edition");return;}
  scroll.post(()->scroll.scrollTo(0,v.getTop()));
 }
 void read(String ch,String target){
  List<String[]> meta=rows("SELECT title,spec,url,author,published,revision FROM chapters WHERE id=?",ch);
  if(meta.isEmpty()){toast("Chapter unavailable");return;}
  save();current=ch;ensure("");sql("UPDATE study SET seen=? WHERE ch=? AND bid=''",System.currentTimeMillis(),ch);
  int y=Integer.parseInt(one("SELECT pos FROM study WHERE ch=? AND bid=''",ch));layout();
  String[] m=meta.get(0);source=m[2];title=m[0];
  LinearLayout bar=strip(body);button(bar,"‹ Back",()->screen(tab));
  button(bar,full?"Exit full":"Full screen",()->{full=!full;read(ch,"");});
  for(int d:new int[]{-2,2})button(bar,d<0?"A−":"A+",()->{prefs.edit().putInt("font",Math.max(13,Math.min(35,font+d))).apply();read(ch,"");});
  button(bar,"Save / Note",()->edit("","",""));
  button(bar,one("SELECT done FROM study WHERE ch=? AND bid=''",ch).equals("1")?"✓ Completed":"Mark complete",()->{sql("UPDATE study SET done=1-done WHERE ch=? AND bid=''",ch);read(ch,"");});
  small(m[1]+"   /   OFFLINE");head(title);line(m[3]+" · Published "+m[4]+" · Revised "+m[5]+"\nCurrency unverified · Check original before clinical use",15);
  action("Original source  ↗",()->open(source));
  LinearLayout contents=column();contents.setVisibility(8);action("Contents  ▾",()->contents.setVisibility(contents.getVisibility()==0?8:0));body.addView(contents);
  String ref=one("SELECT bid FROM blocks WHERE ch=? AND data LIKE '%\"type\":\"reference\"%' ORDER BY rowid LIMIT 1",ch);
  if(!ref.isEmpty())action("References  ↓",()->go(ref));
  small("Long press a passage for notes, highlights or ChatGPT");
  try{
   for(String[] r:rows("SELECT b.bid,b.section,data,mark FROM blocks b LEFT JOIN study s ON b.ch=s.ch AND b.bid=s.bid WHERE b.ch=? ORDER BY b.rowid",ch)){
    JSONObject b=new JSONObject(r[2]);String id=r[0],kind=b.getString("type"),text=b.getString("text");View v;
    if(kind.equals("table")){
     HorizontalScrollView h=new HorizontalScrollView(this);TableLayout table=new TableLayout(this);h.addView(table);body.addView(h);v=h;
     JSONArray a=b.getJSONArray("rows");for(int i=0;i<a.length();i++){
      TableRow row=new TableRow(this);table.addView(row);JSONArray cells=a.getJSONArray(i);
      for(int j=0;j<cells.length();j++){
       TextView cell=label(cells.getString(j),font,i==0?accent:fg);cell.setMaxWidth(dp(320));cell.setBackgroundColor(i%2==0?card:bg);
       cell.setOnLongClickListener(x->{edit(id,r[1],text);return true;});row.addView(cell);
      }
     }button(body,"Table · Save or share",()->edit(id,r[1],text));
    }else{
     boolean heading=kind.equals("heading");TextView t=line(text,font+(heading?4:0));v=t;
     if(heading){button(contents,text,()->go(id));t.setTextColor(accent);t.setTypeface(Typeface.DEFAULT_BOLD);}
     if(kind.equals("warning")){t.setTypeface(Typeface.DEFAULT_BOLD);t.setBackgroundColor(0x55d88c23);}
     if(kind.equals("image")){
      String path=new File(getFilesDir(),b.getString("asset")).getPath();ImageView iv=new ImageView(this);iv.setAdjustViewBounds(true);iv.setScaleType(ImageView.ScaleType.FIT_CENTER);iv.setContentDescription(text);body.addView(iv,-1,-2);
      iv.setOnClickListener(x->zoom(path));int token=epoch;
      worker.execute(()->{Bitmap bm=decode(path,850);runOnUiThread(()->{if(epoch==token){if(bm!=null)iv.setImageBitmap(bm);else t.append("\n[Image unavailable]");}});});
     }
    }
    anchors.put(id,v);if(r[3].equals("1"))v.setBackgroundColor(0x557ebc58);
    v.setOnLongClickListener(x->{edit(id,r[1],text);return true;});
    JSONArray links=b.optJSONArray("links");if(links!=null)for(int i=0;i<links.length();i++){
     JSONObject link=links.getJSONObject(i);String href=link.getString("href");
     action("↗  "+link.getString("label"),()->{if(href.startsWith("https://"))open(href);else{String[] a=href.split("#",-1);if(a[0].isEmpty())go(a[a.length-1]);else read(a[0],a.length>1?a[1]:"");}});
    }
   }
  }catch(Exception e){line("Rendering failed. Content incomplete. Verify against original.",20);}
  List<String[]> list=rows("SELECT id,title FROM chapters ORDER BY spec,title");
  for(int i=0;i<list.size();i++)if(list.get(i)[0].equals(ch))for(int d:new int[]{-1,1})if(i+d>=0&&i+d<list.size()){
   String[] r=list.get(i+d);action((d<0?"Previous · ":"Next · ")+r[1],()->read(r[0],""));
  }
  if(target.isEmpty())scroll.post(()->scroll.scrollTo(0,y));else go(target);
 }
 Bitmap decode(String path,int max){
  BitmapFactory.Options o=new BitmapFactory.Options();o.inJustDecodeBounds=true;BitmapFactory.decodeFile(path,o);o.inJustDecodeBounds=false;
  o.inSampleSize=1;while(Math.max(o.outWidth,o.outHeight)/o.inSampleSize>max)o.inSampleSize*=2;
  return BitmapFactory.decodeFile(path,o);
 }
 void zoom(String path){
  Dialog d=new Dialog(this,android.R.style.Theme_Material_NoActionBar_Fullscreen);
  ImageView iv=new ImageView(this);iv.setImageBitmap(decode(path,4096));iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
  ScaleGestureDetector scale=new ScaleGestureDetector(this,new ScaleGestureDetector.SimpleOnScaleGestureListener(){
   public boolean onScale(ScaleGestureDetector s){float f=Math.max(1,Math.min(8,iv.getScaleX()*s.getScaleFactor()));iv.setScaleX(f);iv.setScaleY(f);return true;}
  });
  float[] xy=new float[2];iv.setOnTouchListener((v,e)->{scale.onTouchEvent(e);float x=e.getRawX(),y=e.getRawY();
   if(e.getAction()==2&&e.getPointerCount()==1&&iv.getScaleX()>1){v.setTranslationX(v.getTranslationX()+x-xy[0]);v.setTranslationY(v.getTranslationY()+y-xy[1]);}
   if(iv.getScaleX()==1){v.setTranslationX(0);v.setTranslationY(0);}xy[0]=x;xy[1]=y;return true;});
  d.setContentView(iv);d.show();
 }
 void edit(String id,String section,String text){
  ensure(id);String[] r=rows("SELECT fav,mark,note,folder FROM study WHERE ch=? AND bid=?",current,id).get(0);
  LinearLayout p=column();CheckBox fav=new CheckBox(this),mark=new CheckBox(this);fav.setText("Favorite");mark.setText("Highlight passage");fav.setChecked(r[0].equals("1"));mark.setChecked(r[1].equals("1"));p.addView(fav);if(!id.isEmpty())p.addView(mark);
  EditText note=new EditText(this),folder=new EditText(this);note.setHint("Private study note");note.setText(r[2]);folder.setHint("Collection, e.g. Important");folder.setText(r[3]);p.addView(folder);p.addView(note);
  ScrollView wrap=new ScrollView(this);wrap.addView(p);
  AlertDialog.Builder dialog=new AlertDialog.Builder(this).setTitle("Personal study").setView(wrap).setNegativeButton("Cancel",null).setPositiveButton("Save",(d,i)->{
   sql("UPDATE study SET fav=?,mark=?,note=?,folder=? WHERE ch=? AND bid=?",fav.isChecked()?1:0,mark.isChecked()?1:0,note.getText().toString(),folder.getText().toString(),current,id);read(current,id);
  });
  if(!text.isEmpty())dialog.setNeutralButton("Ask ChatGPT",(d,i)->share(section,text));dialog.show();
 }
 void share(String section,String text){
  String[] prompts={"Explain this","Translate into Arabic","Summarize","Explain pharmacological rationale","Explain mechanism of action","Discuss from a clinical pharmacist perspective","Compare with current clinical guidelines and cite sources","Explain the treatment algorithm","Generate study questions"};
  new AlertDialog.Builder(this).setTitle("Online · Share only permitted text, no patient data").setItems(prompts,(d,i)->{
   String msg=prompts[i]+"\n"+title+" / "+section+"\n"+source+"\n\n"+text;
   if(msg.length()>100000){toast("Passage too large to share intact");return;}
   startActivity(Intent.createChooser(new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT,msg),"Choose ChatGPT"));
  }).show();
 }
 void pick(int code){
  Intent i=new Intent(code==2?Intent.ACTION_CREATE_DOCUMENT:Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType(code==2?"application/json":"*/*");
  if(code==2)i.putExtra(Intent.EXTRA_TITLE,"study.json");startActivityForResult(i,code);
 }
 interface Task{void run()throws Exception;}
 void task(Task task){
  worker.execute(()->{try{task.run();}catch(Exception e){runOnUiThread(()->toast("Operation failed: "+e.getMessage()));}});
 }
 protected void onActivityResult(int code,int result,Intent data){
  super.onActivityResult(code,result,data);if(result!=RESULT_OK||data==null)return;Uri uri=data.getData();
  if(code==1){toast("Checking archive…");task(()->inspect(uri));}
  else if(code==2)task(()->{
   JSONArray a=new JSONArray();for(String[] r:rows("SELECT ch,bid,fav,mark,note,folder,pos,done,seen FROM study"))a.put(new JSONArray(Arrays.asList(r)));
   byte[] bytes=a.toString().getBytes("UTF-8");Pack.check(bytes.length<=32000000);
   try(OutputStream out=getContentResolver().openOutputStream(uri,"wt")){out.write(bytes);}runOnUiThread(()->toast("Backup saved"));
  });
  else if(code==3)new AlertDialog.Builder(this).setMessage("Replace matching study entries with this backup?").setPositiveButton("Restore",(d,k)->task(()->{
   try(InputStream in=getContentResolver().openInputStream(uri)){
    JSONArray a=new JSONArray(new String(Pack.read(in,32000000),"UTF-8"));db.beginTransaction();
    try{for(int i=0;i<a.length();i++){
     JSONArray r=a.getJSONArray(i);Pack.id(r.getString(0));if(!r.getString(1).isEmpty())Pack.id(r.getString(1));
     sql("INSERT OR REPLACE INTO study VALUES(?,?,?,?,?,?,?,?,?)",r.getString(0),r.getString(1),r.getInt(2),r.getInt(3),r.getString(4),r.getString(5),r.getInt(6),r.getInt(7),r.getLong(8));
    }db.setTransactionSuccessful();}finally{db.endTransaction();}
   }runOnUiThread(()->{screen(5);toast("Restored");});
  })).setNegativeButton("Cancel",null).show();
 }
 void inspect(Uri uri)throws Exception{
  File tmp=File.createTempFile("import",".zip",getCacheDir());
  try{
   try(InputStream in=getContentResolver().openInputStream(uri);OutputStream out=new FileOutputStream(tmp)){
    byte[] buf=new byte[32768];int n;long bytes=0;while((n=in.read(buf))!=-1){bytes+=n;Pack.check(bytes<1500000000L);out.write(buf,0,n);}
   }
   List<JSONObject> changes=new ArrayList<>();List<String> names=new ArrayList<>();
   try(ZipFile z=new ZipFile(tmp)){
    JSONArray list=Pack.manifest(z);
    for(int i=0;i<list.length();i++){
     JSONObject m=list.getJSONObject(i);List<String[]> old=rows("SELECT digest,revision,url FROM chapters WHERE id=?",m.getString("id"));
     if(!old.isEmpty()){Pack.check(old.get(0)[2].equals(m.getString("url")));if(old.get(0)[0].equals(Pack.hash(m.toString().getBytes("UTF-8"))))continue;}
     changes.add(m);names.add(m.getString("title")+" · "+(old.isEmpty()?"New":old.get(0)[1])+" → "+m.optString("revision","Unknown"));
    }
   }
   if(changes.isEmpty()){tmp.delete();runOnUiThread(()->toast("No changes"));return;}
   runOnUiThread(()->{
    if(isDestroyed()){tmp.delete();return;}
    boolean[] chosen=new boolean[names.size()];Arrays.fill(chosen,true);
    new AlertDialog.Builder(this).setTitle("Confirm rights to store and index · dates unverified").setMultiChoiceItems(names.toArray(new String[0]),chosen,(d,i,v)->chosen[i]=v)
    .setPositiveButton("Import",(d,i)->{toast("Indexing locally…");task(()->install(tmp,changes,chosen));}).setNegativeButton("Cancel",(d,i)->tmp.delete()).setOnCancelListener(d->tmp.delete()).show();
   });
  }catch(Exception e){tmp.delete();throw e;}
 }
 void install(File tmp,List<JSONObject> changes,boolean[] chosen)throws Exception{
  List<File> created=new ArrayList<>();boolean ok=false;
  try(ZipFile z=new ZipFile(tmp)){
   db.beginTransaction();
   try{
    for(int i=0;i<chosen.length;i++)if(chosen[i]){
     JSONObject m=changes.get(i);String ch=m.getString("id"),name=m.getString("title"),section="";
     JSONArray a=Pack.blocks(z,m);
     sql("DELETE FROM idx WHERE docid IN (SELECT rowid FROM blocks WHERE ch=?)",ch);sql("DELETE FROM blocks WHERE ch=?",ch);
     sql("INSERT OR REPLACE INTO chapters VALUES(?,?,?,?,?,?,?,?)",ch,name,m.getString("specialty"),m.getString("url"),m.getString("author"),m.optString("published","Unknown"),m.optString("revision","Unknown"),Pack.hash(m.toString().getBytes("UTF-8")));
     for(int j=0;j<a.length();j++){
      JSONObject b=a.getJSONObject(j);String type=b.getString("type"),text=b.getString("text");
      if(type.equals("heading"))section=text;
      if(type.equals("image")){
       String hash=b.getString("asset");File f=new File(getFilesDir(),hash);
       if(!f.exists()){
        byte[] data=Pack.file(z,"images/"+hash,24000000);Pack.check(hash.equals(Pack.hash(data)));
        File stage=File.createTempFile("asset",".tmp",getFilesDir());
        try{try(OutputStream out=new FileOutputStream(stage)){out.write(data);}
         Bitmap sample=decode(stage.getPath(),600);Pack.check(sample!=null);sample.recycle();Pack.check(stage.renameTo(f));created.add(f);
        }finally{stage.delete();}
       }
      }
      String id=b.getString("id");sql("INSERT INTO blocks VALUES(?,?,?,?)",ch,id,section,b.toString());
      sql("INSERT INTO idx(docid,title,section,body) SELECT rowid,?,?,? FROM blocks WHERE ch=? AND bid=?",j==0?name:"",type.equals("heading")?section:"",text,ch,id);
     }
    }
    db.setTransactionSuccessful();
   }finally{db.endTransaction();}ok=true;
  }finally{tmp.delete();if(!ok)for(File f:created)f.delete();}
  runOnUiThread(()->{screen(0);toast("Import complete");});
 }
}
