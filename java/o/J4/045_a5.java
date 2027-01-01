// FRAGMENT
// Reads the Meta store id (12 or more digits) from the store link of an app (H5.m); null when there is none.
// Suggested name: getMetaStoreId
public static String a5(H5 app) {
    if (app != null && app.m != null) {
        Matcher matcher = Pattern.compile("(?:oculus|meta)\\.com/.*?(\\d{12,})").matcher(app.m);
        if (matcher.find()) {
            return matcher.group(1);
        }
    }
    return null;
}
