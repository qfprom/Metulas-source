package o;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import com.stormwiwormpi.metulas.NotifListener;
import com.stormwiwormpi.metulas.PartyService;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import org.json.JSONObject;

/**
 * Two callbacks in one class, told apart by what a holds:
 * a = T4 (online client): methods a and f, called by the MQTT client P1. Suggested name: MqttListener.
 * a = Context: methods b, c, d, e and g, events for PartyService. Suggested name: PartyListener.
 * R4 is a user: a=id, b=name, d=status text, e=home, f=avatar, g=last seen, b()=is online.
 */
public final class e2 {
    public final Object a;

    public e2(Object target) {
        this.a = target;
    }

    // Connected: subscribes to all topics and asks who is there ("WHO|" + own id). Suggested name: onConnected.
    public void a() {
        T4 client = (T4) this.a;
        client.D0.f("metulas/v5/users/+");
        client.D0.f("metulas/v5/pfp/+");
        client.D0.f("metulas/v7/vault/+");
        client.D0.f("metulas/v5/inbox/" + client.d);
        client.D0.f("metulas/v5/ping");
        String voiceTopic = client.Q;
        if (voiceTopic != null && client.M) {
            client.D0.f(voiceTopic.concat("+"));
        }
        String screenTopic = client.G;
        if (screenTopic != null && client.M) {
            client.D0.f(screenTopic.concat("+"));
        }
        client.U();
        client.T();
        if (!client.I()) {
            client.w0();
        }
        if (!client.I()) {
            client.D0.d("metulas/v5/ping", "WHO|" + client.d, false);
        }
    }

    // Game invite from a user. Suggested name: onGameInvite.
    public void b(R4 user, String gameId, String gameName) {
        w4 shell = PartyService.h;
        if (shell != null) {
            shell.a.P5(new v4(shell, gameId, user, gameName, 0));
        }
        if (!PartyService.i) {
            PartyService.a((Context) this.a, 54, "Game Invite", "@" + user.b + " invited you to " + gameName, true);
        }
    }

    // Party invite or Messenger call: ringtone, shell and notification. Suggested name: onPartyInvite.
    public void c(R4 user) {
        boolean messenger = PartyService.g != null && PartyService.g.v;
        Context context = (Context) this.a;
        synchronized (NotifListener.class) {
            NotifListener.e(context, messenger ? "sounds/mivr_traditional_ringtone.ogg"
                    : "sounds/oculus_parties_ringtone.ogg");
        }
        w4 shell = PartyService.h;
        if (shell != null) {
            shell.a.P5(new u4(shell, user, 2));
        }
        PartyService.g(context);
        if (!PartyService.i) {
            PartyService.a(context, 53, messenger ? "Messenger Call" : "Party Invite",
                    messenger ? o.a.i("@", user.b, " is calling you on Messenger")
                            : o.a.i("@", user.b, " invited you to a Party"), true);
        }
    }

    // Friend request. Suggested name: onFriendRequest.
    public void d(R4 user) {
        w4 shell = PartyService.h;
        if (shell != null) {
            shell.a.P5(new u4(shell, user, 1));
        }
        if (!PartyService.i) {
            PartyService.a((Context) this.a, 52, "Friend Request", o.a.i("@", user.b, " sent you a friend request"),
                    false);
        }
    }

    // Chat message; no notification when T4.J(user id) is true. UNSURE: J probably means "muted".
    // Suggested name: onMessage.
    public void e(R4 user, String text) {
        w4 shell = PartyService.h;
        if (shell != null) {
            shell.a.P5(new i(shell, user, text, 16));
        }
        boolean silent = PartyService.g != null && PartyService.g.J(user.a);
        if (!PartyService.i && !silent) {
            PartyService.a((Context) this.a, 51, o.a.m("@", user.b), text, false);
        }
    }

