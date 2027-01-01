package com.stormwiwormpi.metulas;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.SharedPreferences;
import android.media.AudioManager;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.IBinder;
import android.os.PowerManager;
import o.D;
import o.T4;
import o.d2;
import o.e2;
import o.w4;

// Decompiled from com/stormwiwormpi/metulas/PartyService. Names are the obfuscated ones.
// Foreground service that keeps people, calls and voice alive.
public final class PartyService extends Service {
    public static final Object f; // lock for g
    public static volatile T4 g = null; // the one SocialManager
    public static volatile w4 h = null; // bridge to the UI
    public static volatile boolean i = false; // UNSURE: UI is in front (set elsewhere)
    public static volatile PartyService j = null; // running service
    public static volatile boolean k = false; // microphone muted
    public static final Object l; // lock that wakes the microphone guard
    public Thread a; // microphone guard thread
    public PowerManager.WakeLock b; // wake lock
    public WifiManager.WifiLock c; // wifi lock
    public volatile String d; // last notification state
    public volatile boolean e; // channel was created

    // Creates the two locks.
    static {
        f = new Object();
        l = new Object();
    }

    // Empty constructor.
    public PartyService() {
    }

    // Shows an alert notification. Suggested name: showAlert.
    public static void a(Context context, int id, String title, String text, boolean isCall) {
        try {
            String text2;
            NotificationManager notificationManager = (NotificationManager)context.getSystemService("notification");
            if (notificationManager != null) {
                notificationManager.createNotificationChannel(new NotificationChannel("metulas_party_alerts", "People & Parties", 4));
                PendingIntent pendingIntent = PendingIntent.getActivity(context, id, new Intent(context, MainActivity.class).addFlags(0x30020000), 0xc000000);
                Notification.Builder builder = new Notification.Builder(context, "metulas_party_alerts").setSmallIcon(0x7f020000).setContentTitle(title).setContentText(text);
                Notification.Builder builder2 = builder.setContentIntent(pendingIntent).setAutoCancel(true);
                if (isCall) {
                    text2 = "call";
                } else {
                    text2 = "msg";
                }
                notificationManager.notify(id, builder2.setCategory(text2).build());
            }
        } catch (Throwable ignored) {
        }
    }

    // Updates the running service or starts it. Suggested name: ensureRunning.
    public static void b(Context context) {
        try {
            PartyService partyService = PartyService.j;
            if (partyService != null) {
                partyService.d(false);
                return;
            }
            Intent intent = new Intent(context.getApplicationContext(), PartyService.class).setAction("com.stormwiwormpi.metulas.PARTY_ENSURE");
            Context context2 = context.getApplicationContext();
            context2.startForegroundService(intent);
        } catch (Throwable ignored) {
        }
    }

    // Returns the one T4, creates it if needed. Suggested name: getSocial.
    public static T4 c(ContextWrapper context, SharedPreferences prefs) {
        synchronized (PartyService.f) {
            if (PartyService.g == null) {
                Context appContext = context.getApplicationContext();
                PartyService.g = new T4(appContext, prefs, new e2(appContext));
            }
            return PartyService.g;
        }
    }

    // Mutes or unmutes the microphone. Suggested name: setMicMuted.
    public static void e(Context context, boolean muted) {
        PartyService.k = muted;
        CaptureService.z = muted;
        try {
            AudioManager audio = (AudioManager) context.getApplicationContext().getSystemService("audio");
            if (audio != null) {
                audio.setMicrophoneMute(muted);
            }
        } catch (Throwable ignored) {
        }
        synchronized (PartyService.l) {
            PartyService.l.notifyAll();
        }
        if (muted) {
            PartyService.b(context);
        }
    }

    // Updates the notification; starts the service only for an active or incoming call. Suggested name: refresh.
    public static void g(Context context) {
        PartyService partyService = PartyService.j;
        if (partyService != null) {
            partyService.d(false);
            return;
        }
        if (PartyService.g != null && (PartyService.g.q != null || PartyService.g.s != null)) {
            PartyService.b(context);
        }
    }

