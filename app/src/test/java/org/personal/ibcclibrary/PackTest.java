package org.personal.ibcclibrary;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.*;
import java.util.zip.*;
import org.json.*;
public class PackTest {
 @Test public void search(){
 assertEquals("aki* OR \"acute kidney injury\"",Pack.query("AKI"));
 assertEquals(Pack.query("GBS"),Pack.query("Guillain-Barré syndrome"));
 assertEquals("",Pack.query("**\""));
 assertEquals(Pack.query("noradrenaline"),Pack.query("Norepinephrine"));
 }
 @Test public void archive()throws Exception{
 File f=File.createTempFile("test",".zip");
 byte[] data="[{\"id\":\"r\",\"type\":\"table\",\"rows\":[[\"α\",\"0.001 µg\"]]}]".getBytes("UTF-8");
 JSONObject m=new JSONObject().put("id","a").put("title","Test").put("specialty","Test").put("author","QA").put("url","https://example.org").put("sha256",Pack.hash(data));
 try(ZipOutputStream o=new ZipOutputStream(new FileOutputStream(f))){
 o.putNextEntry(new ZipEntry("a.json"));o.write(data);o.putNextEntry(new ZipEntry("manifest.json"));o.write(new JSONObject().put("chapters",new JSONArray().put(m)).toString().getBytes("UTF-8"));}
 try(ZipFile z=new ZipFile(f)){
 assertEquals(1,Pack.manifest(z).length());
 assertEquals("α\t0.001 µg",Pack.blocks(z,m).getJSONObject(0).getString("text"));
 m.put("sha256","bad");assertThrows(IOException.class,()->Pack.blocks(z,m));
 assertThrows(IOException.class,()->Pack.file(z,"missing",20));
 assertThrows(IOException.class,()->Pack.id("../bad"));
 }f.delete();
 }
}
