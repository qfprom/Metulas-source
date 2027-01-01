// FRAGMENT
// Compares two files for the files page with the sort M8; folders first when "foldersFirst" is set.
// Suggested name: compareFiles.
public final int I0(File left, File right, boolean foldersFirst) {
    if (foldersFirst && left.isDirectory() != right.isDirectory()) {
        if (!left.isDirectory()) {
            return 1;
        }
        return -1;
    }
    int sort = this.M8;
    if (sort == 0) {
        return Long.compare(right.lastModified(), left.lastModified());
    }
    if (sort == 1) {
        return Long.compare(left.lastModified(), right.lastModified());
    }
    if (sort == 2) {
        return Long.compare(right.length(), left.length());
    }
    if (sort == 3) {
        return Long.compare(left.length(), right.length());
    }
    return left.getName().compareToIgnoreCase(right.getName());
}
