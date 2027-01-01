// FRAGMENT
// Opens the keyboard for an input target and fills the buffer L3 with its current text.
// Suggested name: openKeyboard
public final void v5(String target, String text) {
    if (!target.equals(this.s2)) {
        this.L3.setLength(0);
    }
    this.s2 = target;
    if (text != null) {
        this.L3.setLength(0);
        this.L3.append(text);
    }
    if (target.equals("name") || target.equals("setup_name")) {
        this.L3.setLength(0);
        this.L3.append(this.a1.getString("profile_name", ""));
    }
    if (target.equals("display_name")) {
        this.L3.setLength(0);
        this.L3.append(this.b1());
    }
    if (target.equals("bio")) {
        this.L3.setLength(0);
        this.L3.append(this.U5());
    }
    if (target.equals("new_account")) {
        this.L3.setLength(0);
        StringBuilder typed = this.L3;
        String newName = this.h8;
        if (newName == null) {
            typed.append("");
        } else {
            typed.append(newName);
        }
    }
    if (target.equals("people_search")) {
        this.L3.setLength(0);
        StringBuilder typed2 = this.L3;
        String peopleQuery = this.B7;
        if (peopleQuery == null) {
            typed2.append("");
        } else {
            typed2.append(peopleQuery);
        }
    }
    if (target.equals("store_search")) {
        this.L3.setLength(0);
        StringBuilder typed3 = this.L3;
        String storeQuery = this.y9;
        if (storeQuery == null) {
            typed3.append("");
        } else {
            typed3.append(storeQuery);
        }
    }
    if (target.equals("people_add")) {
        this.L3.setLength(0);
    }
    if (target.equals("meta_user")) {
        this.L3.setLength(0);
        SharedPreferences prefs = this.a1;
        this.L3.append(prefs.getString("meta_username", prefs.getString("profile_name", "")));
    }
    if (target.equals("wifi_pass") || target.equals("setup_pass") || (target.equals("login_pass") || target.equals("acct_pass"))) {
        this.L3.setLength(0);
    }
    if (target.equals("login_user")) {
        this.L3.setLength(0);
        StringBuilder typed4 = this.L3;
        String loginUser = this.O7;
        if (loginUser == null) {
            typed4.append("");
        } else {
            typed4.append(loginUser);
        }
    }
    if (target.equals("url")) {
        f0 browser = this.f9;
        if (browser != null && browser.y() != null) {
            this.L3.setLength(0);
            if (!this.f9.y().b.startsWith("https://metulas.local/browser/newtab.html")) {
                this.L3.append(this.f9.y().b);
            }
            this.E6(this.L3.toString());
        }
    }
    this.I8.setLength(0);
    this.F8 = 0;
    this.D3 = true;
    this.R4(3);
    this.R4(this.N3);
}
