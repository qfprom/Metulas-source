package o;

import android.content.Context;
import android.graphics.RectF;
import android.graphics.SurfaceTexture;
import android.media.MediaPlayer;
import android.opengl.GLES20;
import android.opengl.GLES30;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.SystemClock;
import android.view.Surface;
import java.nio.ByteBuffer;

// Player for the menu videos and the PC picture, drawn by the native layer as an external texture. Suggested name: PanelVideoPlayer.
// The class name is o.n1; the folder has the suffix .1 because Windows ignores the letter case.
public final class n1 {
    public volatile int A;
    public volatile int B;
    public volatile int C;
    public volatile int D;
    public volatile String E;
    public volatile boolean F;
    public int G;
    public int H;
    public volatile boolean I;
    public volatile D J;
    public volatile boolean K;
    public final Handler a;
    public MediaPlayer b;
    public int c;
    public volatile boolean d;
    public volatile boolean e;
    public volatile boolean f;
    public volatile long g;
    public volatile long h;
    public volatile int i;
    public volatile int j;
    public volatile int k;
    public volatile String l;
    public volatile boolean m;
    public volatile int n;
    public volatile boolean o;
    public volatile int p;
    public volatile int q;
    public volatile float[] r;
    public volatile long s;
    public volatile Surface t;
    public SurfaceTexture u;
    public int v;
    public volatile boolean w;
    public volatile boolean x;
    public final float[] y;
    public volatile ByteBuffer z;

    // Starts the video thread.
    public n1() {
        this.y = new float[16];
        HandlerThread handlerThread = new HandlerThread("metulas-video", -4);
        handlerThread.start();
        this.a = new Handler(handlerThread.getLooper());
    }

    // Releases the active source and player. Suggested name: release.
    public final void a() {
        D oD = this.J;
        this.J = null;
        this.K = false;
        if (oD != null) {
            try {
                oD.run();
            } catch (Throwable ignored) {
            }
        }
        MediaPlayer mediaPlayer = this.b;
        this.b = null;
        if (mediaPlayer != null) {
            try {
                mediaPlayer.release();
            } catch (Throwable ignored) {
            }
        }
    }

    // Marks play request n as failed. Suggested name: markFailed.
    public final void b(int n) {
        synchronized (this) {
            if (n != this.c) {
                return;
            }
        }
        this.h = SystemClock.uptimeMillis();
        this.e = true;
    }

    // Tells whether this video is the active one. Suggested name: isCurrent.
    public final boolean c(String str) {
        if (str == null || !str.equals(this.l)) {
            return false;
        }
        return true;
    }

    // Starts the player; waits for the surface, at most 200 tries of 10 ms. Suggested name: startPlayer.
    public final void d(Context context, String file, float volume, boolean loop, int request, int tries) {
        synchronized (this) {
            if (request != this.c) {
                return;
            }
        }
        if (this.t == null) {
            if (tries > 200) {
                this.b(request);
                return;
            }
            this.a.postDelayed(new j1(this, context, file, volume, loop, request, tries), 10L);
            return;
        }
        this.a();
        try {
            MediaPlayer mediaPlayer = new MediaPlayer();
            this.b = mediaPlayer;
            mediaPlayer.setDataSource(z5.g(context, file));
            mediaPlayer.setSurface(this.t);
            mediaPlayer.setLooping(loop);
            mediaPlayer.setVolume(volume, volume);
            mediaPlayer.setOnVideoSizeChangedListener(new k1(this, 0));
            mediaPlayer.setOnPreparedListener(new l1(this, request));
            mediaPlayer.setOnCompletionListener(new m1(this, request));
            mediaPlayer.setOnErrorListener(new g1(this, request));
            mediaPlayer.prepareAsync();
        } catch (Throwable ignored) {
            this.b(request);
        }
    }

    // Sets the panel and the area in parts of the panel size. Suggested name: setTarget.
    public final void e(int n, RectF rectF, float f, float f2) {
        this.r = new float[]{(float) n, rectF.left / f, rectF.top / f2, rectF.right / f, rectF.bottom / f2, 1.0f, 0.0f, rectF.width(), rectF.height()};
    }

    // Plays a video file. Suggested name: play.
    public final void f(Context context, String file, float volume, boolean loop) {
        int n;
        synchronized (this) {
            n = this.c + 1;
            this.c = n;
        }
        this.f = false;
        this.e = false;
        this.d = false;
        this.h = 0L;
        this.g = 0L;
        this.q = 0;
        this.p = 0;
        this.n = 0;
        this.k = 0;
        this.o = false;
        this.l = file;
        this.s = 0L;
        this.a.post(new i1(this, context, file, volume, loop, n));
    }

    // Stops the video. Suggested name: stop.
    public final void g() {
        synchronized (this) {
            this.c++;
        }
        this.r = null;
        this.l = null;
        this.f = false;
        this.s = 0L;
        this.m = false;
        this.F = true;
        this.a.post(new D(this, 4));
    }

