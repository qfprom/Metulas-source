package o;

import android.service.notification.StatusBarNotification;
import com.stormwiwormpi.metulas.NotifListener;

// Notification click handlers of J4.g2. Suggested name: NotificationClick.
public final class g3 implements Runnable {
    public final int a;
    public final J4 b;
    public final StatusBarNotification c;

    // Constructor: stores the values.
    public g3(J4 shell, StatusBarNotification notification, int kind) {
        this.a = kind;
        this.b = shell;
        this.c = notification;
    }

    // a selects the handler.
    public final void run() {
        switch (this.a) {
            case 0: { // open and remove
                StatusBarNotification statusBarNotification = this.c;
                J4 j4 = this.b;
                j4.getClass();
                try {
                    if (statusBarNotification.getNotification().contentIntent != null) {
                        statusBarNotification.getNotification().contentIntent.send();
                    }
                } catch (Exception caught) {
                }
                NotifListener.b(j4.X0, statusBarNotification);
                j4.Y0.g("sv_select.ogg");
                j4.R4(j4.N3);
                j4.R4(1);
                break;
            }
            case 1: { // remove with the back sound
                J4 j42 = this.b;
                NotifListener.b(j42.X0, this.c);
                j42.Y0.g("sfx_back.ogg");
                j42.R4(j42.N3);
                j42.R4(1);
                break;
            }
            case 2: { // remove with the select sound
                J4 j43 = this.b;
                NotifListener.b(j43.X0, this.c);
                j43.Y0.g("sv_select.ogg");
                j43.R4(j43.N3);
                j43.R4(1);
                break;
            }
            case 3: { // open; remove only if it cancels itself
                StatusBarNotification statusBarNotification2 = this.c;
                J4 j44 = this.b;
                j44.getClass();
                try {
                    if (statusBarNotification2.getNotification().contentIntent != null) {
                        statusBarNotification2.getNotification().contentIntent.send();
                    }
                } catch (Exception caught) {
                }
                if ((statusBarNotification2.getNotification().flags & 0x10) != 0) {
                    NotifListener.b(j44.X0, statusBarNotification2);
                }
                j44.R4(j44.N3);
                break;
            }
            default: { // remove with the disappear sound
                J4 j45 = this.b;
                NotifListener.b(j45.X0, this.c);
                j45.Y0.g("ui_disappear2");
                j45.R4(j45.N3);
                j45.R4(1);
                break;
            }
        }
    }
}
