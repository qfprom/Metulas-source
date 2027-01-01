// FRAGMENT
// Handles one key of the virtual keyboard: "\u0008" is backspace, "\n" is enter, all else is text. The field s2 names the input target.
// desk_* goes to the PC view, web goes to the browser, all others edit the buffer L3; enter runs the action of the target.
// Suggested name: onKeyboardKey
public final void E4(String keyText) {
    String key = keyText;
    String backspaceSound = "kb_backspace.ogg";
    String pressSound = "kb_press.ogg";
    V4 sounds = this.Y0;
    StringBuilder currentWord = this.I8;
    if (this.s2.startsWith("desk_")) {
        String casedKey;
        boolean printable;
        B20: {
            printable = !key.equals("\u0008") && !key.equals("\n");
            casedKey = printable && (this.G3 || this.G8) ? key.toUpperCase(Locale.ROOT) : key;
            if (printable) {
                if (!casedKey.equals(" ")) {
                    if (currentWord.length() >= 32) {
                        break B20;
                    }
                    currentWord.append(casedKey);
                    break B20;
                }
            } else if (!key.equals("\n") && currentWord.length() != 0) {
                currentWord.setLength(currentWord.length() - 1);
                break B20;
            }
            currentWord.setLength(0);
        }
        if (this.G3 && !this.G8) {
            this.G3 = false;
        }
        if (printable || !key.equals("\u0008")) {
            backspaceSound = pressSound;
        }
        sounds.g(backspaceSound);
        this.Y0().N(this.s2, casedKey);
        this.R4(3);
    } else {
        boolean toBrowser = this.s2.equals("web") && this.f9 != null;
        I5 store = this.V3;
        StringBuilder typed = this.L3;
        if (key.equals("\u0008")) {
            if (toBrowser) {
                this.f9.l(67);
                if (currentWord.length() > 0) {
                    currentWord.setLength(currentWord.length() - 1);
                }
            } else if (typed.length() > 0) {
                typed.setLength(typed.offsetByCodePoints(typed.length(), -1));
            }
            sounds.g(backspaceSound);
        } else if (key.equals("\n")) {
            if (this.C4()) {
                pressSound = "kb_transcribe_ding.ogg";
            }
            sounds.g(pressSound);
            currentWord.setLength(0);
            if (toBrowser) {
                this.f9.l(66);
            } else if ((this.s2.equals("people_chat") || this.s2.equals("chat")) && this.z7 != null) {
                String message = typed.toString().trim();
                typed.setLength(0);
                if (!message.isEmpty()) {
                    this.I6(this.z7, message);
                }
            } else if (this.s2.equals("url")) {
                f0 browser = this.f9;
                if (browser != null) {
                    browser.h(typed.toString());
                }
                typed.setLength(0);
                this.D3 = false;
            } else {
                B120: {
                    SharedPreferences prefs = this.a1;
                    String userName = "";
                    if (this.s2.equals("name") || this.s2.equals("setup_name")) {
                        String rawName = typed.toString().trim().replaceFirst("^@", userName);
                        T4 social = this.d1;
                        if (social == null) {
                            if (!rawName.isEmpty()) {
                                this.K7 = null;
                                prefs.edit().putString("profile_name", rawName).apply();
                                this.U6("Username set to @".concat(rawName));
                                typed.setLength(0);
                                this.R4(1);
                                this.R4(this.N3);
                            }
                        } else {
                            p3 claimResult = new p3(this, 10);
                            if (rawName != null) {
                                userName = rawName.trim().replaceFirst("^@", userName);
                            }
                            String nameError = social.C0(userName);
                            if (nameError == null) {
                                (new Thread(new i(social, userName, claimResult, 19), "metulas-claim")).start();
                            } else {
                                claimResult.a(nameError, false);
                            }
                        }
                    } else if (this.s2.equals("setup_pass")) {
                        String password = typed.toString();
                        typed.setLength(0);
                        if (password.length() >= 4) {
                            this.L7 = password;
                            sounds.g("sv_select.ogg");
                            this.U6("Backup password ready");
                        } else {
                            sounds.g("ui_select_neg_m.ogg");
                            this.U6("Password must be at least 4 characters");
                        }
                    } else {
                        if (this.s2.equals("login_user")) {
                            this.O7 = typed.toString().trim().replaceFirst("^@", userName);
                        } else if (this.s2.equals("login_pass")) {
                            this.P7 = typed.toString();
                        } else {
                            if (!this.s2.equals("acct_pass")) {
                                if (this.s2.equals("display_name")) {
                                    String displayName = typed.toString().trim();
                                    typed.setLength(0);
                                    if (displayName.isEmpty()) {
                                        break B120;
                                    }
                                    prefs.edit().putString("display_name", displayName).apply();
                                    this.L7();
                                    this.B6();
                                    sounds.g("sv_select.ogg");
                                    this.U6("Display name updated");
                                } else {
                                    if (!this.s2.equals("bio")) {
                                        if (this.s2.equals("new_account")) {
                                            this.h8 = typed.toString().trim();
                                            typed.setLength(0);
                                            this.R4(this.N3);
                                            break B120;
                                        }
                                        if (this.s2.equals("wifi_pass") && this.A6 != null) {
                                            String bio = typed.toString();
                                            typed.setLength(0);
                                            this.L0(this.A6, bio);
                                            this.A6 = null;
                                            break B120;
                                        }
                                        String friendName;
                                        if (this.s2.equals("people_add")) {
                                            friendName = typed.toString().trim().replaceFirst("^@", userName);
                                            typed.setLength(0);
                                            if (friendName.isEmpty()) {
                                                break B120;
                                            }
                                        } else {
                                            if (this.s2.equals("people_search")) {
                                                this.B7 = typed.toString().trim();
                                                break B120;
                                            }
                                            if (this.s2.equals("store_search")) {
                                                this.y9 = typed.toString().trim();
                                                this.z9 = null;
                                                this.h2 = 0.0f;
                                                if (this.o9 != 6 && (!this.x4() || this.h0 != 5)) {
                                                    store.E(this.y9);
                                                    break B120;
                                                }
                                                store.F(this.y9);
                                                break B120;
                                            }
                                            if (!this.s2.equals("friend")) {
                                                if (this.s2.equals("file_search")) {
                                                    this.Q8 = typed.toString().trim();
                                                    this.h2 = 0.0f;
                                                    break B120;
                                                }
                                                if (this.s2.equals("file_mkdir")) {
                                                    String folderName = typed.toString().trim();
                                                    typed.setLength(0);
                                                    if (folderName.isEmpty()) {
                                                        break B120;
                                                    }
                                                    if (!(new File(this.P0(), folderName)).mkdirs()) {
                                                        this.U6("Couldn\'t create folder");
                                                        break B120;
                                                    }
                                                    this.U6("Created ".concat(folderName));
                                                    break B120;
                                                }
                                                if (!this.s2.equals("file_rename") || this.T8 == null) {
                                                    break B120;
                                                }
                                                String fileName = typed.toString().trim();
                                                typed.setLength(0);
                                                if (!fileName.isEmpty()) {
                                                    File parent = this.T8.getParentFile();
                                                    if (this.T8.renameTo(new File(parent, fileName))) {
                                                        this.U6("Renamed to ".concat(fileName));
                                                        this.U3.c();
                                                    } else {
                                                        this.U6("Couldn\'t rename");
                                                    }
                                                }
                                                this.T8 = null;
                                                break B120;
                                            }
                                            friendName = typed.toString().trim().replaceFirst("^@", userName);
                                            if (friendName.isEmpty()) {
                                                break B120;
                                            }
                                        }
                                        this.I7(friendName);
                                        break B120;
                                    }
                                    String wifiPassword = typed.toString();
                                    typed.setLength(0);
                                    prefs.edit().putString("profile_bio", wifiPassword.trim()).apply();
                                    this.L7();
                                    this.B6();
                                    sounds.g("sv_select.ogg");
                                }
                                this.R4(this.N3);
                                break B120;
                            }
                            this.U7 = typed.toString();
                        }
                        typed.setLength(0);
                    }
                }
                this.D3 = false;
            }
        } else {
            if (this.G3 || this.G8) {
                key = key.toUpperCase(Locale.ROOT);
            }
            int maxLength = this.s2.equals("people_chat") ? 1000 : 200;
            if (toBrowser) {
                this.f9.B(key);
                if (key.equals(" ") || key.equals(".") || (key.equals(",") || key.equals("/"))) {
                    currentWord.setLength(0);
                } else if (currentWord.length() < 32) {
                    currentWord.append(key);
                }
            } else if (typed.length() < maxLength) {
                typed.append(key);
                if (key.equals(" ")) {
                    this.J4(typed.toString());
                }
            }
            if (this.G3 && !this.G8) {
                this.G3 = false;
            }
            sounds.g(pressSound);
        }
        if (!toBrowser) {
            if (this.s2.equals("people_search")) {
                this.B7 = typed.toString().trim();
            }
            if (this.s2.equals("store_search")) {
                String query = typed.toString().trim();
                this.y9 = query;
                if (query.isEmpty() || this.y9.length() >= 2) {
                    if (this.o9 == 6 || this.x4() && this.h0 == 5) {
                        store.F(this.y9);
                    } else {
                        store.E(this.y9);
                    }
                }
            }
            if (this.s2.equals("file_search")) {
                this.Q8 = typed.toString().trim();
            }
            if (this.s2.equals("url")) {
                this.E6(typed.toString());
            }
            this.h2 = 0.0f;
            this.l2 = 0.0f;
        }
        this.R4(3);
    }
    this.R4(this.N3);
}
