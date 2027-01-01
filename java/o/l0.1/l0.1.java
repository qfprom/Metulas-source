package o;

import android.media.AudioRecord;
import android.media.MediaCodec;
import android.media.MediaMuxer;
import android.os.SystemClock;
import java.nio.ByteBuffer;

// Video recorder threads: 0 = video encoder to muxer, other = microphone encoder to muxer. Suggested name: RecorderLoop.
// The class name is o.l0; the folder has the suffix .1 because Windows ignores the letter case.
public final class l0 implements Runnable {
    public final int a;
    public final o0 b;

    // Stores the values.
    public l0(o0 oo0, int n) {
        this.a = n;
        this.b = oo0;
    }

    // Runs the action that field a selects.
    public final void run() {
        switch (this.a) {
            case 0: {
                this.b.getClass();
                MediaCodec.BufferInfo bufferInfo = new MediaCodec.BufferInfo();
                long time = 0L;
                while (true) {
                    int dequeueOutputBuffer;
                    block1: {
                        block2: {
                            try {
                                dequeueOutputBuffer = this.b.c.dequeueOutputBuffer(bufferInfo, 20000L);
                                if (dequeueOutputBuffer != -2) {
                                    if (dequeueOutputBuffer < 0) {
                                        break block2;
                                    }
                                    break block1;
                                }
                            } catch (Exception ignored) {
                                break;
                            }
                            Object obj = this.b.g;
                            synchronized (obj) {
                                MediaMuxer mediaMuxer = this.b.f;
                                if (mediaMuxer == null || this.b.i >= 0) {
                                    continue;
                                }
                                this.b.i = mediaMuxer.addTrack(this.b.c.getOutputFormat());
                                time = System.currentTimeMillis();
                                this.b.d();
                                continue;
                            }
                        }
                        if (dequeueOutputBuffer != -1 || !this.b.p || this.b.h && SystemClock.uptimeMillis() - this.b.q <= 1500L) {
                            continue;
                        }
                        break;
                    }
                    Object obj2 = this.b.g;
                    synchronized (obj2) {
                        if (!this.b.h && this.b.i >= 0 && this.b.k && System.currentTimeMillis() - time > 450L) {
                            this.b.k = false;
                            this.b.d();
                        }
                        ByteBuffer outputBuffer = this.b.c.getOutputBuffer(dequeueOutputBuffer);
                        if (outputBuffer != null && (bufferInfo.flags & 2) == 0 && bufferInfo.size > 0 && this.b.h && this.b.f != null) {
                            outputBuffer.position(bufferInfo.offset);
                            outputBuffer.limit(bufferInfo.offset + bufferInfo.size);
                            this.b.f.writeSampleData(this.b.i, outputBuffer, bufferInfo);
                        }
                    }
                    this.b.c.releaseOutputBuffer(dequeueOutputBuffer, false);
                    if ((bufferInfo.flags & 4) != 0) {
                        break;
                    }
                }
                Thread thread = this.b.o;
                if (thread != null) {
                    try {
                        thread.join(450L);
                    } catch (Throwable ignored) {
                    }
                    this.b.o = null;
                }
                this.b.b(this.b.h);
                return;
            }
            default: {
                MediaCodec mediaCodec = this.b.d;
                AudioRecord audioRecord = this.b.e;
                if (mediaCodec != null && audioRecord != null) {
                    byte[] bytes = new byte[4096];
                    MediaCodec.BufferInfo bufferInfo2 = new MediaCodec.BufferInfo();
                    long time2 = System.nanoTime() / 1000L;
                    block4: while (!this.b.p) {
                        try {
                            int read = audioRecord.read(bytes, 0, 4096);
                            if (read > 0) {
                                int dequeueInputBuffer = mediaCodec.dequeueInputBuffer(10000L);
                                if (dequeueInputBuffer >= 0) {
                                    ByteBuffer inputBuffer = mediaCodec.getInputBuffer(dequeueInputBuffer);
                                    if (inputBuffer != null) {
                                        inputBuffer.clear();
                                        int n = Math.min(read, inputBuffer.remaining());
                                        inputBuffer.put(bytes, 0, n);
                                        mediaCodec.queueInputBuffer(dequeueInputBuffer, 0, n, Math.max(0L, System.nanoTime() / 1000L - time2), 0);
                                    }
                                }
                            }
                            while (true) {
                                int dequeueOutputBuffer2 = mediaCodec.dequeueOutputBuffer(bufferInfo2, 0L);
                                if (dequeueOutputBuffer2 == -2) {
                                    Object obj3 = this.b.g;
                                    synchronized (obj3) {
                                        if (this.b.f != null && this.b.j < 0 && !this.b.h) {
                                            this.b.j = this.b.f.addTrack(mediaCodec.getOutputFormat());
                                            this.b.d();
                                        }
                                    }
                                } else {
                                    if (dequeueOutputBuffer2 < 0) {
                                        continue block4;
                                    }
                                    ByteBuffer outputBuffer2 = mediaCodec.getOutputBuffer(dequeueOutputBuffer2);
                                    if (outputBuffer2 != null && (bufferInfo2.flags & 2) == 0 && bufferInfo2.size > 0) {
                                        Object obj4 = this.b.g;
                                        synchronized (obj4) {
                                            if (this.b.h && this.b.j >= 0 && this.b.f != null) {
                                                outputBuffer2.position(bufferInfo2.offset);
                                                outputBuffer2.limit(bufferInfo2.offset + bufferInfo2.size);
                                                this.b.f.writeSampleData(this.b.j, outputBuffer2, bufferInfo2);
                                            }
                                        }
                                    }
                                    mediaCodec.releaseOutputBuffer(dequeueOutputBuffer2, false);
                                }
                            }
                        } catch (Throwable ignored) {
                            break;
                        }
                    }
                    try {
                        audioRecord.stop();
                    } catch (Throwable ignored) {
                    }
                }
                return;
            }
        }
    }
}
