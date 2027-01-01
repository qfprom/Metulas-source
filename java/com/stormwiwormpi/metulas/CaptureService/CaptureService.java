package com.stormwiwormpi.metulas;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Intent;
import android.content.SharedPreferences;
import android.hardware.display.VirtualDisplay;
import android.media.AudioFormat;
import android.media.AudioPlaybackCaptureConfiguration;
import android.media.AudioRecord;
import android.media.MediaCodec;
import android.media.MediaFormat;
import android.media.MediaMuxer;
import android.media.MediaScannerConnection;
import android.media.projection.MediaProjection;
import android.media.projection.MediaProjectionManager;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.IBinder;
import android.os.ParcelFileDescriptor;
import android.os.SystemClock;
import android.provider.MediaStore;
import android.util.Log;
import android.view.Surface;
import java.io.File;
import java.nio.ByteBuffer;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

// Records the whole screen with system sound and microphone as MP4. It makes no photos: those come from o/m0.
// Threads: p0 job 0 = video output (b), 1 = sound output (b), 2 = mixes system sound and microphone.
public final class CaptureService extends Service {
    public static volatile boolean A = false;   // permission session is open
    public static volatile int B = 0;           // result code of the permission
    public static volatile Intent C = null;     // result data of the permission
    public static volatile p3 D = null;         // gets the result text
    public static volatile boolean y = false;   // recording runs
    public static volatile boolean z = false;
    public MediaProjection a;
    public VirtualDisplay b;
    public MediaCodec c;                // video encoder
    public MediaCodec d;                // sound encoder
    public MediaMuxer e;
    public ParcelFileDescriptor f;
    public Uri g;                       // entry in the media list (without full file access)
    public File h;                      // file (with full file access)
    public AudioRecord i;               // microphone
    public AudioRecord j;               // system sound
    public Thread k;
    public Thread l;
    public volatile boolean m;          // stop requested
    public volatile long n;             // time of the stop
    public final Object o;              // lock for the muxer
    public int p;                       // video track
    public int q;                       // sound track
    public long r;                      // first video time
    public long s;                      // first sound time
    public long t;                      // last written video time
    public long u;                      // last written sound time
    public boolean v;                   // muxer started
    public boolean w;                   // records sound
    public final q0 x;                  // callback: the system ended the session

    // Sets the start values.
    public CaptureService() {
        this.m = false;
        this.o = new Object();
        this.p = -1;
        this.q = -1;
        this.r = -1L;
        this.s = -1L;
        this.t = -1L;
        this.u = -1L;
        this.v = false;
        this.w = false;
        this.x = new q0(this);
    }

    // Question for the permission; from Android 14 only for the whole display. Suggested name: permissionIntent.
    public static Intent a(MediaProjectionManager manager) {
        if (Build.VERSION.SDK_INT >= 34) {
            try {
                Class<?> config = Class.forName("android.media.projection.MediaProjectionConfig");
                Object whole = config.getMethod("createConfigForDefaultDisplay", (Class[]) null).invoke(null, (Object[]) null);
                return (Intent) MediaProjectionManager.class.getMethod("createScreenCaptureIntent", new Class[]{config})
                        .invoke(manager, new Object[]{whole});
            } catch (Throwable ignored) {
            }
        }
        return manager.createScreenCaptureIntent();
    }

