package o;

import android.content.ComponentName;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.res.AssetManager;
import android.content.res.Resources;
import android.database.DatabaseErrorHandler;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.os.Environment;
import android.os.Process;
import android.util.Log;
import android.view.LayoutInflater;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;

/**
 * Context for a game that runs inside the app: own package name, files and resources. Suggested name: GameContext.
 * d1 = the loaded game: a=context of Metulas, b=package context of the game, c=package name, d=ApplicationInfo,
 * e=class loader, f=data folder, g=external data folder, h=Application.
 */
public final class c1 extends ContextWrapper {
    static volatile int asMetulas;               // thread id that sees the package name of Metulas; 0 = none

    public final d1 a;
    public final Context b;                      // context of Metulas

    public c1(Context base, d1 game) {
        super(base);
        this.a = game;
        this.b = game.a;
    }

    // Permission result: storage permissions count as granted when g.i() is true.
    // UNSURE: g.i() is probably "may manage all files". Suggested name: storagePermission.
    public static int a(int result, String permission) {
        if (result != 0 && (permission.equals("android.permission.READ_EXTERNAL_STORAGE")
                || permission.equals("android.permission.WRITE_EXTERNAL_STORAGE")) && o.g.i()) {
            return 0;
        }
        return result;
    }

    // True when the intent is for the game itself. Suggested name: isOwnIntent.
    public final boolean b(Intent intent) {
        if (intent.getComponent() != null) {
            return this.a.c.equals(intent.getComponent().getPackageName());
        }
        return this.a.c.equals(intent.getPackage());
    }

    // Blocked for components of the game itself; others go through. Result when blocked: false.
    @Override
    public final boolean bindService(Intent intent, ServiceConnection connection, int flags) {
        if (!this.b(intent)) {
            return super.bindService(intent, connection, flags);
        }
        Log.w("MetulasGame", "without service ".concat(String.valueOf(intent.getComponent())));
        return false;
    }

    // System result, then a().
    @Override
    public final int checkCallingOrSelfPermission(String permission) {
        return a(super.checkCallingOrSelfPermission(permission), permission);
    }

    // System result, then a() when it is about this app.
    @Override
    public final int checkPermission(String permission, int pid, int uid) {
        int result = super.checkPermission(permission, pid, uid);
        return uid == Process.myUid() ? a(result, permission) : result;
    }

    // System result, then a().
    @Override
    public final int checkSelfPermission(String permission) {
        return a(super.checkSelfPermission(permission), permission);
    }

    // No separate storage: returns this.
    @Override
    public final Context createDeviceProtectedStorageContext() {
        return this;
    }

    // This context for the package of the game.
    @Override
    public final Context createPackageContext(String packageName, int flags) throws
            android.content.pm.PackageManager.NameNotFoundException {
        return this.a.c.equals(packageName) ? this : super.createPackageContext(packageName, flags);
    }

    // Names in "databases", never null.
    @Override
    public final String[] databaseList() {
        String[] names = new File(this.a.f, "databases").list();
        return names == null ? new String[0] : names;
    }

    // Deletes a database of the game.
    @Override
    public final boolean deleteDatabase(String name) {
        return SQLiteDatabase.deleteDatabase(this.getDatabasePath(name));
    }

    // Deletes a file of the game.
    @Override
    public final boolean deleteFile(String name) {
        return this.getFileStreamPath(name).delete();
    }

    // Preferences are stored by Metulas as "game_<package>_<name>".
    @Override
    public final boolean deleteSharedPreferences(String name) {
        return this.b.deleteSharedPreferences("game_" + this.a.c + "_" + name);
    }

    // Names in the files folder, never null.
    @Override
    public final String[] fileList() {
        String[] names = this.getFilesDir().list();
        return names == null ? new String[0] : names;
    }

    // Application of the game, or this while it does not exist.
    @Override
    public final Context getApplicationContext() {
        return this.a.h != null ? this.a.h : this;
    }

    // ApplicationInfo of the game.
    @Override
    public final ApplicationInfo getApplicationInfo() {
        return this.a.d;
    }

    // Assets of the game.
    @Override
    public final AssetManager getAssets() {
        return this.a.b.getAssets();
    }

    // Folder "cache", made when missing.
    @Override
    public final File getCacheDir() {
        File dir = new File(this.a.f, "cache");
        if (!dir.isDirectory()) {
            dir.mkdirs();
        }
        return dir;
    }

    // Class loader of the game.
    @Override
    public final ClassLoader getClassLoader() {
        return this.a.e;
    }

    // Folder "code_cache", made when missing.
    @Override
    public final File getCodeCacheDir() {
        File dir = new File(this.a.f, "code_cache");
        if (!dir.isDirectory()) {
            dir.mkdirs();
        }
        return dir;
    }

    // Data folder of the game.
    @Override
    public final File getDataDir() {
        return this.a.f;
    }

    // Full paths stay; other names are in "databases", made when missing.
    @Override
    public final File getDatabasePath(String name) {
        if (name.startsWith("/")) {
            return new File(name);
        }
        File dir = new File(this.a.f, "databases");
        if (!dir.isDirectory()) {
            dir.mkdirs();
        }
        return new File(dir, name);
    }

    // Folder "app_<name>", made when missing.
    @Override
    public final File getDir(String name, int mode) {
        File dir = new File(this.a.f, o.a.m("app_", name));
        if (!dir.isDirectory()) {
            dir.mkdirs();
        }
        return dir;
    }

    // External folder "cache", made when missing.
    @Override
    public final File getExternalCacheDir() {
        File dir = new File(this.a.g, "cache");
        if (!dir.isDirectory()) {
            dir.mkdirs();
        }
        return dir;
    }

