// FRAGMENT
// Deletes a file or a whole folder. Suggested name: deleteRecursively.
public static void X0(File file) {
    if (file.isDirectory()) {
        File[] children = file.listFiles();
        if (children != null) {
            int count = children.length;
            for (int i = 0; i < count; i++) {
                J4.X0(children[i]);
            }
        }
    }
    file.delete();
}
