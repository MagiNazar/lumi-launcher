package io.github.maginazar.updates;

import android.content.*;
import android.database.*;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;
import java.io.*;

public final class ApkProvider extends ContentProvider {
    static Uri uri(Context c){
        return Uri.parse("content://"+c.getPackageName()+".updates/"+Feed.prefs(c).getString("ready","")+"/Lumi.apk");
    }
    public boolean onCreate(){return true;}
    public String getType(Uri u){return "application/vnd.android.package-archive";}
    public ParcelFileDescriptor openFile(Uri u,String mode)throws FileNotFoundException{
        if(!"r".equals(mode)||!uri(getContext()).equals(u))throw new FileNotFoundException();
        return ParcelFileDescriptor.open(Feed.apk(getContext()),ParcelFileDescriptor.MODE_READ_ONLY);
    }
    public Cursor query(Uri u,String[] projection,String where,String[] args,String sort){
        if(!uri(getContext()).equals(u))return null;
        MatrixCursor result=new MatrixCursor(projection==null?
            new String[]{OpenableColumns.DISPLAY_NAME,OpenableColumns.SIZE}:projection);
        MatrixCursor.RowBuilder row=result.newRow();
        for(String col:result.getColumnNames()){
            if(OpenableColumns.DISPLAY_NAME.equals(col))row.add("Lumi.apk");
            else if(OpenableColumns.SIZE.equals(col))row.add(Feed.apk(getContext()).length());
            else row.add(null);
        }
        return result;
    }
    public Uri insert(Uri u,ContentValues v){throw new UnsupportedOperationException();}
    public int update(Uri u,ContentValues v,String s,String[] a){throw new UnsupportedOperationException();}
    public int delete(Uri u,String s,String[] a){throw new UnsupportedOperationException();}
}
