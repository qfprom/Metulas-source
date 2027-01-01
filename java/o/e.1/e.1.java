package o;

import android.app.Activity;
import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;
import android.media.MediaCodec;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.util.Log;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.ShortBuffer;

// Plays the environment sound in a loop with fades and direction. Suggested name: AmbientPlayer.
public final class e implements Runnable {
    public final Activity a;
    public final Thread b;
    public volatile String c; // wanted path
    public volatile boolean d; // thread runs
    public volatile float e; // head direction in radians
    public volatile boolean f; // mono
    public volatile float g; // balance, -1 to 1
    public MediaExtractor h;
    public MediaCodec i;
    public AudioTrack j;
    public String k; // open path
    public int l; // channels
    public int m; // sample rate
    public float n; // current volume
    public short[] o; // output buffer

    // Starts the thread "metulas-ambient".
    public e(Activity activity) {
        this.d = true;
        this.g = 0.0f;
        this.l = 2;
        this.m = 48000;
        this.o = new short[0];
        this.a = activity;
        Thread thread = new Thread(this, "metulas-ambient");
        this.b = thread;
        thread.start();
    }

    // Stops and frees track, codec and extractor. Suggested name: close.
    public final void a() {
        try {
            AudioTrack audioTrack = this.j;
            if (audioTrack != null) {
                audioTrack.pause();
                this.j.flush();
                this.j.release();
            }
        } catch (Exception caught) {
        }
        try {
            MediaCodec mediaCodec = this.i;
            if (mediaCodec != null) {
                mediaCodec.stop();
                this.i.release();
            }
        } catch (Exception caught) {
        }
        try {
            MediaExtractor mediaExtractor = this.h;
            if (mediaExtractor != null) {
                mediaExtractor.release();
            }
        } catch (Exception caught) {
        }
        this.j = null;
        this.i = null;
        this.h = null;
        this.k = null;
        this.n = 0.0f;
    }

    // Opens a file ("/...") or an asset and starts codec and track. Suggested name: open.
    public final void b(String path) throws java.io.IOException {
        this.k = path;
        this.n = 0.0f;
        if (!path.startsWith("/")) {
            MediaExtractor mediaExtractor = new MediaExtractor();
            this.h = mediaExtractor;
            mediaExtractor.setDataSource(z5.g(this.a, path));
        } else {
            MediaExtractor mediaExtractor2 = new MediaExtractor();
            this.h = mediaExtractor2;
            mediaExtractor2.setDataSource(path);
        }
        int i = 0;
        L10: {
            for (; i < this.h.getTrackCount(); i++) {
                String mime = this.h.getTrackFormat(i).getString("mime");
                if (mime != null && mime.startsWith("audio/")) {
                    break L10;
                }
            }
            i = -1;
        }
        if (i < 0) {
            this.a();
            return;
        }
        this.h.selectTrack(i);
        MediaFormat trackFormat = this.h.getTrackFormat(i);
        this.l = trackFormat.getInteger("channel-count");
        this.m = trackFormat.getInteger("sample-rate");
        MediaCodec createDecoderByType = MediaCodec.createDecoderByType(trackFormat.getString("mime"));
        this.i = createDecoderByType;
        createDecoderByType.configure(trackFormat, null, null, 0);
        this.i.start();
        int minBufferSize = AudioTrack.getMinBufferSize(this.m, 12, 2);
        if (minBufferSize <= 0) {
            this.a();
            return;
        }
        AudioTrack build = new AudioTrack.Builder().setAudioAttributes(new AudioAttributes.Builder().setUsage(1).setContentType(2).build()).setAudioFormat(new AudioFormat.Builder().setSampleRate(this.m).setEncoding(2).setChannelMask(12).build()).setBufferSizeInBytes(Math.max(minBufferSize * 2, 16384)).setTransferMode(1).build();
        this.j = build;
        if (build.getState() == 1) {
            this.j.play();
            return;
        }
        this.a();
    }

