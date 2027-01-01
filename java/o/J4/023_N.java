// FRAGMENT
// Leaves a chat: deletes its stored messages and local lines. Suggested name: leaveChat
public static void N(J4 self, E4 person) {
    self.m7 = false;
    T4 social = self.d1;
    if (social != null) {
        String id = person.a;
        if (id != null && !id.isEmpty()) {
            social.g.remove(id);
            social.h.remove(id);
            social.c0();
            social.c.g();
        }
    }
    self.F7.remove(person.a);
    a.k("Left chat with @", person.b, self);
    self.R4(self.N3);
}
