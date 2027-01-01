// FRAGMENT
// Speaks a text through the screen reader, if it is on. The same text is not repeated within 1200 ms.
// Suggested name: speak
public final void c7(String text) {
    if (text == null || text.trim().isEmpty() || !this.a1.getBoolean("screen_reader", false)) {
        return;
    }
    long now = SystemClock.uptimeMillis();
    if (!text.equals(this.I5) || now - this.J5 >= 1200L) {
        this.I5 = text;
        this.J5 = now;
        this.X0.runOnUiThread(new b2(4, text, this));
        return;
    }
}
