// FRAGMENT
// Prefix "vcfg_<package>_" if the started app (U2, else v2) has its own value for this setting, otherwise null.
// Suggested name: perAppPrefix
public final String D5(String key) {
    String launchPackage = U2;
    String packageName = launchPackage == null ? v2 : launchPackage;
    if (packageName == null || !a1.contains("vcfg_" + packageName + "_" + key)) {
        return null;
    }
    return a.i("vcfg_", packageName, "_");
}
