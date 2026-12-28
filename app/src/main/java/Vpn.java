package com.nshare2;
import android.content.Context;
import android.content.Intent;
import android.net.VpnService;
import android.os.ParcelFileDescriptor;
import hev.htproxy.TProxyService;
import java.io.File;
import java.io.FileWriter;
public class Vpn extends VpnService {
    private ParcelFileDescriptor tun;
    public static void start(Context c, String ip, int port) {
        c.getSharedPreferences("v", 0).edit()
            .putString("ip", ip).putInt("port", port).apply();
        c.startService(new Intent(c, Vpn.class));
    }
    public static void stop(Context c) {
        c.stopService(new Intent(c, Vpn.class));
    }
    public int onStartCommand(Intent i, int f, int id) {
        String ip = getSharedPreferences("v", 0)
            .getString("ip", "192.168.49.1");
        int port = getSharedPreferences("v", 0).getInt("port", 1080);
        try {
            Builder b = new Builder();
            b.setSession("NShare").setMtu(1500);
            b.addAddress("10.0.0.2", 32);
            b.addRoute("0.0.0.0", 0);
            b.addDnsServer("8.8.8.8");
            b.addDisallowedApplication(getPackageName());
            tun = b.establish();
            if (tun == null) return START_NOT_STICKY;
            File cfg = new File(getFilesDir(), "tproxy.conf");
            FileWriter w = new FileWriter(cfg);
            w.write("tunnel:\n  mtu: 1500\n");
            w.write("socks5:\n  port: " + port + "\n");
            w.write("  address: " + ip + "\n  udp: 'udp'\n");
            w.close();
            final String path = cfg.getAbsolutePath();
            final int fd = tun.getFd();
            new Thread(() -> TProxyService.TProxyStartService(path, fd)).start();
        } catch (Exception e) { }
        return START_STICKY;
    }
    public void onDestroy() {
        try { TProxyService.TProxyStopService(); } catch (Exception e) { }
        try { if (tun != null) tun.close(); } catch (Exception e) { }
        super.onDestroy();
    }
}