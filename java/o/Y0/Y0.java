package o;

import android.os.SystemClock;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.RandomAccessFile;
import java.net.HttpURLConnection;
import java.util.ArrayList;
import java.util.concurrent.CopyOnWriteArrayList;

/** Global download list. Suggested name: Downloads. W0.b(offset) opens a connection from a byte offset. */
public abstract class Y0 {
    public static final CopyOnWriteArrayList a = new CopyOnWriteArrayList();  // entries (V0) in queue order
    public static volatile boolean b;                                         // one download at a time
    public static volatile boolean c;                                         // all paused; only used when b is set
    public static volatile D d;                                               // run() after a change
    public static final ArrayList e = new ArrayList();
    public static long f;

    // Adds an entry and replaces older ones with the same key (running ones are cancelled).
    // Suggested name: add.
    public static V0 a(String key, String title) {
        V0 entry = new V0(key, title);
        for (Object item : a) {
            V0 old = (V0) item;
            if (old.b.equals(key)) {
                if (!old.a()) {
                    b(old);
                }
                a.remove(old);
            }
        }
        a.add(entry);
        c();
        return entry;
    }

    // Cancels and removes an entry; D case 3 closes the connection on its own thread. Suggested name: cancel.
    public static void b(V0 entry) {
        entry.n = true;
        a.remove(entry);
        HttpURLConnection connection = entry.r;
        if (connection != null) {
            new Thread(new D(connection, 3), "metulas-dl-stop").start();
        }
        c();
    }

    // Tells the screen about a change. Suggested name: notifyChanged.
    public static void c() {
        D listener = d;
        if (listener != null) {
            listener.run();
        }
    }

    // Marks an entry as failed, unless it was cancelled. Suggested name: fail.
    public static void d(V0 entry, String error) {
        if (entry.n) {
            return;
        }
        entry.p = error;
        entry.j = 0L;
        c();
    }

    // Finds an entry by its number, or null. Suggested name: find.
    public static V0 e(int number) {
        for (Object item : a) {
            V0 entry = (V0) item;
            if (entry.a == number) {
                return entry;
            }
        }
        return null;
    }

    // Marks an entry as finished with its file. Suggested name: finish.
    public static void f(V0 entry, File file) {
        entry.g = file;
        long length = file.length();
        entry.i = length;
        entry.h = length;
        entry.o = true;
        entry.j = 0L;
        entry.l = System.currentTimeMillis();
        c();
    }

    // First entry that is neither over nor paused, or null. Suggested name: firstActive.
    public static V0 g() {
        for (Object item : a) {
            V0 entry = (V0) item;
            if (!entry.a() && !entry.m) {
                return entry;
            }
        }
        return null;
    }

    // Downloads to a file with pause, resume and at most 4 retries in a row (700 ms * number of the retry).
    // onProgress runs at most every 150 ms. U0 when cancelled; the file is then deleted. Suggested name: download.
    public static void h(V0 entry, HttpURLConnection first, W0 source, File file, Runnable onProgress)
            throws IOException {
        byte[] buffer = new byte[65536];
        try (RandomAccessFile out = new RandomAccessFile(file, "rw")) {
            out.setLength(0L);
            HttpURLConnection connection = first;
            long position = 0L;
            long lastProgress = 0L;
            int failures = 0;
            while (true) {
                if (connection != null && !k(entry)) {
                    connection.disconnect();
                    connection = null;
                }
                while (true) {
                    if (entry.n) {
                        throw new U0();
                    }
                    if (k(entry)) {
                        break;
                    }
                    SystemClock.sleep(120L);
                }
                IOException error = null;
                try {
                    if (connection == null) {
                        connection = source.b(position);
                    }
                    if (connection == null) {
                        throw new IOException("Couldn't reach the server");
                    }
                    entry.r = connection;
                    int code = connection.getResponseCode();
                    if (code < 200 || code >= 300) {
                        throw new IOException("HTTP " + code);
                    }
                    if (position > 0L && code != 206) {
                        // The server ignored the range: start again.
                        position = 0L;
                        out.setLength(0L);
                    }
                    long length = connection.getContentLengthLong();
                    if (length > 0L) {
                        entry.i = position + length;
                    }
                    out.seek(position);
                    InputStream in = connection.getInputStream();
                    while (k(entry) && !entry.n) {
                        int count = in.read(buffer);
                        if (count < 0) {
                            if (entry.i > 0L && position < entry.i) {
                                error = new IOException("The connection was lost");
                                break;
                            }
                            entry.i = position;
                            return;
                        }
                        out.write(buffer, 0, count);
                        position += count;
                        entry.h = position;
                        failures = 0;
                        long now = SystemClock.uptimeMillis();
                        if (now - lastProgress > 150L) {
                            lastProgress = now;
                            onProgress.run();
                        }
                    }
                } catch (IOException exception) {
                    error = exception;
                } finally {
                    entry.r = null;
                    if (connection != null) {
                        connection.disconnect();
                    }
                }
                if (entry.n) {
                    throw new U0();
                }
                if (error != null) {
                    failures++;
                    if (failures > 4) {
                        throw error;
                    }
                    SystemClock.sleep((long) failures * 700L);
                }
                connection = null;
            }
        } finally {
            if (entry.n) {
                file.delete();
            }
        }
    }

    // Moves an entry in front of the active entry number "place" (0 = first). Suggested name: moveTo.
    public static synchronized void i(V0 entry, int place) {
        if (!a.remove(entry)) {
            return;
        }
        int index = 0;
        int active = 0;
        while (index < a.size() && active < place) {
            V0 other = (V0) a.get(index);
            if (!other.a() && !other.m) {
                active++;
            }
            index++;
        }
        a.add(Math.min(index, a.size()), entry);
        c();
    }

    // Failed entry: removes it and runs its retry action. Others: resumes it in first place.
    // Suggested name: resumeOrRetry.
    public static void j(V0 entry) {
        if (entry.p != null) {
            Runnable retry = entry.q;
            if (retry != null) {
                a.remove(entry);
                retry.run();
            }
            return;
        }
        c = false;
        entry.m = false;
        i(entry, 0);
    }

    // True when the entry may load now. Suggested name: mayRun.
    public static boolean k(V0 entry) {
        if (entry.m) {
            return false;
        }
        return !b || !c && g() == entry;
    }
}
