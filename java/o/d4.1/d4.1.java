package o;

import android.app.Activity;
import android.net.wifi.ScanResult;
import android.net.wifi.WifiManager;
import android.os.Environment;
import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// Collected lambdas of the menu o.J4: settings, Wi-Fi, people, pictures. The smali folder is o/d4.1; the class is o.d4.
public final class d4 implements Runnable {
    public final int a; // synthetic: which lambda
    public final J4 b;  // synthetic

    public d4(J4 b, int a) { // synthetic
        this.a = a;
        this.b = b;
    }

    // Runs lambda a. (run)
    public final void run() {
        J4 shell = this.b;
        switch (this.a) {
            case 0: // free teleport switch
                shell.N6("free_teleport", !shell.a1.getBoolean("free_teleport", true));
                return;
            case 1:
                // LEFT OUT: Steam (switches "steam_pt_real", default false, with N6, then shell.d0.c.j())
                return;
            case 2:
                shell.u2 = null;
                shell.R4(shell.N3);
                return;
            case 3:
                findPictures(shell);
                return;
            case 4:
                shell.getClass();
                shell.P5(new O3(shell, 7));
                return;
            case 5: // open people, first page
                shell.p5(D4.n);
                shell.a7 = 0;
                shell.g7 = true;
                shell.R4(shell.N3);
                return;
            case 6: // people: add a friend
                shell.l7 = false; // field l7
                shell.a7 = 3;
                shell.v5("people_add", null);
                shell.R4(shell.N3);
                return;
            case 7:
                shell.n7 = false; // field n7
                shell.R4(shell.N3);
                return;
            case 8:
                shell.o3();
                return;
            case 9:
                shell.H7 = !shell.H7;
                shell.R4(shell.N3);
                return;
            case 10: // dismiss the incoming invitation or call (T4.J and T4.K)
                shell.d1.J = null;
                shell.d1.K = null;
                shell.R4(shell.N3);
                return;
            case 11:
                shell.c1("recenter");
                return;
            case 12: { // switch f7, also given to T4.t as a number
                shell.f7 = !shell.f7;
                int number = shell.f7 ? 1 : 0;
                shell.d7 = number;
                if (shell.d1 != null) {
                    shell.d1.t = number;
                }
                shell.M6(shell.f7);
                shell.Y0.g("sv_select.ogg");
                shell.R4(7);
                shell.R4(shell.N3);
                return;
            }
            case 13:
                shell.c1("a11y_settings");
                return;
            case 14: { // set date: dialog 1 with the day of now
                Calendar calendar = Calendar.getInstance(shell.l3());
                calendar.setTime(shell.j3());
                shell.S5 = calendar.get(1);
                shell.T5 = calendar.get(2);
                shell.U5 = calendar.get(5);
                shell.Q5 = false;
                shell.X5 = Math.max(1970, Math.min(shell.S5 - 3, 2020)); // first year in the list
                shell.P5 = 1; // field P5
                shell.e2 = null;
                shell.Y0.g("sv_select.ogg");
                shell.R4(shell.N3);
                return;
            }
            case 15:
                shell.U6("Turn off \"Use network-provided time\" to set date");
                return;
            case 16: { // set time: dialog 2 with the time of now
                Calendar calendar = Calendar.getInstance(shell.l3());
                calendar.setTime(shell.j3());
                shell.V5 = calendar.get(11);
                shell.W5 = calendar.get(12);
                shell.R5 = false;
                shell.P5 = 2; // field P5
                shell.e2 = null;
                shell.Y0.g("sv_select.ogg");
                shell.R4(shell.N3);
                return;
            }
            case 17:
                shell.U6("Turn off \"Use network-provided time\" to set time");
                return;
            case 18: // dock: window D4.e
                shell.Y0.g("v57_dock_click");
                shell.Z7(D4.e);
                return;
            case 19: // Wi-Fi panel of the system, otherwise the settings page
                if (!shell.B5("android.settings.panel.action.WIFI")) {
                    shell.B5("android.settings.WIFI_SETTINGS");
                }
                return;
            case 20:
                scanWifi(shell);
                return;
            case 21:
                shell.B6.clear(); // field B6
                shell.R4(shell.N3);
                return;
            case 22: // dock: people
                shell.Y0.g("v57_dock_click");
                shell.p5(D4.n);
                shell.a7 = 0;
                shell.g7 = true;
                shell.R4(shell.N3);
                return;
            case 23:
                shell.Z0.p();
                shell.R4(shell.N3);
                return;
            case 24:
                shell.c1("display_settings");
                return;
            case 25:
                shell.y5("android.settings.action.MANAGE_OVERLAY_PERMISSION");
                return;
            case 26:
                readGuardian(shell);
                return;
            case 27:
                shell.y5("android.settings.action.MANAGE_WRITE_SETTINGS");
                return;
            case 28:
                shell.e4();
                return;
            default:
                shell.a1.edit().putBoolean("direct_touch", true).putBoolean("free_teleport", true)
                        .putBoolean("auto_connections", true).putBoolean("boundaryless_mr", true)
                        .putBoolean("fast_hand_tracking", true).putBoolean("pt_hand_outline", true).apply();
                shell.Y0.g("sv_select.ogg");
                shell.U6("Experimental features reset to default");
                shell.R4(shell.N3);
                return;
        }
    }

