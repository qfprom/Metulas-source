// FRAGMENT
// Returns the cache file of an environment thumbnail. Suggested name: envThumbFile
public final File S7(int envId) {
    File filesDir = this.X0.getFilesDir();
    return new File(filesDir, a.i("env_thumbs/v2_", this.t3(envId), ".png"));
}
