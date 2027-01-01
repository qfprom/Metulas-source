package com.stormwiwormpi.metulas;

import android.app.Notification;
import android.app.NotificationManager;
import android.content.ComponentName;
import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.os.SystemClock;
import android.provider.Settings;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import o.*;

// Reads the notifications of the device for the menu, and rings when another app reports a call.
public class NotifListener extends NotificationListenerService {
    public static volatile NotifListener a;                  // the connected listener (instance)
    public static volatile List b = Collections.EMPTY_LIST;  // notifications now, sorted (current)
    public static volatile U2 c;                             // run when the list changed (onChanged)
    public static volatile H3 d;                             // run for a new notification worth a toast and sound (onNew)
    public static final Set e = Collections.synchronizedSet(new HashSet()); // dismissed ones as "key@time" (hidden)
    public static MediaPlayer f;                             // ringtone (ringer)
    public static String g;                                  // key of the ringing notification (ringingKey)
    public static final ConcurrentHashMap h = new ConcurrentHashMap(); // key to last time posted (lastPosted)

    public NotifListener() {
    }

    // True when the user gave this app access to notifications. (hasAccess)
    public static boolean a(Context context) {
        try {
            NotificationManager manager = (NotificationManager) context.getSystemService(NotificationManager.class);
            if (manager != null && manager.isNotificationListenerAccessGranted(new ComponentName(context, NotifListener.class))) {
                return true;
            }
        } catch (Throwable ignored) {
        }
        String enabled = Settings.Secure.getString(context.getContentResolver(), "enabled_notification_listeners");
        return enabled != null && enabled.contains(context.getPackageName());
    }

    // Dismisses one notification, here and in the system. (dismiss)
    public static void b(Context context, StatusBarNotification notification) {
        e.add(d(notification));
        g(context);
        NotifListener listener = a;
        if (listener != null) {
            try {
                listener.cancelNotification(notification.getKey());
            } catch (Exception ignored) {
            }
        }
        U2 changed = c;
        if (changed != null) {
            changed.run();
        }
    }

    // Dismisses all notifications. (dismissAll)
    public static void c(Context context) {
        for (Object item : b) {
            e.add(d((StatusBarNotification) item));
        }
        g(context);
        NotifListener listener = a;
        if (listener != null) {
            try {
                listener.cancelAllNotifications();
            } catch (Exception ignored) {
            }
        }
        U2 changed = c;
        if (changed != null) {
            changed.run();
        }
    }

    // Name of one posting of a notification: key, "@", time. (postId)
    public static String d(StatusBarNotification notification) {
        String key = notification.getKey();
        long time = notification.getPostTime();
        return key + "@" + time;
    }

    // Plays a sound of the app in a loop as ringtone, after stopping the old one. (ring)
    public static synchronized void e(Context context, String sound) {
        i(context);
        try {
            f = new MediaPlayer();
            f.setAudioAttributes(new AudioAttributes.Builder().setUsage(1).setContentType(2).build());
            f.setDataSource(z5.g(context, sound));
            f.setLooping(true);
            f.prepare();
            f.start();
        } catch (Throwable ignored) {
            i(context);
        }
    }

    // Saves the dismissed ones. (saveHidden)
    public static void g(Context context) {
        HashSet copy;
        synchronized (e) {
            copy = new HashSet(e);
        }
        context.getSharedPreferences("v40shell", 0).edit().putStringSet("notif_hidden", copy).apply();
    }

    // Stops the ringtone and gives the audio focus back; static form with the class as lock. (stopRinging)
    public static synchronized void i(Context context) {
        g = null;
        if (f != null) {
            try {
                f.stop();
            } catch (Throwable ignored) {
            }
            try {
                f.release();
            } catch (Throwable ignored) {
            }
            f = null;
        }
        try {
            AudioManager audio = (AudioManager) context.getSystemService("audio");
            if (audio != null) {
                audio.abandonAudioFocus(null);
            }
        } catch (Throwable ignored) {
        }
    }

    // The notifications that were not dismissed. (visible)
    public static ArrayList j() {
        ArrayList out = new ArrayList();
        for (Object item : b) {
            StatusBarNotification notification = (StatusBarNotification) item;
            if (!e.contains(d(notification))) {
                out.add(notification);
            }
        }
        return out;
    }

