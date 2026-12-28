package io.github.maginazar.lumi;

import android.app.Activity;
import android.content.*;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.*;
import android.widget.*;

public final class MainActivity extends Activity {
    private SharedPreferences prefs;
    private CheckBox positionLock;
    private final SharedPreferences.OnSharedPreferenceChangeListener syncLock=(p,key)->{
        if("locked".equals(key) && positionLock!=null)
            positionLock.setChecked(p.getBoolean(key,false));
    };
    private boolean dark;
    private int ink(int light){
        if(!dark)return light;
        switch(light){
            case 0xff132b53: return 0xfff1f6ff;
            case 0xff2855ab: case 0xff365993: return 0xff99c6ff;
            case 0xff455e80: case 0xff52698a: return 0xffacbfda;
            default: return 0xffd3e4ff;
        }
    }
    private void toggle(String key, String text, boolean def) {
        CheckBox box=new CheckBox(this);
        if(key.equals("locked"))positionLock=box;
        box.setText(text); box.setMinHeight(dp(48));
        box.setTextSize(16);
        box.setChecked(prefs.getBoolean(key,def));
        box.setOnCheckedChangeListener((v,b)->{
            prefs.edit().putBoolean(key,b).apply();
            if(key.equals("dark"))recreate();
        });
        column.addView(box,params(2,-2));
    }
    private void slider(String key,String text,int min,int max,int def,String suffix) {
        int n=prefs.getInt(key,def);
        TextView caption=label(text+"  ·  "+n+suffix,15,10,0xff264678);
        SeekBar bar=new SeekBar(this);
        bar.setContentDescription(text);
        bar.setMax(max-min);
        bar.setProgress(n-min);
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
            public void onProgressChanged(SeekBar b,int value,boolean user){
                caption.setText(text+"  ·  "+(value+min)+suffix);
                prefs.edit().putInt(key,value+min).apply();
                if(key.equals("size")) resizePreview();
            }
            public void onStartTrackingTouch(SeekBar b){}
            public void onStopTrackingTouch(SeekBar b){}
        });
        column.addView(bar,params(0,dp(42)));
    }
    private void resizePreview(){
        float s=prefs.getInt("size",100)/100f;
        preview.setLayoutParams(new LinearLayout.LayoutParams(dp(Math.round(84*s)),dp(Math.round(91*s))));
    }
    private void controls(){
        label("Movement",20,24,0xff132b53);
        RadioGroup modes=new RadioGroup(this);
        String[] names={"Precise","Playful","Zoomies"};
        for(int i=0;i<names.length;i++){
            RadioButton b=new RadioButton(this);
            b.setId(100+i);
            b.setText(names[i]);
            modes.addView(b,-1,dp(44));
        }
        modes.check(100+prefs.getInt("mode",1));
        modes.setOnCheckedChangeListener((v,id)->prefs.edit().putInt("mode",id-100).apply());
        column.addView(modes,params(0,-2));
        label("Spin sensitivity",20,20,0xff132b53);
        RadioGroup spins=new RadioGroup(this);
        String[] levels={"Precise (default)","Balanced","Easy"};
        for(int i=0;i<levels.length;i++){
            RadioButton b=new RadioButton(this);
            b.setId(200+i);
            b.setText(levels[i]);
            spins.addView(b,-1,dp(44));
        }
        spins.check(200+prefs.getInt("spinSensitivity",Motion.DEFAULT_SPIN));
        spins.setOnCheckedChangeListener((v,id)->prefs.edit().putInt("spinSensitivity",id-200).apply());
        column.addView(spins,params(0,-2));
        label("Touch and play",20,20,0xff132b53);
        toggle("reverse","Single tap opens ChatGPT instead",false);
        toggle("holdMenu","Hold to open menu (off hides Lumi)",true);
        toggle("locked","Lock position",false);
        toggle("idles","Idle expressions and movements",true);
        toggle("howlSound","Play sound for Interact → Howl",true);
        toggle("autoNap","Nap after 6 minutes without touching Lumi",true);
        toggle("greeting","Wave on 50% of eligible unlocks",true);
        toggle("haptic","Haptic feedback",true);
        toggle("hover","React to stylus hover",true);
        toggle("reduce","Reduce motion",false);
        label("To pet Lumi, stroke side to side or up and down. You can keep stroking, or lift your finger to see her smile more clearly. Trace a steady, complete circle to spin. Tap a sleeping Lumi to wake her, or stroke her to let her sleep.",15,6,0xff334c70);
        label("Visibility",20,20,0xff132b53);
        slider("active","Active opacity",40,100,100,"%");
        toggle("fade","Fade when idle",true);
        slider("floor","Minimum opacity",10,100,28,"%");
        slider("step","Fade amount",1,30,18," points");
        slider("interval","Time between fades",5,120,36," s");
        label("Touch Lumi to wake her. Even when faded she catches taps. Minimum opacity is capped at active opacity.",14,4,0xff455e80);
    }
    private LinearLayout column;
    private TextView status;
    private Button action;
    private Wolf preview;
    private int pose;
    private int dp(int n) { return Math.round(getResources().getDisplayMetrics().density*n); }
    private LinearLayout.LayoutParams params(int top, int height) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1,height);
        p.topMargin=dp(top);
        return p;
    }
    private TextView label(String copy, int size, int top, int color) {
        TextView v=new TextView(this);
        v.setText(copy); v.setTextSize(size); v.setTextColor(ink(color));
        v.setGravity(Gravity.CENTER); v.setLineSpacing(dp(2),1);
        column.addView(v,params(top,-2));
        return v;
    }
    private Button button(String title, boolean primary, View.OnClickListener listener) {
        Button b=new Button(this);
        b.setAllCaps(false); b.setText(title); b.setTextSize(16);
        b.setTextColor(primary ? (dark ? 0xff102240 : Color.WHITE) : ink(0xff264678));
        GradientDrawable bg=new GradientDrawable();
        bg.setCornerRadius(dp(18)); bg.setColor(dark ? (primary ? 0xffa1caff : 0xff233958)
            : (primary ? 0xff2855ab : 0xffe1ebfd));
        b.setBackground(bg); b.setOnClickListener(listener);
        column.addView(b,params(primary ? 22 : 12,dp(56)));
        return b;
    }
    @Override public void onCreate(Bundle saved) {
        prefs=getSharedPreferences("play",MODE_PRIVATE);
        dark=prefs.getBoolean("dark",false);
        if(dark)setTheme(android.R.style.Theme_Material_NoActionBar);
        super.onCreate(saved);
        if(dark){
            getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(0xff0c1627));
            getWindow().setStatusBarColor(0xff0c1627);
            getWindow().setNavigationBarColor(0xff0c1627);
            getWindow().getDecorView().setSystemUiVisibility(0);
        }
        ScrollView root=new ScrollView(this);
        root.setFillViewport(true);
        root.setVerticalScrollBarEnabled(true);
        root.setScrollbarFadingEnabled(false);
        root.setScrollBarSize(dp(5));
        if(android.os.Build.VERSION.SDK_INT>=29){
            GradientDrawable thumb=new GradientDrawable();
            thumb.setColor(dark?0xff99c6ff:0xff5276ae);
            thumb.setCornerRadius(dp(3));
            thumb.setSize(dp(5),dp(36));
            root.setVerticalScrollbarThumbDrawable(thumb);
        }
        column=new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setGravity(Gravity.CENTER);
        column.setPadding(dp(24),dp(30),dp(24),dp(30));
        root.addView(column);
        root.setOnApplyWindowInsetsListener((v,insets)->{
            v.setPadding(insets.getSystemWindowInsetLeft(),insets.getSystemWindowInsetTop(),
                insets.getSystemWindowInsetRight(),insets.getSystemWindowInsetBottom());
            return insets;
        });
        setContentView(root);
        TextView tag=label("LUMI  /  ANDROID",12,0,0xff365993);
        tag.setLetterSpacing(.18f);
        preview=new Wolf(this);
        preview.setContentDescription("Preview Lumi's animations");
        preview.setOnClickListener(v -> {
            int[] sequence={Motion.WAVE,Motion.HOWL,Motion.JUMP,Motion.THINK,Motion.REVIEW};
            preview.play(sequence[pose++ % sequence.length]);
        });
        column.addView(preview); resizePreview();
        TextView title=label(getApplicationInfo().loadLabel(getPackageManager()).toString(),32,8,0xff132b53);
        title.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        label("Tap for a reaction, double tap for ChatGPT. Swap below. Drag to move. Hold for the menu or to hide, as set below.",16,10,0xff334c70);
        slider("size","Lumi size",50,200,100,"%");
        status=label("",15,20,0xff315481);
        action=button("",true,v -> {
            boolean hiding=LumiService.visible;
            if (hiding) startService(new Intent(this,LumiService.class).setAction("hide"));
            else if (!Settings.canDrawOverlays(this)) {
                try { startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:"+getPackageName()))); }
                catch (ActivityNotFoundException ex) {
                    Toast.makeText(this,"Find Display over other apps in Settings",Toast.LENGTH_LONG).show();
                }
            } else startForegroundService(new Intent(this,LumiService.class));
            action.postDelayed(this::refresh,hiding?Motion.waveDuration()+250:350);
        });
        button("Open ChatGPT",false,v -> launch(this));
        toggle("home","Open ChatGPT on its home screen",true);
        toggle("dark","Dark mode",false);
        label("More settings below  ↓",14,12,0xff365993);
        controls();
        io.github.maginazar.updates.Updates.attach(this,column);
        label("Lumi needs permission to appear over other apps. She can’t read your screen, messages or notifications.",14,20,0xff455e80);
        TextView terms=label("License",15,8,0xff2855ab);
        terms.setMinHeight(dp(48));
        terms.setOnClickListener(v -> showLicense());
        label("Created by MagiNazar",15,8,0xff132b53);
        label("Built with assistance from OpenAI Codex",14,4,0xff455e80);
        label("Independent project  ·  v"+appVersion(),12,18,0xff52698a);
    }
    private String appVersion(){
        try{return getPackageManager().getPackageInfo(getPackageName(),0).versionName;}
        catch(android.content.pm.PackageManager.NameNotFoundException ex){return "unknown";}
    }
    private void showLicense() {
        StringBuilder text=new StringBuilder();
        try (java.io.BufferedReader reader=new java.io.BufferedReader(
                new java.io.InputStreamReader(getAssets().open("LICENSE.txt"),
                    java.nio.charset.StandardCharsets.UTF_8))) {
            String line;
            while ((line=reader.readLine())!=null) text.append(line).append("\n");
        } catch (java.io.IOException ex) {
            Toast.makeText(this,"Could not open the bundled license.",Toast.LENGTH_LONG).show();
            return;
        }
        new android.app.AlertDialog.Builder(this).setTitle("License")
            .setMessage(text.toString()).setPositiveButton("Close",null).show();
    }
    static void launch(Context c) {
        final String pkg="com.openai.chatgpt";
        if(c.getSharedPreferences("play",MODE_PRIVATE).getBoolean("home",true)){
            // Ask the installed app to open its root without clearing its task.
            Intent home=new Intent(Intent.ACTION_VIEW,Uri.parse("https://chatgpt.com/"))
                .setPackage(pkg).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            try { c.startActivity(home); return; }
            catch(ActivityNotFoundException | SecurityException unsupported){
                // Some app versions only handle specific links.
            }
        }
        Intent chat=c.getPackageManager().getLaunchIntentForPackage(pkg);
        if (chat == null) {
            Toast.makeText(c,"Install ChatGPT by OpenAI. Opening its store page.",Toast.LENGTH_LONG).show();
            chat=new Intent(Intent.ACTION_VIEW,Uri.parse("https://play.google.com/store/apps/details?id=com.openai.chatgpt"));
        }
        try { c.startActivity(chat.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); }
        catch (ActivityNotFoundException | SecurityException ex) {
            Toast.makeText(c,"Couldn’t open ChatGPT. Check your app settings.",Toast.LENGTH_LONG).show();
        }
    }
    private void refresh() {
        boolean allowed=Settings.canDrawOverlays(this);
        status.setText(LumiService.visible ? "Lumi is on screen" : allowed ? "Ready to bring Lumi on screen" :
            "Choose Lumi in Settings, allow display over other apps, then return here.");
        action.setText(LumiService.visible ? "Hide Lumi" : allowed ? "Show Lumi" : "Open overlay settings");
    }
    @Override protected void onResume(){ super.onResume(); prefs.registerOnSharedPreferenceChangeListener(syncLock);syncLock.onSharedPreferenceChanged(prefs,"locked");refresh(); preview.awake(true); }
    @Override protected void onPause(){ prefs.unregisterOnSharedPreferenceChangeListener(syncLock);preview.awake(false); super.onPause(); }
    @Override public void onWindowFocusChanged(boolean focus){ super.onWindowFocusChanged(focus); if(focus && status!=null)refresh(); }
}
