// FRAGMENT
// Maps an app entry to the built-in system icon index, or -1 if it has none. Suggested name: systemIconIndex.
// 0 store, 1 browser, 2 explore, 3 files, 4 gallery or file viewer, 5 settings, 6 camera or sharing, 7 tv, 8 people, 9 move.
public static int N7(s app) {
    String label = app.b.toLowerCase(Locale.ROOT);
    if (label.equals("store") || label.endsWith(" store")) {
        return 0;
    }
    if (label.equals("browser") || app.a.equals("com.oculus.browser")) {
        return 1;
    }
    if (label.contains("explore")) {
        return 2;
    }
    if (label.equals("files")) {
        return 3;
    }
    if (label.equals("file viewer") || label.equals("gallery")) {
        return 4;
    }
    if (label.equals("settings")) {
        return 5;
    }
    if (label.equals("tv") || app.a.equals("com.oculus.tv")) {
        return 7;
    }
    if (label.equals("people") || label.equals("social")) {
        return 8;
    }
    if (label.equals("camera") || label.equals("sharing") || app.a.equals("com.oculus.socialplatform")) {
        return 6;
    }
    if (label.contains("move") || app.a.equals("com.oculus.fitnesstracker")) {
        return 9;
    }
    return -1;
}
