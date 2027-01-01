// FRAGMENT
// Comparator: sorts apps by rank map, then by label. Suggested name: compareAppRank
public static int z(HashMap rank, s appA, s appB) {
    Integer rankA = (Integer) rank.get(appA.a);
    Integer rankB = (Integer) rank.get(appB.a);
    int a1 = rankA != null ? rankA.intValue() : 0x7FFFFFFF;
    int b1 = rankB != null ? rankB.intValue() : 0x7FFFFFFF;
    if (a1 != b1) {
        return Integer.compare(a1, b1);
    }
    return appA.b.compareToIgnoreCase(appB.b);
}
