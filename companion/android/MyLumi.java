package io.github.maginazar.companion;

import android.app.*;
import android.os.Bundle;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import java.io.IOException;
import java.text.DateFormat;
import java.util.Date;
import java.util.List;

public final class MyLumi extends Activity {
    private static final int SNOW=0xfff4f8ff, MIST=0xffbed0e6, ICE=0xff90e7de, INK=0xff0d1930;
    private static final String[] STAGES={"First meeting","Acquainted","Comfortable","Friendly","Affectionate","Bonded"};
    private static final String[] ACTIONS={"Pet","Play","Feed","Home"};
    private final Button[] buttons=new Button[4];
    private final TextView[] hearts=new TextView[5];
    private TextView message,progress,stage,food,history;
    private LinearLayout heartRow;
    private Switch vacation;
    private LumiPortrait portrait;
    private BondStore store;
    private Bond bond;
    private Reactions reactions;

    private int dp(int n) { return Math.round(n*getResources().getDisplayMetrics().density); }
    private GradientDrawable panel(int a,int b) {
        GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{a,b});
        d.setCornerRadius(dp(20));
        return d;
    }
    private LinearLayout box(LinearLayout parent,boolean horizontal) {
        LinearLayout v=new LinearLayout(this);
        v.setOrientation(horizontal?LinearLayout.HORIZONTAL:LinearLayout.VERTICAL);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
        lp.topMargin=dp(12);
        parent.addView(v,lp);
        return v;
    }
    private TextView label(LinearLayout parent,String s,int size,int color) {
        TextView v=new TextView(this);
        v.setText(s); v.setTextColor(color); v.setTextSize(size);
        v.setPadding(0,dp(4),0,dp(4));
        v.setGravity(Gravity.CENTER);
        parent.addView(v,new LinearLayout.LayoutParams(-1,-2));
        return v;
    }
    private void failure() {
        bond=null;
        new AlertDialog.Builder(this).setTitle("Lumi’s journal is unavailable")
            .setMessage("Your latest change may not have saved. Check available storage and reopen My Lumi. Keep your existing app data.")
            .setCancelable(false).setPositiveButton("Close",(d,w)->finish()).show();
    }
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        store=new BondStore(getFilesDir().toPath());
        try { bond=store.load(System.currentTimeMillis()); }
        catch(IOException e) { failure(); return; }
        reactions=new Reactions(bond);
        ScrollView scroll=new ScrollView(this);
        scroll.setBackgroundColor(INK);
        scroll.setOnApplyWindowInsetsListener((v,insets)->{
            v.setPadding(insets.getSystemWindowInsetLeft(),insets.getSystemWindowInsetTop(),
                insets.getSystemWindowInsetRight(),insets.getSystemWindowInsetBottom());
            return insets;
        });
        LinearLayout root=new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18),dp(18),dp(18),dp(28));
        scroll.addView(root);
        label(root,"F I R S T   B O N D S",12,ICE);
        label(root,"My Lumi",32,SNOW).setTypeface(Typeface.SERIF,Typeface.BOLD);
        LinearLayout hero=box(root,false);
        hero.setBackground(panel(0xff254d66,0xff1c2648));
        hero.setPadding(dp(16),dp(14),dp(16),dp(14));
        stage=label(hero,"",18,ICE);
        try {
            portrait=new LumiPortrait(this);
            hero.addView(portrait,new LinearLayout.LayoutParams(-1,dp(138)));
        } catch(IOException unavailable) {
            ImageView still=new ImageView(this);
            still.setImageResource(R.drawable.lumi);
            still.setScaleType(ImageView.ScaleType.FIT_CENTER);
            still.setContentDescription("Lumi, a silver wolf pup");
            hero.addView(still,new LinearLayout.LayoutParams(-1,dp(138)));
        }
        message=label(hero,"",16,SNOW);
        message.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        heartRow=box(hero,true);
        for(int i=0;i<5;i++) {
            hearts[i]=label(heartRow,"♥",30,SNOW);
            hearts[i].setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));
        }
        progress=label(hero,"",14,MIST);
        food=label(hero,"",15,ICE);
        LinearLayout row=null;
        for(Bond.Action action:Bond.Action.values()) {
            int i=action.ordinal();
            if(i%2==0) row=box(root,true);
            Button btn=buttons[i]=new Button(this);
            btn.setAllCaps(false); btn.setTextSize(17); btn.setTextColor(INK);
            btn.setBackground(panel(0xffcaf7ef,0xffa5d8ef));
            btn.setMinHeight(dp(52));
            btn.setOnClickListener(v->care(action));
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);
            if(i%2==1) lp.leftMargin=dp(10);
            row.addView(btn,lp);
        }
        vacation=new Switch(this);
        vacation.setText("Vacation mode"); vacation.setTextSize(17); vacation.setTextColor(SNOW);
        vacation.setMinHeight(dp(56)); vacation.setSaveEnabled(false);
        vacation.setOnClickListener(v->{
            if(portrait!=null) portrait.show(PortraitClip.REST);
            bond.vacation(vacation.isChecked(),System.currentTimeMillis());
            commit("Welcome back. Lumi’s ears perk up.");
        });
        root.addView(vacation,new LinearLayout.LayoutParams(-1,-2));
        label(root,"Lumi’s journal",23,SNOW).setGravity(Gravity.START);
        history=label(root,"",15,MIST);
        history.setGravity(Gravity.START);
        history.setLineSpacing(dp(3),1);
        io.github.maginazar.updates.Updates.attach(this,root);
        setContentView(scroll);
    }
    @Override public void onPause() {
        if(portrait!=null) portrait.show(PortraitClip.REST);
        super.onPause();
    }
    @Override public void onResume() {
        super.onResume();
        if(bond==null) return;
        bond.advance(System.currentTimeMillis());
        render(bond.introduced()?"Lumi tilts her head when she sees you.":"Try each activity once to earn your first heart.");
    }
    private void care(Bond.Action action) {
        int before=bond.unlocked();
        boolean reduced=!android.animation.ValueAnimator.areAnimatorsEnabled();
        Reactions.Cue cue=reactions.care(action,System.currentTimeMillis(),true,reduced);
        String text;
        switch(cue) {
            case PAW: text="Lumi puts a paw in your palm."; break;
            case NUZZLE: text="Lumi nuzzles your cheek."; break;
            case PLAY_BOW: text="Front paws down, tail up. Your move!"; break;
            case STATIONARY_WELCOME:
            case QUIET_WELCOME: text="Lumi presses her nose to your hand. Welcome back!"; break;
            case MEAL: text="Lumi licks the bowl clean."; break;
            case DEN: text="Lumi curls up at home."; break;
            default: text=action==Bond.Action.PLAY?"Lumi pounces into the snow.":"Lumi leans into your hand.";
        }
        if(bond.unlocked()>before) text+=" Heart "+bond.unlocked()+" earned!";
        commit(text);
        if(bond!=null && portrait!=null) portrait.show(PortraitClip.choose(action,cue,reduced));
    }
    private void commit(String text) {
        try { store.save(bond); render(text); }
        catch(IOException e) { failure(); }
    }
    private void render(String text) {
        boolean paused=bond.onVacation();
        vacation.setChecked(paused);
        String mood=paused?"Resting":bond.fullness()==0?"Hungry":bond.introduced()?"Content":"Curious";
        stage.setText(mood+"  ·  "+STAGES[bond.unlocked()]);
        message.setText(paused?"Care and affection are paused. Take your time.":text);
        heartRow.setVisibility(bond.introduced()?View.VISIBLE:View.GONE);
        int done=0;
        for(Bond.Action a:Bond.Action.values()) {
            boolean complete=bond.completed(a);
            if(complete) done++;
            buttons[a.ordinal()].setText(ACTIONS[a.ordinal()]+(complete&&!bond.introduced()?" ✓":""));
            buttons[a.ordinal()].setEnabled(!paused);
            buttons[a.ordinal()].setAlpha(paused?.5f:1f);
        }
        for(int i=0;i<5;i++){
            Bond.Heart h=bond.heart(i+1);
            hearts[i].setTextColor(h==Bond.Heart.RED?0xffff829b:h==Bond.Heart.BLUE?0xff78bdff:0xff8999b7);
            hearts[i].setContentDescription("Heart "+(i+1)+(h==Bond.Heart.RED?" earned":h==Bond.Heart.BLUE?" recovering":" undiscovered"));
        }
        progress.setText(bond.introduced()?bond.quarters()/4.0+" of 5 hearts"+
            (bond.quarters()<4*bond.unlocked()?" · Blue hearts recover faster":""):done+" of 4 activities");
        food.setText("Fullness  "+bond.fullness()+" / 5");
        DateFormat fmt=DateFormat.getDateTimeInstance(DateFormat.MEDIUM,DateFormat.SHORT);
        List<Bond.Entry> log=bond.journal();
        StringBuilder entries=new StringBuilder();
        for(int i=log.size()-1;i>=0;i--){
            Bond.Entry e=log.get(i);
            if(entries.length()>0) entries.append("\n\n");
            entries.append(fmt.format(new Date(e.time))).append("\n");
            entries.append(e.event==Bond.Event.MET?"You met Lumi.":e.event==Bond.Event.REUNION?
                "Together again.":"Heart "+e.level+" · "+STAGES[e.level]);
        }
        history.setText(entries);
    }
}
