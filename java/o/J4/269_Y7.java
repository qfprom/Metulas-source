// FRAGMENT
// Draws a toggle switch at the right end of a settings row and adds its hit area (animated in v57, plain otherwise).
// Suggested name: drawToggle
public final void Y7(Canvas canvas, String hitId, float rightX, float rowTop, boolean on, Runnable toggle) {
    Paint paint = this.w1;
    int surface;
    RectF rect;
    if (this.C4()) {
        float target = on ? 1.0f : 0.0f;
        HashMap knobPos = this.P2;
        Float stored = (Float) knobPos.get(hitId);
        float shown = stored == null ? target : stored.floatValue();
        knobPos.put(hitId, Float.valueOf(shown));
        this.Q2.put(hitId, Float.valueOf(target));
        float eased = J4.h3(shown);
        float pressScale = this.T5(this.N3, hitId);
        float hoverAmt = this.Z3(this.N3, hitId);
        RectF baseRect = new RectF(rightX - 92.0f, 24.0f + rowTop, rightX, rowTop + 70.0f);
        RectF trackRect = J4.D6(baseRect, pressScale);
        float trackR = trackRect.height() / 2.0f;
        this.z6(canvas, trackRect.left, trackRect.top, trackRect.right, trackRect.bottom, trackR, J4.K4(eased, this.q, this.i));
        if (hoverAmt > 0.01f) {
            float left = trackRect.left;
            float top = trackRect.top;
            float right = trackRect.right;
            float bottom = trackRect.bottom;
            this.z6(canvas, left, top, right, bottom, trackR, J4.C6(0x1CFFFFFF, hoverAmt));
        }
        float knobX = (trackRect.width() - trackR * 2.0f) * eased + (trackRect.left + trackR);
        paint.setColor(0xFFFFFFFF);
        canvas.drawCircle(knobX, trackRect.centerY(), hoverAmt * 1.8f + (trackR - 4.5f), paint);
        if (eased > 0.3f) {
            float checkAmt = Math.min(1.0f, (eased - 0.3f) / 0.7f);
            float cy = trackRect.centerY();
            this.M1(canvas, "check_alt_filled_24", knobX, cy, checkAmt * 20.0f, J4.C6(this.i, checkAmt));
        }
        surface = this.N3;
        rect = new RectF(baseRect.left - 20.0f, rowTop, baseRect.right, rowTop + 96.0f);
    } else {
        RectF oldRect = new RectF(rightX - 84.0f, 28.0f + rowTop, rightX, 68.0f + rowTop);
        float left2 = oldRect.left;
        float top2 = oldRect.top;
        float right2 = oldRect.right;
        float bottom2 = oldRect.bottom;
        int fill = on ? this.i : this.q;
        this.z6(canvas, left2, top2, right2, bottom2, 20.0f, fill);
        paint.setColor(0xFFFFFFFF);
        float cx = on ? oldRect.right - 20.0f : oldRect.left + 20.0f;
        float cy2 = oldRect.centerY();
        float radius = this.a4(hitId) ? 17.0f : 15.0f;
        canvas.drawCircle(cx, cy2, radius, paint);
        surface = this.N3;
        rect = new RectF(oldRect.left - 20.0f, rowTop, oldRect.right, rowTop + 96.0f);
    }
    e3 action = new e3(3, toggle, this);
    this.i6(surface, hitId, rect, action);
}