    // Moves the output of one encoder into the file until the end; the video thread then closes everything
    // and reports the result. Suggested name: drainEncoder.
    public final void b(MediaCodec codec, boolean video) {
        MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
        while (true) {
            int index;
            try {
                index = codec.dequeueOutputBuffer(info, 20000L);
            } catch (Exception e) {
                break;
            }
            if (index == -2) { // format is known: add the track, start when all tracks are there
                synchronized (this.o) {
                    if (video) {
                        this.p = this.e.addTrack(codec.getOutputFormat());
                    } else {
                        this.q = this.e.addTrack(codec.getOutputFormat());
                    }
                    if (this.p >= 0 && (!this.w || this.q >= 0) && !this.v) {
                        this.e.start();
                        this.v = true;
                        this.o.notifyAll();
                    }
                }
            } else if (index >= 0) {
                ByteBuffer data = codec.getOutputBuffer(index);
                if ((info.flags & 2) == 0 && info.size > 0) {
                    synchronized (this.o) {
                        while (!this.v && !this.m) {
                            try {
                                this.o.wait(50L);
                            } catch (InterruptedException e) {
                                break;
                            }
                        }
                        int track = video ? this.p : this.q;
                        if (this.v && track >= 0) {
                            long time = info.presentationTimeUs;
                            if (video) {
                                if (this.r < 0L) {
                                    this.r = time;
                                }
                                time = Math.max(this.t + 1L, time - this.r);
                                this.t = time;
                            } else {
                                if (this.s < 0L) {
                                    this.s = time;
                                }
                                time = Math.max(this.u + 1L, time - this.s);
                                this.u = time;
                            }
                            MediaCodec.BufferInfo out = new MediaCodec.BufferInfo();
                            out.set(info.offset, info.size, time, info.flags);
                            data.position(info.offset);
                            data.limit(info.offset + info.size);
                            this.e.writeSampleData(track, data, out);
                        }
                    }
                }
                codec.releaseOutputBuffer(index, false);
                if ((info.flags & 4) != 0) {
                    break;
                }
            } else if (index == -1 && this.m
                    && (!this.v || SystemClock.uptimeMillis() - this.n > 1500L)) {
                break;
            }
        }
        if (!video) {
            return;
        }
        synchronized (this) {
            y = false;
            this.m = true;
            try {
                if (this.l != null) {
                    this.l.join(500L);
                }
            } catch (Exception ignored) {
            }
            try {
                if (this.k != null) {
                    this.k.join(500L);
                }
            } catch (Exception ignored) {
            }
            if (this.b != null) {
                this.b.release();
                this.b = null;
            }
            if (this.j != null) {
                try {
                    this.j.stop();
                } catch (Exception ignored) {
                }
                this.j.release();
                this.j = null;
            }
            if (this.i != null) {
                try {
                    this.i.stop();
                } catch (Exception ignored) {
                }
                this.i.release();
                this.i = null;
            }
            if (this.c != null) {
                try {
                    this.c.stop();
                    this.c.release();
                } catch (Exception ignored) {
                }
                this.c = null;
            }
            if (this.d != null) {
                try {
                    this.d.stop();
                    this.d.release();
                } catch (Exception ignored) {
                }
                this.d = null;
            }
            boolean saved = this.v;
            if (this.e != null) {
                try {
                    if (saved) {
                        this.e.stop();
                    }
                    this.e.release();
                } catch (Exception e) {
                    saved = false;
                }
                this.e = null;
            }
            String folder = null;
            if (this.h != null) {
                MediaScannerConnection.scanFile(this, new String[]{this.h.getPath()}, new String[]{"video/mp4"}, null);
                folder = "Oculus/VideoShots";
            }
            if (this.g != null) {
                try {
                    if (this.f != null) {
                        this.f.close();
                    }
                } catch (Exception ignored) {
                }
                ContentValues values = new ContentValues();
                values.put("is_pending", Integer.valueOf(0));
                getContentResolver().update(this.g, values, null, null);
                folder = "Movies/Oculus";
            }
            if (D != null) {
                D.c(saved && folder != null ? "Video saved to ".concat(folder) : "The video couldn't be saved.");
            }
            this.h = null;
            this.g = null;
            this.f = null;
            if (this.a != null && A) {
                e("Ready to record"); // the session stays open for the next recording
            } else {
                stopForeground(1);
                stopSelf();
            }
        }
    }

    // Ends the session, reports a text and stops the service. Suggested name: fail.
    public final void c(String message) {
        A = false;
        if (this.a != null) {
            try {
                this.a.unregisterCallback(this.x);
                this.a.stop();
            } catch (Throwable ignored) {
            }
            this.a = null;
        }
        B = 0;
        C = null;
        y = false;
        if (D != null) {
            D.c(message);
        }
        stopForeground(1);
        stopSelf();
    }