    // GL thread: updates the textures and fills the values for the native layer.
    // Returns 0 = nothing, 1 = video, 2 = picture strip. Suggested name: updateTexture.
    public final int h(int texture, boolean srgb, float[] out) {
        if (texture != this.v || this.u == null) {
            this.v = texture;
            SurfaceTexture surfaceTexture = this.u;
            if (surfaceTexture != null) {
                try {
                    surfaceTexture.release();
                } catch (Throwable ignored) {
                }
            }
            Surface surface = this.t;
            SurfaceTexture surfaceTexture2 = new SurfaceTexture(texture);
            this.u = surfaceTexture2;
            surfaceTexture2.setOnFrameAvailableListener(new h1(this, 0), this.a);
            Surface surface2 = new Surface(this.u);
            this.t = surface2;
            this.G = 0;
            this.I = false;
            this.x = false;
            this.a.post(new i(this, surface2, surface, 5));
        }
        if (this.w) {
            this.w = false;
            try {
                this.u.updateTexImage();
                if (this.f) {
                    this.x = true;
                }
            } catch (Throwable ignored) {
            }
        }
        if (this.F) {
            int n = this.G;
            if (n != 0) {
                GLES20.glDeleteTextures(1, new int[]{n}, 0);
            }
            this.G = 0;
            this.I = false;
            this.z = null;
            this.E = null;
            this.F = false;
        } else {
            ByteBuffer byteBuffer = this.z;
            if (byteBuffer != null && !this.I) {
                int n2 = this.A;
                int n3 = this.B;
                int n4 = n3 / this.D;
                int n5 = this.G;
                if (n5 == 0) {
                    int[] ints = new int[1];
                    GLES20.glGenTextures(1, ints, 0);
                    int n6 = ints[0];
                    this.G = n6;
                    this.H = 0;
                    GLES20.glBindTexture(3553, n6);
                    GLES30.glTexStorage2D(3553, 1, srgb ? 35907 : 32856, n2, n3);
                    GLES20.glTexParameteri(3553, 10241, 9729);
                    GLES20.glTexParameteri(3553, 10240, 9729);
                    GLES20.glTexParameteri(3553, 10242, 33071);
                    GLES20.glTexParameteri(3553, 10243, 33071);
                } else {
                    GLES20.glBindTexture(3553, n5);
                }
                byteBuffer.position(this.H * n4 * n2 * 4);
                GLES20.glPixelStorei(3317, 4);
                GLES20.glTexSubImage2D(3553, 0, 0, this.H * n4, n2, n4, 6408, 5121, byteBuffer);
                GLES20.glBindTexture(3553, 0);
                int n7 = this.H + 1;
                this.H = n7;
                if (n7 >= this.D) {
                    this.I = true;
                    this.z = null;
                }
            }
        }
        float[] floats = this.r;
        if (floats == null) {
            return 0;
        }
        out[16] = floats[0];
        out[17] = floats[1];
        out[18] = floats[2];
        out[19] = floats[3];
        out[20] = floats[4];
        out[21] = floats[5];
        out[22] = floats[6];
        out[28] = floats[7];
        out[29] = floats[8];
        out[30] = this.m ? 1.0f : 0.0f;
        long time = this.s;
        if (time <= 0L || !this.I) {
            if (!this.x) {
                return 0;
            }
            this.u.getTransformMatrix(this.y);
            System.arraycopy(this.y, 0, out, 0, 16);
            return 1;
        }
        int n8 = (int) (Math.max(0L, SystemClock.uptimeMillis() - time) * 60L / 1000L % (long) (this.C * this.D));
        out[23] = (float) this.G;
        out[24] = (float) (n8 % this.C) / (float) this.C;
        out[25] = (float) (n8 / this.C) / (float) this.D;
        out[26] = 1.0f / (float) this.C;
        out[27] = 1.0f / (float) this.D;
        return 2;
    }

    // Tells whether a video picture is ready. Suggested name: hasFrame.
    public final boolean i() {
        if (!this.x || !this.f) {
            return false;
        }
        return true;
    }

    // Follows the position every 40 ms for the loop part p to q. Suggested name: watchLoop.
    public final void j(int n) {
        synchronized (this) {
            if (n != this.c) {
                return;
            }
        }
        MediaPlayer mediaPlayer = this.b;
        if (mediaPlayer == null) {
            return;
        }
        try {
            int currentPosition = mediaPlayer.getCurrentPosition();
            this.n = currentPosition;
            if (this.q > 0 && currentPosition >= this.q) {
                this.o = true;
                mediaPlayer.seekTo((long) this.p, 3);
            }
        } catch (Throwable ignored) {
        }
        this.a.postDelayed(new C(this, n, 3), 40L);
    }
}
