// FRAGMENT
// Reads the imported environments in files/envs (scene.bin must exist, name.txt gives the name).
// Suggested name: loadCustomEnvs.
public final void N4() {
    ArrayList found = new ArrayList();
    File[] folders = new File(this.X0.getFilesDir(), "envs").listFiles();
    if (folders != null) {
        Arrays.sort(folders, new n(9));
        int count = folders.length;
        for (int i = 0; i < count; i++) {
            File folder = folders[i];
            if (folder.isDirectory() && new File(folder, "scene.bin").exists()) {
                String name = folder.getName();
                try {
                    name = new String(Files.readAllBytes(new File(folder, "name.txt").toPath()), "UTF-8").trim();
                } catch (Exception ex) {
                }
                found.add(new String[] {folder.getName(), name});
            }
        }
    }
    this.Y4 = (String[][]) found.toArray(new String[0][]);
}
