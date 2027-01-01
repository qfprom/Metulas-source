// FRAGMENT
// Moves a file or a whole folder: first by rename, else by copy and delete. Returns false if anything failed.
// Suggested name: moveRecursively
public static boolean b5(File from, File to) {
    boolean allMoved = true;
    if (!from.exists() || !to.exists() && from.renameTo(to)) {
        return true;
    }
    if (!from.isDirectory()) {
        File parent = to.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        if (to.exists()) {
            to.delete();
        }
        if (from.renameTo(to)) {
            return true;
        }
        try (FileInputStream in = new FileInputStream(from);
             FileOutputStream out = new FileOutputStream(to)) {
            byte[] buffer = new byte[65536];
            while (true) {
                int read = in.read(buffer);
                if (read == -1) {
                    break;
                }
                out.write(buffer, 0, read);
            }
        } catch (Throwable error) {
            return false;
        }
        from.delete();
        return true;
    }
    if (!to.exists() && !to.mkdirs()) {
        return false;
    }
    File[] children = from.listFiles();
    if (children != null) {
        for (int i = 0; i < children.length; i++) {
            File child = children[i];
            if (!J4.b5(child, new File(to, child.getName()))) {
                allMoved = false;
            }
        }
    }
    if (!allMoved) {
        return allMoved;
    }
    from.delete();
    return allMoved;
}
