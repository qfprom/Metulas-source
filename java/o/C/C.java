package o;

import android.media.AudioTrack;
import java.util.Iterator;
import java.util.concurrent.TimeUnit;

// Several small jobs with one number; a selects the job.
public final /* synthetic */ class C implements Runnable {
    public final /* synthetic */ int a;
    public final /* synthetic */ int b;
    public final /* synthetic */ Object c;

    // Stores target, number and job.
    public /* synthetic */ C(Object target, int value, int action) {
        this.a = action;
        this.c = target;
        this.b = value;
    }

    // 0 and 1 = Bluetooth answers, 2 = browser colours, 3 = media page, 4 and 5 = setup pages,
    // other = playback thread of a voice call.
    @Override
    public final void run() {
        switch (this.a) {
            case 0: { // Bluetooth advertising answered
                H remote = ((E) this.c).a;
                remote.n = false;
                if (!remote.l) {
                    return;
                }
                if (this.b == 1 && remote.m) {
                    remote.m = false;
                    remote.c();
                } else if (this.b != 3) {
                    remote.c.a(a.f("advertise ", this.b)); // class o/a, not the field a
                }
                return;
            }
            case 1: { // Bluetooth service added
                H remote = ((G) this.c).a;
                if (this.b == 0) {
                    remote.f();
                } else if (remote.l) {
                    remote.c.a(a.f("service ", this.b));
                }
                return;
            }
            case 2: { // background of all browser tabs; local pages use the given colour, others white
                Iterator tabs = ((f0) this.c).i.iterator();
                while (tabs.hasNext()) {
                    c0 tab = (c0) tabs.next();
                    if (tab.a == null) {
                        continue;
                    }
                    tab.a.setBackgroundColor(f0.k(tab.b) ? this.b : -1);
                    if (f0.k(tab.b)) {
                        tab.a.evaluateJavascript("if(window.loadMyStuff)loadMyStuff();", null);
                    }
                }
                return;
            }
            case 3:
                ((n1) this.c).j(this.b);
                return;
            case 4:
                ((J2) this.c).a.f(this.b);
                return;
            case 5: {
                P2 setup = (P2) this.c;
                setup.a.Y0.g("sv_select.ogg");
                setup.g(this.b);
                return;
            }
            default: {
                T4 call = (T4) this.c;
                int session = this.b;
                while (call.L && call.M && call.R == session) {
                    try {
                        byte[] data = (byte[]) call.v0.poll(200L, TimeUnit.MILLISECONDS);
                        if (data == null || data.length < 2) {
                            continue;
                        }
                        int rate = call.t0;
                        if (rate == 16000) {
                            data = T4.o(data.length, data);
                        } else if (rate != 48000) {
                            data = T4.B0(data.length, data);
                        }
                        float gain = call.u0;
                        if (gain <= 0.005f) {
                            continue;
                        }
                        if (Math.abs(gain - 1.0f) > 0.02f) {
                            byte[] scaled = new byte[data.length];
                            int samples = data.length / 2;
                            for (int n = 0; n < samples; n++) {
                                int low = n * 2;
                                int high = low + 1;
                                int value = Math.max(-32767, Math.min(32767, Math.round(
                                        (float) (short) ((data[low] & 255) | (data[high] << 8)) * gain)));
                                scaled[low] = (byte) (value & 255);
                                scaled[high] = (byte) ((value >> 8) & 255);
                            }
                            data = scaled;
                        }
                        synchronized (call.r0) {
                            if (!call.M || call.R != session) {
                                return;
                            }
                            AudioTrack track = call.s0;
                            if (track == null || track.getState() != 1) {
                                track = call.j();
                                call.s0 = track;
                            }
                            if (track == null || track.getState() != 1) {
                                continue;
                            }
                            boolean failed;
                            boolean threw = false;
                            try {
                                failed = track.write(data, 0, data.length) < 0;
                            } catch (Throwable e) {
                                failed = true;
                                threw = true;
                            }
                            if (failed) {
                                if (!threw) {
                                    try {
                                        track.pause();
                                        track.flush();
                                        track.stop();
                                        track.release();
                                    } catch (Throwable ignored) {
                                    }
                                    try {
                                        call.s0 = call.j();
                                        continue;
                                    } catch (Throwable ignored) {
                                    }
                                }
                                try {
                                    track.release();
                                } catch (Throwable ignored) {
                                }
                                call.s0 = call.j();
                            }
                        }
                    } catch (InterruptedException e) {
                        return;
                    } catch (Throwable ignored) {
                    }
                }
                return;
            }
        }
    }
}
