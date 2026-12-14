package org.personal.ibcclibrary;
import java.io.*;
import java.util.*;
import java.util.zip.*;
import java.security.*;
import java.nio.charset.StandardCharsets;
import org.json.*;

final class Pack {
 static final String[] terms={"norepinephrine|noradrenaline","epinephrine|adrenaline","acetaminophen|paracetamol","aki|acute kidney injury","dka|diabetic ketoacidosis","crrt|continuous renal replacement therapy","gbs|guillain barre syndrome","siadh|syndrome of inappropriate antidiuretic hormone secretion","ufh|unfractionated heparin","lmwh|low molecular weight heparin","ards|acute respiratory distress syndrome","pe|pulmonary embolism"};
 static String norm(String q){return java.text.Normalizer.normalize(q,java.text.Normalizer.Form.NFD).toLowerCase(Locale.ROOT).replaceAll("\\p{M}","").replaceAll("[^\\p{L}\\p{N}]+"," ").trim();}
 static List<String> alternatives(String q){
  String n=norm(q);
  for(String pair:terms){List<String> a=Arrays.asList(pair.split("[|]"));if(a.contains(n))return a;}
  return Collections.singletonList(n);
 }
 static String query(String q){
  List<String> parts=new ArrayList<>();
  for(String a:alternatives(q))if(!a.isEmpty())parts.add(a.contains(" ")?"\""+a+"\"":a+"*");
  return String.join(" OR ",parts);
 }
 static void check(boolean ok)throws IOException{if(!ok)throw new IOException("Missing, duplicate or invalid package data");}
 static String id(String s)throws IOException{check(s.matches("[A-Za-z0-9_-]{1,100}"));return s;}
 static byte[] read(InputStream in,int max)throws IOException{
  ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] buf=new byte[16384];int n;
  while((n=in.read(buf))!=-1){check(out.size()+n<=max);out.write(buf,0,n);}return out.toByteArray();
 }
 static String hash(byte[] b)throws Exception{
  StringBuilder h=new StringBuilder();for(byte v:MessageDigest.getInstance("SHA-256").digest(b))h.append(Integer.toHexString(256+(v&255)).substring(1));return h.toString();
 }
 static byte[] file(ZipFile z,String path,int limit)throws Exception{
  ZipEntry e=z.getEntry(path);check(e!=null&&e.getSize()>=0&&e.getSize()<=limit);
  try(InputStream in=z.getInputStream(e)){return read(in,limit);}
 }
 static JSONObject json(ZipFile z,String path)throws Exception{return new JSONObject(new String(file(z,path,8000000),StandardCharsets.UTF_8));}
 static JSONArray manifest(ZipFile z)throws Exception{
  JSONArray list=json(z,"manifest.json").getJSONArray("chapters");Set<String> seen=new HashSet<>();
  check(list.length()>0&&list.length()<=3000);
  for(int i=0;i<list.length();i++){
   JSONObject m=list.getJSONObject(i);check(seen.add(id(m.getString("id"))));
   for(String key:new String[]{"title","specialty","url","author","sha256"})check(!m.getString(key).trim().isEmpty());
   check(m.getString("url").startsWith("https://")&&m.getString("sha256").matches("[a-f0-9]{64}"));
  }return list;
 }
 static JSONArray blocks(ZipFile z,JSONObject m)throws Exception{
  byte[] raw=file(z,id(m.getString("id"))+".json",8000000);check(hash(raw).equals(m.getString("sha256")));
  JSONArray a=new JSONArray(new String(raw,StandardCharsets.UTF_8));check(a.length()>0);Set<String> seen=new HashSet<>();
  for(int i=0;i<a.length();i++){
   JSONObject b=a.getJSONObject(i);check(seen.add(id(b.getString("id"))));
   String type=b.getString("type");check(type.matches("heading|text|warning|table|image|reference|algorithm"));
   if(type.equals("table")){
    JSONArray rows=b.getJSONArray("rows");check(rows.length()>0);List<String> lines=new ArrayList<>();
    for(int j=0;j<rows.length();j++){JSONArray row=rows.getJSONArray(j);check(row.length()>0);List<String> cells=new ArrayList<>();
     for(int k=0;k<row.length();k++){check(row.get(k) instanceof String);cells.add(row.getString(k));}
     lines.add(String.join("\t",cells));}
    b.put("text",String.join("\n",lines));
   }
   check(b.get("text") instanceof String && !b.getString("text").trim().isEmpty());
   if(type.equals("image"))check(b.getString("asset").matches("[a-f0-9]{64}"));
  }return a;
 }
}
