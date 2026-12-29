package id.lia.contohasal;
import android.app.Activity;
import android.os.Bundle;
import android.widget.TextView;
public final class ContohActivity extends Activity {
    static { System.loadLibrary("contoh"); System.loadLibrary("kedua"); }
    @Override public void onCreate(Bundle state) { super.onCreate(state); TextView t=new TextView(this); t.setText("Aplikasi contoh Lia berjalan.");t.setTextSize(24);setContentView(t); }
}
