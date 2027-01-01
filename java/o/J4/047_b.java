// FRAGMENT
// Action on a person row: opens the chat with this person in the People window.
// Suggested name: openChatWith
public static void b(J4 menu, E4 person) {
    menu.a7 = 1;
    String personId = person.a;
    menu.z7 = personId;
    T4 social = menu.d1;
    if (social != null) {
        social.N(personId);
    }
    menu.R4(1);
    menu.R4(menu.N3);
}
