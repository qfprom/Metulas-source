package o;

import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.net.nsd.NsdManager;
import android.util.Log;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.stormwiwormpi.metulas.MainActivity;
import com.stormwiwormpi.metulas.WindowLink;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.spec.PKCS8EncodedKeySpec;

// Phone: switches app windows on by pairing with wireless debugging on the same device. Suggested name: WindowsSetup.
public final class f6 {
    public final MainActivity a;
    public final SharedPreferences b; // preferences "v40shell"
    public final WindowManager c;
    public LinearLayout d; // open card
    public TextView e; // instruction text
    public TextView f; // code text
    public final StringBuilder g; // typed code
    public volatile boolean h; // setup runs
    public volatile int i; // pairing port, -1 = none

    // Gets preferences and window manager.
    public f6(MainActivity activity) {
        this.g = new StringBuilder();
        this.i = -1;
        this.a = activity;
        this.b = activity.getSharedPreferences("v40shell", 0);
        this.c = (WindowManager) activity.getSystemService("window");
    }

    // Paired: saves it and closes the card. Suggested name: onPaired.
    public final void a() {
        this.b.edit().putBoolean("adb_paired", true).putBoolean("app_windows", true).apply();
        this.l("Apps now open in Metulas windows");
        this.a.runOnUiThread(new b6(this, 5));
    }

    // dp to pixels. Suggested name: dp.
    public final int b(float dp) {
        return Math.round(dp * this.a.getResources().getDisplayMetrics().density);
    }

    // Looks for a local adb service by mDNS and returns its port, or -1. Suggested name: findPort.
    public final int c(String serviceType, int timeoutMs, r2 stop) {
        int[] ints = new int[]{-1};
        Object object = new Object();
        NsdManager servicediscovery = (NsdManager) this.a.getSystemService("servicediscovery");
        d6 thed6 = new d6(servicediscovery, object, ints);
        try {
            servicediscovery.discoverServices(serviceType, 1, thed6);
            long time = System.currentTimeMillis() + (long) timeoutMs;
            synchronized (object) {
                while (ints[0] < 0 && System.currentTimeMillis() < time && (stop == null || !stop.getAsBoolean())) {
                    object.wait(200L);
                }
            }
        } catch (Exception caught) {
        }
        try {
            servicediscovery.stopServiceDiscovery(thed6);
        } catch (Exception caught) {
        }
        return ints[0];
    }

    // Closes the card. Suggested name: hideCard.
    public final void d() {
        LinearLayout linearLayout = this.d;
        this.d = null;
        if (linearLayout == null) {
            return;
        }
        try {
            this.c.removeView(linearLayout);
        } catch (Exception caught) {
        }
    }

    // Loads the RSA key from windows.key or makes a new one. Suggested name: loadKey.
    public final b e() throws Exception {
        File file = new File(this.a.getFilesDir(), "windows.key");
        synchronized (b.class) {
            if (file.isFile()) {
                try {
                    return new b(KeyFactory.getInstance("RSA").generatePrivate(new PKCS8EncodedKeySpec(Files.readAllBytes(file.toPath()))));
                } catch (Exception caught) {
                }
            }
            KeyPairGenerator instance = KeyPairGenerator.getInstance("RSA");
            instance.initialize(2048);
            KeyPair generateKeyPair = instance.generateKeyPair();
            Files.write(file.toPath(), generateKeyPair.getPrivate().getEncoded(), new OpenOption[0]);
            return new b(generateKeyPair.getPrivate());
        }
    }

    // Makes one key of the number pad. Suggested name: keyButton.
    public final TextView f(Runnable onClick, String label) {
        TextView textView = this.k(label, 18.0f, 0xfff2f4f7, true);
        textView.setGravity(17);
        int n = this.b(12.0f);
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(0x26ffffff);
        gradientDrawable.setCornerRadius((float) n);
        textView.setBackground(new InsetDrawable(gradientDrawable, this.b(3.0f)));
        textView.setOnClickListener(new x2(onClick, 1));
        return textView;
    }

    // Waits for the pairing service while the card is open. Suggested name: waitForPairing.
    public final void g() {
        int n = -1;
        while (true) {
            this.i = n;
            if (this.d == null || this.i >= 0) {
                break;
            }
            n = this.c("_adb-tls-pairing._tcp", 20000, new r2(this, 7));
        }
        if (this.d == null) {
            return;
        }
        this.a.runOnUiThread(new b6(this, 6));
    }

