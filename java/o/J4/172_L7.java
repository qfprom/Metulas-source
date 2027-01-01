// FRAGMENT
// Copies the live profile (names, bio, avatar) into the account record of the active account.
// Name collision: o.a is a class here; J4 has a field with the same name.
// Suggested name: syncActiveAccount
public final void L7() {
    ArrayList arrayList = this.Y7;
    int count = arrayList.size();
    int n1 = 0;
    while (n1 < count) {
        int n2 = n1 + 1;
        A4 objA4 = (A4) arrayList.get(n1);
        if (objA4.a.equals(this.a8)) {
            objA4.b = b1();
            objA4.c = W5();
            objA4.d = U5();
            SharedPreferences sharedPreferences = this.a1;
            objA4.e = a.b(sharedPreferences, "av_id", 0, 31, 0);
            objA4.f = sharedPreferences.getInt("avatar", -1);
            objA4.h = V5().exists() ? V5().getName() : "";
            objA4.i = T4.g(sharedPreferences);
            return;
        }
        n1 = n2;
    }
}
