package com.nshare2;

import android.content.Intent;
import android.net.VpnService;
import android.os.ParcelFileDescriptor;

import java.io.File;
import java.io.FileWriter;

import hev.htproxy.TProxyService;

public class Vpn extends VpnService {
    ParcelFileDescriptor tun;

    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && "STOP".equals(intent.getAction())) {
            stopVpn();
            stopSelf();
            return START_NOT_STICKY;
        }
        startVpn();
        return START_STICKY;
    }

    void startVpn() {
        try {
            if (tun != null) return;
            Builder b = new Builder();
            b.setSession("n-share2");
            b.setMtu(1500);
            b.addAddress("10.10.0.2", 24);
            b.addRoute("0.0.0.0", 0);
            b.addDnsServer("8.8.8.8");
            b.addDnsServer("1.1.1.1");
            try { b.addDisallowedApplication(getPackageName()); } catch (Exception ignored) {}
            tun = b.establish();
            if (tun == null) return;

            File cfg = new File(getFilesDir(), "tunnel.yaml");
            FileWriter w = new FileWriter(cfg);
            w.write("tunnel:\n");
            w.write("  mtu: 1500\n");
            w.write("socks5:\n");
            w.write("  address: 192.168.49.1\n");
            w.write("  port: 108
