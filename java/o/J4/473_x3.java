// FRAGMENT
// Runs a spoken command. Returns false if nothing matched. The wake words (meta, oculus, quest, metulas) are removed first.
// Suggested name: runVoiceCommand
public final boolean x3(String spoken) {
    String command = spoken.trim().toLowerCase(Locale.US).replaceAll("^(hey |ok |okay )?(meta|oculus|quest|metulas)[, ]*", "").replaceAll("[.!?]+$", "").trim();
    if (command.isEmpty()) {
        return false;
    }
    if (command.equals("go home") || command.equals("home") || (command.equals("close window") || command.equals("close menu")) || command.equals("hide menu")) {
        this.F0(true);
        this.U6("Voice: Going Home");
        return true;
    }
    if (command.contains("recenter") || command.contains("reset view") || command.equals("reset")) {
        this.f6();
        this.U6("Voice: View reset");
        return true;
    }
    if (command.contains("take a photo") || command.contains("take photo") || (command.contains("screenshot") || command.contains("capture photo")) || command.equals("photo")) {
        this.P7();
        this.U6("Voice: Taking photo");
        return true;
    }
    if (command.contains("stop recording") || command.contains("stop video")) {
        if (this.t4()) {
            this.b8();
        }
        this.U6("Voice: Recording stopped");
        return true;
    }
    if (command.contains("record video") || command.contains("start recording") || command.contains("record screen")) {
        if (!this.t4()) {
            this.b8();
        }
        this.U6("Voice: Recording started");
        return true;
    }
    if (command.contains("passthrough on") || command.contains("enable passthrough") || (command.contains("turn on passthrough") || command.equals("passthrough"))) {
        if (this.v3() != 2) {
            this.a8();
        }
        this.U6("Voice: Passthrough ".concat(this.v3() == 2 ? "on" : "toggled"));
        return true;
    }
    if (command.contains("passthrough off") || command.contains("disable passthrough") || (command.contains("turn off passthrough") || command.contains("exit passthrough"))) {
        if (this.v3() == 2) {
            this.a8();
        }
        this.U6("Voice: Passthrough off");
        return true;
    }
    if (command.contains("night mode on") || command.contains("night display on") || command.contains("turn on night")) {
        this.N6("night", true);
        this.U6("Voice: Night mode on");
        return true;
    }
    if (command.contains("night mode off") || command.contains("night display off") || command.contains("turn off night")) {
        this.N6("night", false);
        this.U6("Voice: Night mode off");
        return true;
    }
    if (command.contains("do not disturb on") || command.contains("turn on do not disturb") || command.equals("dnd on")) {
        this.N6("sounds", false);
        this.U6("Voice: Do Not Disturb on");
        return true;
    }
    if (command.contains("do not disturb off") || command.contains("turn off do not disturb") || command.equals("dnd off")) {
        this.N6("sounds", true);
        this.U6("Voice: Do Not Disturb off");
        return true;
    }
    if (command.contains("unmute")) {
        if (this.y4()) {
            this.c8();
        }
        this.U6("Voice: Microphone unmuted");
        return true;
    }
    if (command.equals("mute") || command.contains("mute microphone") || command.contains("mute mic")) {
        if (!this.y4()) {
            this.c8();
        }
        this.U6("Voice: Microphone muted");
        return true;
    }
    if (command.contains("hand tracking on") || command.contains("enable hand tracking")) {
        this.N6("hand_tracking", true);
        this.U6("Voice: Hand tracking on");
        return true;
    }
    if (command.contains("hand tracking off") || command.contains("disable hand tracking")) {
        this.N6("hand_tracking", false);
        this.U6("Voice: Hand tracking off");
        return true;
    }
    if (command.contains("switch view") || command.contains("toggle view")) {
        this.N6("full_view", this.a1.getBoolean("full_view", false) ^ true);
        this.U6("Voice: Switched view");
        return true;
    }
    if (command.contains("near view") || command.contains("tablet mode")) {
        this.N6("full_view", false);
        this.U6("Voice: Near view");
        return true;
    }
    if (command.contains("far view") || command.contains("curved view")) {
        this.N6("full_view", true);
        this.U6("Voice: Far curved view");
        return true;
    }
    if (command.contains("volume up") || command.equals("louder")) {
        this.Q6(Math.min(1.0f, this.o8() + 0.15f));
        this.U6("Voice: Volume " + Math.round(this.o8() * 100.0f) + "%");
        return true;
    }
    if (command.contains("volume down") || command.equals("quieter")) {
        this.Q6(Math.max(0.0f, this.o8() - 0.15f));
        this.U6("Voice: Volume " + Math.round(this.o8() * 100.0f) + "%");
        return true;
    }
    if (command.startsWith("set volume") || command.startsWith("volume ")) {
        Matcher matcher = Pattern.compile("(\\d+)").matcher(command);
        if (matcher.find()) {
            int percent = Math.max(0, Math.min(100, Integer.parseInt(matcher.group(1))));
            this.Q6((float) percent / 100.0f);
            this.U6("Voice: Volume " + percent + "%");
            return true;
        }
    }
    if (command.contains("brightness up") || command.equals("brighter")) {
        this.J6(Math.min(1.0f, this.N3() + 0.18f));
        this.U6("Voice: Brightness " + Math.round(this.N3() * 100.0f) + "%");
        return true;
    }
    if (command.contains("brightness down") || command.equals("dimmer")) {
        this.J6(Math.max(0.05f, this.N3() - 0.18f));
        this.U6("Voice: Brightness " + Math.round(this.N3() * 100.0f) + "%");
        return true;
    }
    if (command.contains("what time") || command.equals("time")) {
        a.k("It\'s ", this.G3("h:mm a", Locale.getDefault()), this);
        return true;
    }
    if (command.contains("battery")) {
        a.k("Headset battery: ", this.b4 >= 0 ? a.e(this.b4, "%") : "--", this);
        return true;
    }
    if (command.contains("v57") || command.contains("version 57")) {
        this.s6(1);
        return true;
    }
    if (command.contains("v41") || command.contains("v44") || command.contains("classic menu")) {
        this.s6(0);
        return true;
    }
    B115: {
        if (command.contains("environment") || command.startsWith("switch to ") || command.startsWith("go to ")) {
            String envQuery = command.replaceAll(".*(environment to|environment|switch to|go to) ", "").trim();
            int i = 0;
            while (true) {
                if (i >= this.s3()) {
                    break B115;
                }
                String envName = this.w3(i).toLowerCase(Locale.US);
                if (!envQuery.isEmpty() && (envName.contains(envQuery) || envQuery.contains(envName))) {
                    break;
                }
                i += 1;
            }
            this.K6(i);
            a.k("Voice: Environment \u2192 ", this.w3(i), this);
            return true;
        }
    }
    s bestApp = null;
    if (command.startsWith("search store for ") || command.startsWith("find in store ")) {
        String storeQuery = command.replaceFirst("^(search store for|find in store) ", "").trim();
        this.p5(D4.o);
        this.z9 = null;
        this.y9 = storeQuery;
        this.V3.E(storeQuery);
        this.h2 = 0.0f;
        this.U6("Voice: Store search \"" + storeQuery + "\"");
        return true;
    }
    if (command.startsWith("search for ") || command.startsWith("search ") || command.startsWith("google ")) {
        String webQuery = command.replaceFirst("^(search for|search|google) ", "").trim();
        this.s5(null);
        f0 browser = this.f9;
        if (browser != null) {
            browser.h(webQuery);
        }
        this.U6("Voice: Searching \"" + webQuery + "\"");
        return true;
    }
    if (!command.startsWith("open ") && !command.startsWith("launch ") && (!command.startsWith("start ") && !command.startsWith("show "))) {
        return false;
    }
    String target = command.replaceFirst("^(open|launch|start|show) (the |my )?", "").trim();
    if (target.equals("store") || target.equals("shop")) {
        this.V3.f();
        this.p5(D4.o);
        this.U6("Voice: Opened Store");
        return true;
    }
    if (target.equals("browser") || target.equals("internet") || target.equals("web")) {
        this.s5(null);
        this.U6("Voice: Opened Browser");
        return true;
    }
    if (target.equals("settings")) {
        this.p5(D4.c);
        this.W1 = -1;
        this.U6("Voice: Opened Settings");
        return true;
    }
    if (target.equals("files") || target.equals("media") || (target.equals("photos") || target.equals("videos"))) {
        this.p5(D4.i);
        this.U6("Voice: Opened Files");
        return true;
    }
    if (target.equals("people") || target.equals("friends") || (target.equals("party") || target.equals("messenger"))) {
        this.p5(D4.n);
        this.U6("Voice: Opened People");
        return true;
    }
    if (target.equals("camera") || target.equals("share") || target.equals("sharing")) {
        this.p5(D4.e);
        this.U6("Voice: Opened Camera");
        return true;
    }
    if (target.equals("library") || target.equals("apps") || target.equals("app library")) {
        this.p5(D4.a);
        this.U6("Voice: Opened App Library");
        return true;
    }
    if (target.equals("explore") || target.equals("feed") || target.equals("horizon feed")) {
        this.p5(D4.k);
        this.U6("Voice: Opened Horizon Feed");
        return true;
    }
    if (target.equals("notifications") || target.equals("notifs")) {
        this.p5(D4.j);
        this.U6("Voice: Opened Notifications");
        return true;
    }
    if (target.equals("profile") || target.equals("account")) {
        this.p5(D4.f);
        this.U6("Voice: Opened Profile");
        return true;
    }
    if (target.equals("quick settings")) {
        this.p5(D4.b);
        this.U6("Voice: Opened Quick Settings");
        return true;
    }
    if (target.equals("avatar") || target.equals("avatar editor")) {
        this.r5();
        this.U6("Voice: Opened Avatar Editor");
        return true;
    }
    Iterator it = this.Z0.l.iterator();
    int bestScore = 0;
    String label;
    String lowerLabel;
    int score;
    while (it.hasNext()) {
        s app = (s) it.next();
        if (!app.h) {
            label = app.b;
            if (label != null) {
                lowerLabel = label.toLowerCase(Locale.US);
                score = lowerLabel.equals(target) ? 100 : lowerLabel.startsWith(target) ? 80 : lowerLabel.contains(target) ? 60 : 0;
                if (score > bestScore) {
                    bestApp = app;
                    bestScore = score;
                }
            }
        }
    }
    if (bestApp == null) {
        return false;
    }
    this.F4(bestApp, false);
    a.k("Voice: Opening ", bestApp.b, this);
    return true;
}
