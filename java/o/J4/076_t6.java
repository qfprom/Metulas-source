// FRAGMENT
// Moves the files of an app back from "<package>._metulas_bak" in Android/obb and Android/data.
// Suggested name: restoreBackupFolders.
public static void t6(String packageName) {
    if (packageName != null && !packageName.isEmpty()) {
        String[] roots = new String[] {"Android/obb", "Android/data"};
        for (int i = 0; i < 2; i++) {
            String root = roots[i];
            try {
                File rootDir = new File(Environment.getExternalStorageDirectory(), root);
                File target = new File(rootDir, packageName);
                File backup = new File(rootDir, packageName + "._metulas_bak");
                if (backup.isDirectory()) {
                    if (!target.exists()) {
                        target.mkdirs();
                    }
                    File[] children = backup.listFiles();
                    boolean allMoved = true;
                    if (children != null) {
                        int count = children.length;
                        for (int k = 0; k < count; k++) {
                            File child = children[k];
                            if (!J4.b5(child, new File(target, child.getName()))) {
                                allMoved = false;
                            }
                        }
                    }
                    if (allMoved) {
                        backup.delete();
                    }
                }
            } catch (Throwable ex) {
            }
        }
    }
}