    // Not a method in the app: case 3. Finds the 24 first pictures in the order of o.n(8), shows the list, then loads
    // a small picture (200) of each.
    private static void findPictures(J4 shell) {
        shell.getClass();
        ArrayList files = new ArrayList();
        File root = Environment.getExternalStorageDirectory();
        String[] folders = {"Download", "Pictures", "DCIM/Camera", "Oculus/Screenshots", "Pictures/Oculus"};
        for (int n = 0; n < 5; n++) {
            File[] list = new File(root, folders[n]).listFiles();
            if (list == null) {
                continue;
            }
            for (File file : list) {
                String name = file.getName().toLowerCase(Locale.ROOT);
                if (name.endsWith(".jpg") || name.endsWith(".jpeg") || name.endsWith(".png") || name.endsWith(".webp")) {
                    files.add(file);
                }
            }
        }
        Collections.sort(files, new n(8)); // class o.n
        while (files.size() > 24) {
            files.remove(files.size() - 1);
        }
        shell.k8 = files;
        for (int n = 0; n < 3; n++) {
            shell.R4(J4.L9[n]);
        }
        int count = files.size();
        for (int at = 0; at < count; at++) {
            File file = (File) files.get(at);
            android.graphics.Bitmap small = J4.V0(file, 200);
            synchronized (shell.l8) {
                shell.l8.put(file.getPath(), small);
            }
            for (int n = 0; n < 3; n++) {
                shell.R4(J4.L9[n]);
            }
        }
    }

    // Not a method in the app: case 20. Lists the Wi-Fi networks, each name once with its best signal.
    private static void scanWifi(J4 shell) {
        shell.getClass();
        try {
            Activity activity = shell.X0;
            if (activity.checkSelfPermission("android.permission.ACCESS_FINE_LOCATION") != 0) {
                activity.requestPermissions(new String[] {"android.permission.ACCESS_FINE_LOCATION"}, 202);
                shell.U6("Allow location permission to scan Wi-Fi networks");
                return;
            }
            WifiManager wifi = (WifiManager) activity.getApplicationContext().getSystemService("wifi");
            if (wifi == null) {
                return;
            }
            wifi.startScan();
            java.util.List results = wifi.getScanResults();
            if (results == null) {
                return;
            }
            LinkedHashMap best = new LinkedHashMap();
            for (Object item : results) {
                ScanResult result = (ScanResult) item;
                if (result.SSID == null || result.SSID.isEmpty()) {
                    continue;
                }
                ScanResult old = (ScanResult) best.get(result.SSID);
                if (old == null || result.level > old.level) {
                    best.put(result.SSID, result);
                }
            }
            ArrayList list = new ArrayList(best.values());
            Collections.sort(list, new n(13)); // class o.n
            shell.z6 = list;
            shell.R4(shell.N3);
        } catch (Throwable ignored) {
            shell.U6("Couldn't scan Wi-Fi");
        }
    }

    // Not a method in the app: case 26. Reads the boundary mode of the headset from dumpsys into J4.F9.
    private static void readGuardian(J4 shell) {
        shell.getClass();
        try {
            java.lang.Process process = new ProcessBuilder("dumpsys", "activity", "service", "com.oculus.guardian")
                    .redirectErrorStream(true).start();
            Pattern pattern = Pattern.compile("\"currentBoundMode\"\\s*:\\s*\"(\\w+)\"");
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    Matcher matcher = pattern.matcher(line);
                    if (!matcher.find()) {
                        continue;
                    }
                    String mode = matcher.group(1);
                    if (mode.equalsIgnoreCase("Roomscale")) {
                        mode = "Roomscale";
                    } else if (mode.equalsIgnoreCase("Stationary")) {
                        mode = "Stationary";
                    }
                    if (!mode.equals(shell.F9)) {
                        shell.F9 = mode;
                        for (int n = 0; n < 3; n++) {
                            shell.R4(J4.L9[n]);
                        }
                    }
                    break;
                }
            }
            process.destroy();
        } catch (Exception ignored) {
        } finally {
            shell.G9 = false;
        }
    }
}
