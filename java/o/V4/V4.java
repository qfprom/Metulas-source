package o;

import android.app.Activity;
import android.content.Context;
import android.media.AudioAttributes;
import android.media.SoundPool;
import android.os.SystemClock;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.HashMap;

// Sound effects of the menu, one set per menu version. Suggested name: SoundEffects.
// Menu values (pref "menu_ver", J4.r, names in J4.M9): 0 = v44, 1 = v57, 2 = v17, 3 = v1,
// 4 = Home 1.0, 5 = Rift Core 2.0, 6 = SteamVR, 7 = v50 (uses the sounds of 0).
public final class V4 {
    public final Context a;
    public final SoundPool b;
    public final HashMap<String, Integer> c;   // asset path -> SoundPool id (cache)
    public final boolean[] d;                  // set for menu n already loaded
    public final HashMap<String, Integer> e;   // event -> id, base set (v44, v50, fallback)
    public final HashMap<String, Integer> f;   // event -> id, v57
    public final HashMap<String, Integer> g;   // event -> id, v17
    public final HashMap<String, Integer> h;   // event -> id, v1
    public final HashMap<String, Integer> i;   // event -> id, Home 1.0 (collides with method i only by name)
    public final HashMap<String, Integer> j;   // event -> id, Rift
    public final HashMap<String, Integer> k;   // event -> id, Steam
    public final HashMap<Integer, Boolean> l;  // id -> loaded without error
    public boolean m;                          // interface sounds on
    public boolean n;                          // hover sounds on
    public volatile int o;                     // menu version
    public volatile float p;                   // position of the source, -1 left to 1 right
    public volatile boolean q;                 // true: no panning (mono)
    public volatile float r;                   // left/right balance, -1 to 1
    public volatile long s;                    // time of the last release/select sound
    public int t;                              // id of a sound that waits for its load
    public long u;                             // time of that request
    public volatile float v;                   // left volume of the waiting sound
    public volatile float w;                   // right volume of the waiting sound
    public volatile Thread x;                  // thread whose sounds are collected instead of played
    public String y;                           // collected event with the best priority
    public float z;                            // volume of the collected event

    // Makes the pool (8 streams, usage MEDIA, content type SONIFICATION) and loads the set of the menu.
    public V4(Activity activity, int menu) {
        this.c = new HashMap<>();
        this.d = new boolean[7];
        this.e = new HashMap<>();
        this.f = new HashMap<>();
        this.g = new HashMap<>();
        this.h = new HashMap<>();
        this.i = new HashMap<>();
        this.j = new HashMap<>();
        this.k = new HashMap<>();
        this.l = new HashMap<>();
        this.m = true;
        this.n = true;
        this.o = 0;
        this.p = 0.0f;
        this.q = false;
        this.r = 0.0f;
        this.s = 0L;
        this.t = 0;
        this.u = 0L;
        this.z = 1.0f;
        this.a = activity.getApplicationContext();
        this.o = Math.max(0, Math.min(7, menu));
        this.b = new SoundPool.Builder()
                .setMaxStreams(8)
                .setAudioAttributes(new AudioAttributes.Builder().setUsage(1).setContentType(4).build())
                .build();
        this.b.setOnLoadCompleteListener(new U4(this));
        c(this.o);
    }

    // Priority of an event when several are collected: 0 is the weakest, 3 the strongest.
    // Suggested name: priority.
    public static int a(String event) {
        if ("sfx_release_main.ogg".equals(event) || "sfx_press.ogg".equals(event) || "direct_press".equals(event)) {
            return 0;
        }
        if ("sv_select.ogg".equals(event) || "v57_dock_click".equals(event)) {
            return 1;
        }
        if ("ui_appear.ogg".equals(event) || "ui_appear2".equals(event)
                || "ui_disappear.ogg".equals(event) || "ui_disappear2".equals(event)) {
            return 2;
        }
        return 3;
    }

