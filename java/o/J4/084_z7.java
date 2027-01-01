// FRAGMENT
// Logs one startup step with the uptime. Suggested name: logStartup
public static void z7(String step) {
    StringBuilder line = new StringBuilder("startup: ");
    long now = SystemClock.uptimeMillis();
    line.append(step);
    line.append(" at ");
    line.append(now);
    Log.w("Metulas", line.toString());
}
