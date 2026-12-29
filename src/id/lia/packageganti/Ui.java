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
    /** Use window-provided safe areas so bars, cutouts, and the keyboard never cover content. */
    static void fitSystemWindows(Activity activity,View root){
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
