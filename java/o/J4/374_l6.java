// FRAGMENT
// Shuts the menu down: receivers, sounds, party, browser window and speech. leaveParty also leaves the running party.
// Suggested name: shutdown
public final void l6(boolean leaveParty) {
    if (J4.Z9 == this) {
        J4.Z9 = null;
    }
    try {
        this.X0.unregisterReceiver(this.d4);
    } catch (Exception error) {
        // ignored
    }
    L2 power = this.h5;
    power.getClass();
    try {
        this.X0.unregisterReceiver(power.m);
    } catch (Throwable error) {
        // ignored
    }
    MediaPlayer powerPlayer = power.j;
    if (powerPlayer != null) {
        powerPlayer.release();
        power.j = null;
    }
    s1 guardian = this.i5;
    guardian.s(false);
    guardian.D();
    MediaPlayer guardianPlayer = guardian.v;
    if (guardianPlayer != null) {
        guardianPlayer.release();
        guardian.v = null;
    }
    try {
        this.X0.unregisterReceiver(this.g4);
    } catch (Exception error) {
        // ignored
    }
    try {
        this.X0.unregisterReceiver(this.h4);
    } catch (Exception error) {
        // ignored
    }
    this.T4 = false;
    Object lock = this.L4;
    synchronized (lock) {
        this.L4.notifyAll();
    }
    if (leaveParty) {
        T4 social = this.d1;
        if (social != null && (social.M || this.d1.q != null || this.d1.s != null)) {
            try {
                this.d1.p();
            } catch (Throwable error) {
                // ignored
            }
        }
    }
    PartyService.i = false;
    PartyService.h = null;
    this.Y0.b.release();
    e ambience = this.d5;
    ambience.d = false;
    ambience.b.interrupt();
    v0 battery = this.W3;
    if (battery != null) {
        battery.e();
    }
    if (this.l4 != null) {
        try {
            this.l4.a();
        } catch (Throwable error) {
            // ignored
        }
        this.l4 = null;
    }
    this.K5 = false;
    this.Y5 = false;
    TextToSpeech speech = this.G5;
    if (speech == null) {
        return;
    }
    try {
        speech.stop();
        this.G5.shutdown();
    } catch (Throwable error) {
        // ignored
    }
    this.G5 = null;
}
