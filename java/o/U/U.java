package o;

import android.app.DownloadManager;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Environment;
import android.webkit.CookieManager;
import java.io.File;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Locale;

// One download of the web browser.
public final class U implements Runnable {
    public final f0 a;     // synthetic: browser
    public final String b; // synthetic: first file name
    public final String c; // synthetic: address
    public final String d; // synthetic: user agent
    public final String e; // synthetic: cookies from the page
    public final String f; // synthetic: referer
    public final b0 g;     // synthetic: row in the download list (a name, b path, c done, d size, e finished, f failed)
    public final String h; // synthetic: content disposition
    public final String i; // synthetic: mime type
    public final V0 j;     // synthetic: download object (d name, h size, n cancelled)

    public U(f0 a, String b, String c, String d, String e, String f, b0 g, String h, String i, V0 j) { // synthetic
        this.a = a;
        this.b = b;
        this.c = c;
        this.d = d;
        this.e = e;
        this.f = f;
        this.g = g;
        this.h = h;
        this.i = i;
        this.j = j;
    }

    // Follows up to 8 redirects with cookies, finds the file name, downloads with o.Y0, gives APK files without a good
    // ending their name. On an error it hands the download to the system; if that fails too, it is marked as failed.
    public final void run() {
        f0 web = this.a;
        String name = this.b;
        b0 row = this.g;
        V0 download = this.j;
        web.getClass();
        HttpURLConnection connection = null;
        try {
            try {
                String address = this.c;
                for (int hop = 0; hop < 8; hop++) {
                    HttpURLConnection opened = (HttpURLConnection) new URL(address).openConnection();
                    connection = opened;
                    opened.setInstanceFollowRedirects(false);
                    opened.setConnectTimeout(15000);
                    opened.setReadTimeout(30000);
                    opened.setRequestProperty("User-Agent", this.d);
                    String cookies = CookieManager.getInstance().getCookie(address);
                    if (cookies == null || cookies.isEmpty()) {
                        cookies = this.e;
                    }
                    if (cookies != null && !cookies.isEmpty()) {
                        opened.setRequestProperty("Cookie", cookies);
                    }
                    if (this.f != null && !this.f.isEmpty()) {
                        opened.setRequestProperty("Referer", this.f);
                    }
                    int code = opened.getResponseCode();
                    if (code != 301 && code != 302 && code != 303 && code != 307 && code != 308) {
                        break;
                    }
                    String location = opened.getHeaderField("Location");
                    opened.disconnect();
                    if (location == null || location.isEmpty()) {
                        break;
                    }
                    address = new URL(new URL(address), location).toString();
                }
                int status = connection != null ? connection.getResponseCode() : -1;
                if (status < 200 || status >= 300) {
                    throw new IOException("HTTP " + status);
                }
                row.d = connection.getContentLengthLong();
                String disposition = connection.getHeaderField("Content-Disposition");
                String type = connection.getContentType();
                if (type != null && type.contains(";")) {
                    type = type.substring(0, type.indexOf(';')).trim();
                }
                if (disposition == null || disposition.isEmpty()) {
                    disposition = this.h;
                }
                if (type == null || type.isEmpty()) {
                    type = this.i;
                }
                String better = f0.r(address, disposition, type);
                boolean poor = name.toLowerCase(Locale.ROOT).endsWith(".bin") || name.startsWith("download");
                if (better != null && !better.isEmpty() && (poor || !better.toLowerCase(Locale.ROOT).endsWith(".bin"))) {
                    name = better; // smali uses the new name also when one of these three lines fails
                    download.d = better;
                    row.a = better;
                    web.c.run();
                }
                File folder = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                if (!folder.exists()) {
                    folder.mkdirs();
                }
                File file = f0.C(folder, name);
                row.b = file.getAbsolutePath();
                Y0.h(download, connection, new V(address, this.d, this.f), file, new i(web, row, download, 1));
                row.d = download.h;
                row.c = download.h;
                String lower = file.getName().toLowerCase(Locale.ROOT);
                if (!lower.endsWith(".apk") && (lower.endsWith(".bin") || !lower.contains(".")) && f0.i(file)) {
                    String base = lower.endsWith(".bin")
                            ? file.getName().substring(0, file.getName().length() - 4) : file.getName();
                    File renamed = f0.C(folder, base + ".apk");
                    if (file.renameTo(renamed)) {
                        name = renamed.getName();
                        download.d = name;
                        row.a = name;
                        row.b = renamed.getAbsolutePath();
                        file = renamed;
                    }
                }
                row.e = true;
                Y0.f(download, file);
                MediaScannerConnection.scanFile(web.b, new String[] {file.getAbsolutePath()}, null, null);
                web.c.run();
                V2 message = f0.x;
                if (message != null) {
                    message.accept("Downloaded " + file.getName(), Boolean.TRUE);
                }
            } catch (Throwable error) {
                if (download.n) { // cancelled by the user
                    f0.w.remove(row);
                    web.c.run();
                    return;
                }
                try {
                    String type = name.toLowerCase(Locale.ROOT).endsWith(".apk")
                            ? "application/vnd.android.package-archive" : this.i;
                    DownloadManager.Request request = new DownloadManager.Request(Uri.parse(this.c))
                            .setMimeType(type)
                            .addRequestHeader("Cookie", String.valueOf(this.e))
                            .setNotificationVisibility(2)
                            .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, name);
                    ((DownloadManager) web.b.getSystemService("download")).enqueue(request);
                    Y0.b(download);
                    row.e = true;
                    web.c.run();
                    V2 message = f0.x;
                    if (message != null) {
                        message.accept("Download queued: " + name, Boolean.TRUE);
                    }
                } catch (Throwable ignored) {
                    row.f = true;
                    error.getMessage(); // called once more without use
                    Y0.d(download, String.valueOf(error.getMessage())); // the first error, not the second
                    web.c.run();
                    V2 message = f0.x;
                    if (message != null) {
                        message.accept("Download failed: " + name, Boolean.TRUE);
                    }
                }
            }
        } finally {
            if (connection != null) {
                try {
                    connection.disconnect();
                } catch (Throwable ignored) {
                }
            }
        }
    }
}
