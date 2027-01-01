package com.stormwiwormpi.metulas;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.Locale;

// Gives the system installer read access to an APK file of this app. Suggested name: ApkProvider.
public final class ApkProvider extends ContentProvider {
    // Nothing to set up.
    public ApkProvider() {
    }

    // Address of a file for the installer. Suggested name: uriFor.
    public static Uri a(File file) {
        return new Uri.Builder().scheme("content").authority("com.stormwiwormpi.metulas.apk")
                .path(file.getAbsolutePath()).build();
    }

    // Not supported.
    @Override
    public final int delete(Uri uri, String selection, String[] args) {
        return 0;
    }

    // APK type for names ending in .apk, else plain bytes.
    @Override
    public final String getType(Uri uri) {
        String path = uri.getPath();
        return path != null && path.toLowerCase(Locale.ROOT).endsWith(".apk")
                ? "application/vnd.android.package-archive" : "application/octet-stream";
    }

    // Not supported.
    @Override
    public final Uri insert(Uri uri, ContentValues values) {
        return null;
    }

    // Always ready.
    @Override
    public final boolean onCreate() {
        return true;
    }

    // Opens the file of the address read only. The original does not check which file it is.
    @Override
    public final ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
        String path = uri.getPath();
        File file = path == null ? null : new File(path);
        if (file == null || !file.isFile()) {
            throw new FileNotFoundException(String.valueOf(uri));
        }
        return ParcelFileDescriptor.open(file, 0x10000000);
    }

    // One row with name and size.
    @Override
    public final Cursor query(Uri uri, String[] columns, String selection, String[] args, String order) {
        String path = uri.getPath();
        File file = path == null ? null : new File(path);
        if (columns == null) {
            columns = new String[]{"_display_name", "_size"};
        }
        MatrixCursor cursor = new MatrixCursor(columns, 1);
        Object[] row = new Object[columns.length];
        for (int n = 0; n < columns.length; n++) {
            if ("_display_name".equals(columns[n])) {
                row[n] = file != null ? file.getName() : "file.apk";
            } else if ("_size".equals(columns[n])) {
                row[n] = Long.valueOf(file != null ? file.length() : 0L);
            }
        }
        cursor.addRow(row);
        return cursor;
    }

    // Not supported.
    @Override
    public final int update(Uri uri, ContentValues values, String selection, String[] args) {
        return 0;
    }
}
