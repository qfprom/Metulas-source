// FRAGMENT
// Shows a toast text. "@name: text" becomes a message toast. Suggested name: showToast.
// F1 is the menu clock in seconds; the toast is panel 6 and lasts 3.4 s (Rift: 4.4 s).
public final void U6(String text) {
    SharedPreferences prefs = this.a1;
    boolean doNotDisturb = prefs.getBoolean("dnd", false);
    if (!doNotDisturb && (!this.x4() || prefs.getBoolean("st_show_toasts", true))) {
        if (this.C7()) {
            // Toast inside the web page of the SteamVR menu (C7 is only true for r == 6). Kept: it is part of the shared toast code.
            String body;
            String category;
            String sender;
            String picture;
            if (text.startsWith("@")) {
                int nameEnd;
                for (nameEnd = 1; nameEnd < text.length() && text.charAt(nameEnd) != ' ' && text.charAt(nameEnd) != ':'; nameEnd++) {
                }
                String name = text.substring(1, nameEnd);
                String rest = text.substring(text.startsWith(": ", nameEnd) ? nameEnd + 2 : Math.min(text.length(), nameEnd + 1));
                String messageBody = text.startsWith(": ", nameEnd) || rest.isEmpty() ? rest : a.h(rest.substring(0, 1).toUpperCase(Locale.ROOT), rest.substring(1));
                T4 social = this.d1;
                if (social == null) {
                    picture = null;
                } else {
                    ArrayList contacts = social.t();
                    int contactCount = contacts.size();
                    picture = null;
                    for (int i = 0; i < contactCount; i++) {
                        R4 contact = (R4) contacts.get(i);
                        if (name.equals(contact.b)) {
                            String contactId = contact.a;
                            int hash = contactId.hashCode();
                            int avatarNumber = ((hash ^ hash >>> 16) & 0xfffffff) + 100000;
                            this.P0.put(Integer.valueOf(avatarNumber), contactId);
                            picture = String.format(Locale.ROOT, "/avatars/%08x%02x.png", new Object[]{Integer.valueOf(avatarNumber), Integer.valueOf(this.K5(contact))});
                        }
                    }
                }
                sender = name;
                category = "people";
                body = messageBody;
            } else {
                int colon = text.indexOf(": ");
                sender = colon <= 0 || colon > 26 ? null : text.substring(0, colon);
                picture = null;
                category = "";
                body = colon <= 0 || colon > 26 ? text : text.substring(colon + 2);
            }
            String title = sender != null ? sender : "Metulas";
            String image;
            if (picture != null) {
                image = picture;
            } else {
                String lower = text.toLowerCase(Locale.ROOT);
                image = "/overlays/thumbnail?key=metulas.".concat(category.equals("people") || lower.contains("party") || lower.contains("friend") ? "party" : lower.contains("photo") || lower.contains("screenshot") ? "camera" : lower.contains("record") ? "record" : lower.contains("video") ? "record" : "metulas");
            }
            this.d0.e("window.__mtNote", new Object[]{title, body, image, category});
            if (prefs.getBoolean("screen_reader", false)) {
                this.c7(text);
            }
        } else {
            this.Y0.f(0.6f, "oc_notif_toast.wav", true);
            this.t2 = text;
            this.F5 = text;
            double now = this.F1;
            this.l3 = now;
            this.m3 = now + (this.u4() ? 4.4 : 3.4);
            this.q2 = 0.0f;
            this.R4(6);
            if (prefs.getBoolean("screen_reader", false)) {
                this.c7(text);
            }
        }
    }
}
