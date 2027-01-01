// FRAGMENT
// Unsends one own message: marks it in the local list and sends UNSEND to the contact. Suggested name: unsendMessage.
// The block up to c.g() is an inlined method of T4. Q4: a id, b own message, e reaction, f unsent.
public static void G(J4 self, R4 contact, B4 message) {
    T4 social = self.d1;
    String messageId = message.a;
    social.getClass();
    if (messageId != null && !messageId.isEmpty()) {
        List messages = (List) social.g.get(contact.a);
        if (messages != null) {
            synchronized (messages) {
                Iterator iterator = messages.iterator();
                while (iterator.hasNext()) {
                    Q4 entry = (Q4) iterator.next();
                    if (messageId.equals(entry.a) && entry.b) {
                        entry.f = true;
                        entry.e = "";
                        break;
                    }
                }
            }
            social.c0();
        }
        String ownId = social.d;
        String ownName = T4.b0(social.P());
        String cleanId = T4.b0(messageId);
        StringBuilder packet = a.j("UNSEND|", ownId, "|", ownName, "|");
        packet.append(cleanId);
        social.l0(contact, packet.toString());
        social.c.g();
    }
    self.E7 = null;
    self.Y0.g("ui_disappear.ogg");
    self.R4(self.N3);
}
