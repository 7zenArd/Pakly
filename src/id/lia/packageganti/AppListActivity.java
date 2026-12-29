package id.lia.packageganti;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Switch;
import android.widget.TextView;
import java.text.Collator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Locale;

public final class AppListActivity extends Activity {
    private final ArrayList<Entry> all=new ArrayList<>(),visible=new ArrayList<>();
    private EditText search; private Switch showSystem; private TextView counter,empty,emptyTitle; private LinearLayout emptyState; private ListView list; private AppsAdapter adapter; private boolean loaded;
    private final android.os.Handler ui=new android.os.Handler(android.os.Looper.getMainLooper());
    private int dp(float n){return Ui.dp(this,n);}
    private static final class Entry {final ApplicationInfo app;final String label;final boolean system,split;Entry(ApplicationInfo a,String l){app=a;label=l;system=(a.flags&ApplicationInfo.FLAG_SYSTEM)!=0&&(a.flags&ApplicationInfo.FLAG_UPDATED_SYSTEM_APP)==0;split=a.splitSourceDirs!=null&&a.splitSourceDirs.length>0;}}
    @Override public void onCreate(Bundle state){
        super.onCreate(state);getWindow().setStatusBarColor(Ui.FOREST);getWindow().setNavigationBarColor(Ui.LIGHT);
        LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setBackgroundColor(Ui.LIGHT);Ui.fitSystemWindows(this,root);setContentView(root);
        LinearLayout header=new LinearLayout(this);header.setOrientation(LinearLayout.VERTICAL);header.setPadding(dp(22),dp(18),dp(22),dp(20));header.setBackgroundColor(Ui.FOREST);root.addView(header);
        TextView back=Ui.text(this,"Kembali",14,0xffd7cafa,true);back.setMinHeight(dp(42));back.setGravity(Gravity.CENTER_VERTICAL);back.setOnClickListener(v->finish());header.addView(back);
        TextView title=Ui.text(this,"Pilih aplikasi",26,Color.WHITE,true);Ui.add(header,title,2);
        TextView sub=Ui.text(this,"Cari aplikasi yang sudah ada di HP.",14,0xffb5b1c1,false);Ui.add(header,sub,6);
        search=new EditText(this);search.setSingleLine(true);search.setTextSize(15);search.setHint("Cari nama atau package");search.setHintTextColor(0xffaaa6b6);search.setTextColor(Ui.INK);search.setPadding(dp(16),0,dp(16),0);search.setBackground(Ui.shape(this,Ui.SURFACE,Ui.LINE,14));
        LinearLayout.LayoutParams searchParams=new LinearLayout.LayoutParams(-1,dp(52));searchParams.topMargin=dp(16);header.addView(search,searchParams);
        LinearLayout bar=new LinearLayout(this);bar.setGravity(Gravity.CENTER_VERTICAL);bar.setPadding(dp(22),dp(12),dp(22),dp(8));root.addView(bar);
        counter=Ui.text(this,"Memuat aplikasi...",13,Ui.MUTED,false);bar.addView(counter,new LinearLayout.LayoutParams(0,-2,1));
        showSystem=new Switch(this);showSystem.setText("Sertakan sistem");showSystem.setChecked(true);showSystem.setTextSize(13);showSystem.setTextColor(Ui.INK);showSystem.setPadding(dp(8),dp(4),0,dp(4));bar.addView(showSystem);
        list=new ListView(this);list.setDivider(null);list.setCacheColorHint(Color.TRANSPARENT);list.setPadding(dp(16),0,dp(16),dp(12));list.setClipToPadding(false);root.addView(list,new LinearLayout.LayoutParams(-1,0,1));
        emptyState=new LinearLayout(this);emptyState.setOrientation(LinearLayout.VERTICAL);emptyState.setGravity(Gravity.CENTER);emptyState.setPadding(dp(28),0,dp(28),dp(48));emptyState.setVisibility(View.GONE);root.addView(emptyState,new LinearLayout.LayoutParams(-1,0,1));
        ImageView emptyIcon=new ImageView(this);emptyIcon.setImageResource(getResources().getIdentifier("empty_search","drawable",getPackageName()));emptyIcon.setContentDescription(null);emptyState.addView(emptyIcon,new LinearLayout.LayoutParams(dp(88),dp(88)));
        emptyTitle=Ui.text(this,"Aplikasi tidak ditemukan",18,Ui.INK,true);emptyTitle.setGravity(Gravity.CENTER);Ui.add(emptyState,emptyTitle,20);
        empty=Ui.text(this,"Coba nama atau package lain.",14,Ui.MUTED,false);empty.setGravity(Gravity.CENTER);Ui.add(emptyState,empty,7);
        adapter=new AppsAdapter();list.setAdapter(adapter);
        search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int c,int f){}public void onTextChanged(CharSequence s,int a,int b,int c){filter();}public void afterTextChanged(Editable e){}});
        showSystem.setOnCheckedChangeListener((CompoundButton b,boolean checked)->filter());
        list.setOnItemClickListener((parent,view,position,id)->select(visible.get(position)));
        new Thread(()->{
            PackageManager pm=getPackageManager();ArrayList<Entry> found=new ArrayList<>();
            try{for(ApplicationInfo app:pm.getInstalledApplications(0)){if(app.sourceDir==null)continue;String label=app.packageName;try{label=String.valueOf(pm.getApplicationLabel(app));}catch(Exception ignored){}found.add(new Entry(app,label));}}
            catch(Exception ignored){}
            Collator collator=Collator.getInstance();Collections.sort(found,(a,b)->collator.compare(a.label,b.label));
            ui.post(()->{if(isFinishing()||isDestroyed())return;all.clear();all.addAll(found);loaded=true;filter();});
        }).start();
    }
    private void filter(){
        String q=search.getText().toString().trim().toLowerCase(Locale.ROOT);visible.clear();
        for(Entry e:all)if((showSystem.isChecked()||!e.system)&&(q.isEmpty()||e.label.toLowerCase(Locale.ROOT).contains(q)||e.app.packageName.toLowerCase(Locale.ROOT).contains(q)))visible.add(e);
        adapter.notifyDataSetChanged();if(!loaded){counter.setText("Memuat aplikasi...");list.setVisibility(View.VISIBLE);emptyState.setVisibility(View.GONE);return;}counter.setText(visible.size()+" aplikasi");boolean no=visible.isEmpty();list.setVisibility(no?View.GONE:View.VISIBLE);emptyState.setVisibility(no?View.VISIBLE:View.GONE);emptyTitle.setText(q.isEmpty()?"Belum ada aplikasi":"Aplikasi tidak ditemukan");empty.setText(q.isEmpty()?"Aktifkan pilihan sistem untuk melihat lebih banyak aplikasi.":"Coba nama atau package lain.");
    }
    private void select(Entry e){
        if(e.split){new AlertDialog.Builder(this).setTitle("Aplikasi terdiri dari beberapa APK").setMessage("Aplikasi ini memakai split APK. Versi Pakly saat ini hanya mendukung aplikasi yang terdiri dari satu APK, jadi belum bisa memprosesnya.").setPositiveButton("Mengerti",null).show();return;}
        Intent data=new Intent();data.putExtra("apk_path",e.app.sourceDir);data.putExtra("app_name",e.label);data.putExtra("package_name",e.app.packageName);setResult(RESULT_OK,data);finish();
    }
    private final class AppsAdapter extends BaseAdapter{
        public int getCount(){return visible.size();} public Object getItem(int p){return visible.get(p);} public long getItemId(int p){return p;}
        public View getView(int position,View recycled,ViewGroup parent){
            Entry e=visible.get(position);LinearLayout row=new LinearLayout(AppListActivity.this);row.setOrientation(LinearLayout.HORIZONTAL);row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(dp(12),dp(11),dp(12),dp(11));row.setMinimumHeight(dp(76));row.setBackground(Ui.shape(AppListActivity.this,Ui.SURFACE,0,14));
            ImageView icon=new ImageView(AppListActivity.this);try{icon.setImageDrawable(getPackageManager().getApplicationIcon(e.app));}catch(Exception ex){icon.setImageDrawable(getPackageManager().getDefaultActivityIcon());}icon.setContentDescription(null);row.addView(icon,new LinearLayout.LayoutParams(dp(42),dp(42)));
            LinearLayout text=new LinearLayout(AppListActivity.this);text.setOrientation(LinearLayout.VERTICAL);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.leftMargin=dp(13);row.addView(text,lp);
            TextView name=Ui.text(AppListActivity.this,e.label,15,Ui.INK,true);name.setMaxLines(1);name.setEllipsize(android.text.TextUtils.TruncateAt.END);text.addView(name);
            TextView pkg=Ui.text(AppListActivity.this,e.app.packageName,12,Ui.MUTED,false);pkg.setMaxLines(1);pkg.setEllipsize(android.text.TextUtils.TruncateAt.MIDDLE);Ui.add(text,pkg,3);
            if(e.split){TextView badge=Ui.text(AppListActivity.this,"Split",11,0xffffd49a,true);badge.setBackground(Ui.shape(AppListActivity.this,0xff4d3a2d,0,10));badge.setPadding(dp(8),dp(5),dp(8),dp(5));row.addView(badge);}
            LinearLayout wrapper=new LinearLayout(AppListActivity.this);wrapper.setOrientation(LinearLayout.VERTICAL);wrapper.setPadding(0,0,0,dp(7));wrapper.addView(row);return wrapper;
        }
    }
}
