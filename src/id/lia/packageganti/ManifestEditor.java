package id.lia.packageganti;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/** Edits the package declaration of a binary Android XML manifest. */
final class ManifestEditor {
    private static final int XML = 0x0003, STRING_POOL = 0x0001, START_TAG = 0x0102;
    private static int u16(byte[] b, int p) { return (b[p]&255) | ((b[p+1]&255)<<8); }
    private static int i32(byte[] b, int p) { return (b[p]&255)|((b[p+1]&255)<<8)|((b[p+2]&255)<<16)|(b[p+3]<<24); }
    private static void put32(byte[] b, int p, int v) { b[p]=(byte)v; b[p+1]=(byte)(v>>>8); b[p+2]=(byte)(v>>>16); b[p+3]=(byte)(v>>>24); }
    private static int[] len8(byte[] b,int p) { int x=b[p]&255; return x<128?new int[]{x,p+1}:new int[]{((x&127)<<8)|(b[p+1]&255),p+2}; }
    private static int[] len16(byte[] b,int p) { int x=u16(b,p); return x<32768?new int[]{x,p+2}:new int[]{((x&32767)<<16)|u16(b,p+2),p+4}; }
    private static void len8(ByteArrayOutputStream o,int n) { if(n>32767) throw new IllegalArgumentException("Struktur APK tidak didukung."); if(n>=128)o.write((n>>8)|128); o.write(n&255); }
    private static void len16(ByteArrayOutputStream o,int n) { if(n>=32768){int hi=(n>>16)|32768;o.write(hi&255);o.write(hi>>8);}o.write(n&255);o.write((n>>8)&255); }

