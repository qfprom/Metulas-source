// FRAGMENT
// Reads "dumpsys activity processes" and returns the first number that the pattern da finds, or -1.
// Suggested name: readForegroundPid. UNSURE: the meaning of the number depends on the pattern da.
public static int p8() {
    int found = -1;
    try {
        java.lang.Process process = (new ProcessBuilder(new String[]{"dumpsys", "activity", "processes"})).redirectErrorStream(true).start();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
            while (true) {
                String line = reader.readLine();
                if (line == null) {
                    break;
                }
                // Keeps reading to the end after the first hit, so that the process can finish.
                if (found <= 0) {
                    Matcher matcher = J4.da.matcher(line);
                    if (matcher.find()) {
                        found = Integer.parseInt(matcher.group(1));
                    }
                }
            }
        }
        process.waitFor();
    } catch (Exception error) {
        // ignored, the value found so far is returned
    }
    return found;
}
