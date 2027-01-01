package o;

import android.content.SharedPreferences;
import android.media.AudioManager;
import com.stormwiwormpi.metulas.CaptureService;
import java.nio.ByteBuffer;

/** Threads of the screen recorder. a = case, b = CaptureService (c video encoder, d audio encoder). */
public final class p0 implements Runnable {
    public final int a;
    public final CaptureService b;

    public p0(CaptureService service, int which) {
        this.a = which;
        this.b = service;
    }

    // Case 0: writes the video encoder output, case 1: writes the audio encoder output, case 2: mixes the sound.
    @Override
    public final void run() {
        switch (this.a) {
            case 0:
                this.b.b(this.b.c, true);
                return;
            case 1:
                this.b.b(this.b.d, false);
                return;
            default:
                this.mixAudio();
        }
    }

    // Case 2: adds the mono microphone (i) to the stereo system sound (j), limits to 16 bit and feeds the audio
    // encoder until CaptureService.m is set, then sends the end flag 4. (Not a separate method in the original.)
    private void mixAudio() {
        CaptureService service = this.b;
        short[] system = new short[2048];
        short[] microphone = new short[1024];
        short[] mixed = new short[2048];
        AudioManager audio = (AudioManager) service.getSystemService("audio");
        SharedPreferences preferences = service.getSharedPreferences("v40shell", 0);
        long start = System.nanoTime();
        while (!service.m) {
            int systemCount = service.j != null ? service.j.read(system, 0, 2048) : 0;
            int microphoneCount = service.i != null ? service.i.read(microphone, 0, 1024) : 0;
            if (systemCount <= 0 && microphoneCount <= 0) {
                try {
                    Thread.sleep(5L);
                } catch (InterruptedException ignored) {
                    break;
                }
                continue;
            }
            boolean muted = CaptureService.z || preferences.getBoolean("mic_muted", false)
                    || audio != null && audio.isMicrophoneMute();
            int frames = Math.max(systemCount / 2, microphoneCount);
            if (frames <= 0) {
                continue;
            }
            for (int frame = 0; frame < frames; frame++) {
                int left = frame * 2;
                int right = left + 1;
                int systemLeft = left < systemCount ? system[left] : 0;
                int systemRight = right < systemCount ? system[right] : 0;
                int voice = !muted && frame < microphoneCount ? microphone[frame] : 0;
                mixed[left] = (short) Math.max(-32768, Math.min(32767, systemLeft + voice));
                mixed[right] = (short) Math.max(-32768, Math.min(32767, systemRight + voice));
            }
            try {
                int index = service.d.dequeueInputBuffer(10000L);
                if (index >= 0) {
                    ByteBuffer buffer = service.d.getInputBuffer(index);
                    buffer.clear();
                    for (int sample = 0; sample < frames * 2; sample++) {
                        buffer.putShort(mixed[sample]);
                    }
                    service.d.queueInputBuffer(index, 0, frames * 4, (System.nanoTime() - start) / 1000L, 0);
                }
            } catch (Exception ignored) {
                break;
            }
        }
        try {
            int index = service.d.dequeueInputBuffer(10000L);
            if (index >= 0) {
                service.d.queueInputBuffer(index, 0, 0, (System.nanoTime() - start) / 1000L, 4);
            }
        } catch (Exception ignored) {
        }
    }
}
