// FRAGMENT
// Loads the headset accounts and tells whether the active one (a8) is an admin; true when it is not found.
// Suggested name: isActiveAccountAdmin
public final boolean n4() {
    this.p3();
    ArrayList accounts = this.Y7;
    int size = accounts.size();
    for (int i = 0; i < size; i++) {
        A4 account = (A4) accounts.get(i);
        if (account.a.equals(this.a8)) {
            return account.g;
        }
    }
    return true;
}