    // Only getExternalCacheDir.
    @Override
    public final File[] getExternalCacheDirs() {
        return new File[] {this.getExternalCacheDir()};
    }

    // External folder "files" or a folder in it, made when missing.
    @Override
    public final File getExternalFilesDir(String type) {
        File dir = new File(this.a.g, "files");
        if (type != null) {
            dir = new File(dir, type);
        }
        if (!dir.isDirectory()) {
            dir.mkdirs();
        }
        return dir;
    }

    // Only getExternalFilesDir.
    @Override
    public final File[] getExternalFilesDirs(String type) {
        return new File[] {this.getExternalFilesDir(type)};
    }

    // External folder "media", made when missing.
    @Override
    public final File[] getExternalMediaDirs() {
        File dir = new File(this.a.g, "media");
        if (!dir.isDirectory()) {
            dir.mkdirs();
        }
        return new File[] {dir};
    }

    // File in the files folder.
    @Override
    public final File getFileStreamPath(String name) {
        return new File(this.getFilesDir(), name);
    }

    // Folder "files", made when missing.
    @Override
    public final File getFilesDir() {
        File dir = new File(this.a.f, "files");
        if (!dir.isDirectory()) {
            dir.mkdirs();
        }
        return dir;
    }

    // Folder "no_backup", made when missing.
    @Override
    public final File getNoBackupFilesDir() {
        File dir = new File(this.a.f, "no_backup");
        if (!dir.isDirectory()) {
            dir.mkdirs();
        }
        return dir;
    }

    // The real obb folder of the game (this is f1's obb method, inlined).
    @Override
    public final File getObbDir() {
        return new File(Environment.getExternalStorageDirectory(), "Android/obb/".concat(this.a.c));
    }

    // Only getObbDir.
    @Override
    public final File[] getObbDirs() {
        return new File[] {this.getObbDir()};
    }

    // Package name of Metulas, as the system expects.
    @Override
    public final String getOpPackageName() {
        return this.b.getOpPackageName();
    }

    // APK of the game.
    @Override
    public final String getPackageCodePath() {
        return this.a.d.sourceDir;
    }

    // Package name of the game; of Metulas on the thread in asMetulas.
    @Override
    public final String getPackageName() {
        if (asMetulas != 0 && asMetulas == Process.myTid()) {
            return this.b.getPackageName();
        }
        return this.a.c;
    }

    // APK of the game.
    @Override
    public final String getPackageResourcePath() {
        return this.a.d.sourceDir;
    }

    // Resources of the game.
    @Override
    public final Resources getResources() {
        return this.a.b.getResources();
    }

    // Preferences are stored by Metulas as "game_<package>_<name>", always private.
    @Override
    public final SharedPreferences getSharedPreferences(String name, int mode) {
        return this.b.getSharedPreferences("game_" + this.a.c + "_" + name, 0);
    }

    // Layout inflater for this context; other services from Metulas, else from the base context.
    @Override
    public final Object getSystemService(String name) {
        if ("layout_inflater".equals(name)) {
            Object service = super.getSystemService(name);
            return service instanceof LayoutInflater ? ((LayoutInflater) service).cloneInContext(this) : service;
        }
        Object service = this.b.getSystemService(name);
        return service != null ? service : super.getSystemService(name);
    }

    // Nothing to move: true.
    @Override
    public final boolean moveDatabaseFrom(Context source, String name) {
        return true;
    }

    // Nothing to move: true.
    @Override
    public final boolean moveSharedPreferencesFrom(Context source, String name) {
        return true;
    }

    // Reads a file of the game.
    @Override
    public final FileInputStream openFileInput(String name) throws FileNotFoundException {
        return new FileInputStream(this.getFileStreamPath(name));
    }

    // Writes a file of the game; mode 0x8000 (MODE_APPEND) appends.
    @Override
    public final FileOutputStream openFileOutput(String name, int mode) throws FileNotFoundException {
        return new FileOutputStream(this.getFileStreamPath(name), (mode & 0x8000) != 0);
    }

    // Opens a database of the game by its full path, mode 0.
    @Override
    public final SQLiteDatabase openOrCreateDatabase(String name, int mode, SQLiteDatabase.CursorFactory factory) {
        return this.b.openOrCreateDatabase(this.getDatabasePath(name).getPath(), 0, factory);
    }

    // The same with an error handler.
    @Override
    public final SQLiteDatabase openOrCreateDatabase(String name, int mode, SQLiteDatabase.CursorFactory factory,
            DatabaseErrorHandler handler) {
        return this.b.openOrCreateDatabase(this.getDatabasePath(name).getPath(), 0, factory, handler);
    }

    // Changes the intent with f1.p first.
    @Override
    public final void startActivity(Intent intent) {
        super.startActivity(f1.p(intent));
    }

    // Changes the intent with f1.p first.
    @Override
    public final void startActivity(Intent intent, Bundle options) {
        super.startActivity(f1.p(intent), options);
    }

    // Blocked for components of the game itself; others go through. Result when blocked: null.
    @Override
    public final ComponentName startForegroundService(Intent intent) {
        if (!this.b(intent)) {
            return super.startForegroundService(intent);
        }
        Log.w("MetulasGame", "without service ".concat(String.valueOf(intent.getComponent())));
        return null;
    }

    // Blocked for components of the game itself; others go through. Result when blocked: null.
    @Override
    public final ComponentName startService(Intent intent) {
        if (!this.b(intent)) {
            return super.startService(intent);
        }
        Log.w("MetulasGame", "without service ".concat(String.valueOf(intent.getComponent())));
        return null;
    }

    // False for components of the game itself.
    @Override
    public final boolean stopService(Intent intent) {
        return !this.b(intent) && super.stopService(intent);
    }
}