    // Opens system sound (stereo), microphone (mono) and the AAC encoder; sets w if that worked.
    // Suggested name: startSound.
    public final void d() {
        this.w = false;
        int size = Math.max(8192, AudioRecord.getMinBufferSize(48000, 12, 2) * 2);
        if (checkSelfPermission("android.permission.RECORD_AUDIO") == 0) {
            try {
                AudioPlaybackCaptureConfiguration capture = new AudioPlaybackCaptureConfiguration.Builder(this.a)
                        .addMatchingUsage(14).addMatchingUsage(1).addMatchingUsage(0).build();
                this.j = new AudioRecord.Builder()
                        .setAudioFormat(new AudioFormat.Builder().setEncoding(2).setSampleRate(48000).setChannelMask(12).build())
                        .setBufferSizeInBytes(size).setAudioPlaybackCaptureConfig(capture).build();
                if (this.j.getState() != 1) {
                    this.j.release();
                    this.j = null;
                }
            } catch (Throwable e) {
                this.j = null;
            }
            try {
                this.i = new AudioRecord(1, 48000, 16, 2, size);
                if (this.i.getState() != 1) {
                    this.i.release();
                    this.i = null;
                }
            } catch (Throwable e) {
                this.i = null;
            }
        }
        if (this.j == null && this.i == null) {
            return;
        }
        try {
            MediaFormat format = MediaFormat.createAudioFormat("audio/mp4a-latm", 48000, 2);
            format.setInteger("aac-profile", 2);
            format.setInteger("bitrate", 128000);
            format.setInteger("max-input-size", 16384);
            this.d = MediaCodec.createEncoderByType("audio/mp4a-latm");
            this.d.configure(format, null, null, 1);
            this.d.start();
            if (this.j != null) {
                this.j.startRecording();
            }
            if (this.i != null) {
                this.i.startRecording();
            }
            this.w = true;
        } catch (Throwable e) {
            if (this.j != null) {
                this.j.release();
                this.j = null;
            }
            if (this.i != null) {
                this.i.release();
                this.i = null;
            }
            if (this.d != null) {
                this.d.release();
                this.d = null;
            }
        }
    }

