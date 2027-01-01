package o;

import android.content.SharedPreferences;
import org.json.JSONObject;

/**
 * Changes from the SteamVR settings page. Suggested name: SteamSettingsApply. a=kind, b=Steam settings, c=JSON with the changes.
 * Name conflict: a. without "this." is the class o.a, not the field.
 */
public final class k5 implements Runnable {
    public final int a;
    public final l5 b;
    public final JSONObject c;

    // Stores the captured values.
    public k5(l5 steam, JSONObject changes, int kind) {
        this.a = kind;
        this.b = steam;
        this.c = changes;
    }

    // Kind 0: brightness, refresh rate, supersampling, performance graph, motion smoothing. Other: scale and field of view, global or for one app ("vcfg_"
    // keys). Suggested name: run.
    public final void run() {
        switch (this.a) {
            case 0: {
                l5 steam = this.b;
                steam.getClass();
                JSONObject changes = this.c;
                boolean flag = changes.has("user_brightness_value");
                J4 menu = steam.b;
                if (flag) {
                    menu.J6((float) changes.optDouble("user_brightness_value", 1.0));
                }
                if (changes.has("refresh_rate_value")) {
                    menu.n7((float) changes.optDouble("refresh_rate_value", 90.0));
                }
                if (changes.has("supersample_manual_override")) {
                    menu.o7(changes.optBoolean("supersample_manual_override"), -1.0f);
                }
                if (changes.has("supersample_scale_value")) {
                    menu.o7(true, (float) changes.optDouble("supersample_scale_value", 1.0));
                }
                if (changes.has("perf_graph_in_hmd")) {
                    menu.m7("st_perf_overlay", Boolean.valueOf(changes.optBoolean("perf_graph_in_hmd")));
                }
                if (changes.has("motion_smoothing")) {
                    menu.m7("st_motion_smooth", Boolean.valueOf(changes.optBoolean("motion_smoothing")));
                }
                steam.i = 0.0;
                return;
            }
            default: {
                J4 menu2 = this.b.b;
                menu2.getClass();
                JSONObject changes2 = this.c;
                String app = changes2.optString("app", "");
                boolean flag2 = app.isEmpty();
                SharedPreferences prefs = menu2.a1;
                SharedPreferences.Editor editor;
                if (flag2) {
                    editor = prefs.edit();
                    if (changes2.has("worldscale")) {
                        float worldScale = (float) changes2.optDouble("worldscale", 1.0);
                        SharedPreferences.Editor ed = editor.putFloat("world_scale", worldScale);
                        int scaleMode = Math.abs(worldScale - 1.0f) < 0.005f ? 0 : !(worldScale > 2.0f) && !(worldScale < 0.5f) ? 1 : 2;
                        ed.putInt("world_scale_mode", scaleMode);
                    }
                    if (changes2.has("fovscale")) {
                        editor.putFloat("st_fov_scale", (float) changes2.optDouble("fovscale", 100.0) / 100.0f);
                    }
                } else {
                    String prefix = a.i("vcfg_", app, "_");
                    editor = prefs.edit();
                    if (changes2.optBoolean("reset")) {
                        editor.remove(prefix + "res").remove(prefix + "ws").remove(prefix + "wsm").remove(prefix + "fov").remove(prefix + "hz");
                    }
                    if (changes2.has("resolution")) {
                        editor.putFloat(a.h(prefix, "res"), (float) changes2.optInt("resolution", 100) / 100.0f);
                    }
                    if (changes2.optDouble("resolution_override", 0.0) > 0.0) {
                        float ratio = (float) changes2.optDouble("resolution_override") / 2064.0f;
                        editor.putFloat(a.h(prefix, "res"), ratio * ratio);
                    }
                    if (changes2.has("worldscale")) {
                        float appScale = (float) changes2.optDouble("worldscale", 1.0);
                        SharedPreferences.Editor ed2 = editor.putFloat(prefix + "ws", appScale);
                        String modeKey = a.h(prefix, "wsm");
                        int appScaleMode = !(appScale > 2.0f) && !(appScale < 0.5f) ? 1 : 2;
                        ed2.putInt(modeKey, appScaleMode);
                    }
                    if (changes2.has("fovscale")) {
                        editor.putFloat(a.h(prefix, "fov"), (float) changes2.optDouble("fovscale", 100.0) / 100.0f);
                    }
                    if (changes2.has("preferred_refresh_rate")) {
                        int hz = (int) Math.round(changes2.optDouble("preferred_refresh_rate", 0.0));
                        if (hz > 0) {
                            editor.putInt(prefix + "hz", hz);
                        } else {
                            editor.remove(prefix + "hz");
                        }
                    }
                }
                editor.apply();
                return;
            }
        }
    }
}
