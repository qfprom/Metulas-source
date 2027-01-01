// FRAGMENT
// Formats the shell time (j3) in the chosen time zone (l3).
// Suggested name: formatTime.
public final String G3(String pattern, Locale locale) {
    SimpleDateFormat format = new SimpleDateFormat(pattern, locale);
    format.setTimeZone(this.l3());
    return format.format(this.j3());
}
