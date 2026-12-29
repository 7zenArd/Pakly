package id.lia.packageganti;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ImageView;
import android.widget.ScrollView;
import android.widget.TextView;
import org.json.JSONArray;
import org.json.JSONObject;
import java.text.DateFormat;
import java.util.Date;

public final class HistoryActivity extends Activity {
    private LinearLayout list; private Button clear;
    private int dp(float n){return Ui.dp(this,n);}
    @Override public void onCreate(Bundle state){
        super.onCreate(state);getWindow().setStatusBarColor(Ui.LIGHT);getWindow().setNavigationBarColor(Ui.LIGHT);
        LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setBackgroundColor(Ui.LIGHT);Ui.fitSystemWindows(this,root);setContentView(root);
        clear=Ui.button(this,"Hapus",false);clear.setTextSize(13);clear.setMinHeight(dp(48));
        LinearLayout header=Ui.pageHeader(this,"Riwayat","Catatan disimpan di perangkat ini.",clear);root.addView(header);
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        list=new LinearLayout(this);list.setOrientation(LinearLayout.VERTICAL);list.setPadding(dp(20),dp(12),dp(20),dp(26));scroll.addView(list);
        clear.setOnClickListener(v->new AlertDialog.Builder(this).setTitle("Hapus riwayat?").setMessage("Hanya catatan riwayat yang dihapus. APK yang sudah disimpan tetap ada.").setNegativeButton("Batal",null).setPositiveButton("Hapus",(d,w)->{HistoryStore.clear(this);render();}).show());
        render();
    }
    private void render(){
        JSONArray entries=HistoryStore.read(this);list.removeAllViews();clear.setEnabled(entries.length()>0);
        if(entries.length()==0){
            LinearLayout empty=new LinearLayout(this);empty.setOrientation(LinearLayout.VERTICAL);empty.setGravity(Gravity.CENTER);empty.setPadding(dp(24),dp(90),dp(24),dp(24));list.addView(empty,new LinearLayout.LayoutParams(-1,-2));
            ImageView icon=new ImageView(this);icon.setImageResource(getResources().getIdentifier("empty_app","drawable",getPackageName()));icon.setContentDescription(null);empty.addView(icon,new LinearLayout.LayoutParams(dp(80),dp(80)));
            TextView title=Ui.text(this,"Belum ada riwayat",19,Ui.INK,true);title.setGravity(Gravity.CENTER);Ui.add(empty,title,16);
            TextView detail=Ui.text(this,"APK yang berhasil dibuat akan muncul di sini.",14,Ui.MUTED,false);detail.setGravity(Gravity.CENTER);Ui.add(empty,detail,9);return;
        }
        TextView hint=Ui.text(this,"Riwayat hanya menyimpan catatan. Simpan APK setelah dibuat agar filenya tetap tersedia.",13,Ui.MUTED,false);Ui.add(list,hint,0);
        DateFormat df=DateFormat.getDateTimeInstance(DateFormat.MEDIUM,DateFormat.SHORT);
        for(int i=0;i<entries.length();i++){
            JSONObject entry=entries.optJSONObject(i);if(entry==null)continue;
            LinearLayout card=new LinearLayout(this);card.setOrientation(LinearLayout.VERTICAL);card.setPadding(dp(16),dp(16),dp(16),dp(16));card.setBackground(Ui.shape(this,Ui.SURFACE,0,16));Ui.add(list,card,12);
            TextView label=Ui.text(this,entry.optString("label","Aplikasi"),16,Ui.INK,true);card.addView(label);
            TextView date=Ui.text(this,df.format(new Date(entry.optLong("time")))+"  ·  "+android.text.format.Formatter.formatFileSize(this,entry.optLong("bytes")),12,Ui.MUTED,false);Ui.add(card,date,5);
            Ui.divider(card,14);
            Ui.detail(card,"Package asli",entry.optString("original"),12);
            Ui.detail(card,"Package baru",entry.optString("target"),14);
        }
    }
}