    // Builds the foreground notification. Does nothing if nothing changed, unless forced. Suggested name:
    // updateNotification.
    public final void d(boolean force) {
        try {
            T4 social = PartyService.g;
            boolean inCall = social != null && (social.q != null || social.M);
            boolean incoming = social != null && social.s != null && !inCall;
            // u = active call is a Messenger call, v = incoming call is a Messenger call
            boolean messenger = social != null && (inCall ? social.u : social.v);
            String title;
            if (inCall) {
                title = messenger ? "Messenger Call" : "Party Active";
            } else if (incoming) {
                title = messenger ? "Incoming Messenger Call" : "Incoming Party Invite";
            } else {
                title = "People";
            }
            String text;
            if (inCall) {
                String prefix = messenger ? "In Messenger call with " : "In Party with ";
                text = prefix + social.q + (social.N ? " \u00b7 Muted" : "");
            } else if (incoming) {
                text = "@" + social.s.b + (messenger ? " is calling you" : " invited you to a Party");
            } else {
                text = "Connected for calls and messages";
            }
            boolean micAllowed = this.checkSelfPermission("android.permission.RECORD_AUDIO") == 0;
            String state = title + "|" + text + "|" + inCall + "|" + incoming + "|" + micAllowed;
            this.f(inCall || incoming);
            if (!force && state.equals(this.d)) {
                return;
            }
            this.d = state;
            if (!this.e) {
                NotificationManager manager = (NotificationManager) this.getSystemService("notification");
                if (manager != null) {
                    manager.createNotificationChannel(new NotificationChannel("metulas_party_bg", "Party & Voice", 2));
                    this.e = true;
                }
            }
            PendingIntent open = PendingIntent.getActivity(this, 46, new Intent(this, MainActivity.class).addFlags(0x30020000), 0xc000000);
            Notification notification = new Notification.Builder(this, "metulas_party_bg")
                    .setSmallIcon(0x7f020000)
                    .setContentTitle(title)
                    .setContentText(text)
                    .setContentIntent(open)
                    .setOngoing(true)
                    .build();
            if (Build.VERSION.SDK_INT >= 30) {
                // 129 = microphone (128) + dataSync (1); 1 = dataSync only
                int type = micAllowed && inCall ? 129 : 1;
                try {
                    this.startForeground(46, notification, type);
                } catch (Throwable first) {
                    try {
                        this.startForeground(46, notification, 1);
                    } catch (Throwable second) {
                        if (Build.VERSION.SDK_INT < 34) {
                            try {
                                this.startForeground(46, notification);
                                return;
                            } catch (Throwable third) {
                            }
                        }
                        this.stopSelf();
                    }
                }
            } else {
                this.startForeground(46, notification);
            }
        } catch (Throwable ignored) {
        }
    }

    // Takes or releases the wake lock (4 hours at most) and the wifi lock. Suggested name: setLocks.
    public final void f(boolean hold) {
        try {
            if (!hold) {
                PowerManager.WakeLock wakeLock3 = this.b;
                if (wakeLock3 != null && wakeLock3.isHeld()) {
                    this.b.release();
                }
                WifiManager.WifiLock wifiLock3 = this.c;
                if (wifiLock3 != null && wifiLock3.isHeld()) {
                    this.c.release();
                }
                return;
            }
            if (this.b == null) {
                PowerManager powerManager = (PowerManager)this.getSystemService("power");
                if (powerManager != null) {
                    PowerManager.WakeLock wakeLock = powerManager.newWakeLock(1, "metulas:party_voice");
                    this.b = wakeLock;
                    wakeLock.setReferenceCounted(false);
                }
            }
            PowerManager.WakeLock wakeLock2 = this.b;
            if (wakeLock2 != null && !wakeLock2.isHeld()) {
                this.b.acquire(14400000L/*0xdbba00*/);
            }
            if (this.c == null) {
                WifiManager wifiManager = (WifiManager)this.getApplicationContext().getSystemService("wifi");
                if (wifiManager != null) {
                    WifiManager.WifiLock wifiLock = wifiManager.createWifiLock(3, "metulas:party_wifi");
                    this.c = wifiLock;
                    wifiLock.setReferenceCounted(false);
                }
            }
            WifiManager.WifiLock wifiLock2 = this.c;
            if (wifiLock2 == null || wifiLock2.isHeld()) {
                return;
            }
            this.c.acquire();
        } catch (Throwable ignored) {
        }
    }

    // Not a bound service.
    public final IBinder onBind(Intent intent) {
        return null;
    }

    // Unmutes the microphone, creates T4, starts the microphone guard.
    public final void onCreate() {
        super.onCreate();
        PartyService.j = this;
        SharedPreferences prefs = this.getSharedPreferences("v40shell", 0);
        PartyService.k = false;
        CaptureService.z = false;
        prefs.edit().putBoolean("mic_muted", false).apply();
        try {
            AudioManager audio = (AudioManager) this.getSystemService("audio");
            if (audio != null) {
                audio.setMicrophoneMute(false);
            }
        } catch (Throwable ignored) {
        }
        PartyService.c(this, prefs);
        d2.e();
        this.d(false);
        if (this.a != null && this.a.isAlive()) {
            return;
        }
        this.a = new Thread(new D(this, 9), "metulas-mic-guard");
        this.a.setDaemon(true);
        this.a.start();
    }

    // Releases the locks.
    public final void onDestroy() {
        PartyService.j = null;
        this.f(false);
        super.onDestroy();
    }

    // Refreshes the notification; START_STICKY.
    public final int onStartCommand(Intent intent, int n, int n2) {
        PartyService.j = this;
        PartyService.c(this, this.getSharedPreferences("v40shell", 0));
        this.d(true);
        return 1;
    }
}
