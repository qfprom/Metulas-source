package o;

import android.os.Bundle;
import android.speech.RecognitionListener;
import java.util.ArrayList;

// Decompiled from o/x4.1 (the folder suffix only keeps class names apart). Names are the obfuscated ones.
// Speech recognition events for voice commands.
public final class x4 implements RecognitionListener {
    public final J4 a;

    // Keeps the values for run().
    public x4(J4 shell) {
        this.a = shell;
    }

    // Not used.
    public final void onBeginningOfSpeech() {
    }

    // Not used.
    public final void onBufferReceived(byte[] bytes) {
    }

    // Listening ends.
    public final void onEndOfSpeech() {
        this.a.W6 = false;
        J4 shell = this.a;
        shell.R4(shell.N3);
    }

    // Shows the error text.
    public final void onError(int n) {
        String text;
        this.a.W6 = false;
        this.a.getClass();
        this.a.getClass();
        if (n == 7) {
            text = "Didn\'t catch that \u2014 try again";
        } else {
            if (n == 6) {
                text = "No speech detected";
            } else {
                if (n == 3) {
                    text = "Microphone busy";
                } else {
                    if (n == 2) {
                        text = "Voice needs network or on-device speech";
                    } else {
                        text = a.g("Voice recognition unavailable (", n, ")");
                    }
                }
            }
        }
        this.a.a4 = text;
        J4 shell = this.a;
        shell.R4(shell.N3);
    }

    // Not used.
    public final void onEvent(int n, Bundle bundle) {
    }

    // Shows the text so far.
    public final void onPartialResults(Bundle bundle) {
        ArrayList arrayList;
        if (bundle == null) {
            arrayList = null;
        } else {
            arrayList = bundle.getStringArrayList("results_recognition");
        }
        if (arrayList != null && !arrayList.isEmpty()) {
            String text = ((String)arrayList.get(0)).trim();
            if (!text.isEmpty()) {
                this.a.getClass();
                this.a.a4 = a.i("Voice: \"", text, "\"");
                J4 shell = this.a;
                shell.R4(shell.N3);
            }
        }
    }

    // Listening starts.
    public final void onReadyForSpeech(Bundle bundle) {
        this.a.W6 = true;
        this.a.getClass();
        this.a.U6("Voice Commands: Listening\u2026 say \"open browser\", \"take photo\", etc.");
        J4 shell = this.a;
        shell.R4(shell.N3);
    }

    // Runs the command (W3, job 4).
    public final void onResults(Bundle bundle) {
        ArrayList arrayList;
        this.a.W6 = false;
        this.a.getClass();
        this.a.getClass();
        if (bundle == null) {
            arrayList = null;
        } else {
            arrayList = bundle.getStringArrayList("results_recognition");
        }
        if (arrayList != null && !arrayList.isEmpty()) {
            String text = ((String)arrayList.get(0)).trim();
            J4 shell = this.a;
            shell.P5(new W3(this, text, 4));
        }
        J4 shell2 = this.a;
        shell2.R4(shell2.N3);
    }

    // Computes a level; the result is not used.
    public final void onRmsChanged(float f) {
        Math.max(0.0f, Math.min(1.0f, ((f + 2.0f) / 12.0f)));
        this.a.getClass();
    }
}