    // Loads the base set from assets "sounds/" into e, once. Suggested name: loadBaseSet.
    public final synchronized void b() {
        if (this.d[0]) {
            return;
        }
        this.d[0] = true;
        String[] names = {
            "startup.mp3",
            "sfx_hover.ogg",
            "sfx_press.ogg",
            "sfx_back.ogg",
            "sfx_scroll.ogg",
            "ui_appear.ogg",
            "ui_disappear.ogg",
            "ui_success_01.ogg",
            "ui_select_neg_m.ogg",
            "sv_select.ogg",
            "sfx_system_gesture.ogg",
            "sfx_grab.ogg",
            "sfx_drop.ogg",
            "sfx_release_main.ogg",
            "oc_notif_toast.wav",
            "kb_press.ogg",
            "kb_hover.ogg",
            "kb_backspace.ogg",
            "kb_layout.ogg",
            "kb_transcribe_ding.ogg",
            "camera_click.ogg",
            "camera_focus.ogg",
            "Effect_Tick.ogg",
            "meta_call.wav",
            "mivr_traditional_ringtone.ogg",
            "msgr_vr_connected.ogg",
            "msgr_vr_hangup.ogg",
            "msgr_vr_join.ogg",
            "msgr_vr_leave.ogg",
            "msgr_vr_ringback.ogg",
            "oculus_parties_connected.ogg",
            "oculus_parties_hangup.ogg",
            "oculus_parties_join.ogg",
            "oculus_parties_leave.ogg",
            "oculus_parties_ringback_pn.ogg",
            "oculus_parties_ringtone.ogg",
            "sv_swipe.ogg",
            "ui_general_keypress_01.ogg",
            "VideoRecord.ogg",
            "VideoStop.ogg",
        };
        for (int n = 0; n < 40; n++) {
            String name = names[n];
            try {
                Integer id = h(this.a, this.c, "sounds/" + name);
                if (id != null) {
                    this.e.put(name, id);
                }
            } catch (Exception ignored) {
            }
        }
    }

