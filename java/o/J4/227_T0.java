// FRAGMENT
// Returns the file of an installed environment. Suggested name: envFile
public final File T0(String name) {
    File filesDir = this.X0.getFilesDir();
    return new File(filesDir, a.m("envs/", name));
}
