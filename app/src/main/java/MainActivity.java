package com.nshare2;
import android.app.Activity;
import android.content.Intent;
import android.net.VpnService;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.net.Inet4Address;
import java.net.NetworkInterface;
import java.util.Enumeration;
public class MainActivity extends Activity {
    TextView status;
    EditText ipBox;
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(40, 40, 40, 40);
        TextView t = new TextView(this);
        t.setText("NShare");
        t.setTextSize(28);
        status = new TextView(this);
        status.setText("اختر وضعك");
        ipBox = new EditText(this);
        ipBox.setHint("IP التلفون الثاني");
        Button share = new Button(this);
        share.setText("مشاركة النت من هذا التلفون");
        share.setOnClickListener(v -> {
            Socks.start(1080);
            status.setText("المشاركة شغالة\nIP هذا التلفون: " + myIp() + "\nالمنفذ: 1080");
        });
        Button connect = new Button(this);
        connect.setText("الاتصال بتلفون ثاني");
        connect.setOnClickListener(v -> {
            Intent i = VpnService.prepare(this);
            if (i != null) startActivityForResult(i, 1);
            else startVpn();
        });
        Button stop = new Button(this);
        stop.setText("إيقاف");
        stop.setOnClickListener(v -> {
            Socks.stop();
            Vpn.stop(this);
            status.setText("توقف");
        });
        l.addView(t);
        l.addView(status);
        l.addView(ipBox);
        l.addView(share);
        l.addView(connect);
        l.addView(stop);
        setContentView(l);
    }
    void startVpn() {
        String ip = ipBox.getText().toString().trim();
        if (ip.isEmpty()) {
            status.setText("اكتب IP التلفون الثاني أولا");
            return;
        }
        Vpn.start(this, ip, 1080);
        status.setText("دا يتصل بـ " + ip);
    }
    protected void onActivityResult(int r, int c, Intent d) {
        if (r == 1 && c == RESULT_OK) startVpn();
    }
    String myIp() {
        try {
            Enumeration<NetworkInterface> e = NetworkInterface.getNetworkInterfaces();
            while (e.hasMoreElements()) {
                Enumeration<java.net.InetAddress> a = e.nextElement().getInetAddresses();
                while (a.hasMoreElements()) {
                    java.net.InetAddress addr = a.nextElement();
                    if (!addr.isLoopbackAddress() && addr instanceof Inet4Address)
                        return addr.getHostAddress();
                }
            }
        } catch (Exception e) { }
        return "غير معروف";
    }
}