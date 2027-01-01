// FRAGMENT
// Index of the next environment that still needs a preview picture, or -1. Goes to the native side in J3[14].
// Suggested name: nextEnvThumbIndex
public final int T7() {
    if (!this.b5) {
        return -1;
    }
    int i = 0;
    while (true) {
        if (i >= this.s3()) {
            return -1;
        }
        if (this.Z4[i] == null && !this.a5[i]) {
            return i;
        }
        i += 1;
    }
}
