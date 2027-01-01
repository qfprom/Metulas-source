// FRAGMENT
// File for a custom thumbnail: files/custom_thumbs/<safe name>.png; creates the folder. Suggested name: getCustomThumbFile
// Note: o.a is the class "a" of package "o"; fields of J4 have the same names.
public final File U0(String name) {
    File folder = new File(this.X0.getFilesDir(), "custom_thumbs");
    folder.mkdirs();
    return new File(folder, o.a.h((name == null ? "" : name).replaceAll("[^a-zA-Z0-9._-]", "_"), ".png"));
}
