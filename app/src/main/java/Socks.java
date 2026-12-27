package com.nshare2;

import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

public class Socks {
    static ServerSocket server;
    static volatile boolean running;

    public static void start() {
        if (running) return;
        running = true;
        new Thread(() -> {
            try {
                server = new ServerSocket(1080);
                while (running) {
                    Socket c = server.accept();
                    new Thread(() -> handle(c)).start();
                }
            } catch (Exception ignored) {}
        }).start();
    }

    public static void stop() {
        running = false;
        try { if (server != null) server.close(); } catch (Exception ignored) {}
    }

    static void handle(Socket c) {
        try {
            c.setSoTimeout(30000);
            InputStream in = c.getInputStream();
            OutputStream out = c.getOutputStream();
            int ver = in.read();
            int n = in.read();
            if (ver != 5 || n < 0) { c.close(); return; }
            for (int i = 0; i < n; i++) in.read();
            out.write(new byte[]{5, 0});
            out.flush();

            int v = in.read(), cmd = in.read(), rsv
