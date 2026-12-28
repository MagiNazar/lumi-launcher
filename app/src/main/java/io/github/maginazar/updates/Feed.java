package io.github.maginazar.updates;

import android.content.*;
import android.content.pm.*;
import android.net.*;
import org.json.*;
import java.io.*;
import java.net.*;
import java.security.MessageDigest;
import java.util.Locale;
import javax.net.ssl.HttpsURLConnection;

final class Feed {
    static final String REPO="MagiNazar/lumi-launcher";
    static final String WEB="https://github.com/"+REPO+"/releases";
    static SharedPreferences prefs(Context c){return c.getSharedPreferences("updates",0);}
    static File apk(Context c){return new File(c.getCacheDir(),"update.apk");}
    static boolean wifi(Context c){
        ConnectivityManager cm=c.getSystemService(ConnectivityManager.class);
        NetworkCapabilities caps=cm.getNetworkCapabilities(cm.getActiveNetwork());
        return caps!=null && caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI);
    }
    static String hex(byte[] b){
        StringBuilder s=new StringBuilder();
        for(byte v:b)s.append(String.format(Locale.US,"%02x",v&255));
        return s.toString();
    }
    static int flags(){
        return android.os.Build.VERSION.SDK_INT>=28?PackageManager.GET_SIGNING_CERTIFICATES:PackageManager.GET_SIGNATURES;
    }
    static String signer(PackageInfo p)throws Exception{
        Signature[] signatures=android.os.Build.VERSION.SDK_INT>=28?
            p.signingInfo.getApkContentsSigners():p.signatures;
        if(signatures==null||signatures.length!=1)throw new IOException("Signer unavailable");
        return hex(MessageDigest.getInstance("SHA-256").digest(signatures[0].toByteArray()));
    }
    static void check(Context c,boolean background,boolean download)throws IOException{
        SharedPreferences p=prefs(c);
        if(Thread.currentThread().isInterrupted() || (background && (!p.getBoolean("auto",false)
            || (download&&!p.getBoolean("download",false)))) ||
            (download&&p.getBoolean("wifi",true)&&!wifi(c))) throw new IOException("Paused");
    }
    static void read(Context c,String address,OutputStream out,int limit,boolean background,boolean download)throws Exception{
        URL url=new URL(address);
        for(int i=0;i<4;i++){
            check(c,background,download);
            String h=url.getHost();
            if(!"https".equals(url.getProtocol()) || url.getUserInfo()!=null || url.getPort()!=-1 ||
                !(h.equals("api.github.com") || (download&&h.equals("release-assets.githubusercontent.com"))))
                throw new IOException("Unexpected host");
            URLConnection connection;
            if(download && prefs(c).getBoolean("wifi",true)){
                ConnectivityManager cm=c.getSystemService(ConnectivityManager.class);
                Network active=cm.getActiveNetwork();
                NetworkCapabilities caps=cm.getNetworkCapabilities(active);
                if(caps==null||!caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI))
                    throw new IOException("Wi-Fi unavailable");
                connection=active.openConnection(url);
            }else connection=url.openConnection();
            HttpsURLConnection con=(HttpsURLConnection)connection;
            try {
                con.setConnectTimeout(10000);
                con.setReadTimeout(15000);
                con.setInstanceFollowRedirects(false);
                con.setRequestProperty("User-Agent","Lumi-Updates");
                con.setRequestProperty("Accept",download?"application/octet-stream":"application/vnd.github+json");
                int status=con.getResponseCode();
                if(status==302||status==307){
                    url=new URL(url,con.getHeaderField("Location"));
                    continue;
                }
                if(status!=200)throw new IOException("Release unavailable");
                try(InputStream in=con.getInputStream()){
                    byte[] buffer=new byte[32768];
                    int n;
                    while((n=in.read(buffer))!=-1){
                        check(c,background,download);
                        if((limit-=n)<0)throw new IOException("Size limit");
                        out.write(buffer,0,n);
                    }
                }
                return;
            } finally {con.disconnect();}
        }
        throw new IOException("Redirect limit");
    }
    static PackageInfo installed(Context c)throws Exception{
        return c.getPackageManager().getPackageInfo(c.getPackageName(),flags());
    }
    static String api(){return "https://api.github.com/repos/"+REPO+"/releases";}
    static JSONObject latest(Context c,boolean background)throws Exception{
        SharedPreferences p=prefs(c);
        int current=installed(c).versionCode;
        ByteArrayOutputStream bytes=new ByteArrayOutputStream();
        read(c,api()+"?per_page=50",bytes,4*1024*1024,background,false);
        JSONArray list=new JSONArray(bytes.toString("UTF-8"));
        JSONObject best=null;
        int high=current;
        for(int i=0;i<list.length();i++){
            JSONObject release=list.getJSONObject(i);
            if(release.getBoolean("draft"))continue;
            JSONArray assets=release.getJSONArray("assets");
            for(int j=0;j<assets.length();j++){
                JSONObject a=assets.getJSONObject(j);
                int code=Policy.candidate(c.getPackageName(),a.getString("name"),release.getBoolean("prerelease"),
                    p.getBoolean("preview",false),current,0);
                if(code<=high || a.optLong("size")<=0 || a.optLong("size")>Policy.LIMIT ||
                    !a.optString("digest").matches("sha256:[a-f0-9]{64}") || a.optLong("id")<=0)continue;
                high=code;
                best=new JSONObject().put("code",code).put("id",a.getLong("id")).put("size",a.getLong("size"))
                    .put("name",a.getString("name")).put("digest",a.getString("digest"))
                    .put("notes",release.optString("body","")).put("preview",release.getBoolean("prerelease"));
            }
        }
        return best;
    }
    static void verify(Context c,File file,JSONObject r)throws Exception{
        if(file.length()!=r.getLong("size")||file.length()>Policy.LIMIT)throw new IOException("Length mismatch");
        MessageDigest md=MessageDigest.getInstance("SHA-256");
        try(InputStream in=new FileInputStream(file)){
            byte[] buf=new byte[32768];
            int n;
            while((n=in.read(buf))!=-1)md.update(buf,0,n);
        }
        if(!("sha256:"+hex(md.digest())).equals(r.getString("digest")))throw new IOException("Digest mismatch");
        PackageInfo local=installed(c);
        PackageInfo next=c.getPackageManager().getPackageArchiveInfo(file.getPath(),flags());
        if(next==null || !Policy.trusted(c.getPackageName(),next.packageName,local.versionCode,r.getInt("code"),
            next.versionCode,signer(local),signer(next)) ||
            !r.getString("name").endsWith("-"+next.versionName+"-vc"+next.versionCode+".apk"))
            throw new IOException("Untrusted update");
    }
    static void download(Context c,JSONObject r,boolean background)throws Exception{
        File tmp=File.createTempFile("lumi-",".apk",c.getCacheDir());
        try{
            try(OutputStream out=new FileOutputStream(tmp)){
                read(c,api()+"/assets/"+r.getLong("id"),out,r.getInt("size"),background,true);
            }
            verify(c,tmp,r);
            check(c,background,true);
            if(!tmp.renameTo(apk(c)))throw new IOException("Cannot save");
            prefs(c).edit().putString("ready",r.getString("digest")).apply();
        } finally {tmp.delete();}
    }
}
