// FRAGMENT
// Loads the headset accounts from the preferences once; without any it creates the admin account. Suggested name: loadAccounts.
// Y7: accounts, a8: active id. A4: a id, b name, c user name, d bio, e avatar, f colour, g admin, h photo, i avatar config.
public final void p3() {
    if (this.Z7) {
        return;
    }
    this.Z7 = true;
    ArrayList accounts = this.Y7;
    accounts.clear();
    SharedPreferences prefs = this.a1;
    this.a8 = prefs.getString("active_account_id", "admin");
    String json = prefs.getString("headset_accounts_v1", "");
    if (!json.isEmpty()) {
        try {
            JSONArray array = new JSONArray(json);
            for (int i = 0; i < array.length(); i++) {
                JSONObject object = array.getJSONObject(i);
                A4 account = new A4();
                account.a = object.optString("id", "acct_" + i);
                String name = object.optString("name", "Quest User");
                account.b = name;
                account.c = object.optString("username", name);
                account.d = object.optString("bio", "");
                account.e = Math.max(0, Math.min(31, object.optInt("av", 0)));
                account.f = object.optInt("col", -1);
                account.g = object.optBoolean("admin", i == 0);
                account.h = object.optString("photo", "");
                account.i = object.optString("avcfg", "");
                accounts.add(account);
            }
        } catch (Throwable ignored) {
        }
    }
    if (accounts.isEmpty()) {
        A4 admin = new A4();
        admin.a = "admin";
        admin.b = this.b1();
        admin.c = this.W5();
        admin.d = this.U5();
        admin.e = a.b(prefs, "av_id", 0, 31, 0);
        admin.f = prefs.getInt("avatar", -1);
        admin.g = true;
        admin.h = this.V5().exists() ? this.V5().getName() : "";
        admin.i = T4.g(prefs);
        accounts.add(admin);
        this.a8 = "admin";
        this.B6();
    } else {
        this.L7();
    }
}
