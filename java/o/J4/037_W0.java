// FRAGMENT
// Deletes a file or a whole folder tree.
// Suggested name: deleteRecursive
public static void W0(File file) {
    if (file != null && file.exists()) {
        if (file.isDirectory()) {
            File[] children = file.listFiles();
            if (children != null) {
                int count = children.length;
                for (int index = 0; index < count; index++) {
                    W0(children[index]);
                }
            }
        }
        file.delete();
    }
}
