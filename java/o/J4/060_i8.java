// FRAGMENT
// True if the Android version text is above 14, or has no number. Everything except digits and dots is removed first.
// Suggested name: isNewerThanAndroid14
public static boolean i8(String version) {
    String digits = version.replaceAll("[^0-9.]", "");
    if (!digits.isEmpty() && !digits.equals(".")) {
        try {
            return Float.parseFloat(digits) > Float.parseFloat("14");
        } catch (NumberFormatException error) {
            return true;
        }
    }
    return true;
}
