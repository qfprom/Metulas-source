// FRAGMENT
// Returns the texts of the question box: title, text, note, button no, button yes. reason: 4 is 32-bit, 3 closed itself, 2 stopped, otherwise opens normally.
// Name collision: o.a is a class here; J4 has a field with the same name.
// Suggested name: openInsideTexts
public final String[] o0(s app, int reason) {
    Activity activity = this.X0;
    String text = "The menu isn't inside the game then. Press the Meta button to open it: the game pauses".concat(z5.M(activity) ? ", and a 3D picture of it stays around the menu." : " behind it.");
    if (reason != 4) {
        if (reason != 3) {
            if (reason != 2) {
                String text2 = f1.w(activity, app.a);
                return new String[] {a.h(app.b, " opens normally"), !"checks".equals(text2) && !"asks".equals(text2) ? "This app can't run inside Metulas, so it opens as its own app, with your account and your saves." : "This game checks that it's the original from the store. Metulas leaves it alone and opens it as its own app, with your account, your saves and its servers.", text, "Don't show again", "Open"};
            }
            return new String[] {a.h(app.b, " closed itself"), "It asked Meta whether you have it, and Meta saw Metulas there instead of the game. From now on it opens normally, with your account and your saves.", text, "Not now", "Open"};
        }
        return new String[] {a.h(app.b, " stopped"), "Something went wrong while it ran inside Metulas.", "Try it again, or let it open normally from now on, as its own app with its own saves.", "Open normally", "Try again"};
    }
    return new String[] {a.h(app.b, " is a 32-bit game"), "The headset can't run it in the same app as Metulas. Metulas brings a small second app for such games, so that the menu is in them too.", "The headset asks you once whether it may be installed.", "Open normally", "Add it"};
}
