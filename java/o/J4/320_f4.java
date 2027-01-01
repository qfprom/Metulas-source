// FRAGMENT
// Starts the import of an environment file, unless one runs already.
// Suggested name: importEnvironment.
public final void f4(File file) {
    if (this.S6 != null) {
        return;
    }
    this.S6 = file.getName();
    this.T6 = null;
    this.R4(this.N3);
    new Thread(new w3(this, file, 18), "metulas-env-import").start();
}
