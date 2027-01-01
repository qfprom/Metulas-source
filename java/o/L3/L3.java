package o;

import android.speech.tts.TextToSpeech;

/**
 * Starts the screen reader voice and says the first text. Suggested name: SpeechInit. a=menu, b=text.
 * Name conflict: a. without "this." is the class o.a, not the field.
 */
public final class L3 implements TextToSpeech.OnInitListener {
    public final J4 a;
    public final String b;

    // Stores the captured values.
    public L3(J4 menu, String text) {
        this.a = menu;
        this.b = text;
    }

    // Sets the speed (0.78, 1.0 or 1.35) and speaks the text. Suggested name: onInit.
    public final void onInit(int status) {
        J4 menu = this.a;
        String text = this.b;
        if (status == 0) {
            menu.H5 = true;
            float rate = (new float[]{0.78f, 1.0f, 1.35f})[a.b(menu.a1, "sr_speed", 1, 2, 0)];
            try {
                menu.G5.setSpeechRate(rate);
                menu.G5.speak(text, 0, null, "sr");
                return;
            } catch (Throwable ignored) {
            }
        } else {
            menu.getClass();
        }
    }
}
