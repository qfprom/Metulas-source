// FRAGMENT
// Text with free and total storage, in GB of 1.0E9 bytes; empty on an error.
// Suggested name: getStorageText
public static String F7() {
    try {
        StatFs statFs = new StatFs(Environment.getDataDirectory().getPath());
        return String.format(Locale.US, "%.2f GB free of %.2f GB", new Object[] {Double.valueOf((double) statFs.getAvailableBytes() / 1000000000.0), Double.valueOf((double) statFs.getTotalBytes() / 1000000000.0)});
    } catch (Exception e) {
        return "";
    }
}
