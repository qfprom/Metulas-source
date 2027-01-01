// FRAGMENT
// Makes a preference key belong to the current account: adds "_<account id>" except for "admin".
// Suggested name: accountKey
public final String c0(String key) {
    String accountId = a8;
    if (accountId != null && !accountId.isEmpty() && !"admin".equals(a8)) {
        return a.n(key, "_", a8);
    }
    return key;
}
