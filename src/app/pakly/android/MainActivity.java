package app.pakly.android;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.text.InputType;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.ImageView;
import android.widget.FrameLayout;
import android.widget.ProgressBar;
import android.content.res.ColorStateList;
import android.animation.ValueAnimator;
import android.graphics.drawable.Drawable;
import com.android.apksig.ApkSigner;
import java.io.*;
import java.security.KeyPairGenerator;
import java.security.KeyStore;
import java.security.PrivateKey;
import java.security.cert.X509Certificate;
import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.zip.*;

public final class MainActivity extends Activity {
    private static final int PICK=10,SAVE=11,PICK_INSTALLED=12;
    private TextView fileInfo,sourceTitle,originalInfo,status,resultOriginal,resultTarget,resultSize,resultState;
    private LinearLayout resultCard;
    private ProgressBar progress;
    private ScrollView scroll;
    private ImageView sourceIcon;
    private EditText packageInput;
    private Button pick,pickInstalled,build,save,install;
    private File source,output;
    private String originalPackage;
    private String completedPackage;
    private final android.os.Handler ui=new android.os.Handler(android.os.Looper.getMainLooper());
    private int dp(float n){return (int)(n*getResources().getDisplayMetrics().density+0.5f);}
    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        getWindow().setStatusBarColor(Ui.FOREST);getWindow().setNavigationBarColor(Ui.LIGHT);
        source=new File(getCacheDir(),"source.apk");output=new File(getCacheDir(),"output.apk");
        scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setBackgroundColor(Ui.LIGHT);FrameLayout screen=new FrameLayout(this);screen.addView(scroll);Ui.fitSystemWindows(this,screen);setContentView(screen);
        LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);scroll.addView(root);
        LinearLayout header=new LinearLayout(this);header.setOrientation(LinearLayout.VERTICAL);header.setPadding(dp(22),dp(26),dp(22),dp(25));header.setBackgroundColor(Ui.FOREST);root.addView(header);
        LinearLayout top=new LinearLayout(this);top.setGravity(Gravity.CENTER_VERTICAL);header.addView(top);
        ImageView brand=new ImageView(this);brand.setImageResource(getResources().getIdentifier("icon_foreground","drawable",getPackageName()));brand.setBackground(Ui.shape(this,Ui.PALE,0,14));brand.setContentDescription(null);top.addView(brand,new LinearLayout.LayoutParams(dp(48),dp(48)));
        TextView title=Ui.text(this,"Pakly",29,Ui.WHITE,true);LinearLayout.LayoutParams titleParams=new LinearLayout.LayoutParams(0,-2,1);titleParams.leftMargin=dp(12);top.addView(title,titleParams);
        Button history=Ui.button(this,"Riwayat",false);history.setTextSize(13);history.setMinHeight(dp(42));top.addView(history,new LinearLayout.LayoutParams(dp(104),dp(42)));history.setOnClickListener(v->startActivity(new Intent(this,HistoryActivity.class)));
        TextView sub=Ui.text(this,"Ubah package aplikasi di perangkat ini.",15,0xffb5b1c1,false);Ui.add(header,sub,14);
        LinearLayout body=new LinearLayout(this);body.setOrientation(LinearLayout.VERTICAL);body.setPadding(dp(20),dp(24),dp(20),dp(30));root.addView(body);
        body.addView(Ui.text(this,"Sumber aplikasi",18,Ui.INK,true));
        Ui.add(body,Ui.text(this,"Pilih aplikasi terpasang atau file APK.",14,Ui.MUTED,false),5);
        LinearLayout selected=new LinearLayout(this);selected.setGravity(Gravity.CENTER_VERTICAL);selected.setPadding(dp(16),dp(17),dp(16),dp(17));selected.setBackground(Ui.shape(this,Ui.PALE,0,14));Ui.add(body,selected,14);
        sourceIcon=new ImageView(this);sourceIcon.setImageResource(getResources().getIdentifier("empty_app","drawable",getPackageName()));sourceIcon.setContentDescription(null);selected.addView(sourceIcon,new LinearLayout.LayoutParams(dp(42),dp(42)));
        LinearLayout details=new LinearLayout(this);details.setOrientation(LinearLayout.VERTICAL);LinearLayout.LayoutParams detailParams=new LinearLayout.LayoutParams(0,-2,1);detailParams.leftMargin=dp(12);selected.addView(details,detailParams);
        sourceTitle=Ui.text(this,"Belum ada sumber",15,Ui.INK,true);sourceTitle.setMaxLines(1);sourceTitle.setEllipsize(android.text.TextUtils.TruncateAt.END);details.addView(sourceTitle);
        fileInfo=Ui.text(this,"Pilih sumber APK di bawah.",12,Ui.MUTED,false);fileInfo.setMaxLines(2);Ui.add(details,fileInfo,4);
        LinearLayout choices=new LinearLayout(this);choices.setOrientation(LinearLayout.HORIZONTAL);Ui.add(body,choices,12);
        pickInstalled=Ui.button(this,"Aplikasi terpasang",true);pickInstalled.setTextSize(13);choices.addView(pickInstalled,new LinearLayout.LayoutParams(0,dp(52),1));
        pick=Ui.button(this,"File APK",false);LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(0,dp(52),1);cp.leftMargin=dp(9);choices.addView(pick,cp);
        Ui.add(body,Ui.text(this,"Package asli",16,Ui.INK,true),20);
        originalInfo=Ui.text(this,"Belum dipilih",14,Ui.MUTED,false);originalInfo.setPadding(dp(15),dp(14),dp(15),dp(14));originalInfo.setMinHeight(dp(50));originalInfo.setGravity(Gravity.CENTER_VERTICAL);originalInfo.setBackground(Ui.shape(this,Ui.SURFACE,Ui.LINE,12));originalInfo.setTextIsSelectable(true);Ui.add(body,originalInfo,8);
        Ui.add(body,Ui.text(this,"Package tujuan",18,Ui.INK,true),22);
        Ui.add(body,Ui.text(this,"Masukkan package yang berbeda dari package asli.",14,Ui.MUTED,false),5);
        packageInput=new EditText(this);packageInput.setSingleLine(true);packageInput.setTextSize(15);packageInput.setTextColor(Ui.INK);packageInput.setHintTextColor(0xffa8a4b4);packageInput.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_URI);packageInput.setHint("contoh: id.nama.aplikasi");packageInput.setPadding(dp(15),0,dp(15),0);packageInput.setBackground(Ui.shape(this,Ui.SURFACE,Ui.LINE,12));LinearLayout.LayoutParams inputParams=new LinearLayout.LayoutParams(-1,dp(54));inputParams.topMargin=dp(12);body.addView(packageInput,inputParams);
        build=Ui.button(this,"Buat APK",true);Ui.add(body,build,20);build.setEnabled(false);
        status=Ui.text(this,"Menunggu sumber APK.",14,Ui.MUTED,false);Ui.add(body,status,14);
        progress=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);progress.setIndeterminate(true);progress.setIndeterminateTintList(ColorStateList.valueOf(Ui.GREEN));progress.setVisibility(View.GONE);LinearLayout.LayoutParams progressParams=new LinearLayout.LayoutParams(-1,dp(5));progressParams.topMargin=dp(12);body.addView(progress,progressParams);
        resultCard=new LinearLayout(this);resultCard.setOrientation(LinearLayout.VERTICAL);resultCard.setPadding(dp(16),dp(18),dp(16),dp(18));resultCard.setBackground(Ui.shape(this,Ui.PALE,Ui.LINE,16));resultCard.setVisibility(View.GONE);Ui.add(body,resultCard,20);
        TextView resultHeading=Ui.text(this,"APK berhasil dibuat",19,Ui.INK,true);resultCard.addView(resultHeading);
        resultOriginal=Ui.detail(resultCard,"Package asli","",16);
        Ui.divider(resultCard,14);
        resultTarget=Ui.detail(resultCard,"Package baru","",12);
        Ui.divider(resultCard,14);
        resultSize=Ui.detail(resultCard,"Ukuran APK","",12);
        resultState=Ui.text(this,"APK disimpan sementara. Simpan agar tetap tersedia.",13,Ui.MUTED,false);Ui.add(resultCard,resultState,10);
        LinearLayout actions=new LinearLayout(this);actions.setOrientation(LinearLayout.HORIZONTAL);Ui.add(resultCard,actions,17);
        save=Ui.button(this,"Simpan",true);actions.addView(save,new LinearLayout.LayoutParams(0,dp(52),1));save.setEnabled(false);
        install=Ui.button(this,"Instal",false);LinearLayout.LayoutParams ip=new LinearLayout.LayoutParams(0,dp(52),1);ip.leftMargin=dp(9);actions.addView(install,ip);install.setEnabled(false);
        TextView note=Ui.text(this,"APK hasil ditandatangani oleh Pakly. Jika dipasang, aplikasi menjadi terpisah dari aplikasi asli dan mungkin tidak berjalan.",13,Ui.MUTED,false);Ui.add(body,note,22);
        TextView keyNote=Ui.text(this,"Kunci penandatangan dibuat dan disimpan di perangkat ini. Jika Pakly dihapus atau perangkat direset, APK hasil sebelumnya mungkin tidak dapat diperbarui.",13,Ui.MUTED,false);Ui.add(body,keyNote,10);
        packageInput.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int start,int count,int after){} public void onTextChanged(CharSequence s,int start,int before,int count){if(completedPackage!=null&&!completedPackage.contentEquals(s)){completedPackage=null;save.setEnabled(false);install.setEnabled(false);resultCard.setVisibility(View.GONE);status.setVisibility(View.VISIBLE);status.setText("Package tujuan berubah. Buat ulang APK untuk menyimpan atau memasangnya.");}} public void afterTextChanged(Editable e){}});
        pickInstalled.setOnClickListener(v->startActivityForResult(new Intent(this,AppListActivity.class),PICK_INSTALLED));
        pick.setOnClickListener(v->{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("*/*");startActivityForResult(i,PICK);});
        build.setOnClickListener(v->startBuild());
        save.setOnClickListener(v->{Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("application/vnd.android.package-archive");i.putExtra(Intent.EXTRA_TITLE,"hasil-"+packageInput.getText().toString()+".apk");startActivityForResult(i,SAVE);});
        install.setOnClickListener(v->installResult());
        if(state==null){showIntro(screen);showPreviousVersionNotice(screen);}
    }
    @Override protected void onActivityResult(int request,int result,Intent intent){
        super.onActivityResult(request,result,intent);if(result!=RESULT_OK||intent==null)return;
        if(request==PICK_INSTALLED){String path=intent.getStringExtra("apk_path");if(path!=null)loadSource(null,path,intent.getStringExtra("app_name"));return;}
        Uri uri=intent.getData();if(uri==null)return;
        if(request==PICK){loadSource(uri,null,null);}
        else if(request==SAVE){
            setBusy(true,"Menyimpan APK...");save.setEnabled(false);install.setEnabled(false);
            new Thread(()->{try(InputStream in=new FileInputStream(output);OutputStream out=getContentResolver().openOutputStream(uri,"w")){if(out==null)throw new IOException("Lokasi penyimpanan tidak dapat diakses.");copy(in,out);ui.post(()->{setBusy(false,"APK berhasil disimpan.");resultState.setText("APK telah disimpan di lokasi yang dipilih.");save.setEnabled(true);install.setEnabled(true);});}catch(Exception e){ui.post(()->{setBusy(false,"Tidak dapat menyimpan APK. "+safe(e,"Coba lagi atau pilih lokasi lain."));save.setEnabled(true);install.setEnabled(true);});}}).start();
        }
    }
    private void loadSource(Uri uri,String path,String selectedLabel){
        originalPackage=null;completedPackage=null;resultCard.setVisibility(View.GONE);originalInfo.setText("Belum dipilih");fileInfo.setText("Membaca APK...");save.setEnabled(false);install.setEnabled(false);setBusy(true,"Membaca APK...");
        new Thread(()->{try{
            try(InputStream in=path!=null?new FileInputStream(path):getContentResolver().openInputStream(uri);OutputStream out=new FileOutputStream(source)){if(in==null)throw new IOException("File tidak dapat dibaca.");copy(in,out);}
            PackageInfo info=getPackageManager().getPackageArchiveInfo(source.getAbsolutePath(),0);
            if(info==null||info.packageName==null)throw new IOException("File bukan APK yang dapat dibaca.");
            String pkg=info.packageName;String label=selectedLabel;Drawable icon=getPackageManager().getDefaultActivityIcon();
            if(info.applicationInfo!=null){info.applicationInfo.sourceDir=source.getAbsolutePath();info.applicationInfo.publicSourceDir=source.getAbsolutePath();try{if(label==null)label=String.valueOf(info.applicationInfo.loadLabel(getPackageManager()));icon=info.applicationInfo.loadIcon(getPackageManager());}catch(Exception ignored){}}
            final String display=label==null?"APK dipilih":label;final Drawable appIcon=icon;output.delete();
            ui.post(()->{originalPackage=pkg;sourceTitle.setText(display);fileInfo.setText(android.text.format.Formatter.formatFileSize(this,source.length())+"  ·  APK siap diproses");originalInfo.setText(pkg);sourceIcon.setImageDrawable(appIcon);packageInput.setText(pkg+".baru");setBusy(false,"APK siap. Periksa package tujuan.");});
        }catch(Exception e){source.delete();ui.post(()->{sourceTitle.setText("Belum ada sumber");fileInfo.setText("Pilih sumber APK di bawah.");sourceIcon.setImageResource(getResources().getIdentifier("empty_app","drawable",getPackageName()));setBusy(false,"Tidak dapat membaca APK. "+safe(e,"Pastikan file dapat diakses, lalu coba lagi."));});}}).start();
    }
    private void startBuild(){
        String name=packageInput.getText().toString().trim();
        if(!name.matches("[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z][A-Za-z0-9_]*)+")){packageInput.setError("Gunakan format seperti id.nama.aplikasi.");return;}
        if(source==null||!source.isFile()||originalPackage==null){status.setText("Pilih aplikasi atau file APK terlebih dahulu.");return;}
        if(name.equals(originalPackage)){packageInput.setError("Package tujuan harus berbeda dari package asli.");return;}
        completedPackage=null;resultCard.setVisibility(View.GONE);setBusy(true,"Menyiapkan APK...");save.setEnabled(false);install.setEnabled(false);
        final String appName=sourceTitle.getText().toString();
        new Thread(()->{try{
            File unsigned=new File(getCacheDir(),"unsigned.apk");output.delete();
            stage("Menyusun APK...");
            String old=repack(source,unsigned,name);
            stage("Menyiapkan tanda tangan...");
            KeyStore ks=KeyStore.getInstance("AndroidKeyStore");ks.load(null);
            String alias="packageganti_signing";
            if(!ks.containsAlias(alias)){
                KeyPairGenerator g=KeyPairGenerator.getInstance(KeyProperties.KEY_ALGORITHM_RSA,"AndroidKeyStore");
                g.initialize(new KeyGenParameterSpec.Builder(alias,KeyProperties.PURPOSE_SIGN|KeyProperties.PURPOSE_VERIFY).setDigests(KeyProperties.DIGEST_SHA256,KeyProperties.DIGEST_SHA512).setSignaturePaddings(KeyProperties.SIGNATURE_PADDING_RSA_PKCS1).setKeySize(2048).build());g.generateKeyPair();
            }
            PrivateKey key=(PrivateKey)ks.getKey(alias,null);X509Certificate cert=(X509Certificate)ks.getCertificate(alias);
            ApkSigner.SignerConfig signer=new ApkSigner.SignerConfig.Builder("packageganti",key,Collections.singletonList(cert)).build();
            stage("Menandatangani APK...");
            new ApkSigner.Builder(Collections.singletonList(signer)).setInputApk(unsigned).setOutputApk(output).setV1SigningEnabled(true).setV2SigningEnabled(true).setV3SigningEnabled(false).setMinSdkVersion(26).build().sign();
            unsigned.delete();
            stage("Memeriksa APK hasil...");
            checkNativeAlignment(output);
            PackageInfo result=getPackageManager().getPackageArchiveInfo(output.getAbsolutePath(),0);
            if(result==null||!name.equals(result.packageName)){output.delete();throw new IOException("Package hasil tidak sesuai atau APK tidak dapat dibaca.");}
            long size=output.length();long when=System.currentTimeMillis();
            ui.post(()->{completedPackage=name;HistoryStore.add(this,appName,old,name,size,when);setBusy(false,"APK berhasil dibuat.");status.setVisibility(View.GONE);resultOriginal.setText(old);resultTarget.setText(name);resultSize.setText(android.text.format.Formatter.formatFileSize(this,size));resultState.setText("APK disimpan sementara. Simpan agar tetap tersedia.");resultCard.setVisibility(View.VISIBLE);save.setEnabled(true);install.setEnabled(true);scroll.post(()->scroll.smoothScrollTo(0,resultCard.getBottom()));});
        }catch(Exception|LinkageError e){output.delete();ui.post(()->setBusy(false,"Tidak dapat membuat APK. "+safe(e,"Coba lagi atau pilih APK lain.")));}}).start();
    }
    private static String repack(File input,File unsigned,String target)throws Exception{
        try(ZipFile zip=new ZipFile(input)){
            if(zip.getEntry("AndroidManifest.xml")==null)throw new IOException("Manifest APK tidak ditemukan.");
            if(zip.getEntry("toc.pb")!=null||zip.getEntry("BundleConfig.pb")!=null)throw new IOException("Paket split APK atau bundle belum didukung.");
            byte[] manifest;
            try(InputStream in=zip.getInputStream(zip.getEntry("AndroidManifest.xml"))){ByteArrayOutputStream b=new ByteArrayOutputStream();copy(in,b);manifest=b.toByteArray();}
            ManifestEditor.Result edited=ManifestEditor.rename(manifest,target);
            HashSet<String> names=new HashSet<>();
            try(CountingOutputStream count=new CountingOutputStream(new FileOutputStream(unsigned));ZipOutputStream out=new ZipOutputStream(count)){
                java.util.Enumeration<? extends ZipEntry> entries=zip.entries();
                while(entries.hasMoreElements()){
                    ZipEntry e=entries.nextElement();String name=e.getName();String upper=name.toUpperCase(Locale.ROOT);
                    if(!names.add(name))throw new IOException("APK berisi file duplikat.");
                    if(upper.startsWith("META-INF/")&&(upper.endsWith(".RSA")||upper.endsWith(".DSA")||upper.endsWith(".EC")||upper.endsWith(".SF")||upper.equals("META-INF/MANIFEST.MF")))continue;
                    ZipEntry n=new ZipEntry(name);n.setTime(315532800000L);
                    boolean manifestEntry=name.equals("AndroidManifest.xml");
                    if(!manifestEntry && e.getMethod()==ZipEntry.STORED){
                        n.setMethod(ZipEntry.STORED);n.setSize(e.getSize());n.setCompressedSize(e.getSize());n.setCrc(e.getCrc());
                        int alignment=name.startsWith("lib/")&&name.endsWith(".so")?16384:4;
                        // apksig adds an 8-byte alignment record to stored native entries.
                        long off=count.count+30+name.getBytes("UTF-8").length+(alignment==16384?8:0);
                        int extra=(int)((alignment-(off+4)%alignment)%alignment);byte[] padding=new byte[extra+4];padding[0]=0x35;padding[1]=(byte)0xd9;padding[2]=(byte)extra;padding[3]=(byte)(extra>>8);n.setExtra(padding);
                    }
                    out.putNextEntry(n);if(manifestEntry)out.write(edited.bytes);else if(!e.isDirectory())try(InputStream in=zip.getInputStream(e)){copy(in,out);}out.closeEntry();
                }
            }
            return edited.oldPackage;
        }
    }
    private void installResult(){
        if(!output.isFile()){status.setText("Buat APK terlebih dahulu.");return;}
        if(!getPackageManager().canRequestPackageInstalls()){
            new AlertDialog.Builder(this).setMessage("Izinkan Pakly memasang aplikasi di pengaturan Android. Setelah itu, kembali dan pilih Instal.").setNegativeButton("Batal",null).setPositiveButton("Buka pengaturan",(d,w)->startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,Uri.parse("package:"+getPackageName())))).show();return;
        }
        Intent i=new Intent(Intent.ACTION_VIEW);i.setDataAndType(Uri.parse("content://"+getPackageName()+".apk/output.apk"),"application/vnd.android.package-archive");i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);try{startActivity(i);}catch(Exception e){status.setText("Tidak dapat membuka pemasang Android. "+safe(e,"Coba lagi atau gunakan APK yang telah disimpan."));}
    }
    private static long le(byte[] b,int p,int n){long v=0;for(int i=0;i<n;i++)v|=((long)b[p+i]&255)<<(8*i);return v;}
    private static void checkNativeAlignment(File apk)throws IOException{
        try(RandomAccessFile f=new RandomAccessFile(apk,"r")){
            long len=f.length();int tailSize=(int)Math.min(len,65557);byte[] tail=new byte[tailSize];f.seek(len-tailSize);f.readFully(tail);
            int end=-1;for(int i=tail.length-22;i>=0;i--)if(le(tail,i,4)==0x06054b50L&&i+22+(int)le(tail,i+20,2)==tail.length){end=i;break;}
            if(end<0)throw new IOException("Struktur APK hasil tidak lengkap.");
            int entries=(int)le(tail,end+10,2);long central=le(tail,end+16,4);
            if(entries==65535||central==0xffffffffL)throw new IOException("APK dengan format ZIP64 belum didukung.");
            for(int i=0;i<entries;i++){
                f.seek(central);byte[] h=new byte[46];f.readFully(h);if(le(h,0,4)!=0x02014b50L)throw new IOException("Struktur APK hasil tidak valid.");
                int method=(int)le(h,10,2),nameLen=(int)le(h,28,2),extraLen=(int)le(h,30,2),commentLen=(int)le(h,32,2);long local=le(h,42,4);
                byte[] name=new byte[nameLen];f.readFully(name);String n=new String(name,"UTF-8");central+=46L+nameLen+extraLen+commentLen;
                if(method==0&&n.startsWith("lib/")&&n.endsWith(".so")){
                    f.seek(local);byte[] lh=new byte[30];f.readFully(lh);if(le(lh,0,4)!=0x04034b50L)throw new IOException("Struktur library native tidak valid.");
                    long offset=local+30+le(lh,26,2)+le(lh,28,2);
                    if((offset%16384)!=0)throw new IOException("Susunan library native tidak didukung. APK hasil tidak disimpan.");
                }
            }
        }
    }
    private void stage(String message){ui.post(()->status.setText(message));}
    private void setBusy(boolean busy,String message){pick.setEnabled(!busy);pickInstalled.setEnabled(!busy);build.setEnabled(!busy&&originalPackage!=null);packageInput.setEnabled(!busy);status.setVisibility(View.VISIBLE);status.setText(message);progress.setVisibility(busy?View.VISIBLE:View.GONE);}
    private void showPreviousVersionNotice(View screen){
        if(getPreferences(MODE_PRIVATE).getBoolean("previous_version_notice_seen",false))return;
        try{getPackageManager().getPackageInfo("id.lia.packageganti",0);}catch(Exception e){return;}
        screen.postDelayed(()->{
            if(isFinishing()||isDestroyed())return;
            new AlertDialog.Builder(this).setTitle("Pakly menggunakan package baru")
                .setMessage("Versi sebelumnya tetap terpasang. Riwayat dan kunci penandatangan APK hasil tidak berpindah otomatis. Pertahankan versi sebelumnya jika masih perlu memperbarui APK yang dibuat di sana.")
                .setPositiveButton("Mengerti",(dialog,which)->getPreferences(MODE_PRIVATE).edit().putBoolean("previous_version_notice_seen",true).apply()).show();
        },1200);
    }
    private void showIntro(FrameLayout screen){
        if(!ValueAnimator.areAnimatorsEnabled())return;
        LinearLayout intro=new LinearLayout(this);intro.setOrientation(LinearLayout.VERTICAL);intro.setGravity(Gravity.CENTER);intro.setBackgroundColor(Ui.LIGHT);intro.setClickable(true);screen.addView(intro,new FrameLayout.LayoutParams(-1,-1));
        ImageView mark=new ImageView(this);mark.setImageResource(getResources().getIdentifier("icon_foreground","drawable",getPackageName()));intro.addView(mark,new LinearLayout.LayoutParams(dp(136),dp(136)));
        TextView name=Ui.text(this,"Pakly",32,Ui.INK,true);name.setGravity(Gravity.CENTER);Ui.add(intro,name,4);
        TextView line=Ui.text(this,"Ubah ID package APK",14,Ui.MUTED,false);line.setGravity(Gravity.CENTER);Ui.add(intro,line,8);
        mark.setAlpha(0f);mark.setScaleX(.82f);mark.setScaleY(.82f);mark.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(480).setInterpolator(new android.view.animation.DecelerateInterpolator()).start();
        name.setAlpha(0f);name.setTranslationY(dp(8));name.animate().alpha(1f).translationY(0).setStartDelay(100).setDuration(420).start();line.setAlpha(0f);line.animate().alpha(1f).setStartDelay(200).setDuration(400).start();
        intro.animate().alpha(0f).setStartDelay(900).setDuration(240).withEndAction(()->screen.removeView(intro)).start();
    }
    private static String safe(Throwable e,String fallback){
        String m=e.getMessage();if(m==null)return fallback;
        switch(m){
            case "Lokasi penyimpanan tidak dapat diakses.": case "File tidak dapat dibaca.": case "File bukan APK yang dapat dibaca.":
            case "Manifest APK tidak ditemukan.": case "Paket split APK atau bundle belum didukung.": case "APK berisi file duplikat.":
            case "Package hasil tidak sesuai atau APK tidak dapat dibaca.": case "Struktur APK hasil tidak lengkap.": case "APK dengan format ZIP64 belum didukung.":
            case "Struktur APK hasil tidak valid.": case "Struktur library native tidak valid.": case "Susunan library native tidak didukung. APK hasil tidak disimpan.":
            case "Struktur APK tidak didukung.": case "APK terpisah (split APK) belum didukung.": case "APK dengan sharedUserId belum didukung.":
            case "APK ini memerlukan APK terpisah yang belum didukung.": case "Package asli tidak ditemukan.": case "Package tujuan harus berbeda dari package asli.": return m;
            default: return fallback;
        }
    }
    private static void copy(InputStream in,OutputStream out)throws IOException{byte[] b=new byte[65536];int n;while((n=in.read(b))!=-1)out.write(b,0,n);}
    private static final class CountingOutputStream extends FilterOutputStream{long count;CountingOutputStream(OutputStream out){super(out);}public void write(int b)throws IOException{out.write(b);count++;}public void write(byte[]b,int o,int l)throws IOException{out.write(b,o,l);count+=l;}}
}
