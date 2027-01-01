// FRAGMENT
// Sets or removes (same reaction again) the reaction to a message and sends REACT to the contact. Suggested name: reactToMessage.
// The block up to c.g() is an inlined method of T4. Q4.e: reaction.
public static void y(J4 self, R4 contact, B4 message, String reaction) {
    T4 social = self.d1;
    String messageId = message.a;
    social.getClass();
    if (messageId != null && !messageId.isEmpty()) {
        List messages = (List) social.g.get(contact.a);
        String newReaction = reaction;
        if (messages != null) {
            synchronized (messages) {
                Iterator iterator = messages.iterator();
                while (iterator.hasNext()) {
                    Q4 entry = (Q4) iterator.next();
                    if (messageId.equals(entry.a)) {
                        newReaction = reaction.equals(entry.e) ? "" : reaction;
                        entry.e = newReaction;
                        break;
                    }
                }
            }
            social.c0();
        }
        String ownId = social.d;
        String ownName = T4.b0(social.P());
        String cleanId = T4.b0(messageId);
        String encoded = Base64.encodeToString(newReaction.getBytes(StandardCharsets.UTF_8), 2);
        StringBuilder packet = a.j("REACT|", ownId, "|", ownName, "|");
        packet.append(cleanId);
        packet.append("|");
        packet.append(encoded);
        social.l0(contact, packet.toString());
        social.c.g();
    }
    self.E7 = null;
    self.Y0.g("sv_select.ogg");
    self.R4(self.N3);
}
