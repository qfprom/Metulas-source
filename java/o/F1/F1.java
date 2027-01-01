package o;

/** Actions on the video player M1 (b = MediaPlayer, c = playing, e = ready). a = case, b = M1. */
public final class F1 implements Runnable {
    public final int a;
    public final M1 b;

    public F1(M1 player, int which) {
        this.a = which;
        this.b = player;
    }

    // Case 0: play or pause. Case 1: releases the player.
    @Override
    public final void run() {
        M1 video = this.b;
        if (this.a == 0) {
            if (video.b == null || !video.e) {
                return;
            }
            if (video.b.isPlaying()) {
                video.b.pause();
                video.c = false;
            } else {
                video.b.start();
                video.c = true;
            }
            return;
        }
        try {
            if (video.b != null) {
                video.b.release();
            }
        } catch (Exception ignored) {
        }
        video.b = null;
    }
}
