// FRAGMENT
// Comparator for the chat list: newest last message first, then online people, then by name. Suggested name: compareChats.
public static int e(J4 self, E4 left, E4 right) {
    T4 social = self.d1;
    long leftTime;
    long rightTime;
    if (social == null) {
        leftTime = 0L;
        rightTime = 0L;
    } else {
        List leftMessages = social.s(left.a);
        List rightMessages = social.s(right.a);
        leftTime = leftMessages.isEmpty() ? 0L : ((Q4) leftMessages.get(leftMessages.size() - 1)).d;
        rightTime = rightMessages.isEmpty() ? 0L : ((Q4) rightMessages.get(rightMessages.size() - 1)).d;
    }
    if (leftTime != rightTime) {
        return Long.compare(rightTime, leftTime);
    }
    boolean leftOnline = left.e;
    if (leftOnline == right.e) {
        return left.b.compareToIgnoreCase(right.b);
    }
    if (!leftOnline) {
        return 1;
    }
    return -1;
}