    // Reads the list again: without ongoing ones and those of this app; sorted by o.n(6). Forgets dismissed ones
    // that are gone. (refresh)
    public final void f() {
        ArrayList list = new ArrayList();
        try {
            StatusBarNotification[] active = getActiveNotifications();
            if (active != null) {
                for (StatusBarNotification notification : active) {
                    if (!notification.isOngoing() && !notification.getPackageName().equals(getPackageName())) {
                        list.add(notification);
                    }
                }
            }
        } catch (Exception ignored) {
        }
        Collections.sort(list, new n(6));
        b = list;
        HashSet present = new HashSet();
        int count = list.size();
        for (int at = 0; at < count; at++) {
            present.add(d((StatusBarNotification) list.get(at)));
        }
        boolean removed;
        synchronized (e) {
            removed = e.retainAll(present);
        }
        if (removed) {
            g(this);
        }
        U2 changed = c;
        if (changed != null) {
            changed.run();
        }
    }

    // Stops the ringtone; same as i, but with this object as lock. (stopRinging)
    public final synchronized void h() {
        g = null;
        if (f != null) {
            try {
                f.stop();
            } catch (Throwable ignored) {
            }
            try {
                f.release();
            } catch (Throwable ignored) {
            }
            f = null;
        }
        try {
            AudioManager audio = (AudioManager) getSystemService("audio");
            if (audio != null) {
                audio.abandonAudioFocus(null);
            }
        } catch (Throwable ignored) {
        }
    }

    // System gives access. (onListenerConnected)
    public final void onListenerConnected() {
        a = this;
        f();
    }

    // System takes access away. (onListenerDisconnected)
    public final void onListenerDisconnected() {
        a = null;
    }

    // New or changed notification: rings for calls (Messenger with its own ringtone), then refreshes the list and runs d
    // unless it is ongoing, shows progress, or is a repeat. (onNotificationPosted)
    public final void onNotificationPosted(StatusBarNotification posted) {
        Notification content = posted.getNotification();
        if (content != null) {
            boolean call = "call".equals(content.category) || (content.flags & 4) != 0; // 4 = FLAG_INSISTENT
            if (!call) {
                CharSequence title = content.extras == null ? null : content.extras.getCharSequence("android.title");
                CharSequence text = content.extras == null ? null : content.extras.getCharSequence("android.text");
                // o.a.n joins three strings; "o.a" is the class a in package o
                String all = o.a.n(String.valueOf(title), " ", String.valueOf(text)).toLowerCase(Locale.ROOT);
                call = all.contains("incoming call") || all.contains("is calling");
            }
            if (call) {
                String key = posted.getKey();
                boolean messenger = posted.getPackageName().toLowerCase(Locale.ROOT).contains("messenger");
                synchronized (this) {
                    if (!key.equals(g) || f == null) {
                        h();
                        g = key;
                        try {
                            AudioManager audio = (AudioManager) getSystemService("audio");
                            if (audio != null) {
                                audio.requestAudioFocus(null, 3, 4); // STREAM_MUSIC, GAIN_TRANSIENT_EXCLUSIVE
                            }
                            String sound = messenger ? "sounds/mivr_traditional_ringtone.ogg" : "sounds/oculus_parties_ringtone.ogg";
                            f = new MediaPlayer();
                            f.setAudioAttributes(new AudioAttributes.Builder().setUsage(1).setContentType(2).build());
                            f.setDataSource(z5.g(this, sound));
                            f.setLooping(true);
                            f.prepare();
                            f.start();
                        } catch (Throwable ignored) {
                            h();
                        }
                    }
                }
            }
        }
        boolean quiet = isQuiet(posted);
        f();
        H3 fresh = d;
        if (fresh != null && !quiet) {
            fresh.run();
        }
    }

    // Not a method in the app: this is the second half of onNotificationPosted, split off only to avoid jumps.
    private static boolean isQuiet(StatusBarNotification posted) {
        if (posted.isOngoing()) {
            return true;
        }
        Notification content = posted.getNotification();
        if (content == null) {
            return true;
        }
        if (content.extras != null) {
            int max = content.extras.getInt("android.progressMax", 0);
            boolean endless = content.extras.getBoolean("android.progressIndeterminate", false);
            if (max > 0 || endless) {
                return true;
            }
        }
        if ("com.android.providers.downloads".equals(posted.getPackageName()) && "progress".equals(content.category)) {
            return true;
        }
        long now = SystemClock.uptimeMillis();
        Long last = (Long) h.put(posted.getKey(), Long.valueOf(now));
        if (last == null) {
            return false;
        }
        return now - last.longValue() < 5000L || (content.flags & 8) != 0; // 8 = FLAG_ONLY_ALERT_ONCE
    }

    // Notification gone: stops its ringtone and refreshes the list. (onNotificationRemoved)
    public final void onNotificationRemoved(StatusBarNotification removed) {
        if (removed.getKey().equals(g)) {
            h();
        }
        h.remove(removed.getKey());
        f();
    }
}
