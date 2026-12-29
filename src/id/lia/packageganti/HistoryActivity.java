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
    private LinearLayout list; private TextView subtitle; private Button clear;
    private int dp(float n){return Ui.dp(this,n);}
    @Override public void onCreate(Bundle state){
        super.onCreate(state);getWindow().setStatusBarColor(Ui.LIGHT);getWindow().setNavigationBarColor(Ui.LIGHT);
        LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setBackgroundColor(Ui.LIGHT);Ui.fitSystemWindows(this,root);setContentView(root);
        LinearLayout header=new LinearLayout(this);header.setOrientation(LinearLayout.VERTICAL);header.setPadding(dp(20),dp(15),dp(20),dp(12));root.addView(header);
        TextView back=Ui.text(this,"‹  Kembali",15,Ui.GREEN,true);back.setMinHeight(dp(44));back.setGravity(Gravity.CENTER_VERTICAL);back.setOnClickListener(v->finish());header.addView(back);
        LinearLayout titleRow=new LinearLayout(this);titleRow.setGravity(Gravity.CENTER_VERTICAL);Ui.add(header,titleRow,8);
        TextView title=Ui.text(this,"Riwayat",28,Ui.INK,true);titleRow.addView(title,new LinearLayout.LayoutParams(0,-2,1));
        clear=Ui.button(this,"Hapus",false);clear.setTextSize(13);clear.setMinHeight(dp(42));titleRow.addView(clear,new LinearLayout.LayoutParams(dp(86),dp(42)));
        subtitle=Ui.text(this,"",14,Ui.MUTED,false);Ui.add(header,subtitle,8);
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        list=new LinearLayout(this);list.setOrientation(LinearLayout.VERTICAL);list.setPadding(dp(20),dp(12),dp(20),dp(26));scroll.addView(list);
        clear.setOnClickListener(v->new AlertDialog.Builder(this).setTitle("Hapus riwayat?").setMessage("Hanya catatan riwayat yang dihapus. APK yang sudah disimpan tetap ada.").setNegativeButton("Batal",null).setPositiveButton("Hapus",(d,w)->{HistoryStore.clear(this);render();}).show());
        render();
    }
    private void render(){
        JSONArray entries=HistoryStore.read(this);list.removeAllViews();clear.setEnabled(entries.length()>0);
        subtitle.setText("Catatan disimpan di perangkat ini.");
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
            TextView before=Ui.text(this,"Package asli\n"+entry.optString("original"),13,Ui.MUTED,false);before.setTextIsSelectable(true);Ui.add(card,before,14);
            TextView after=Ui.text(this,"Package baru\n"+entry.optString("target"),13,Ui.INK,false);after.setTextIsSelectable(true);Ui.add(card,after,11);
        }
    }
}
