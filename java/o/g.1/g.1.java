package o;

import android.app.ActivityManager;
import android.app.ApplicationExitInfo;
import android.content.pm.InstallSourceInfo;
import android.content.pm.PackageManager;
import android.os.Environment;
import android.view.Display;
import com.stormwiwormpi.metulas.MainActivity;
import java.util.List;

// Wrappers for calls of newer Android versions (made by the compiler). Suggested name: ApiCalls.
// The class name is o.g; the folder has the suffix .1 because Windows ignores the letter case.
public abstract class g {

    // Android wrapper.
    public static int a(ApplicationExitInfo applicationExitInfo) {
        return applicationExitInfo.getReason();
    }

    // Android wrapper.
    public static long b(ApplicationExitInfo applicationExitInfo) {
        return applicationExitInfo.getTimestamp();
    }

    // Android wrapper.
    public static ApplicationExitInfo c(Object obj) {
        return (ApplicationExitInfo) obj;
    }

    // Android wrapper.
    public static InstallSourceInfo d(PackageManager packageManager, String str) throws Exception {
        return packageManager.getInstallSourceInfo(str);
    }

    // Android wrapper.
    public static Display e(MainActivity mainActivity) {
        return mainActivity.getDisplay();
    }

    // Android wrapper.
    public static String f(ApplicationExitInfo applicationExitInfo) {
        return applicationExitInfo.getProcessName();
    }

    // Android wrapper.
    public static String g(InstallSourceInfo installSourceInfo) {
        return installSourceInfo.getInstallingPackageName();
    }

    // Android wrapper.
    public static List h(ActivityManager activityManager) {
        return activityManager.getHistoricalProcessExitReasons(null, 0, 12);
    }

    // Android wrapper.
    public static boolean i() {
        return Environment.isExternalStorageManager();
    }

    // Android wrapper.
    public static int j(ApplicationExitInfo applicationExitInfo) {
        return applicationExitInfo.getPid();
    }
}
