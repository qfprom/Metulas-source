package o;

import android.content.AttributionSource;
import android.content.pm.PackageInstaller;
import android.hardware.BatteryState;
import android.view.InputDevice;

// Decompiled from o/r0.1 (the folder suffix only keeps class names apart). Names are the obfuscated ones.
// Helpers for new Android APIs.
public abstract class r0 {

    // Battery level.
    public static float a(BatteryState batteryState) {
        return batteryState.getCapacity();
    }

    // New AttributionSource builder.
    public static AttributionSource.Builder b(int n) {
        return new AttributionSource.Builder(n);
    }

    // Sets the package "com.android.shell".
    public static AttributionSource.Builder c(AttributionSource.Builder builder) {
        return builder.setPackageName("com.android.shell");
    }

    // Builds the AttributionSource.
    public static AttributionSource d(AttributionSource.Builder builder) {
        return builder.build();
    }

    // Battery of an input device.
    public static BatteryState e(InputDevice inputDevice) {
        return inputDevice.getBatteryState();
    }

    // AttributionSource class.
    public static Class f() {
        return AttributionSource.class;
    }

    // Empty.
    public static void g() {
    }

    // Installs without a question if Android allows it (2 = USER_ACTION_NOT_REQUIRED).
    public static void h(PackageInstaller.SessionParams sessionParams) {
        sessionParams.setRequireUserAction(2);
    }

    // True if there is a battery.
    public static boolean i(BatteryState batteryState) {
        return batteryState.isPresent();
    }
}