    // Loads the set of one menu, once; 7 and values out of range use the base set.
    // Suggested name: loadSet.
    public final synchronized void c(int wanted) {
        int menu = 0;
        if (wanted == 7) {
            wanted = 0;
        }
        if (wanted >= 0 && wanted < this.d.length) {
            menu = wanted;
        }
        if (this.d[menu]) {
            return;
        }
        if (menu == 0) {
            b();
            return;
        }
        this.d[menu] = true;
        if (menu == 1) { // v57
            e(new String[][] {
                {"sfx_press.ogg", "sounds_v57/ui_press_indirect.ogg"},
                {"direct_press", "sounds_v57/ui_press_direct.ogg"},
                {"sfx_release_main.ogg", "sounds_v57/ui_button_release_general.ogg"},
                {"sv_select.ogg", "sounds_v57/ui_button_release_general.ogg"},
                {"sfx_back.ogg", "sounds_v57/ui_button_release_general.ogg"},
                {"v57_dock_click", "sounds_v57/ui_button_release_systembar.ogg"},
                {"v57_app_launch", "sounds_v57/ui_immersive_app_open.ogg"},
                {"ui_appear.ogg", "sounds/ui_appear.ogg"},
                {"ui_disappear.ogg", "sounds/ui_disappear.ogg"},
                {"ui_appear2", "sounds_v57/ui_show.ogg"},
                {"ui_disappear2", "sounds_v57/ui_hide.ogg"},
                {"qam_appear.ogg", "sounds_v57/qam_appear.ogg"},
                {"qam_hover.ogg", "sounds_v57/qam_hover.ogg"},
                {"sfx_grab.ogg", "sounds_v57/ui_object_drag.ogg"},
                {"sfx_drop.ogg", "sounds_v57/ui_object_drop.ogg"},
                {"v57_dock_grab", "sounds_v57/ui_grab.ogg"},
                {"v57_dock_drop", "sounds_v57/ui_drop.ogg"},
                {"oc_notif_toast.wav", "sounds_v57/oc_notif_toast.ogg"},
                {"sfx_scroll.ogg", "sounds_v57/sfx_scroll.ogg"},
                {"kb_hover.ogg", "sounds_v57/kb_hover.ogg"},
                {"kb_press.ogg", "sounds_v57/vr_keyboard_primarykey.ogg"},
                {"kb_backspace.ogg", "sounds_v57/vr_keyboard_delete.ogg"},
                {"kb_layout.ogg", "sounds_v57/vr_keyboard_secondarykey.ogg"},
                {"kb_transcribe_ding.ogg", "sounds_v57/vr_keyboard_accept.ogg"},
            }, this.f);
            b();
        } else if (menu == 2) { // v17
            e(new String[][] {
                {"sfx_hover.ogg", "sounds_v17/sfx_hover.ogg"},
                {"qam_hover.ogg", "sounds_v17/sfx_hover.ogg"},
                {"sfx_press.ogg", "sounds_v17/ui_general_click_01.ogg"},
                {"direct_press", "sounds_v17/ui_general_click_01.ogg"},
                {"sfx_release_main.ogg", "sounds_v17/sfx_select_main.ogg"},
                {"sv_select.ogg", "sounds_v17/sfx_select_main.ogg"},
                {"v57_dock_click", "sounds_v17/ui_button_general_select_01.ogg"},
                {"v57_app_launch", "sounds_v17/ui_success_01.ogg"},
                {"sfx_back.ogg", "sounds_v17/sfx_back_main.ogg"},
                {"sfx_scroll.ogg", "sounds_v17/sfx_scroll.ogg"},
                {"ui_appear.ogg", "sounds_v17/sfx_select_main.ogg"},
                {"ui_appear2", "sounds_v17/sfx_select_main.ogg"},
                {"qam_appear.ogg", "sounds_v17/sfx_select_main.ogg"},
                {"ui_disappear.ogg", "sounds_v17/sfx_back_main.ogg"},
                {"ui_disappear2", "sounds_v17/sfx_back_main.ogg"},
                {"ui_success_01.ogg", "sounds_v17/ui_success_01.ogg"},
                {"ui_select_neg_m.ogg", "sounds_v17/ui_select_neg_m.ogg"},
                {"sfx_grab.ogg", "sounds_v17/ui_general_click_01.ogg"},
                {"sfx_drop.ogg", "sounds_v17/ui_button_general_select_01.ogg"},
                {"v57_dock_grab", "sounds_v17/ui_general_click_01.ogg"},
                {"v57_dock_drop", "sounds_v17/ui_button_general_select_01.ogg"},
                {"oc_notif_toast.wav", "sounds_v17/oc_notif_toast.wav"},
                {"kb_hover.ogg", "sounds_v17/kb_hover.ogg"},
                {"kb_press.ogg", "sounds_v17/kb_press.ogg"},
                {"kb_backspace.ogg", "sounds_v17/kb_backspace.ogg"},
                {"kb_layout.ogg", "sounds_v17/kb_layout.ogg"},
                {"kb_transcribe_ding.ogg", "sounds_v17/kb_transcribe_ding.ogg"},
            }, this.g);
            b();
        } else if (menu == 3) { // v1
            e(new String[][] {
                {"sfx_hover.ogg", "sounds_v1/sfx_hover.ogg"},
                {"qam_hover.ogg", "sounds_v1/sfx_hover.ogg"},
                {"sfx_press.ogg", "sounds_v1/ui_general_click_01.ogg"},
                {"direct_press", "sounds_v1/ui_general_click_01.ogg"},
                {"sfx_release_main.ogg", "sounds_v1/sfx_select_main.ogg"},
                {"sv_select.ogg", "sounds_v1/sfx_select_main.ogg"},
                {"v57_dock_click", "sounds_v1/ui_button_general_select_01.ogg"},
                {"v57_app_launch", "sounds_v1/sfx_select_main.ogg"},
                {"sfx_back.ogg", "sounds_v1/sfx_select_main_close.ogg"},
                {"sfx_scroll.ogg", "sounds_v1/sfx_scroll.ogg"},
                {"ui_appear.ogg", "sounds_v1/sfx_select_main.ogg"},
                {"ui_appear2", "sounds_v1/sfx_select_main.ogg"},
                {"qam_appear.ogg", "sounds_v1/sfx_select_main.ogg"},
                {"ui_disappear.ogg", "sounds_v1/sfx_select_main_close.ogg"},
                {"ui_disappear2", "sounds_v1/sfx_select_main_close.ogg"},
                {"ui_success_01.ogg", "sounds_v1/sfx_select_main.ogg"},
                {"ui_select_neg_m.ogg", "sounds_v1/sfx_select_main_close.ogg"},
                {"sfx_grab.ogg", "sounds_v1/ui_general_click_01.ogg"},
                {"sfx_drop.ogg", "sounds_v1/ui_button_general_select_01.ogg"},
                {"v57_dock_grab", "sounds_v1/ui_general_click_01.ogg"},
                {"v57_dock_drop", "sounds_v1/ui_button_general_select_01.ogg"},
                {"oc_notif_toast.wav", "sounds_v1/sfx_cursor_feedback_02.wav"},
                {"kb_hover.ogg", "sounds_v1/hover.ogg"},
                {"kb_press.ogg", "sounds_v1/press.ogg"},
                {"kb_backspace.ogg", "sounds_v1/backspace.ogg"},
                {"kb_layout.ogg", "sounds_v1/layout.ogg"},
                {"kb_transcribe_ding.ogg", "sounds_v1/press.ogg"},
            }, this.h);
            b();
        } else if (menu == 4) {
            // LEFT OUT: Home 1.0 (32 sounds into this.i)
            b();
        } else if (menu == 5) {
            // LEFT OUT: Rift (32 sounds into this.j)
            b();
        } else if (menu == 6) {
            // LEFT OUT: Steam (54 sounds into this.k; b() is not called here)
        }
    }

