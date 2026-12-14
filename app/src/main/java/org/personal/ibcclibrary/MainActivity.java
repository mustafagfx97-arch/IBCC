package org.personal.ibcclibrary;
import android.app.*;
import android.content.*;
import android.database.*;
import android.database.sqlite.*;
import android.graphics.*;
import android.graphics.pdf.*;
import android.net.Uri;
import android.os.*;
import android.provider.OpenableColumns;
import android.text.*;
import android.view.*;
import android.widget.*;
import android.webkit.*;
import android.print.*;
import java.io.*;
import java.util.*;
import java.util.concurrent.*;

public class MainActivity extends Activity {
 final String SITE="https://emcrit.org/ibcc/toc/";
 final String[] cats={"Unsorted","Cardiology","Endocrinology","Gastroenterology","Hematology & Oncology","Infectious diseases","Nephrology","Neurology","Obstetrics","Pharmacology","Pulmonology","Radiology","Rheumatology","Toxicology & Addiction Medicine","Supportive care"};
 final int BG=0xff101820, PANEL=0xff1d2d37, INK=0xffeaf2f4, ACC=0xff79d9cf, SUB=0xffadc1cb;
 final ExecutorService jobs=Executors.newSingleThreadExecutor();
 final Handler handler=new Handler(Looper.getMainLooper());
 SQLiteOpenHelper helper; LinearLayout root, list; TextView status, counter; ImageView image; ScrollView verticalScroll; HorizontalScrollView horizontalScroll;
 String query="", category="All", title="", filename=""; boolean saved=false, reading=false, busy=false; long book; int page,total,serial; float zoom=1f; Runnable debounce; WebView browser; boolean online=false; String webLast=SITE;
 @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);
 helper=new SQLiteOpenHelper(this,"library-v2.db",null,1){
 public void onConfigure(SQLiteDatabase d){d.setForeignKeyConstraintsEnabled(true);}
 public void onCreate(SQLiteDatabase d){d.execSQL("CREATE TABLE books(id INTEGER PRIMARY KEY,title TEXT,category TEXT,file TEXT,pages INTEGER,last INTEGER DEFAULT 0,favorite INTEGER DEFAULT 0,note TEXT DEFAULT '')");d.execSQL("CREATE TABLE pages(book INTEGER REFERENCES books(id) ON DELETE CASCADE,p INTEGER,body TEXT,PRIMARY KEY(book,p))");}
 public void onUpgrade(SQLiteDatabase d,int a,int z){}
 };if(Intent.ACTION_SEND.equals(getIntent().getAction())||Intent.ACTION_SEND_MULTIPLE.equals(getIntent().getAction())){home();receive(getIntent());}else site();}
 @Override protected void onNewIntent(Intent i){super.onNewIntent(i);setIntent(i);receive(i);}
 int dp(float x){return (int)(x*getResources().getDisplayMetrics().density+.5f);}
 LinearLayout col(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
 LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
 TextView txt(String s,int size,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setPadding(0,dp(4),0,dp(4));return t;}
 Button btn(String s,Runnable r){Button b=new Button(this);b.setAllCaps(false);b.setText(s);b.setTextColor(ACC);b.setOnClickListener(v->r.run());return b;}
 void add(LinearLayout l,View v){l.addView(v,new LinearLayout.LayoutParams(-1,-2));}
 void equal(LinearLayout l,View v){l.addView(v,new LinearLayout.LayoutParams(0,-2,1));}
 void base(){root=col();root.setBackgroundColor(BG);root.setPadding(dp(12),dp(8),dp(12),dp(8));setContentView(root);}
 void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
 void external(String url){try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(url)));}catch(Exception e){toast("No browser available");}}
 void closeWeb(){if(browser!=null){browser.stopLoading();browser.destroy();browser=null;}online=false;}
 void site(){closeWeb();reading=false;online=true;serial++;base();
 add(root,txt("IBCC • Official library",23,INK));add(root,txt("Live chapters • Internet required",13,ACC));
 LinearLayout a=row();equal(a,btn("‹ Back",()->{if(browser!=null&&browser.canGoBack())browser.goBack();else home();}));equal(a,btn("Contents",()->browser.loadUrl(SITE)));equal(a,btn("Offline PDFs",this::home));add(root,a);
 EditText find=new EditText(this);find.setSingleLine();find.setHint("Find a topic or word on this page");add(root,find);
 LinearLayout b=row();equal(b,btn("Previous",()->browser.findNext(false)));equal(b,btn("Next",()->browser.findNext(true)));equal(b,btn("Save PDF",()->{if(browser==null)return;PrintManager pm=(PrintManager)getSystemService(PRINT_SERVICE);pm.print("IBCC - "+browser.getTitle(),browser.createPrintDocumentAdapter("IBCC chapter"),new PrintAttributes.Builder().setMediaSize(PrintAttributes.MediaSize.ISO_A4).build());}));add(root,b);
 browser=new WebView(this);browser.setBackgroundColor(Color.WHITE);WebSettings s=browser.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setAllowFileAccess(false);s.setAllowContentAccess(false);s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);s.setBuiltInZoomControls(true);s.setDisplayZoomControls(false);
 browser.setWebViewClient(new WebViewClient(){@Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){Uri u=r.getUrl();String h=u.getHost();if("https".equals(u.getScheme())&&("emcrit.org".equals(h)||"www.emcrit.org".equals(h))&&!u.getPath().toLowerCase(Locale.ROOT).endsWith(".pdf"))return false;if("https".equals(u.getScheme()))external(u.toString());return true;}@Override public void onPageFinished(WebView v,String url){webLast=url;}});browser.setDownloadListener((url,ua,disposition,mime,len)->{if(url.startsWith("https://"))external(url);});
 find.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence x,int st,int c,int a){}public void onTextChanged(CharSequence x,int st,int before,int c){if(browser!=null){if(x.length()==0)browser.clearMatches();else browser.findAllAsync(x.toString());}}public void afterTextChanged(Editable e){}});
 root.addView(browser,new LinearLayout.LayoutParams(-1,0,1));browser.loadUrl(webLast);
 }
 void home(){closeWeb();reading=false;serial++;base();TextView h=txt("Critical Care Library",26,INK);h.setTypeface(null,Typeface.BOLD);add(root,h);add(root,txt("IBCC companion  •  Personal offline reference",13,ACC));
 LinearLayout a=row();equal(a,btn("Official chapters",this::site));equal(a,btn("＋ Import PDFs",this::pick));add(root,a);
 EditText q=new EditText(this);q.setSingleLine();q.setTextSize(17);q.setHint("Search diseases, drugs, full text");q.setText(query);add(root,q);
 LinearLayout f=row();Spinner sp=new Spinner(this);ArrayList<String> labels=new ArrayList<>();labels.add("All");labels.addAll(Arrays.asList(cats));sp.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,labels));sp.setSelection(Math.max(0,labels.indexOf(category)));f.addView(sp,new LinearLayout.LayoutParams(0,-2,1));f.addView(btn(saved?"★ Favorites":"☆ Favorites",()->{saved=!saved;home();}));add(root,f);
 status=txt("",13,SUB);add(root,status);ScrollView scroll=new ScrollView(this);list=col();scroll.addView(list);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
 q.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int c,int z){}public void onTextChanged(CharSequence s,int a,int b,int c){query=s.toString();if(debounce!=null)handler.removeCallbacks(debounce);debounce=()->{if(!reading)refresh();};handler.postDelayed(debounce,300);}public void afterTextChanged(Editable e){}});
 sp.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){public void onNothingSelected(AdapterView<?> p){}public void onItemSelected(AdapterView<?> p,View v,int i,long id){category=labels.get(i);refresh();}});refresh();}
 void refresh(){if(reading||online)return;int token=++serial;String term=query.trim().toLowerCase(Locale.ROOT),cat=category;boolean fav=saved;status.setText(busy?"Importing and indexing…":"Searching…");
 jobs.execute(()->{ArrayList<String[]> items=new ArrayList<>();int count=0;String error="";
 try{SQLiteDatabase d=helper.getReadableDatabase();try(Cursor c=d.rawQuery("SELECT COUNT(*) FROM books",null)){c.moveToFirst();count=c.getInt(0);}
 String filter=(cat.equals("All")?"":" AND b.category=?")+(fav?" AND b.favorite=1":"");ArrayList<String> args=new ArrayList<>();String sql;
 if(term.isEmpty()){sql="SELECT b.id,b.title,b.category,b.last,b.pages,b.favorite,'' FROM books b WHERE 1=1"+filter+" ORDER BY b.title";}
 else{sql="SELECT b.id,b.title,b.category,COALESCE(p.p,b.last),b.pages,b.favorite,COALESCE(p.body,'') FROM books b LEFT JOIN pages p ON p.book=b.id AND instr(lower(p.body),?)>0 WHERE (p.p IS NOT NULL OR instr(lower(b.title),?)>0)"+filter+" ORDER BY b.title,p.p LIMIT 250";args.add(term);args.add(term);}
 if(!cat.equals("All"))args.add(cat);
 try(Cursor c=d.rawQuery(sql,args.toArray(new String[0]))){while(c.moveToNext()){String[] v=new String[7];for(int i=0;i<7;i++)v[i]=c.getString(i);String body=v[6].replaceAll("\\s+"," ");int at=body.toLowerCase(Locale.ROOT).indexOf(term);v[6]=at<0||term.isEmpty()?"":body.substring(Math.max(0,at-65),Math.min(body.length(),at+term.length()+110));items.add(v);}}
 }catch(Exception e){error=e.toString();}int n=count;String err=error;runOnUiThread(()->{if(reading||online||token!=serial)return;list.removeAllViews();status.setText(!err.isEmpty()?err:busy?"Importing…":n+" local chapters • "+items.size()+" results"+(!term.isEmpty()?" (max 250)":""));if(n==0){add(list,txt("No saved PDFs yet. The complete live table of contents is available without importing anything.",16,SUB));add(list,btn("Open full IBCC library",this::site));}for(String[] v:items){LinearLayout card=col();card.setBackgroundColor(PANEL);card.setPadding(dp(12),dp(8),dp(12),dp(8));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(8);list.addView(card,lp);add(card,txt((v[5].equals("1")?"★ ":"")+v[1],18,INK));add(card,txt(v[2]+" • Page "+(Integer.parseInt(v[3])+1)+"/"+v[4],13,ACC));if(!v[6].isEmpty())add(card,txt(v[6],14,SUB));card.setOnClickListener(w->open(Long.parseLong(v[0]),Integer.parseInt(v[3])));card.setOnLongClickListener(w->{manage(Long.parseLong(v[0]));return true;});}});});}
 void pick(){if(busy)return;Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("application/pdf");i.addCategory(Intent.CATEGORY_OPENABLE);i.putExtra(Intent.EXTRA_ALLOW_MULTIPLE,true);startActivityForResult(i,1);}
 @Override protected void onActivityResult(int r,int c,Intent i){super.onActivityResult(r,c,i);if(r==1&&c==RESULT_OK&&i!=null){ArrayList<Uri> uris=new ArrayList<>();if(i.getClipData()!=null){for(int j=0;j<i.getClipData().getItemCount();j++)uris.add(i.getClipData().getItemAt(j).getUri());}else if(i.getData()!=null)uris.add(i.getData());choose(uris);}}
 void receive(Intent i){ArrayList<Uri> u=new ArrayList<>();if(Intent.ACTION_SEND.equals(i.getAction())){Uri x=i.getParcelableExtra(Intent.EXTRA_STREAM,Uri.class);if(x!=null)u.add(x);}else if(Intent.ACTION_SEND_MULTIPLE.equals(i.getAction())){ArrayList<Uri> x=i.getParcelableArrayListExtra(Intent.EXTRA_STREAM,Uri.class);if(x!=null)u.addAll(x);}choose(u);}
 void choose(ArrayList<Uri> u){if(u.isEmpty()||busy)return;new AlertDialog.Builder(this).setTitle("Choose specialty • "+u.size()+" PDFs").setItems(cats,(d,k)->importFiles(u,cats[k])).setNegativeButton("Cancel",null).show();}
 String name(Uri u){try(Cursor c=getContentResolver().query(u,new String[]{OpenableColumns.DISPLAY_NAME},null,null,null)){if(c!=null&&c.moveToFirst())return c.getString(0);}catch(Exception e){}return "Chapter.pdf";}
 String extract(PdfRenderer.Page p){StringBuilder s=new StringBuilder();for(var t:p.getTextContents())s.append(t.getText()).append(' ');return s.toString();}
 PdfRenderer renderer(File f)throws IOException{return new PdfRenderer(ParcelFileDescriptor.open(f,ParcelFileDescriptor.MODE_READ_ONLY));}
 void importFiles(ArrayList<Uri> u,String cat){busy=true;if(!reading)status.setText("Importing…");jobs.execute(()->{int good=0;ArrayList<String> failures=new ArrayList<>();for(Uri uri:u){String display=name(uri);File f=new File(getFilesDir(),UUID.randomUUID()+".pdf");try{try(InputStream in=getContentResolver().openInputStream(uri);OutputStream out=new FileOutputStream(f)){if(in==null)throw new IOException("Missing file");in.transferTo(out);}SQLiteDatabase d=helper.getWritableDatabase();try(PdfRenderer pdf=renderer(f)){d.beginTransaction();try{ContentValues b=new ContentValues();b.put("title",display.replaceFirst("(?i)\\.pdf$","").replace('_',' '));b.put("category",cat);b.put("file",f.getName());b.put("pages",pdf.getPageCount());long id=d.insertOrThrow("books",null,b);for(int p=0;p<pdf.getPageCount();p++){String text="";try(PdfRenderer.Page pp=pdf.openPage(p)){text=extract(pp);}catch(Exception ignored){}ContentValues x=new ContentValues();x.put("book",id);x.put("p",p);x.put("body",text);d.insertOrThrow("pages",null,x);}d.setTransactionSuccessful();}finally{d.endTransaction();}}good++;}catch(Exception e){f.delete();failures.add(display+": "+e.getMessage());}}
 int n=good;runOnUiThread(()->{busy=false;if(!reading)refresh();new AlertDialog.Builder(this).setTitle("Import finished").setMessage(n+" saved; "+failures.size()+" failed.\n"+String.join("\n",failures)).setPositiveButton("OK",null).show();});});}
 void open(long id,int dest){try(Cursor c=helper.getReadableDatabase().rawQuery("SELECT title,file,pages FROM books WHERE id=?",new String[]{""+id})){if(!c.moveToFirst())return;book=id;title=c.getString(0);filename=c.getString(1);total=c.getInt(2);page=Math.max(0,Math.min(dest,total-1));zoom=1;reader();}}
 void reader(){reading=true;serial++;base();LinearLayout top=row();top.addView(btn("‹ Library",this::home));top.addView(txt(title,17,INK),new LinearLayout.LayoutParams(0,-2,1));top.addView(btn("⋮",()->manage(book)));add(root,top);counter=txt("",13,ACC);add(root,counter);
 LinearLayout nav=row();equal(nav,btn("‹ Prev",()->move(-1)));equal(nav,btn("Go to",this::go));equal(nav,btn("Next ›",()->move(1)));add(root,nav);
 verticalScroll=new ScrollView(this);horizontalScroll=new HorizontalScrollView(this);image=new ImageView(this);image.setScaleType(ImageView.ScaleType.FIT_START);horizontalScroll.addView(image,new HorizontalScrollView.LayoutParams(-2,-2));verticalScroll.addView(horizontalScroll);root.addView(verticalScroll,new LinearLayout.LayoutParams(-1,0,1));
 LinearLayout tools=row();equal(tools,btn("−",()->{zoom=Math.max(.75f,zoom-.25f);render();}));equal(tools,btn("＋",()->{zoom=Math.min(2.5f,zoom+.25f);render();}));equal(tools,btn("Ask GPT / text",this::share));add(root,tools);render();}
 void move(int x){if(page+x>=0&&page+x<total){page+=x;render();}}
 void go(){EditText e=new EditText(this);e.setInputType(2);e.setHint("1–"+total);new AlertDialog.Builder(this).setTitle("Jump to page").setView(e).setPositiveButton("Go",(d,w)->{try{int p=Integer.parseInt(e.getText().toString())-1;if(p<0||p>=total)throw new Exception();page=p;render();}catch(Exception ex){toast("Invalid page");}}).setNegativeButton("Cancel",null).show();}
 void render(){int token=++serial,p=page;long id=book;String file=filename;int width=(int)((getResources().getDisplayMetrics().widthPixels-dp(24))*zoom);counter.setText("Page "+(p+1)+" / "+total+" • "+Math.round(zoom*100)+"%");image.setImageDrawable(null);
 jobs.execute(()->{Bitmap b=null;try(PdfRenderer pdf=renderer(new File(getFilesDir(),file));PdfRenderer.Page pp=pdf.openPage(p)){int w=Math.max(200,Math.min(width,2400));int h=Math.max(1,Math.round(w*(float)pp.getHeight()/pp.getWidth()));if(h>4000){w=Math.max(1,w*4000/h);h=4000;}b=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);b.eraseColor(Color.WHITE);pp.render(b,null,null,PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);ContentValues v=new ContentValues();v.put("last",p);helper.getWritableDatabase().update("books",v,"id=?",new String[]{""+id});Bitmap result=b;runOnUiThread(()->{if(!reading||serial!=token){result.recycle();return;}image.setLayoutParams(new HorizontalScrollView.LayoutParams(result.getWidth(),result.getHeight()));image.setImageBitmap(result);verticalScroll.scrollTo(0,0);horizontalScroll.scrollTo(0,0);});}catch(Exception e){if(b!=null)b.recycle();runOnUiThread(()->{if(reading&&serial==token)toast("Page error: "+e.getMessage());});}});}
 void share(){String text="";try(Cursor c=helper.getReadableDatabase().rawQuery("SELECT body FROM pages WHERE book=? AND p=?",new String[]{""+book,""+page})){if(c.moveToFirst())text=c.getString(0);}if(text.isBlank()){toast("No selectable text. Scanned pages require OCR outside the app.");return;}EditText e=new EditText(this);e.setText(text);e.setGravity(Gravity.TOP);e.setMinLines(6);e.setMaxLines(14);String source=title+" — p. "+(page+1);new AlertDialog.Builder(this).setTitle("Select a passage to share").setView(e).setPositiveButton("Share",(d,w)->{int a=e.getSelectionStart(),z=e.getSelectionEnd();if(a<0||z<0||a==z){toast("Select text first");return;}Intent i=new Intent(Intent.ACTION_SEND);i.setType("text/plain");i.putExtra(Intent.EXTRA_TEXT,"Explain this passage, distinguish source from current clinical guidance.\nSource: "+source+"\n\n"+e.getText().subSequence(Math.min(a,z),Math.max(a,z)));startActivity(Intent.createChooser(i,"Share to ChatGPT"));}).setNegativeButton("Close",null).show();}
 void update(long id,String k,String v){ContentValues x=new ContentValues();x.put(k,v);helper.getWritableDatabase().update("books",x,"id=?",new String[]{""+id});if(!reading)refresh();}
 void manage(long id){String[] v=new String[5];try(Cursor c=helper.getReadableDatabase().rawQuery("SELECT title,category,favorite,note,file FROM books WHERE id=?",new String[]{""+id})){if(!c.moveToFirst())return;for(int j=0;j<5;j++)v[j]=c.getString(j);}
 new AlertDialog.Builder(this).setTitle(v[0]).setItems(new String[]{v[2].equals("1")?"Remove favorite":"Add favorite","Change specialty","Personal notes","Rename chapter","Delete local PDF"},(d,k)->{if(k==0)update(id,"favorite",v[2].equals("1")?"0":"1");else if(k==1)new AlertDialog.Builder(this).setTitle("Specialty").setItems(cats,(x,y)->update(id,"category",cats[y])).show();else if(k==2||k==3){EditText e=new EditText(this);e.setText(v[k==2?3:0]);e.setMinLines(k==2?4:1);new AlertDialog.Builder(this).setTitle(k==2?"Personal notes":"Chapter title").setView(e).setPositiveButton("Save",(x,y)->{String s=e.getText().toString();if(k==3&&s.isBlank())return;update(id,k==2?"note":"title",s);if(k==3&&reading){title=s;reader();}}).setNegativeButton("Cancel",null).show();}else new AlertDialog.Builder(this).setMessage("Delete this local copy and its notes?").setNegativeButton("Cancel",null).setPositiveButton("Delete",(x,y)->{helper.getWritableDatabase().delete("books","id=?",new String[]{""+id});new File(getFilesDir(),v[4]).delete();home();}).show();}).show();}
 @Override public void onBackPressed(){if(online){if(browser!=null&&browser.canGoBack())browser.goBack();else home();}else if(reading)home();else super.onBackPressed();}
}
