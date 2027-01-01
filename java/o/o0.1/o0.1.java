package o;

import android.app.Activity;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.graphics.Bitmap;
import android.graphics.Paint;
import android.media.AudioRecord;
import android.media.MediaCodec;
import android.media.MediaFormat;
import android.media.MediaMuxer;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Environment;
import android.os.ParcelFileDescriptor;
import android.os.SystemClock;
import android.provider.MediaStore;
import android.view.Surface;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

// Records the picture of the app itself as an MP4 with microphone sound (in app recorder).
// Suggested name: VideoRecorder.
public final class o0 {
    public final Activity a;
    public final p3 b;                 // gets the result text
    public MediaCodec c;               // video encoder
    public MediaCodec d;               // sound encoder
    public AudioRecord e;
    public MediaMuxer f;
    public final Object g;             // lock for the muxer
    public volatile boolean h;         // muxer started
    public int i;                      // video track, -1 = none
    public int j;                      // sound track, -1 = none
    public boolean k;                  // records sound
    public ParcelFileDescriptor l;
    public Uri m;                      // entry in the media list (only without full file access)
    public File n;                     // file (with full file access)
    public Thread o;                   // sound thread
    public volatile boolean p;         // stop requested
    public volatile long q;            // time of the stop
    public volatile boolean r;
    public volatile boolean s;         // recording runs, pictures come through n0
    public Surface t;                  // input surface of the video encoder
    public Bitmap u;
    public byte[] v;
    public final ExecutorService w;
    public final AtomicBoolean x;      // a picture is being drawn
    public final Paint y;

    // Stores activity and callback.
    public o0(Activity activity, p3 result) {
        this.g = new Object();
        this.h = false;
        this.i = -1;
        this.j = -1;
        this.k = false;
        this.w = Executors.newSingleThreadExecutor();
        this.x = new AtomicBoolean();
        this.y = new Paint(2);
        this.a = activity;
        this.b = result;
    }

    // True with access to all files. Suggested name: hasAllFilesAccess.
    public static boolean a() {
        try {
            return g.i(); // class o/g, not the field g
        } catch (Throwable e) {
            return false;
        }
    }

    // Frees everything, publishes the file and reports the result if a stop was requested.
    // Suggested name: finish.
    public final synchronized void b(boolean success) {
        synchronized (this.g) {
            try {
                if (this.e != null) {
                    this.e.release();
                }
            } catch (Exception ignored) {
            }
            try {
                if (this.d != null) {
                    this.d.stop();
                    this.d.release();
                }
            } catch (Exception ignored) {
            }
            try {
                if (this.c != null) {
                    this.c.stop();
                    this.c.release();
                }
            } catch (Exception ignored) {
            }
            try {
                if (this.f != null && this.h) {
                    this.f.stop();
                }
            } catch (Exception e) {
                success = false;
            }
            try {
                if (this.f != null) {
                    this.f.release();
                }
            } catch (Exception ignored) {
            }
            this.e = null;
            this.d = null;
            this.c = null;
            this.f = null;
            this.h = false;
            this.i = -1;
            this.j = -1;
            this.k = false;
        }
        String folder = null;
        if (this.n != null) {
            MediaScannerConnection.scanFile(this.a, new String[]{this.n.getPath()}, new String[]{"video/mp4"}, null);
            folder = "Oculus/VideoShots";
        }
        if (this.m != null) {
            try {
                if (this.l != null) {
                    this.l.close();
                }
            } catch (Exception ignored) {
            }
            ContentValues values = new ContentValues();
            values.put("is_pending", Integer.valueOf(0));
            this.a.getContentResolver().update(this.m, values, null, null);
            folder = "Movies/Oculus";
        }
        if (this.p) {
            this.b.c(success && folder != null ? "Video saved to ".concat(folder) : "The video couldn't be saved.");
        }
        this.n = null;
        this.m = null;
        this.l = null;
        this.p = false;
    }

    // Asks the encoder to finish; the thread l0 then calls b. Suggested name: requestStop.
    public final synchronized void c() {
        if (this.c == null) {
            return;
        }
        this.q = SystemClock.uptimeMillis();
        this.p = true;
        try {
            this.c.signalEndOfInputStream();
        } catch (Exception ignored) {
        }
    }

    // Starts the muxer as soon as all tracks are known. Suggested name: startMuxerIfReady.
    public final void d() {
        if (this.h || this.f == null || this.i < 0 || (this.k && this.j < 0)) {
            return;
        }
        this.f.start();
        this.h = true;
    }

