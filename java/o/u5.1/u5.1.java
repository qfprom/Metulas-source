package o;

import android.os.SystemClock;
import android.util.Log;
import android.webkit.JavascriptInterface;
import com.stormwiwormpi.metulas.MainActivity;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Arrays;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Object the page of the SteamVR menu (v5) calls. Only used by that menu, which the port leaves out; the
 * class is complete here because it is a class of its own. Suggested name: SteamBridge.
 */
public final class u5 {
    public final v5 a;

    // Keeps the owner.
    public u5(v5 owner) {
        this.a = owner;
    }

    // Runs a command with its arguments (JSON list) and returns JSON or null.
    @JavascriptInterface
    public String call(String command, String arguments) {
        try {
            if ("scene".equals(command)) {
                v5.b(this.a, arguments);
                return null;
            }
            JSONArray list = new JSONArray(arguments == null || arguments.isEmpty() ? "[]" : arguments);
            if ("pose".equals(command)) {
                return v5.a(this.a);
            }
            if ("navAt".equals(command)) {
                this.a.b.P5(new G1(this, (float) list.optDouble(0), (float) list.optDouble(1), 2));
                return null;
            }
            if ("beat".equals(command)) {
                this.a.D = list.optInt(0);
                return null;
            }
            if ("grab".equals(command)) {
                float[] grab = new float[14];
                JSONArray values = list.getJSONArray(0);
                for (int n = 0; n < 14; n++) {
                    grab[n] = (float) values.optDouble(n);
                }
                this.a.H = SystemClock.uptimeMillis();
                this.a.I = true;
                if (this.a.j()) {
                    ByteBuffer data = ByteBuffer.allocate(56).order(ByteOrder.LITTLE_ENDIAN);
                    for (int n = 0; n < 14; n++) {
                        data.putFloat(grab[n]);
                    }
                    d2.r(31, data.array());
                } else {
                    MainActivity.nativeSteamGrab(grab);
                }
                return null;
            }
            if ("grabEnd".equals(command)) {
                this.a.I = false;
                float[] end;
                if (this.a.j()) {
                    int number = list.optInt(0);
                    synchronized (this.a.A) {
                        end = Math.round(this.a.A[0]) == number ? Arrays.copyOfRange(this.a.A, 1, 9) : null;
                    }
                } else {
                    end = MainActivity.nativeSteamGrabEnd(list.optInt(0));
                }
                if (end == null) {
                    return null;
                }
                Log.i("SteamUi", "window carried " + (SystemClock.uptimeMillis() - this.a.H) + " ms, "
                    + ((int) end[7]) + " frames");
                JSONArray place = new JSONArray();
                for (int n = 0; n < 7; n++) {
                    place.put((double) end[n]);
                }
                return place.toString();
            }
            if ("ready".equals(command)) {
                this.a.h = true;
                this.a.c.m();
                Log.i("SteamUi", "ready after " + (SystemClock.uptimeMillis() - this.a.i) + " ms");
                return null;
            }
            Object result = this.a.c.a(command, list);
            if (result == null) {
                return null;
            }
            if (result instanceof String) {
                return JSONObject.quote((String) result).replace("</", "<\\/");
            }
            return result.toString();
        } catch (Throwable t) {
            Log.e("SteamUi", command + " " + arguments, t);
            return null;
        }
    }
}