    // Shows the movable card: developer options hint, or three steps with a number pad. Suggested name: showCard.
    public final void h(boolean pairing) {
        this.d();
        this.g.setLength(0);
        MainActivity mainActivity = this.a;
        LinearLayout linearLayout = new LinearLayout(mainActivity);
        this.d = linearLayout;
        linearLayout.setOrientation(1);
        this.d.setPadding(this.b(16.0f), this.b(12.0f), this.b(16.0f), this.b(14.0f));
        LinearLayout linearLayout2 = this.d;
        int n = this.b(20.0f);
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(0xf21a1d23);
        gradientDrawable.setCornerRadius((float) n);
        gradientDrawable.setStroke(2, 0x2effffff);
        linearLayout2.setBackground(gradientDrawable);
        LinearLayout linearLayout3 = new LinearLayout(mainActivity);
        linearLayout3.addView(this.k("Apps in Metulas windows", 15.0f, 0xfff2f4f7, true), new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView textView = this.k("Close", 14.0f, 0xffb0b6c0, true);
        textView.setPadding(this.b(12.0f), 0, 0, this.b(6.0f));
        textView.setOnClickListener(new o2(this, 1));
        linearLayout3.addView(textView);
        this.d.addView(linearLayout3);
        TextView textView2 = this.k(pairing ? "1. Turn on Wireless debugging and tap it.\n2. Tap \"Pair device with pairing code\".\n3. Type that code here." : "Tap \"Build number\" 7 times to unlock Developer options. Then go back to Metulas and switch app windows on again.", 13.0f, 0xffb0b6c0, false);
        this.e = textView2;
        textView2.setPadding(0, this.b(4.0f), 0, this.b(8.0f));
        this.d.addView(this.e);
        if (pairing) {
            TextView textView3 = this.k("\u2013\u2013\u2013\u2013\u2013\u2013", 24.0f, 0xfff2f4f7, true);
            this.f = textView3;
            textView3.setLetterSpacing(0.3f);
            this.f.setGravity(17);
            this.f.setPadding(0, 0, 0, this.b(6.0f));
            this.d.addView(this.f, new LinearLayout.LayoutParams(-1, -2));
            String[] texts = new String[]{"12345", "67890"};
            for (int i = 0; i < 2; i++) {
                String text = texts[i];
                LinearLayout linearLayout4 = new LinearLayout(mainActivity);
                char[] toCharArray = text.toCharArray();
                int count = toCharArray.length;
                for (int i2 = 0; i2 < count; i2++) {
                    char ch = toCharArray[i2];
                    linearLayout4.addView(this.f(new a6(this, ch), String.valueOf(ch)), new LinearLayout.LayoutParams(this.b(46.0f), this.b(42.0f)));
                }
                if (text.equals("12345")) {
                    linearLayout4.addView(this.f(new b6(this, 0), "\u232b"), new LinearLayout.LayoutParams(this.b(46.0f), this.b(42.0f)));
                }
                this.d.addView(linearLayout4);
            }
        }
        WindowManager.LayoutParams layoutParams = new WindowManager.LayoutParams(this.b(310.0f), -2, 2038, 40, -3);
        layoutParams.gravity = 0x00800035;
        layoutParams.x = this.b(12.0f);
        layoutParams.y = this.b(12.0f);
        this.d.setOnTouchListener(new e6(this, layoutParams));
        try {
            this.c.addView(this.d, layoutParams);
        } catch (Exception caught) {
            this.d = null;
            this.l("Metulas could not show the instructions");
        }
    }

    // Shows the typed code, filled up with dashes to 6. Suggested name: showCode.
    public final void i() {
        StringBuilder stringBuilder = new StringBuilder(this.g);
        while (stringBuilder.length() < 6) {
            stringBuilder.append('\u2013');
        }
        this.f.setText(stringBuilder);
    }

    // Connects to adb and starts the window server; true if it runs. Suggested name: connect.
    public final boolean j(int timeoutMs) {
        try {
            int n = this.c("_adb-tls-connect._tcp", timeoutMs, null);
            if (n < 0) {
                return false;
            }
            b theb = this.e();
            d.s(n, WindowLink.b(this.a), theb);
            for (int i = 0; i < 40 && !WindowLink.f(); i++) {
                try {
                    Thread.sleep(100L);
                } catch (InterruptedException caught) {
                }
            }
        } catch (Exception e) {
            Log.w("Metulas", "app windows", e);
        }
        return WindowLink.f();
    }

    // Makes a text view. Suggested name: label.
    public final TextView k(String text, float sizeSp, int color, boolean bold) {
        TextView textView = new TextView(this.a);
        textView.setText(text);
        textView.setTextSize(sizeSp);
        textView.setTextColor(color);
        if (!bold) {
            return textView;
        }
        textView.setTypeface(Typeface.create("sans-serif-medium", 0));
        return textView;
    }

    // Shows a toast in the shell. Suggested name: toast.
    public final void l(String text) {
        this.a.a.P5(new Z5(this, text, 2));
    }
}
