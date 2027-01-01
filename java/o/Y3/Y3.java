package o;

import android.content.ClipData;
import android.content.ClipboardManager;
import java.util.ArrayList;

// Entries of the small menu of a friend: 0 = menu of a group, other = menu in a chat.
// c is the index of the entry, e = blocked, f = muted, g = the friend's account.
public final /* synthetic */ class Y3 implements Runnable {
    public final /* synthetic */ int a;
    public final /* synthetic */ J4 b;
    public final /* synthetic */ int c;
    public final /* synthetic */ E4 d;
    public final /* synthetic */ boolean e;
    public final /* synthetic */ boolean f;
    public final /* synthetic */ R4 g;

    // Stores menu, index, chat, flags, account and which menu it is.
    public /* synthetic */ Y3(J4 menu, int index, E4 chat, boolean blocked, boolean muted, R4 account, int action) {
        this.a = action;
        this.b = menu;
        this.c = index;
        this.d = chat;
        this.e = blocked;
        this.f = muted;
        this.g = account;
    }

    // Closes the small menu (J4.k7), runs the chosen entry and repaints the centre panel.
    @Override
    public final void run() {
        J4 menu = this.b;
        menu.k7 = false;
        E4 chat = this.d;
        int index = this.c;
        boolean blocked = this.e;
        T4 network = menu.d1;
        switch (this.a) {
            case 0:
                if (index == 0) {
                    menu.D7 = chat.a;
                } else if (index == 1 || index == 2) {
                    if (!blocked) {
                        menu.v7(chat.b);
                    }
                } else if (index == 3) {
                    if (network != null) {
                        network.x0(chat.a);
                    }
                    menu.U6(this.f ? "Notifications unmuted" : a.m("Muted notifications for @", chat.b));
                } else if (index == 4) {
                    menu.m7 = true;
                } else if (index == 5 && network != null) {
                    if (blocked) {
                        network.z0(chat.a);
                        a.k("Unblocked @", chat.b, menu);
                    } else if (this.g != null) {
                        network.h(this.g);
                        a.k("Blocked @", chat.b, menu);
                    }
                }
                menu.R4(menu.N3);
                return;
            default:
                if (index == 0) {
                    menu.D7 = chat.a;
                } else if (index == 1 && !blocked) {
                    menu.v7(chat.b);
                } else if (index == 2) {
                    String link = "https://www.meta.com/horizon/party/" + menu.W5() + "-" + chat.b;
                    try {
                        ClipboardManager clipboard = (ClipboardManager) menu.X0.getSystemService("clipboard");
                        if (clipboard != null) {
                            clipboard.setPrimaryClip(ClipData.newPlainText("Group Link", link));
                        }
                    } catch (Throwable ignored) {
                    }
                    menu.U6("Copied Horizon group link");
                } else if (index == 3 && !blocked) {
                    // The running app, or else the first installed app of the list J4.W3 (e6(1) = at most one).
                    s app = menu.v2 != null ? menu.D3(menu.v2) : null;
                    if (app == null) {
                        ArrayList recent = menu.e6(1);
                        if (!recent.isEmpty()) {
                            app = (s) recent.get(0);
                        }
                    }
                    if (app != null) {
                        menu.I6(chat.a, "[invite:" + app.a + ":" + app.b + "]");
                        menu.U6("Sent " + app.b + " group invite");
                    } else {
                        menu.U6("Launch an app first to send a group invite");
                    }
                } else if (index == 4) {
                    if (network != null) {
                        network.x0(chat.a);
                    }
                    menu.U6(this.f ? "Notifications unmuted" : a.m("Muted notifications for @", chat.b));
                } else if (index == 5) {
                    menu.m7 = true;
                } else if (index == 6 && network != null) {
                    if (blocked) {
                        network.z0(chat.a);
                        a.k("Unblocked @", chat.b, menu);
                    } else if (this.g != null) {
                        network.h(this.g);
                        a.k("Blocked @", chat.b, menu);
                    }
                }
                menu.R4(menu.N3);
                return;
        }
    }
}