    // True when the start sound of this menu is loaded. Suggested name: isStartupLoaded.
    public final boolean d() {
        Integer id = i("startup.mp3");
        synchronized (this.l) {
            return id != null && Boolean.TRUE.equals(this.l.get(id));
        }
    }

    // Loads pairs {event, asset path} into a map; errors are ignored. Suggested name: loadPairs.
    public final void e(String[][] pairs, HashMap<String, Integer> target) {
        for (String[] pair : pairs) {
            try {
                Integer id = h(this.a, this.c, pair[1]);
                if (id != null) {
                    target.put(pair[0], id);
                }
            } catch (Exception ignored) {
            }
        }
    }

    // Plays an event with a volume; with checkEnabled it is silent when interface sounds are off.
    // On thread x it only keeps the event with the best priority. Suggested name: play.
    public final void f(float volume, String event, boolean checkEnabled) {
        if (checkEnabled && !this.m) {
            return;
        }
        if (Thread.currentThread() == this.x) {
            if (this.y == null || a(event) > a(this.y)) {
                this.y = event;
                this.z = volume;
            }
            return;
        }
        if (("sfx_hover.ogg".equals(event) || "kb_hover.ogg".equals(event) || "qam_hover.ogg".equals(event))
                && !this.n) {
            return;
        }
        if (this.o >= 1 && this.o != 7) {
            long now = SystemClock.uptimeMillis();
            // v17, v1, Home 1.0, Rift and Steam have no sound on press, only on release.
            if ((this.o == 2 || this.o == 3 || this.o == 4 || this.o == 5 || this.o == 6)
                    && ("sfx_press.ogg".equals(event) || "direct_press".equals(event))) {
                return;
            }
            if (("sv_select.ogg".equals(event) || "v57_dock_click".equals(event)) && now - this.s < 75L) {
                return;
            }
            if ("sfx_release_main.ogg".equals(event) || "v57_dock_click".equals(event)
                    || "v57_app_launch".equals(event) || "sv_select.ogg".equals(event)) {
                this.s = now;
            }
        }
        Integer id = i(event);
        if (id == null) {
            return;
        }
        float left;
        float right;
        if (!this.q) {
            double angle = ((double) Math.max(-0.85f, Math.min(0.85f, this.p)) + 1.0) * 0.7853981633974483;
            left = (float) Math.cos(angle) * volume * 1.15f;
            right = volume * (float) Math.sin(angle) * 1.15f;
        } else {
            left = volume;
            right = volume;
        }
        float balance = Math.max(-1.0f, Math.min(1.0f, this.r));
        if (balance < -0.01f) {
            right = right * (balance + 1.0f);
        } else if (balance > 0.01f) {
            left = left * (1.0f - balance);
        }
        float leftVolume = Math.min(1.0f, left);
        float rightVolume = Math.min(1.0f, right);
        synchronized (this.l) {
            if (!Boolean.TRUE.equals(this.l.get(id))) {
                // Still loading: U4 plays it if the load ends within 350 ms. Hover sounds do not wait.
                if (!"sfx_hover.ogg".equals(event) && !"kb_hover.ogg".equals(event)
                        && !"qam_hover.ogg".equals(event) && !this.l.containsKey(id)) {
                    this.t = id.intValue();
                    this.u = SystemClock.uptimeMillis();
                    this.v = leftVolume;
                    this.w = rightVolume;
                }
                return;
            }
        }
        this.b.play(id.intValue(), leftVolume, rightVolume, 1, 0, 1.0f);
    }

