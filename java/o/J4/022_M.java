// FRAGMENT
// Cancels a sent friend request and shows a toast.
// Name collision: o.a is a class here; J4 has a field with the same name.
// Suggested name: cancelFriendRequest
public static void M(J4 menu, R4 user) {
    T4 objT4 = menu.d1;
    objT4.getClass();
    user.k = false;
    if (user.c()) {
        objT4.f.remove(user.a);
    }
    objT4.e0();
    objT4.c.g();
    a.k("Cancelled request to @", user.b, menu);
    menu.R4(menu.N3);
}
