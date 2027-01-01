// FRAGMENT
// Id of an environment: 0..11 from the table ca, after that the added ones.
// Suggested name: environmentId
public final String t3(int index) {
    String[][] added = this.Y4;
    if (index < 12) {
        return J4.ca[index];
    }
    int addedIndex = index - 12;
    if (addedIndex >= added.length) {
        return "";
    }
    return added[addedIndex][0];
}
