package o;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.os.Build;
import android.view.InputDevice;
import dalvik.system.PathClassLoader;
import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.lang.reflect.Method;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;

// Thread of the controller battery reader v0: 0 = v0.e(), other = the loop that reads both levels.
public final /* synthetic */ class s0 implements Runnable {
    public final /* synthetic */ int a;
    public final /* synthetic */ v0 b;

    // Stores reader and job.
    public /* synthetic */ s0(v0 reader, int action) {
        this.a = action;
        this.b = reader;
    }

    // Fills level[0] = left and level[1] = right (percent, -1 = unknown) from five sources, one after another
    // until both are known: power_supply files, input devices, Bluetooth, the Oculus class, dumpsys.
    // Then calls v0.f on a change and waits 4, 15 or 60 seconds.
    @Override
    public final void run() {
        switch (this.a) {
            case 0:
                this.b.e();
                return;
            default: {
                v0 reader = this.b;
                while (reader.h) {
                    reader.i = false;
                    if (!reader.j) { // j: paused
                        int[] level = {reader.c, reader.d};
                        if (level[0] < 0 || level[1] < 0) {
                            fromPowerSupply(level);
                        }
                        if ((level[0] < 0 || level[1] < 0) && Build.VERSION.SDK_INT >= 31) {
                            fromInputDevices(level);
                        }
                        if ((level[0] < 0 || level[1] < 0) && v0.a(reader.e)) {
                            fromBluetooth(reader, level);
                        }
                        if ((level[0] < 0 || level[1] < 0) && v0.s != Boolean.FALSE) {
                            fromOculusClass(level);
                        }
                        if ((level[0] < 0 || level[1] < 0)
                                && reader.e.checkSelfPermission("android.permission.DUMP") == 0) {
                            fromDump(level);
                        }
                        if (level[0] != reader.a || level[1] != reader.b) {
                            reader.a = level[0];
                            reader.b = level[1];
                            reader.f.run();
                        }
                    }
                    long wait = reader.j ? 60000L : reader.a < 0 || reader.b < 0 ? 4000L : 15000L;
                    synchronized (reader.g) {
                        if (reader.h && !reader.i) {
                            try {
                                reader.g.wait(wait);
                            } catch (InterruptedException e) {
                                return;
                            }
                        }
                    }
                }
                return;
            }
        }
    }

    // The five methods below are parts of run() in the original; they are split off only to be readable.

    // Source 1: /sys/class/power_supply. An error ends this source.
    private static void fromPowerSupply(int[] level) {
        try {
            File[] supplies = new File("/sys/class/power_supply").listFiles();
            if (supplies == null) {
                return;
            }
            for (File supply : supplies) {
                if (!supply.isDirectory()) {
                    continue;
                }
                String name = supply.getName().toLowerCase(Locale.ROOT);
                if (name.equals("battery") || name.equals("bms") || name.equals("usb")
                        || name.equals("dc") || name.equals("wireless")) {
                    continue;
                }
                String text = v0.d(new File(supply, "capacity"));
                if (text.isEmpty()) {
                    continue;
                }
                int percent;
                try {
                    percent = Integer.parseInt(text.trim());
                } catch (Exception e) {
                    continue;
                }
                if (percent < 0 || percent > 100) {
                    continue;
                }
                String about = (name + " " + v0.d(new File(supply, "model_name")) + " " + v0.d(new File(supply, "scope"))
                        + " " + v0.d(new File(supply, "uevent"))).toLowerCase(Locale.ROOT);
                if (about.contains("device") || about.contains("hid") || v0.b(about)) {
                    int side = v0.f(about);
                    if (side >= 0 && level[side] < 0) {
                        level[side] = percent;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
    }

    // Source 2: input devices of vendor 10291 or with a controller name; r0 is the class o/r0.
    private static void fromInputDevices(int[] level) {
        try {
            for (int id : InputDevice.getDeviceIds()) {
                InputDevice device = InputDevice.getDevice(id);
                if (device == null) {
                    continue;
                }
                String name = device.getName() == null ? "" : device.getName();
                if (device.getVendorId() != 10291 && !v0.b(name)) {
                    continue;
                }
                android.hardware.BatteryState battery = r0.e(device);
                if (battery == null || !r0.i(battery)) {
                    continue;
                }
                float capacity = r0.a(battery);
                if (capacity < 0.0f || Float.isNaN(capacity)) {
                    continue;
                }
                int percent = Math.max(0, Math.min(100, Math.round(capacity * 100.0f)));
                int side = v0.f(name);
                if (side >= 0 && level[side] < 0) {
                    level[side] = percent;
                }
            }
        } catch (Throwable ignored) {
        }
    }

    // Source 3: paired Bluetooth devices: saved value, hidden getBatteryLevel, else a connection with u0
    // whose answer arrives later (at most one try per device in 30 seconds).
    private static void fromBluetooth(v0 reader, int[] level) {
        try {
            BluetoothAdapter adapter = BluetoothAdapter.getDefaultAdapter();
            if (adapter == null || !adapter.isEnabled()) {
                return;
            }
            Set<BluetoothDevice> devices = adapter.getBondedDevices();
            if (devices == null) {
                return;
            }
            Method method;
            try {
                method = BluetoothDevice.class.getMethod("getBatteryLevel", (Class[]) null);
            } catch (Throwable e) {
                method = null;
            }
            for (BluetoothDevice device : devices) {
                String name = device.getName();
                if (!v0.b(name)) {
                    continue;
                }
                int side = v0.f(name);
                if (side < 0 || level[side] >= 0) {
                    continue;
                }
                String address = device.getAddress();
                int percent = -1;
                if (address != null) {
                    Integer saved = (Integer) reader.k.get(address);
                    if (saved != null) {
                        percent = saved.intValue();
                    }
                }
                if (percent < 0 && method != null) {
                    try {
                        Object value = method.invoke(device, (Object[]) null);
                        if (value instanceof Integer) {
                            percent = ((Integer) value).intValue();
                        }
                    } catch (Throwable ignored) {
                    }
                }
                if (percent >= 0 && percent <= 100) {
                    level[side] = percent;
                } else if (address != null) {
                    long now = System.currentTimeMillis();
                    Long last = (Long) reader.l.get(address);
                    if (last == null || now - last.longValue() > 30000L) {
                        reader.l.put(address, Long.valueOf(now));
                        try {
                            device.connectGatt(reader.e, false, new u0(reader, address), 2);
                        } catch (Throwable ignored) {
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
    }

    // Source 4: class com.oculus.os.Controllers of the system. Type 1 = left, type 0 = right.
    // v0.s remembers if the class exists.
    private static void fromOculusClass(int[] level) {
        try {
            Class<?> controllers;
            try {
                controllers = Class.forName("com.oculus.os.Controllers");
            } catch (Throwable missing) {
                if (!new File("/system_ext/framework/com.oculus.os.platform.jar").exists()
                        && !new File("/system/framework/com.oculus.os.platform.jar").exists()) {
                    v0.s = Boolean.FALSE;
                    return;
                }
                controllers = Class.forName("com.oculus.os.Controllers", true, new PathClassLoader(
                        "/system_ext/framework/com.oculus.os.platform.jar:/system/framework/com.oculus.os.platform.jar",
                        ClassLoader.getSystemClassLoader()));
            }
            v0.s = Boolean.TRUE;
            Object instance = controllers.getDeclaredConstructor((Class[]) null).newInstance((Object[]) null);
            Method getLevel;
            try {
                getLevel = controllers.getMethod("getBatteryLevel", new Class[]{Integer.TYPE});
            } catch (Throwable e) {
                getLevel = null;
            }
            int[] types = {0, 1};
            try {
                Object value = controllers.getMethod("getDeviceTypes", (Class[]) null).invoke(instance, (Object[]) null);
                if (value instanceof int[] && ((int[]) value).length > 0) {
                    types = (int[]) value;
                }
            } catch (Throwable ignored) {
            }
            if (getLevel != null) {
                for (int type : types) {
                    int side = type == 1 ? 0 : type == 0 ? 1 : -1;
                    if (side < 0 || level[side] >= 0) {
                        continue;
                    }
                    try {
                        Object value = getLevel.invoke(instance, new Object[]{Integer.valueOf(type)});
                        if (value instanceof Integer && ((Integer) value).intValue() >= 0
                                && ((Integer) value).intValue() <= 100) {
                            level[side] = ((Integer) value).intValue();
                        }
                    } catch (Throwable ignored) {
                    }
                }
            }
            if (level[0] < 0 || level[1] < 0) {
                Method getStatus = controllers.getMethod("getPairedDeviceStatus", new Class[]{Integer.TYPE});
                for (int type : types) {
                    int side = type == 1 ? 0 : type == 0 ? 1 : -1;
                    if (side < 0 || level[side] >= 0) {
                        continue;
                    }
                    Object status = getStatus.invoke(instance, new Object[]{Integer.valueOf(type)});
                    if (status == null) {
                        continue;
                    }
                    try {
                        Object value = status.getClass().getField("batteryLevel").get(status);
                        if (value instanceof Integer && ((Integer) value).intValue() >= 0
                                && ((Integer) value).intValue() <= 100) {
                            level[side] = ((Integer) value).intValue();
                        }
                    } catch (Throwable ignored) {
                    }
                }
            }
        } catch (Throwable ignored) {
        }
    }

    // Source 5: text of "dumpsys OVRRemoteService" with the patterns v0.p (side), v0.q and v0.r (percent).
    private static void fromDump(int[] level) {
        try {
            java.lang.Process dump = new ProcessBuilder(new String[]{"dumpsys", "OVRRemoteService"}).redirectErrorStream(true).start();
            try (BufferedReader lines = new BufferedReader(new InputStreamReader(dump.getInputStream()))) {
                int side = -1;
                String line;
                while ((line = lines.readLine()) != null) {
                    if (line.contains("== no device") || line.contains("Paired device:")) {
                        side = -1;
                    }
                    Matcher matcher = v0.p.matcher(line);
                    if (matcher.find()) {
                        String name = matcher.group(1).toLowerCase(Locale.ROOT);
                        if (name.startsWith("left") || name.equals("secondary")) {
                            side = 0;
                        } else if (name.startsWith("right") || name.equals("primary")) {
                            side = 1;
                        }
                    }
                    if (side < 0 || level[side] >= 0) {
                        continue;
                    }
                    int percent = -1;
                    boolean found = false;
                    Matcher first = v0.q.matcher(line);
                    if (first.find()) {
                        try {
                            percent = Integer.parseInt(first.group(1));
                            found = true;
                        } catch (Exception ignored) {
                        }
                    }
                    if (!found) {
                        Matcher second = v0.r.matcher(line);
                        if (second.find()) {
                            try {
                                percent = Integer.parseInt(second.group(1));
                            } catch (Exception ignored) {
                            }
                        }
                    }
                    if (percent >= 0 && percent <= 100) {
                        level[side] = percent;
                    }
                }
            }
            dump.waitFor();
        } catch (Throwable ignored) {
        }
    }
}