    // One MQTT message: voice, screen, profile picture, vault, user status, inbox or ping.
    // Suggested name: onMessageReceived.
    public void f(String topic, byte[] data, boolean retained) {
        T4 client = (T4) this.a;
        if (topic.startsWith("metulas/v5/voice/")) {
            if (client.I() || !client.M || data.length == 0 || topic.endsWith("/" + client.d)) {
                return;
            }
            client.e0 = System.currentTimeMillis();
            if (System.currentTimeMillis() - client.S < 1500L) {
                return;
            }
            byte[] samples;
            // T4.R0 is a 4 byte header; T4.y0 decodes one byte to a 16-bit sample.
            if (T4.F(data.length, data, T4.R0) && data.length > 4) {
                client.O = true;
                int count = data.length - 4;
                byte[] pcm = new byte[count * 2];
                for (int index = 0; index < count; index++) {
                    short sample = T4.y0(data[index + 4]);
                    pcm[index * 2] = (byte) (sample & 0xff);
                    pcm[index * 2 + 1] = (byte) ((sample >> 8) & 0xff);
                }
                samples = T4.Z(count * 2, pcm);
            } else {
                // Old format: three output samples for each input sample, linear between neighbours.
                samples = new byte[data.length * 6];
                short previous = T4.y0(data[0]);
                for (int index = 0; index < data.length; index++) {
                    short sample = T4.y0(data[index]);
                    short first = (short) ((previous * 2 + sample) / 3);
                    short second = (short) ((sample * 2 + previous) / 3);
                    int at = index * 6;
                    samples[at] = (byte) (first & 0xff);
                    samples[at + 1] = (byte) ((first >> 8) & 0xff);
                    samples[at + 2] = (byte) (second & 0xff);
                    samples[at + 3] = (byte) ((second >> 8) & 0xff);
                    samples[at + 4] = (byte) (sample & 0xff);
                    samples[at + 5] = (byte) ((sample >> 8) & 0xff);
                    previous = sample;
                }
            }
            client.A0(samples.length, samples);
            while (!client.v0.offer(samples)) {
                client.v0.poll();
            }
        } else if (topic.startsWith("metulas/v5/screen/")) {
            if (client.I() || !client.M || topic.endsWith("/" + client.d)) {
                return;
            }
            if (data.length == 0) {
                synchronized (client.B) {
                    client.D = null;
                }
                client.F = 0L;
                client.c.g();
                return;
            }
            if (data.length > 58000) {
                return;
            }
            client.f(data);
        } else if (topic.startsWith("metulas/v5/pfp/")) {
            String userId = topic.substring(15);
            if (userId == null || userId.isEmpty() || client.d.equals(userId)) {
                return;
            }
            try {
                File dir = new File(client.a.getFilesDir(), "friends");
                File file = new File(dir, userId.concat(".png"));
                if (data.length == 0) {
                    client.j.remove(userId);
                    if (file.exists()) {
                        file.delete();
                    }
                    client.c.g();
                } else {
                    Bitmap picture = BitmapFactory.decodeByteArray(data, 0, data.length);
                    if (picture != null) {
                        dir.mkdirs();
                        try (FileOutputStream out = new FileOutputStream(file)) {
                            out.write(data);
                        }
                        client.j.put(userId, picture);
                        client.c.g();
                    }
                }
            } catch (Throwable ignored) {
            }
        } else if (topic.startsWith("metulas/v7/vault/")) {
            String key = topic.substring(17);
            if (data.length == 0) {
                client.n.remove(key);
            } else {
                client.n.put(key, new String(data, StandardCharsets.UTF_8));
            }
            synchronized (client.o) {
                client.o.notifyAll();
            }
        } else if (topic.startsWith("metulas/v5/users/")) {
            String text = new String(data, StandardCharsets.UTF_8);
            if (!text.startsWith("{")) {
                return;
            }
            try {
                JSONObject json = new JSONObject(text);
                String userId = json.optString("uid", "").trim();
                String name = json.optString("u", "").trim();
                if (userId.isEmpty() || name.isEmpty() || client.d.equals(userId)) {
                    return;
                }
                client.m.put(name.toLowerCase(Locale.ROOT), userId);
                R4 user = (R4) client.f.get(userId);
                boolean isNew = user == null;
                if (isNew) {
                    user = new R4();
                    user.a = userId;
                    client.f.put(userId, user);
                }
                boolean wasOnline = user.b();
                boolean renamed = isNew || !name.equals(user.b);
                user.b = name;
                user.e = json.optString("home", "");
                user.f = json.optInt("av", -1);
                json.optInt("v", 5); // result is not used in the original either
                long seen = System.currentTimeMillis();
                if (retained) {
                    seen = Math.min(seen, json.optLong("ts", 0L));
                }
                if (seen > user.g) {
                    user.g = seen;
                }
                String status = json.optString("st", "In Home");
                if (!user.b()) {
                    status = "Offline";
                } else if (status.isEmpty()) {
                    status = "Online";
                }
                user.d = status;
                if (renamed || isNew || wasOnline != user.b()) {
                    client.c.g();
                }
            } catch (Throwable ignored) {
            }
        } else if (topic.startsWith("metulas/v5/inbox/")) {
            if (!client.I()) {
                client.C(new String(data, StandardCharsets.UTF_8), "");
            }
        } else if ("metulas/v5/ping".equals(topic)) {
            String text = new String(data, StandardCharsets.UTF_8);
            if (text.startsWith("WHO|") && !text.equals("WHO|" + client.d)) {
                client.U();
            }
        }
    }

    // Something in the friend or party list changed. Suggested name: onChanged.
    public void g() {
        w4 shell = PartyService.h;
        if (shell != null) {
            shell.a.P5(new t4(shell, 0));
        }
        PartyService.g((Context) this.a);
    }
}
