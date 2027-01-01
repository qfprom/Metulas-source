// FRAGMENT
// True when the lower-case file name has a video extension.
// Suggested name: isVideoName
public static boolean D4(String text) {
    return text.endsWith(".mp4") || text.endsWith(".mkv") || text.endsWith(".webm") || text.endsWith(".mov");
}
