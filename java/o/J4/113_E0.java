// FRAGMENT
// Closes the keyboard. Clears the typed text for names, addresses and passwords.
// Suggested name: closeKeyboard
public final void E0() {
    if (!this.D3) {
        return;
    }
    this.D3 = false;
    if (this.s2.equals("name") || this.s2.equals("url") || (this.s2.equals("wifi_pass") || this.s2.equals("setup_pass")) || (this.s2.equals("login_pass") || this.s2.equals("acct_pass"))) {
        this.L3.setLength(0);
    }
    this.R4(this.N3);
}
