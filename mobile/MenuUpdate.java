package ma.snacksamad.order;
import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.security.*;

final class MenuUpdate {
 static final String BASE="https://raw.githubusercontent.com/assoufisamad-crypto/snack-samad/snack-samad-pro/mobile/";
 static final int LIMIT=2*1024*1024;
 static byte[] read(InputStream in,int limit) throws IOException {
  try(InputStream stream=in;ByteArrayOutputStream out=new ByteArrayOutputStream()){
   byte[] buffer=new byte[8192];
   for(int n;(n=stream.read(buffer))!=-1;){
    if(out.size()+n>limit)throw new IOException("Size limit");
    out.write(buffer,0,n);
   }
   return out.toByteArray();
  }
 }
 static byte[] download(String file,int limit)throws IOException{
  HttpURLConnection c=(HttpURLConnection)new URL(BASE+file).openConnection();
  try{
   c.setInstanceFollowRedirects(false);
   c.setUseCaches(false);
   c.setConnectTimeout(4000);c.setReadTimeout(6000);
   if(c.getResponseCode()!=200)throw new IOException("Not available");
   return read(c.getInputStream(),limit);
  }finally{c.disconnect();}
 }
 static String hash(byte[] data){
  try{
   StringBuilder id=new StringBuilder();
   for(byte b:MessageDigest.getInstance("SHA-256").digest(data))id.append(String.format(java.util.Locale.US,"%02x",b&255));
   return id.toString();
  }catch(NoSuchAlgorithmException impossible){throw new AssertionError(impossible);}
 }
 static boolean valid(byte[] data,String digest){
  String html=new String(data,StandardCharsets.UTF_8).trim();
  return hash(data).equals(digest)&&html.startsWith("<!doctype html>")&&html.endsWith("</html>")
   &&html.contains("name=\"samad-shell\" content=\"1\"")&&html.contains("id=\"menu\"")&&html.contains("id=\"basket\"");
 }
 static byte[] cached(File file,byte[] fallback){
  try(DataInputStream in=new DataInputStream(new FileInputStream(file))){
   String id=in.readUTF();
   byte[] data=read(in,LIMIT);
   if(valid(data,id))return data;
  }catch(IOException ignored){}
  return fallback;
 }
 static void save(File file,String id,byte[] data)throws IOException{
  if(!valid(data,id))throw new IOException("Invalid menu");
  File tmp=File.createTempFile("menu",".tmp",file.getParentFile());
  try{
   try(DataOutputStream out=new DataOutputStream(new FileOutputStream(tmp))){
    out.writeUTF(id);out.write(data);
   }
   Files.move(tmp.toPath(),file.toPath(),StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
  }finally{tmp.delete();}
 }
 static synchronized byte[] refresh(File file,byte[] current)throws IOException{
  String digest=new String(download("ui.sha256",128),StandardCharsets.US_ASCII).trim();
  if(!digest.matches("[0-9a-f]{64}")||digest.equals(hash(current)))return current;
  byte[] html=download("ui.html",LIMIT);
  save(file,digest,html);
  return html;
 }
}