    // Plays an event at full volume if interface sounds are on. Suggested name: play.
    public final void g(String event) {
        f(1.0f, event, true);
    }

    // Loads one asset into the pool through a temporary file and caches its id; null if it is missing.
    // Suggested name: loadAsset.
    public final Integer h(Context context, HashMap<String, Integer> cache, String path) throws java.io.IOException {
        Integer id = cache.get(path);
        if (id != null || !z5.t(context, path)) {
            return id;
        }
        byte[] data = z5.K(context, path);
        File file = File.createTempFile("m4s_", ".tmp", context.getCacheDir());
        int loaded;
        try {
            try (FileOutputStream out = new FileOutputStream(file)) {
                out.write(data);
            }
            try (FileInputStream in = new FileInputStream(file)) {
                loaded = this.b.load(in.getFD(), 0L, (long) data.length, 1);
            }
        } finally {
            file.delete();
        }
        cache.put(path, Integer.valueOf(loaded));
        return Integer.valueOf(loaded);
    }

    // Finds the sound id of an event for the current menu, with the base set as fallback.
    // Suggested name: resolve.
    public final Integer i(String event) {
        if (this.o == 1) {
            if ("sfx_hover.ogg".equals(event)) {
                return null; // v57 has no hover sound
            }
            Integer id = this.f.get(event);
            if (id != null) {
                return id;
            }
        } else if (this.o == 2) {
            Integer id = this.g.get("startup.mp3".equals(event) ? "ui_appear.ogg" : event);
            if (id != null) {
                return id;
            }
        } else if (this.o == 3) {
            Integer id = this.h.get("startup.mp3".equals(event) ? "ui_appear.ogg" : event);
            if (id != null) {
                return id;
            }
        } else if (this.o == 4) {
            // LEFT OUT: Home 1.0 (looks in this.i, then the fallback below)
        } else if (this.o == 5) {
            // LEFT OUT: Rift (looks in this.j, then the fallback below)
        } else if (this.o == 6) {
            // LEFT OUT: Steam (returns this.k.get(event), without a fallback)
            return null;
        }
        if ("qam_hover.ogg".equals(event)) {
            return this.e.get("sfx_hover.ogg");
        }
        if ("qam_appear.ogg".equals(event) || "ui_appear2".equals(event)) {
            return this.e.get("ui_appear.ogg");
        }
        if ("ui_disappear2".equals(event)) {
            return this.e.get("ui_disappear.ogg");
        }
        if ("direct_press".equals(event)) {
            return this.e.get("sfx_press.ogg");
        }
        if ("v57_dock_click".equals(event) || "v57_app_launch".equals(event)) {
            return this.e.get("sv_select.ogg");
        }
        if ("v57_dock_grab".equals(event)) {
            return this.e.get("sfx_grab.ogg");
        }
        if ("v57_dock_drop".equals(event)) {
            return this.e.get("sfx_drop.ogg");
        }
        return this.e.get(event);
    }
}
