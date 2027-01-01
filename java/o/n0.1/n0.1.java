package o;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.view.Surface;
import android.view.View;
import java.net.DatagramPacket;
import java.net.InetAddress;
import java.nio.ByteBuffer;

// Jobs with two numbers: 0 = draw a picture of the recorder, 1 = surface of a virtual display,
// other = open a way to the other side of a call.
public final /* synthetic */ class n0 implements Runnable {
    public final /* synthetic */ int a;
    public final /* synthetic */ int b;
    public final /* synthetic */ int c;
    public final /* synthetic */ Object d;
    public final /* synthetic */ Object e;

    // Stores two objects, two numbers and the job.
    public /* synthetic */ n0(Object target, Object value, int first, int second, int action) {
        this.a = action;
        this.d = target;
        this.e = value;
        this.b = first;
        this.c = second;
    }

    // Job 0: recorder, width, height, RGBA bytes.
    public /* synthetic */ n0(o0 recorder, int width, int height, byte[] pixels) {
        this.a = 0;
        this.d = recorder;
        this.b = width;
        this.c = height;
        this.e = pixels;
    }

    // Runs the job; errors are ignored.
    @Override
    public final void run() {
        switch (this.a) {
            case 0: {
                o0 recorder = (o0) this.d;
                int width = this.b;
                int height = this.c;
                byte[] pixels = (byte[]) this.e;
                try {
                    Surface surface;
                    synchronized (recorder) {
                        surface = recorder.s ? recorder.t : null;
                    }
                    if (surface != null && surface.isValid()) {
                        if (recorder.u == null || recorder.u.isRecycled()
                                || recorder.u.getWidth() != width || recorder.u.getHeight() != height) {
                            if (recorder.u != null && !recorder.u.isRecycled()) {
                                recorder.u.recycle();
                            }
                            recorder.u = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
                        }
                        recorder.u.copyPixelsFromBuffer(ByteBuffer.wrap(pixels));
                        Canvas canvas = surface.lockCanvas(null);
                        if (canvas != null) {
                            try {
                                // The picture is upside down; it is cut in the middle to the shape of the video.
                                int outWidth = canvas.getWidth();
                                int outHeight = canvas.getHeight();
                                canvas.save();
                                canvas.scale(1.0f, -1.0f, (float) outWidth * 0.5f, 0.5f * (float) outHeight);
                                float ratio = (float) outWidth / (float) outHeight;
                                int left = 0;
                                int top = 0;
                                int cropWidth = width;
                                int cropHeight = height;
                                if ((float) width / (float) height > ratio) {
                                    cropWidth = Math.round((float) height * ratio);
                                    left = (width - cropWidth) / 2;
                                } else {
                                    cropHeight = Math.round((float) width / ratio);
                                    top = (height - cropHeight) / 2;
                                }
                                canvas.drawBitmap(recorder.u, new Rect(left, top, cropWidth + left, cropHeight + top),
                                        new Rect(0, 0, outWidth, outHeight), recorder.y);
                                canvas.restore();
                            } finally {
                                surface.unlockCanvasAndPost(canvas);
                            }
                        }
                    }
                } catch (Throwable ignored) {
                }
                recorder.x.set(false);
                return;
            }
            case 1: {
                U1 display = (U1) this.d;
                Surface surface = (Surface) this.e;
                if (display.o) {
                    return;
                }
                try {
                    if (surface != null && surface.isValid()) {
                        display.g.resize(this.b > 0 ? this.b : display.a, this.c > 0 ? this.c : display.b, 160);
                        display.g.setSurface(surface);
                    } else {
                        display.g.setSurface(display.f.getSurface());
                    }
                    if (display.h != null && display.h.getWindow() != null) {
                        View root = display.h.getWindow().getDecorView();
                        root.requestLayout();
                        root.invalidate();
                    }
                } catch (Throwable ignored) {
                }
                return;
            }
            default: {
                // Sends up to 24 small packets until the other side answers (T4.b0): 10 fast, then one a second.
                T4 network = (T4) this.d;
                String host = (String) this.e;
                int port = this.b;
                int session = this.c;
                try {
                    InetAddress address = InetAddress.getByName(host);
                    network.a0 = address;
                    network.Y = host;
                    network.Z = port;
                    for (int n = 0; n < 24 && network.L && network.M && network.R == session && !network.b0; n++) {
                        if (network.C0 != null && !network.C0.isClosed()) {
                            try {
                                network.C0.send(new DatagramPacket(T4.K0, T4.K0.length, address, port));
                            } catch (Throwable ignored) {
                            }
                        }
                        Thread.sleep(n < 10 ? 80L : 1000L);
                    }
                } catch (Throwable ignored) {
                }
                return;
            }
        }
    }
}
