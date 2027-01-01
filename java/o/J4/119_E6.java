// FRAGMENT
// Sets the text of the address bar and looks up its search suggestions (cache n9, else a worker). Suggested name: updateUrlSuggestions.
public final void E6(String text) {
    String query = text != null ? text.trim() : "";
    this.l9 = query;
    if (query.isEmpty() || query.startsWith("http://") || query.startsWith("https://")) {
        this.m9 = Collections.EMPTY_LIST;
    } else {
        List cached = (List) this.n9.get(query.toLowerCase(Locale.ROOT));
        if (cached == null) {
            this.k9.execute(new b2(6, query, this));
        } else {
            this.m9 = cached;
            this.R4(this.N3);
        }
    }
}
