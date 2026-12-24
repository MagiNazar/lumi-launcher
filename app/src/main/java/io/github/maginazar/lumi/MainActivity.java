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
        v.setText(copy); v.setTextSize(size); v.setTextColor(color);
        v.setGravity(Gravity.CENTER); v.setLineSpacing(dp(2),1);
        column.addView(v,params(top,-2));
        return v;
    }
    private Button button(String title, boolean primary, View.OnClickListener listener) {
        Button b=new Button(this);
        b.setAllCaps(false); b.setText(title); b.setTextSize(16);
        b.setTextColor(primary ? Color.WHITE : 0xff264678);
        GradientDrawable bg=new GradientDrawable();
        bg.setCornerRadius(dp(18)); bg.setColor(primary ? 0xff2855ab : 0xffe1ebfd);
        b.setBackground(bg); b.setOnClickListener(listener);
        column.addView(b,params(primary ? 22 : 12,dp(56)));
        return b;
    }
    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved);
        ScrollView root=new ScrollView(this);
        root.setFillViewport(true);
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
        column.addView(preview,new LinearLayout.LayoutParams(dp(192),dp(208)));
        TextView title=label("Meet Lumi",32,8,0xff132b53);
        title.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        label("Tap the floating wolf to open ChatGPT. Drag to move, or hold to hide.",16,10,0xff334c70);
        status=label("",15,20,0xff315481);
        action=button("",true,v -> {
            if (LumiService.visible) stopService(new Intent(this,LumiService.class));
            else if (!Settings.canDrawOverlays(this)) {
                try { startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:"+getPackageName()))); }
                catch (ActivityNotFoundException ex) {
                    Toast.makeText(this,"Find Display over other apps in Settings",Toast.LENGTH_LONG).show();
                }
            } else startForegroundService(new Intent(this,LumiService.class));
            action.postDelayed(this::refresh,350);
        });
        button("Open ChatGPT",false,v -> launch(this));
        label("Lumi needs permission to appear over other apps. She can’t read your screen, messages or notifications.",14,20,0xff455e80);
        TextView terms=label("License",15,8,0xff2855ab);
        terms.setMinHeight(dp(48));
        terms.setOnClickListener(v -> showLicense());
        label("Created by MagiNazar",15,8,0xff132b53);
        label("Built with assistance from OpenAI Codex",14,4,0xff455e80);
        label("Independent project  ·  v0.1.2",12,18,0xff52698a);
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
        Intent chat=c.getPackageManager().getLaunchIntentForPackage("com.openai.chatgpt");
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
            "Choose Lumi Launcher in Settings, allow display over other apps, then return here.");
        action.setText(LumiService.visible ? "Hide Lumi" : allowed ? "Show Lumi" : "Open overlay settings");
    }
    @Override protected void onResume(){ super.onResume(); refresh(); preview.awake(true); }
    @Override protected void onPause(){ preview.awake(false); super.onPause(); }
    @Override public void onWindowFocusChanged(boolean focus){ super.onWindowFocusChanged(focus); if(focus && status!=null)refresh(); }
}