    // Decodes one buffer, mixes it to stereo (4 channels are first order ambisonics turned by e), fades to the volume and plays it. Suggested name: pump.
    public final void c(float targetVolume) {
        int dequeueInputBuffer = this.i.dequeueInputBuffer(4000L);
        if (dequeueInputBuffer >= 0) {
            ByteBuffer inputBuffer = this.i.getInputBuffer(dequeueInputBuffer);
            int readSampleData = this.h.readSampleData(inputBuffer, 0);
            if (readSampleData < 0) {
                this.h.seekTo(0L, 2);
                readSampleData = this.h.readSampleData(inputBuffer, 0);
            }
            MediaCodec mediaCodec = this.i;
            if (readSampleData >= 0) {
                mediaCodec.queueInputBuffer(dequeueInputBuffer, 0, readSampleData, this.h.getSampleTime(), 0);
                this.h.advance();
            } else {
                mediaCodec.queueInputBuffer(dequeueInputBuffer, 0, 0, 0L, 0);
            }
        }
        MediaCodec.BufferInfo bufferInfo = new MediaCodec.BufferInfo();
        int dequeueOutputBuffer = this.i.dequeueOutputBuffer(bufferInfo, 4000L);
        if (dequeueOutputBuffer == -2) {
            this.l = this.i.getOutputFormat().getInteger("channel-count");
            return;
        }
        if (dequeueOutputBuffer < 0) {
            return;
        }
        ShortBuffer asShortBuffer = this.i.getOutputBuffer(dequeueOutputBuffer).order(ByteOrder.nativeOrder()).asShortBuffer();
        int n = Math.max(1, this.l);
        int n2 = bufferInfo.size / 2 / n;
        int n3 = n2 * 2;
        if (this.o.length < n3) {
            this.o = new short[n3];
        }
        double d = (double) this.e;
        double d2 = d + 1.5707963267948966;
        float f = (float) Math.cos(d2);
        float f2 = (float) Math.sin(d2);
        double d3 = d - 1.5707963267948966;
        float f3 = (float) Math.cos(d3);
        float f4 = (float) Math.sin(d3);
        float f5 = 1.0f / ((float) this.m * 0.25f);
        int position = asShortBuffer.position();
        int n4 = 0;
        while (n4 < n2) {
            float f6 = this.n;
            this.n = Math.max(-f5, Math.min(f5, targetVolume - f6)) + f6;
            float f8;
            float f7;
            if (n < 4) {
                f7 = (float) asShortBuffer.get(position);
                f8 = n < 2 ? f7 : (float) asShortBuffer.get(position + 1);
            } else {
                float f9 = (float) asShortBuffer.get(position);
                float f10 = (float) asShortBuffer.get(position + 1);
                float f11 = (float) asShortBuffer.get(position + 3);
                f7 = (f10 * f2 + (f11 * f + f9)) * 0.5f;
                f8 = (f10 * f4 + (f11 * f3 + f9)) * 0.5f;
            }
            if (this.f) {
                f7 = (f7 + f8) * 0.5f;
                f8 = f7;
            }
            float f12 = this.g;
            if (f12 < -0.01f) {
                f8 *= f12 + 1.0f;
            } else if (f12 > 0.01f) {
                f7 *= 1.0f - f12;
            }
            int n5 = n4 * 2;
            this.o[n5] = (short) (int) Math.max(-32768.0f, Math.min(32767.0f, this.n * f7));
            this.o[n5 + 1] = (short) (int) Math.max(-32768.0f, Math.min(32767.0f, f8 * this.n));
            n4++;
            position += n;
        }
        this.i.releaseOutputBuffer(dequeueOutputBuffer, false);
        if (n2 <= 0) {
            return;
        }
        AudioTrack audioTrack = this.j;
        if (audioTrack == null || audioTrack.write(this.o, 0, n3) >= 0) {
            return;
        }
        this.a();
    }

    // Sets the wanted sound, null = none. Suggested name: setSound.
    public final void d(String path) {
        this.c = path;
    }

    // Thread: fades out the old sound, opens the new one, plays at 0.7.
    public final void run() {
        while (this.d) {
            try {
                try {
                    String text = this.c;
                    boolean flag = text != null && text.equals(this.k);
                    if (this.i == null) {
                        if (text == null) {
                            Thread.sleep(120L);
                        } else {
                            this.b(text);
                            if (this.i == null) {
                                Thread.sleep(500L);
                            }
                        }
                    } else if (flag || !(this.n <= 0.001f)) {
                        this.c(flag ? 0.7f : 0.0f);
                    } else {
                        this.a();
                    }
                } catch (InterruptedException caught) {
                    break;
                }
            } catch (Exception e) {
                Log.w("Metulas", "environment sound", e);
                this.a();
                try {
                    Thread.sleep(1000L);
                } catch (InterruptedException caught) {
                    break;
                }
            }
        }
        this.a();
    }
}
