package o;

/** One tab of the settings (J4.la): two texts and a list of texts. Suggested name: SettingsTab. */
public final class G4 {
    public final String a;
    public final String b;
    public final String[] c;

    // Keeps the values.
    public G4(String first, String second, String... list) {
        this.a = first;
        this.b = second;
        this.c = list;
    }
}
