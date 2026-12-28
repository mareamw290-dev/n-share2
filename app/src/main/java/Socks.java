package com.nshare2;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
public class Socks {
    private static ServerSocket server;
    private static boolean running;
    public static void start(final int port) {
        if (running) return;
        running = true;
        new Thread(() -> {
            try {
                server = new ServerSocket(port);
                while (running) {
                    final Socket client = server.accept();
                    new Thread(() -> handle(client)).start();
                }
            } catch (Exception e) { }
        }).start();
    }
    public static void stop() {
        running = false;
        try { if (server != null) server.close(); } catch (Exception e) { }
    }
    private static void handle(Socket client) {
        try {
            InputStream in = client.getInputStream();
            OutputStream out = client.getOutputStream();
            int ver = in.read();
            int n = in.read();
            for (int i = 0; i < n; i++) in.read();
            out.write(new byte[]{5, 0});
            out.flush();
            in.read(); int cmd = in.read(); in.read();
            int type = in.read();
            String host;
            if (type == 1) {
                byte[] a = new byte[4]; readFully(in, a);
                host = (a[0]&255)+"."+(a[1]&255)+"."+(a[2]&255)+"."+(a[3]&255);
            } else if (type == 3) {
                int len = in.read();
                byte[] a = new byte[len]; readFully(in, a);
                host = new String(a, "UTF-8");
            } else { client.close(); return; }
            int port = (in.read() << 8) | in.read();
            if (cmd != 1) { client.close(); return; }
            Socket remote = new Socket(host, port);
            out.write(new byte[]{5,0,0,1,0,0,0,0,0,0});
            out.flush();
            new Thread(() -> relay(in, remote)).start();
            relay(remote.getInputStream(), client);
        } catch (Exception e) {
            try { client.close(); } catch (Exception x) { }
        }
    }
        private static void relay(InputStream in, Socket s) {
        try {
            OutputStream out = s.getOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) {
                out.write(buf, 0, n);
                out.flush();
            }
        } catch (Exception e) { }
        try { s.close(); } catch (Exception e) { }
    }
}private static byte[] readFully(InputStream in, int len) throws Exception {
byte[] b = new byte[len];
int off = 0;
while (off < len) {
int n = in.read(b, off, len - off);
if (n == -1) throw new Exception();
off += n;
}
return b;
}
}