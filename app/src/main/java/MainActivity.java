package com.nshare2;

import android.app.Activity;
import android.content.Intent;
import android.net.VpnService;
import android.os.Bundle;
import android.widget.*;
import java.net.*;

public class MainActivity extends Activity {
    EditText ipBox;
    TextView status;

    protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(40, 40, 40, 40);

        status = new TextView(this);
        status.setText("N-Share2");
        status.setTextSize(22);
        l.addView(status);

        Button host = new Button(this);
        host.setText("أنا المشارك (عندي نت)");
        host.setOnClickListener(v -> {
            Socks.start();
            status.setText("المشاركة شغالة\nIP مالك: " + myIp() + "\nالمنفذ: 1080");
        });
        l.addView(host);

        ipBox = new EditText(this);
        ipBox.setHint("اكتب IP التلفون الثاني هنا");
        l.addView(ipBox);

        Button client = new Button(this);
        client.setText("أنا المستلم (أريد نت)");
        client.setOnClickListener(v -> {
            Intent i = VpnService.prepare(this);
            if (i != null) startActivityForResult(i, 1);
            else startVpn();
        });
        l.addView(client);

        Button stop = new Button(this);
        stop.setText("إيقاف");
        stop.setOnClickListener(v -> {
            Vpn.stop(this);
            status.setText("توقف");
        });
        l.addView(stop);

        setContentView(l);
    }

    void startVpn() {
        String ip = ipBox.getText().toString().trim();
        if (ip.isEmpty()) {
            status.setText("اكتب IP التلفون الثاني أولاً");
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
            java.util.Enumeration<NetworkInterface> e = NetworkInterface.getNetworkInterfaces();
            while (e.hasMoreElements()) {
                java.util.Enumeration<InetAddress> a = e.nextElement().getInetAddresses();
                while (a.hasMoreElements()) {
                    InetAddress ip = a.nextElement();
                    if (!ip.isLoopbackAddress() && ip instanceof Inet4Address)
                        return ip.getHostAddress();
                }
            }
        } catch (Exception ignored) {}
        return "ما لكيت IP، تأكد الواي فاي شغال";
    }
}
