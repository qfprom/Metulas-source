// FRAGMENT
// Checks a username and sends a friend request on a new thread.
// Suggested name: addFriendByName.
public final void I7(String username) {
    T4 social = this.d1;
    if (social == null) {
        return;
    }
    p3 result = new p3(this, 15);
    if (social.I()) {
        result.a("Sign in with an account to add friends", false);
        return;
    }
    String name = username == null ? "" : username.trim().replaceFirst("^@", "");
    if (name.length() < 3) {
        result.a("Enter a valid username", false);
        return;
    }
    if (!name.matches("[A-Za-z0-9._-]+")) {
        result.a("Invalid username", false);
        return;
    }
    if (!name.equalsIgnoreCase(social.P())) {
        new Thread(new i(social, name, result, 18), "metulas-add-user").start();
        return;
    }
    result.a("You can't add yourself", false);
}
