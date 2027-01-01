// FRAGMENT
// Draws one slider row (label, value text, slider, divider line) and returns the next y. Suggested name: drawSliderRow.
// The type chooses value, icon and handler: world_scale, haptics, fov, balance, volume, guard_sens; anything else is the brightness.
public final float W6(Canvas canvas, String hitId, float y, float left, float right, String label, String type) {
    float labelY = y + 44.0f;
    this.f8(canvas, label, left, labelY, 27.0f, this.f, this.z1, Paint.Align.LEFT, 0.0f);
    RectF sliderRect = new RectF(left, y + 66.0f, right, y + 130.0f);
    type.getClass();
    SharedPreferences prefs = this.a1;
    switch (type) {
        case "guard_sens": {
            float sensitivity = prefs.getFloat("guard_sens", 1.0f);
            this.f8(canvas, sensitivity < 0.95f ? "Low" : sensitivity > 1.05f ? "High" : "Default", right, labelY, 21.0f, this.h, this.A1, Paint.Align.RIGHT, 0.0f);
            float value = Math.max(0.0f, Math.min(1.0f, sensitivity < 1.0f ? (sensitivity - 0.7f) / 0.6f : (sensitivity - 1.0f) / 1.6f + 0.5f));
            this.F6(canvas, hitId, sliderRect, "guardian_filled_24", value, new p3(this, 18));
            break;
        }
        case "volume": {
            float volume = this.o8();
            this.F6(canvas, hitId, sliderRect, volume < 0.01f ? "volume_off_filled_24" : "volume_on_filled_24", volume, new p3(this, 3));
            break;
        }
        case "balance": {
            float balance = Math.max(-1.0f, Math.min(1.0f, prefs.getFloat("audio_balance", 0.0f)));
            String balanceText;
            if (Math.abs(balance) < 0.06f) {
                balanceText = "Center";
            } else {
                balanceText = a.g(balance >= 0.0f ? "Right " : "Left ", balance >= 0.0f ? Math.round(balance * 100.0f) : Math.round(-balance * 100.0f), "%");
            }
            this.f8(canvas, balanceText, right, labelY, 21.0f, this.h, this.A1, Paint.Align.RIGHT, 0.0f);
            this.F6(canvas, hitId, sliderRect, "volume_on_filled_24", (1.0f + balance) * 0.5f, new p3(this, 19));
            break;
        }
        case "fov": {
            String runningApp = this.U2;
            float fov = this.i3(runningApp == null ? this.v2 : runningApp);
            this.f8(canvas, a.e(Math.round(fov * 100.0f), "%"), right, labelY, 21.0f, this.h, this.A1, Paint.Align.RIGHT, 0.0f);
            this.F6(canvas, hitId, sliderRect, "display_mode_filled_24", (fov - 0.6f) / 0.9f, new p3(this, 7));
            break;
        }
        case "haptics":
            this.F6(canvas, hitId, sliderRect, "vibration_filled_24", prefs.getFloat("haptics", 1.0f), new p3(this, 17));
            break;
        case "world_scale": {
            String runningApp = this.U2;
            float worldScale = this.n3(runningApp == null ? this.v2 : runningApp);
            this.f8(canvas, a.e(Math.round(worldScale * 100.0f), "%"), right, labelY, 21.0f, this.h, this.A1, Paint.Align.RIGHT, 0.0f);
            float value = Math.max(0.0f, Math.min(1.0f, (worldScale - 0.5f) / 1.5f));
            this.F6(canvas, hitId, sliderRect, "eye_tracking_on_filled_24", value, new p3(this, 20));
            break;
        }
        default:
            this.F6(canvas, hitId, sliderRect, "screen_brightness_on_filled_24", this.N3(), new p3(this, 9));
            break;
    }
    Paint paint = this.w1;
    paint.setColor(this.k);
    float bottom = y + 160.0f;
    canvas.drawRect(left, y + 159.0f, right, bottom, paint);
    return bottom;
}
