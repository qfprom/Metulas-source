package o;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.view.View;

/** Icon view of the phone buttons: a drawable, or a drawn icon for names with "x_". Suggested name: IconView. */
public final class B2 extends View {
    public final String a;     // icon name
    public final Drawable b;   // found drawable, or null
    public final float c;      // size in pixels
    public final Paint d;
    public int e;              // colour
    public final J2 f;         // synthetic: outer object

    // Looks for the drawable "v57_" + name, then "v40_" + name.
    public B2(J2 hud, Context context, String icon, float size) {
        super(context); // the original sets f before this call
        this.f = hud;
        this.d = new Paint(1);
        this.e = 0xfff2f4f7;
        this.c = size * hud.c;
        this.a = icon;
        Drawable found = null;
        for (String prefix : new String[] {"v57_", "v40_"}) {
            int id = this.f.a.getResources().getIdentifier(
                o.a.h(prefix, icon), "drawable", this.f.a.getPackageName());
            if (id == 0) {
                continue;
            }
            try {
                found = this.f.a.getResources().getDrawable(id, null).mutate();
                break;
            } catch (Throwable t) {
                // next prefix
            }
        }
        this.b = found;
        invalidate();
    }

    // Draws the drawable in colour e, or one of the seven line icons; other names give a circle.
    @Override
    public final void onDraw(Canvas canvas) {
        String name = this.a;
        float size = this.c;
        float cx = (float) getWidth() * 0.5f;
        float cy = (float) getHeight() * 0.5f;
        float r = size * 0.5f;
        if (this.b != null) {
            this.b.setTint(this.e);
            this.b.setBounds(Math.round(cx - r), Math.round(cy - r), Math.round(cx + r), Math.round(cy + r));
            this.b.draw(canvas);
            return;
        }
        Paint paint = this.d;
        paint.setColor(this.e);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(size * 0.095f);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        Path path = new Path();
        switch (name) {
            case "x_back":
                path.moveTo(0.28f * r + cx, cy - 0.62f * r);
                path.lineTo(cx - r * 0.36f, cy);
                path.lineTo(0.28f * r + cx, cy + 0.62f * r);
                canvas.drawPath(path, paint);
                return;
            case "x_down":
            case "x_up": {
                float way = name.equals("x_up") ? 1.0f : -1.0f;
                float ends = 0.28f * (way * r) + cy;
                path.moveTo(cx - 0.6f * r, ends);
                path.lineTo(cx, cy - way * r * 0.32f);
                path.lineTo(cx + 0.6f * r, ends);
                canvas.drawPath(path, paint);
                return;
            }
            case "x_flip":
                canvas.drawArc(new RectF(cx - 0.75f * r, cy - 0.75f * r, cx + 0.75f * r, cy + 0.75f * r),
                    200.0f, 130.0f, false, paint);
                canvas.drawArc(new RectF(cx - 0.75f * r, cy - 0.75f * r, cx + 0.75f * r, cy + 0.75f * r),
                    20.0f, 130.0f, false, paint);
                path.moveTo(cx + 0.72f * r, cy - 0.82f * r);
                path.lineTo(cx + 0.68f * r, cy - 0.34f * r);
                path.lineTo(cx + 0.22f * r, cy - r * 0.42f);
                path.moveTo(cx - 0.72f * r, cy + 0.82f * r);
                path.lineTo(cx - 0.68f * r, cy + 0.34f * r);
                path.lineTo(cx - 0.22f * r, cy + r * 0.42f);
                canvas.drawPath(path, paint);
                return;
            case "x_pad":
                canvas.drawRoundRect(
                    new RectF(cx - 0.95f * r, cy - 0.55f * r, cx + 0.95f * r, cy + 0.6f * r),
                    0.5f * r, 0.5f * r, paint);
                canvas.drawLine(cx - 0.66f * r, cy, cx - 0.22f * r, cy, paint);
                canvas.drawLine(cx - 0.44f * r, cy - 0.22f * r, cx - 0.44f * r, cy + 0.22f * r, paint);
                paint.setStyle(Paint.Style.FILL);
                canvas.drawCircle(0.3f * r + cx, cy + 0.14f * r, r * 0.13f, paint);
                canvas.drawCircle(cx + 0.6f * r, cy - 0.14f * r, r * 0.13f, paint);
                return;
            case "x_recenter":
                canvas.drawCircle(cx, cy, r * 0.52f, paint);
                for (int n = 0; n < 4; n++) {
                    float dx = n == 0 ? 1.0f : n == 1 ? -1.0f : 0.0f;
                    float dy = n == 2 ? 1.0f : n == 3 ? -1.0f : 0.0f;
                    canvas.drawLine(dx * r * 0.52f + cx, dy * r * 0.52f + cy,
                        dx * r * 0.92f + cx, dy * r * 0.92f + cy, paint);
                }
                paint.setStyle(Paint.Style.FILL);
                canvas.drawCircle(cx, cy, r * 0.17f, paint);
                return;
            case "x_touch":
                paint.setStyle(Paint.Style.FILL);
                canvas.drawCircle(cx, cy, r * 0.3f, paint);
                paint.setStyle(Paint.Style.STROKE);
                canvas.drawCircle(cx, cy, r * 0.62f, paint);
                paint.setAlpha(110);
                canvas.drawCircle(cx, cy, r * 0.95f, paint);
                return;
            default:
                canvas.drawCircle(cx, cy, r * 0.6f, paint);
        }
    }
}