    static final class Result { final byte[] bytes; final String oldPackage; Result(byte[] b,String p){bytes=b;oldPackage=p;} }
    static Result rename(byte[] xml,String target) throws Exception {
        if(xml.length<16 || u16(xml,0)!=XML || i32(xml,4)!=xml.length) throw new IllegalArgumentException("Struktur APK tidak didukung.");
        int sp=8;
        if(u16(xml,sp)!=STRING_POOL) throw new IllegalArgumentException("Struktur APK tidak didukung.");
        int poolSize=i32(xml,sp+4), header=u16(xml,sp+2), count=i32(xml,sp+8), styles=i32(xml,sp+12), flags=i32(xml,sp+16), strStart=i32(xml,sp+20), styleStart=i32(xml,sp+24);
        if(count<0 || count>200000 || styles<0 || sp+poolSize>xml.length || header<28) throw new IllegalArgumentException("Struktur APK tidak didukung.");
        boolean utf8=(flags&0x100)!=0;
        ArrayList<String> strings=new ArrayList<>();
        for(int i=0;i<count;i++){
            int p=sp+strStart+i32(xml,sp+header+4*i);
            if(utf8){int[] a=len8(xml,p),b=len8(xml,a[1]); strings.add(new String(xml,b[1],b[0],StandardCharsets.UTF_8));}
            else {int[] a=len16(xml,p);strings.add(new String(xml,a[1],a[0]*2,StandardCharsets.UTF_16LE));}
        }
        byte[] rest=Arrays.copyOfRange(xml,sp+poolSize,xml.length);
        String old=null;
        for(int pos=0;pos+8<=rest.length;){
            int size=i32(rest,pos+4),type=u16(rest,pos);
            if(size<8 || pos+size>rest.length)throw new IllegalArgumentException("Struktur APK tidak didukung.");
            if(type==START_TAG && "manifest".equals(str(strings,i32(rest,pos+20)))){
                int start=pos+16+u16(rest,pos+24),n=u16(rest,pos+28);
                for(int i=0;i<n;i++){int a=start+i*20; String name=str(strings,i32(rest,a+4)); if("split".equals(name))throw new IllegalArgumentException("APK terpisah (split APK) belum didukung."); if("sharedUserId".equals(name))throw new IllegalArgumentException("APK dengan sharedUserId belum didukung."); if("isSplitRequired".equals(name) && (rest[a+15]&255)==18 && i32(rest,a+16)!=0)throw new IllegalArgumentException("APK ini memerlukan APK terpisah yang belum didukung."); if("package".equals(name))old=value(strings,rest,a);}
                break;
            }
            pos+=size;
        }
        if(old==null || old.isEmpty()) throw new IllegalArgumentException("Package asli tidak ditemukan.");
        if(old.equals(target)) throw new IllegalArgumentException("Package tujuan harus berbeda dari package asli.");
        Set<String> components=new HashSet<>(Arrays.asList("application","activity","activity-alias","service","receiver","provider","instrumentation"));
        Set<String> classAttrs=new HashSet<>(Arrays.asList("name","targetActivity","parentActivityName","backupAgent","manageSpaceActivity","appComponentFactory","zygotePreloadName"));
        for(int pos=0;pos+8<=rest.length;){
            int size=i32(rest,pos+4),type=u16(rest,pos);
            if(type==START_TAG){
                String tag=str(strings,i32(rest,pos+20)); int start=pos+16+u16(rest,pos+24),n=u16(rest,pos+28);
                if(start<pos || start+n*20>pos+size)throw new IllegalArgumentException("Struktur APK tidak didukung.");
                for(int i=0;i<n;i++){
                    int a=start+i*20;String attr=str(strings,i32(rest,a+4));String val=value(strings,rest,a); if(val==null)continue;
                    String replacement=null;
                    if("manifest".equals(tag) && "package".equals(attr)) replacement=target;
                    else if(components.contains(tag)&&classAttrs.contains(attr)){
                        if(val.startsWith("."))replacement=old+val;
                        else if(!val.contains(".") && !val.startsWith("@"))replacement=old+"."+val;
                    }
                    else if("authorities".equals(attr) && val.contains(old)) replacement=val.replace(old,target);
                    else if(("permission".equals(tag)||"permission-group".equals(tag)||"permission-tree".equals(tag)||"uses-permission".equals(tag)) && "name".equals(attr) && val.startsWith(old+".")) replacement=target+val.substring(old.length());
                    else if("permission".equals(attr)&&val.startsWith(old+".")) replacement=target+val.substring(old.length());
                    if(replacement!=null&&!replacement.equals(val)){
                        int idx=strings.indexOf(replacement); if(idx<0){idx=strings.size();strings.add(replacement);}
                        put32(rest,a+8,idx); if((rest[a+15]&255)==3)put32(rest,a+16,idx);
                    }
                }
            }
            pos+=size;
        }
        ByteArrayOutputStream body=new ByteArrayOutputStream(); int[] offsets=new int[strings.size()];
        for(int i=0;i<strings.size();i++){
            offsets[i]=body.size();String s=strings.get(i);
            if(utf8){byte[] b=s.getBytes(StandardCharsets.UTF_8);len8(body,s.length());len8(body,b.length);body.write(b);body.write(0);}
            else {byte[] b=s.getBytes(StandardCharsets.UTF_16LE);len16(body,s.length());body.write(b);body.write(0);body.write(0);}
        }
        while((body.size()&3)!=0)body.write(0);
        int newStart=header+4*strings.size()+4*styles;
        byte[] styleData=styleStart==0?new byte[0]:Arrays.copyOfRange(xml,sp+styleStart,sp+poolSize);
        int newPoolSize=newStart+body.size()+styleData.length;
        byte[] result=new byte[8+newPoolSize+rest.length];System.arraycopy(xml,0,result,0,8);put32(result,4,result.length);
        System.arraycopy(xml,sp,result,8,header);put32(result,12,newPoolSize);put32(result,16,strings.size());put32(result,28,newStart);put32(result,32,styleStart==0?0:newStart+body.size());
        // Appended strings invalidate the sorted flag, but keep UTF encoding and styles.
        put32(result,24,flags&~1);
        for(int i=0;i<offsets.length;i++)put32(result,8+header+i*4,offsets[i]);
        if(styles>0)System.arraycopy(xml,sp+header+count*4,result,8+header+strings.size()*4,styles*4);
        System.arraycopy(body.toByteArray(),0,result,8+newStart,body.size());
        System.arraycopy(styleData,0,result,8+newStart+body.size(),styleData.length);
        System.arraycopy(rest,0,result,8+newPoolSize,rest.length);
        return new Result(result,old);
    }
    private static String str(ArrayList<String>s,int i){return i>=0&&i<s.size()?s.get(i):null;}
    private static String value(ArrayList<String>s,byte[]b,int a){int raw=i32(b,a+8); if(raw>=0)return str(s,raw); return (b[a+15]&255)==3?str(s,i32(b,a+16)):null;}
}
