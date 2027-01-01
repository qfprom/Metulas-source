// FRAGMENT
// Writes a setting of type Boolean, Number or String and redraws; "clock24" also turns off "auto_24hour".
// Suggested name: putSetting
public final void m7(String key, Object value) {
    if ("clock24".equals(key)) {
        N6("auto_24hour", false);
    }
    if (value instanceof Boolean) {
        N6(key, ((Boolean) value).booleanValue());
    } else {
        SharedPreferences prefs = a1;
        if (value instanceof Number) {
            prefs.edit().putInt(key, ((Number) value).intValue()).apply();
        } else if (value instanceof String) {
            prefs.edit().putString(key, (String) value).apply();
        }
    }
    P4();
    R4(N3);
    R4(1);
}
