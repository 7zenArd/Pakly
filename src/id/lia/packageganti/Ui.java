package id.lia.packageganti;

import android.content.Context;
import android.app.Activity;
import android.os.Build;
import android.graphics.Insets;
import android.view.WindowInsets;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.graphics.drawable.StateListDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

final class Ui {
    static final int INK=0xfff3f1f8, MUTED=0xffb5b1c1, FOREST=0xff121119, GREEN=0xffc6b8f7,
            LIGHT=0xff121119, WHITE=Color.WHITE, SURFACE=0xff24232c, LINE=0xff45424f, PALE=0xff25232f, RED=0xfff0aaa2;
    static int dp(Context c,float n){return (int)(n*c.getResources().getDisplayMetrics().density+.5f);}
    static GradientDrawable shape(Context c,int fill,int stroke,int radius){
        GradientDrawable d=new GradientDrawable();d.setColor(fill);d.setCornerRadius(dp(c,radius));if(stroke!=0)d.setStroke(dp(c,1),stroke);return d;
    }
    static TextView text(Context c,String value,int sp,int color,boolean bold){
        TextView t=new TextView(c);t.setText(value);t.setTextSize(sp);t.setTextColor(color);t.setFontFeatureSettings("kern");
        if(bold)t.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));return t;
    }
    static Button button(Context c,String label,boolean primary){
        Button b=new Button(c);b.setText(label);b.setTextSize(14);b.setAllCaps(false);b.setGravity(Gravity.CENTER);b.setMinHeight(dp(c,52));
        b.setPadding(dp(c,12),0,dp(c,12),0);b.setElevation(0);b.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
        int enabled=primary?0xff20192e:INK;
        b.setTextColor(new ColorStateList(new int[][]{new int[]{-android.R.attr.state_enabled},new int[]{}},new int[]{0xffaaa6b4,enabled}));
        StateListDrawable states=new StateListDrawable();states.addState(new int[]{-android.R.attr.state_enabled},shape(c,0xff34323d,0,14));
        states.addState(new int[]{},shape(c,primary?GREEN:SURFACE,primary?0:LINE,14));
        b.setBackground(new RippleDrawable(ColorStateList.valueOf(primary?0x3320192e:0x33c6b8f7),states,null));
        return b;
    }
    static LinearLayout pageHeader(Activity activity,String title,String subtitle,View action){
        LinearLayout header=new LinearLayout(activity);header.setOrientation(LinearLayout.VERTICAL);header.setPadding(dp(activity,20),dp(activity,12),dp(activity,20),dp(activity,12));
        LinearLayout back=new LinearLayout(activity);back.setGravity(Gravity.CENTER_VERTICAL);back.setPadding(0,0,dp(activity,12),0);back.setContentDescription("Kembali");back.setClickable(true);back.setFocusable(true);back.setOnClickListener(v->activity.finish());
        back.setBackground(new RippleDrawable(ColorStateList.valueOf(0x33c6b8f7),null,shape(activity,Color.WHITE,0,10)));
        ImageView arrow=new ImageView(activity);arrow.setImageResource(activity.getResources().getIdentifier("ic_arrow_back","drawable",activity.getPackageName()));arrow.setContentDescription(null);back.addView(arrow,new LinearLayout.LayoutParams(dp(activity,20),dp(activity,20)));
        TextView backLabel=text(activity,"Kembali",15,GREEN,true);backLabel.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);LinearLayout.LayoutParams labelParams=new LinearLayout.LayoutParams(-2,-2);labelParams.leftMargin=dp(activity,6);back.addView(backLabel,labelParams);
        header.addView(back,new LinearLayout.LayoutParams(-2,dp(activity,48)));
        LinearLayout titleRow=new LinearLayout(activity);titleRow.setGravity(Gravity.CENTER_VERTICAL);titleRow.setMinimumHeight(dp(activity,48));add(header,titleRow,8);
        TextView heading=text(activity,title,28,INK,true);titleRow.addView(heading,new LinearLayout.LayoutParams(0,-2,1));
        if(action!=null){LinearLayout.LayoutParams actionParams=new LinearLayout.LayoutParams(dp(activity,86),dp(activity,48));actionParams.leftMargin=dp(activity,8);titleRow.addView(action,actionParams);}
        add(header,text(activity,subtitle,14,MUTED,false),6);return header;
    }
    static TextView detail(LinearLayout parent,String label,String value,int top){
        Context c=parent.getContext();LinearLayout group=new LinearLayout(c);group.setOrientation(LinearLayout.VERTICAL);add(parent,group,top);
        group.addView(text(c,label,12,MUTED,false));TextView content=text(c,value,15,INK,true);content.setTextIsSelectable(true);add(group,content,4);return content;
    }
    static void divider(LinearLayout parent,int top){
        View line=new View(parent.getContext());line.setBackgroundColor(LINE);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(parent.getContext(),1));p.topMargin=dp(parent.getContext(),top);parent.addView(line,p);
    }
    /** Use window-provided safe areas so bars, cutouts, and the keyboard never cover content. */
    static void fitSystemWindows(Activity activity,View root){
        if(root.getBackground()==null)root.setBackgroundColor(LIGHT);
        if(root instanceof ViewGroup)((ViewGroup)root).setClipToPadding(true);
        if(Build.VERSION.SDK_INT<30)return; // Older Android handles decor fitting by default.
        activity.getWindow().setDecorFitsSystemWindows(false);
        root.setOnApplyWindowInsetsListener((view,windowInsets)->{
            Insets bars=windowInsets.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());
            Insets keyboard=windowInsets.getInsets(WindowInsets.Type.ime());
            view.setPadding(bars.left,bars.top,bars.right,Math.max(bars.bottom,keyboard.bottom));
            return windowInsets;
        });
        root.requestApplyInsets();
    }
    static void add(LinearLayout parent,View v,int top){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=dp(parent.getContext(),top);parent.addView(v,p);}
}