    // Starts a recording named after the running app (d2.d) or this app. Suggested name: start.
    public final synchronized boolean e() {
        if (this.s) {
            return true;
        }
        String name = d2.d;
        if (name == null || name.isEmpty()) {
            name = this.a.getPackageName();
        }
        Surface surface = f(name);
        if (surface == null) {
            return false;
        }
        this.t = surface;
        this.s = true;
        return true;
    }

    // Opens file, encoders and threads; returns the surface for the pictures or null.
    // Settings in "v40shell": cap_aspect, cap_bitrate, cap_fps, cap_mic_audio. Suggested name: open.
    public final synchronized Surface f(String name) {
        try {
            String fileName = name + "-" + new SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(new Date()) + ".mp4";
            if (a()) {
                File folder = new File(Environment.getExternalStorageDirectory(), "Oculus/VideoShots");
                folder.mkdirs();
                this.n = new File(folder, fileName);
                this.f = new MediaMuxer(this.n.getPath(), 0);
            } else {
                ContentValues values = new ContentValues();
                values.put("_display_name", fileName);
                values.put("mime_type", "video/mp4");
                values.put("relative_path", "Movies/Oculus");
                values.put("is_pending", Integer.valueOf(1));
                ContentResolver resolver = this.a.getContentResolver();
                this.m = resolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values);
                this.l = resolver.openFileDescriptor(this.m, "rw");
                this.f = new MediaMuxer(this.l.getFileDescriptor(), 0);
            }
            int[] size = new int[][]{{1920, 1080}, {1024, 1024}, {1080, 1920}}[Math.max(0, Math.min(2,
                    this.a.getSharedPreferences("v40shell", 0).getInt("cap_aspect", 0)))];
            int megabits = new int[]{5, 10, 15, 20}[Math.max(0, Math.min(3,
                    this.a.getSharedPreferences("v40shell", 0).getInt("cap_bitrate", 1)))];
            MediaFormat video = MediaFormat.createVideoFormat("video/avc", size[0], size[1]);
            video.setInteger("color-format", 0x7F000789);
            video.setInteger("bitrate", megabits * 1000000);
            video.setInteger("frame-rate", this.a.getSharedPreferences("v40shell", 0).getInt("cap_fps", 1) == 0 ? 24 : 36);
            video.setInteger("i-frame-interval", 1);
            this.c = MediaCodec.createEncoderByType("video/avc");
            this.c.configure(video, null, null, 1);
            Surface surface = this.c.createInputSurface();
            this.c.start();
            this.p = false;
            this.h = false;
            this.i = -1;
            this.j = -1;
            this.k = false;
            if (this.a.getSharedPreferences("v40shell", 0).getBoolean("cap_mic_audio", true)
                    && this.a.checkSelfPermission("android.permission.RECORD_AUDIO") == 0) {
                try {
                    AudioRecord microphone = new AudioRecord(1, 48000, 16, 2,
                            Math.max(AudioRecord.getMinBufferSize(48000, 16, 2) * 2, 8192));
                    if (microphone.getState() == 1) {
                        MediaFormat sound = MediaFormat.createAudioFormat("audio/mp4a-latm", 48000, 1);
                        sound.setInteger("aac-profile", 2);
                        sound.setInteger("bitrate", 128000);
                        sound.setInteger("max-input-size", 16384);
                        MediaCodec encoder = MediaCodec.createEncoderByType("audio/mp4a-latm");
                        encoder.configure(sound, null, null, 1);
                        encoder.start();
                        microphone.startRecording();
                        this.e = microphone;
                        this.d = encoder;
                        this.k = true;
                    } else {
                        microphone.release();
                    }
                } catch (Throwable problem) {
                    if (this.e != null) {
                        try {
                            this.e.release();
                        } catch (Throwable ignored) {
                        }
                        this.e = null;
                    }
                    if (this.d != null) {
                        try {
                            this.d.release();
                        } catch (Throwable ignored) {
                        }
                        this.d = null;
                    }
                    this.k = false;
                }
            }
            System.currentTimeMillis(); // result not used in the original either
            new Thread(new l0(this, 0), "v44-video").start();
            if (this.k) {
                this.o = new Thread(new l0(this, 1), "v57-audio");
                this.o.start();
            }
            return surface;
        } catch (Exception problem) {
            b(false);
            this.r = false;
            this.b.c("Recording couldn't start.");
            return null;
        }
    }

    // Stops a running recording and frees its surface. Suggested name: stop.
    public final synchronized void g() {
        if (!this.s) {
            return;
        }
        this.s = false;
        Surface surface = this.t;
        this.t = null;
        c();
        if (surface != null) {
            try {
                surface.release();
            } catch (Throwable ignored) {
            }
        }
    }
}
