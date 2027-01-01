package o;

import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Path;
import android.graphics.RectF;
import java.util.List;

/** Small shared code pieces that the optimizer pulled out of other methods. Suggested name: Outlined. */
public abstract class a {
    // p0 * p1 + p2 + p3. Suggested name: mulAddAdd.
    public static float a(float p0, float p1, float p2, float p3) {
        return p0 * p1 + p2 + p3;
    }

    // Reads an int setting with default p2, at most max and then at least min. Suggested name: prefInt.
    public static int b(SharedPreferences prefs, String key, int def, int max, int min) {
        return Math.max(min, Math.min(max, prefs.getInt(key, def)));
    }

    // Saves the canvas, clips it to a rectangle and returns the list size. Suggested name: clipAndSize.
    public static int c(List list, Canvas canvas, RectF clip) {
        int size = list.size();
        canvas.save();
        canvas.clipRect(clip);
        return size;
    }

    // Saves the canvas and returns a new, empty path. Suggested name: saveAndPath.
    public static Path d(Canvas canvas) {
        canvas.save();
        return new Path();
    }

    // number + text. Suggested name: join.
    public static String e(int p0, String p1) {
        StringBuilder text = new StringBuilder();
        text.append(p0);
        text.append(p1);
        return text.toString();
    }

    // text + number. Suggested name: join.
    public static String f(String p0, int p1) {
        StringBuilder text = new StringBuilder(p0);
        text.append(p1);
        return text.toString();
    }

    // text + number + text. Suggested name: join.
    public static String g(String p0, int p1, String p2) {
        StringBuilder text = new StringBuilder(p0);
        text.append(p1);
        text.append(p2);
        return text.toString();
    }

    // text + text; p0 may be null (gives "null"). Suggested name: join.
    public static String h(String p0, String p1) {
        StringBuilder text = new StringBuilder();
        text.append(p0);
        text.append(p1);
        return text.toString();
    }

    // text + text + text; p0 must not be null. Suggested name: join.
    public static String i(String p0, String p1, String p2) {
        StringBuilder text = new StringBuilder(p0);
        text.append(p1);
        text.append(p2);
        return text.toString();
    }

    // Builder with five joined texts. Suggested name: builder.
    public static StringBuilder j(String p0, String p1, String p2, String p3, String p4) {
        StringBuilder text = new StringBuilder(p0);
        text.append(p1);
        text.append(p2);
        text.append(p3);
        text.append(p4);
        return text;
    }

    // Gives p0 + p1 to J4.U6 (shows a message). Suggested name: say.
    public static void k(String p0, String p1, J4 shell) {
        StringBuilder text = new StringBuilder(p0);
        text.append(p1);
        shell.U6(text.toString());
    }

    // (p0 + p1) * p2 + p3. Suggested name: addMulAdd.
    public static float l(float p0, float p1, float p2, float p3) {
        return (p0 + p1) * p2 + p3;
    }

    // text + text; p0 must not be null. Suggested name: join.
    public static String m(String p0, String p1) {
        StringBuilder text = new StringBuilder(p0);
        text.append(p1);
        return text.toString();
    }

    // text + text + text; p0 may be null. Suggested name: join.
    public static String n(String p0, String p1, String p2) {
        StringBuilder text = new StringBuilder();
        text.append(p0);
        text.append(p1);
        text.append(p2);
        return text.toString();
    }

    // (p0 - p1) * p2 + p3; a smoothing step when p1 == p3. Suggested name: subMulAdd.
    public static float o(float p0, float p1, float p2, float p3) {
        return (p0 - p1) * p2 + p3;
    }

    // p0 / p1 * p2 + p3. Suggested name: divMulAdd.
    public static float p(float p0, float p1, float p2, float p3) {
        return p0 / p1 * p2 + p3;
    }
}
