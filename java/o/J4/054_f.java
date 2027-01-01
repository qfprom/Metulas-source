// FRAGMENT
// "Add friend" button: with typed text it sends the friend request (I7), otherwise it opens the keyboard for "people_add".
// Suggested name: submitOrOpenAddFriend (lambda body)
public static void f(J4 self) {
    if (self.D3 && self.s2.equals("people_add")) {
        StringBuilder typed = self.L3;
        if (typed.length() > 0) {
            String userName = typed.toString();
            typed.setLength(0);
            self.E0();
            self.I7(userName.trim());
            return;
        }
    }
    self.v5("people_add", null);
}
