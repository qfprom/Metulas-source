// FRAGMENT
// Saves the list of headset accounts (Y7) as JSON and the active account id (a8). Suggested name: saveAccounts
public final void B6() {
    try {
        JSONArray array = new JSONArray();
        ArrayList accounts = this.Y7;
        int count = accounts.size();
        for (int i = 0; i < count; i++) {
            A4 account = (A4) accounts.get(i);
            JSONObject json = new JSONObject();
            json.put("id", account.a);
            json.put("name", account.b);
            json.put("username", account.c);
            json.put("bio", account.d != null ? account.d : "");
            json.put("av", account.e);
            json.put("col", account.f);
            json.put("admin", account.g);
            json.put("photo", account.h != null ? account.h : "");
            json.put("avcfg", account.i != null ? account.i : "");
            array.put(json);
        }
        this.a1.edit().putString("headset_accounts_v1", array.toString()).putString("active_account_id", this.a8).apply();
    } catch (Throwable ignored) {
    }
}