    // Shows notification 202; from Android 14 with type 160 (media projection and microphone).
    // Suggested name: showNotification. Icon 0x7F020000 is the app's own drawable.
    public final void e(String text) {
        NotificationManager manager = (NotificationManager) getSystemService("notification");
        manager.createNotificationChannel(new NotificationChannel("metulas_rec", "Screen Recording", 2));
        Notification notification = new Notification.Builder(this, "metulas_rec").setSmallIcon(0x7F020000)
                .setContentTitle("Metulas").setContentText(text).setOngoing(true).build();
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(202, notification, 160);
        } else {
            startForeground(202, notification);
        }
    }

    // Asks the video encoder to finish. Suggested name: requestStop.
    public final void f() {
        if (!y) {
            stopSelf();
            return;
        }
        if (this.m) {
            return;
        }
        this.n = SystemClock.uptimeMillis();
        this.m = true;
        try {
            if (this.c != null) {
                this.c.signalEndOfInputStream();
            }
        } catch (Exception ignored) {
        }
    }

    // No binding.
    @Override
    public final IBinder onBind(Intent intent) {
        return null;
    }

    // Ends the permission session.
    @Override
    public final void onDestroy() {
        A = false;
        if (this.a != null) {
            try {
                this.a.unregisterCallback(this.x);
                this.a.stop();
            } catch (Throwable ignored) {
            }
            this.a = null;
        }
        super.onDestroy();
    }

    // REC_START with "code" and "data" of the permission starts, REC_STOP stops. Settings in "v40shell":
    // cap_aspect (1280x720, 1024x1024, 720x1280), cap_bitrate (5, 10, 15, 20 Mbit/s), cap_fps (0 = 24, else 36).
    @Override
    public final int onStartCommand(Intent intent, int flags, int startId) {
        if (intent == null) {
            return 2;
        }
        if ("com.stormwiwormpi.metulas.REC_STOP".equals(intent.getAction())) {
            f();
            return 2;
        }
        if (!"com.stormwiwormpi.metulas.REC_START".equals(intent.getAction())) {
            return 2;
        }
        int code = intent.getIntExtra("code", 0);
        Intent data = (Intent) intent.getParcelableExtra("data");
        if (code == -1 && data != null) {
            B = code;
            C = data;
        }
        if (y || (this.a == null && (B != -1 || C == null))) {
            return 2;
        }
        e("Recording screen & audio");
        int savedCode = B;
        Intent savedData = C != null ? (Intent) C.clone() : null;
        try {
            if (this.a == null) {
                if (savedData == null) {
                    c("Screen capture permission needed.");
                    return 2;
                }
                this.a = ((MediaProjectionManager) getSystemService("media_projection")).getMediaProjection(savedCode, savedData);
                if (this.a == null) {
                    c("Screen capture permission expired.");
                    return 2;
                }
                this.a.registerCallback(this.x, null);
                A = true;
            }
            SharedPreferences settings = getSharedPreferences("v40shell", 0);
            int[] size = new int[][]{{1280, 720}, {1024, 1024}, {720, 1280}}[Math.max(0, Math.min(2, settings.getInt("cap_aspect", 0)))];
            int width = size[0];
            int height = size[1];
            int quality = settings.getInt("cap_fps", 1) >= 0 ? settings.getInt("cap_bitrate", 1) : 1;
            int megabits = new int[]{5, 10, 15, 20}[Math.max(0, Math.min(3, quality))];
            int frameRate = settings.getInt("cap_fps", 1) == 0 ? 24 : 36;
            String name = getPackageName() + "-" + new SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(new Date()) + ".mp4";
            if (o0.a()) {
                File folder = new File(Environment.getExternalStorageDirectory(), "Oculus/VideoShots");
                folder.mkdirs();
                this.h = new File(folder, name);
                this.e = new MediaMuxer(this.h.getPath(), 0);
            } else {
                ContentValues values = new ContentValues();
                values.put("_display_name", name);
                values.put("mime_type", "video/mp4");
                values.put("relative_path", "Movies/Oculus");
                values.put("is_pending", Integer.valueOf(1));
                ContentResolver resolver = getContentResolver();
                this.g = resolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values);
                this.f = resolver.openFileDescriptor(this.g, "rw");
                this.e = new MediaMuxer(this.f.getFileDescriptor(), 0);
            }
            MediaFormat format = MediaFormat.createVideoFormat("video/avc", width, height);
            format.setInteger("color-format", 0x7F000789);
            format.setInteger("bitrate", megabits * 1000000);
            format.setInteger("frame-rate", frameRate);
            format.setInteger("i-frame-interval", 1);
            this.c = MediaCodec.createEncoderByType("video/avc");
            this.c.configure(format, null, null, 1);
            Surface surface = this.c.createInputSurface();
            this.c.start();
            d();
            this.b = this.a.createVirtualDisplay("MetulasRec", width, height, 320, 16, surface, null, null);
            this.m = false;
            y = true;
            this.q = -1;
            this.p = -1;
            this.u = -1L;
            this.t = -1L;
            this.s = -1L;
            this.r = -1L;
            this.v = false;
            new Thread(new p0(this, 0), "v44-proj-vid").start();
            if (this.w) {
                this.k = new Thread(new p0(this, 1), "v44-proj-aud");
                this.k.start();
                this.l = new Thread(new p0(this, 2), "v44-proj-mix");
                this.l.start();
            }
        } catch (Throwable e) {
            Log.e("Metulas", "capture service start failed", e);
            c("Recording couldn't start.");
        }
        return 2;
    }
}
