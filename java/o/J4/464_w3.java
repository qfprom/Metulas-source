// FRAGMENT
// Gives the name of an environment: 0..11 built in, from 12 imported.
// Suggested name: environmentName.
public final String w3(int index) {
    String[][] custom = this.Y4;
    if (index < 12) {
        return J4.V9[index];
    }
    int customIndex = index - 12;
    if (customIndex >= custom.length) {
        return "";
    }
    return custom[customIndex][1];
}
