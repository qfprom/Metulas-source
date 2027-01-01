// FRAGMENT
// Accepts a keyboard word suggestion: replaces the partly typed word in the active text target. Suggested name: applySuggestion
public final void l0(String word) {
    if (!word.isEmpty()) {
        boolean toBrowser = this.s2.equals("web") && this.f9 != null;
        boolean toUrl = this.s2.equals("url");
        String partial = this.S0();
        StringBuilder webWord = this.I8;
        if (this.s2.startsWith("desk_")) {
            int i = 0;
            while (i < partial.length()) {
                this.Y0().N(this.s2, "\u0008");
                i++;
            }
            this.Y0().N(this.s2, word.concat(" "));
            webWord.setLength(0);
            this.R4(3);
        } else {
            if (toBrowser) {
                int i2 = 0;
                while (i2 < partial.length()) {
                    this.f9.l(67);
                    i2++;
                }
                this.f9.B(word.concat(" "));
                webWord.setLength(0);
            } else {
                StringBuilder field = this.L3;
                if (partial.length() > 0 && field.length() >= partial.length()) {
                    field.setLength(field.length() - partial.length());
                }
                field.append(word);
                if (!toUrl && !this.s2.equals("name") && !this.s2.equals("setup_name") && !this.s2.equals("login_user")) {
                    field.append(' ');
                }
                this.J4(word);
                if (this.s2.equals("people_search")) {
                    this.B7 = field.toString().trim();
                }
                if (this.s2.equals("store_search")) {
                    this.y9 = field.toString().trim();
                }
                if (this.s2.equals("file_search")) {
                    this.Q8 = field.toString().trim();
                }
                if (toUrl) {
                    this.E6(field.toString());
                }
            }
            String sound = this.C4() ? "kb_transcribe_ding.ogg" : "kb_press.ogg";
            this.Y0.g(sound);
            this.R4(3);
            this.R4(this.N3);
        }
    }
}
