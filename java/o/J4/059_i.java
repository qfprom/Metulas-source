// FRAGMENT
// Switches to another local account: saves environment, theme and photo of the old one, loads those of the new one, and changes the social identity.
// Suggested name: switchAccount(shell, account).
public static void i(J4 shell, A4 account) {
    shell.p3();
    if (account.a.equals(shell.a8)) {
        shell.d8 = false;
        shell.g8 = -1;
        shell.R4(shell.N3);
        return;
    }
    shell.L7();
    shell.a1.edit().putInt(a.m("acct_env_", shell.a8), shell.u3()).putInt(a.m("acct_theme_", shell.a8), shell.a1.getInt("theme", 0)).putBoolean(a.m("acct_mirror_", shell.a8), shell.a1.getBoolean("show_home_mirror", false)).apply();
    ArrayList accounts = shell.Y7;
    for (int i = 0; i < accounts.size(); i++) {
        A4 oldAccount = (A4) accounts.get(i);
        if (oldAccount.a.equals(shell.a8)) {
            File photo = shell.V5();
            if (photo.exists()) {
                File saved = new File(shell.X0.getFilesDir(), a.i("acct_pfp_", oldAccount.a, ".png"));
                try (FileInputStream in = new FileInputStream(photo); FileOutputStream out = new FileOutputStream(saved)) {
                    byte[] buffer = new byte[8192];
                    while (true) {
                        int count = in.read(buffer);
                        if (count <= 0) {
                            break;
                        }
                        out.write(buffer, 0, count);
                    }
                    oldAccount.h = saved.getName();
                } catch (Throwable ex) {
                }
            }
            break;
        }
    }
    String newId = account.a;
    shell.a8 = newId;
    int env = shell.a1.getInt("acct_env_" + newId, 1);
    int theme = shell.a1.getInt("acct_theme_" + account.a, 0);
    boolean mirror = shell.a1.getBoolean("acct_mirror_" + account.a, false);
    SharedPreferences.Editor edit = shell.a1.edit().putString("active_account_id", account.a).putString("display_name", account.b).putString("profile_name", account.c);
    String bio = account.d;
    if (bio == null) {
        bio = "";
    }
    edit.putString("profile_bio", bio).putInt("av_id", account.e).putInt("avatar", account.f).putInt("env", env).putInt("theme", theme).putBoolean("show_home_mirror", mirror).apply();
    SharedPreferences.Editor avatarEdit = shell.a1.edit();
    String avatarText = account.i;
    if (avatarText == null || avatarText.isEmpty()) {
        int avatarKeyCount = T4.T0.length;
        for (int k = 0; k < avatarKeyCount; k++) {
            avatarEdit.putInt(T4.T0[k], 0);
        }
        avatarEdit.putFloat("av_scale", 1.0f);
    } else {
        T4.e(avatarEdit, account.i);
    }
    avatarEdit.apply();
    shell.k0();
    File photoFile = shell.V5();
    String photoName = account.h;
    File accountPhoto = photoName == null || photoName.isEmpty() ? null : new File(shell.X0.getFilesDir(), account.h);
    if (accountPhoto != null && accountPhoto.exists() && !accountPhoto.equals(photoFile)) {
        try (FileInputStream in = new FileInputStream(accountPhoto); FileOutputStream out = new FileOutputStream(photoFile)) {
            byte[] buffer = new byte[8192];
            while (true) {
                int count = in.read(buffer);
                if (count <= 0) {
                    break;
                }
                out.write(buffer, 0, count);
            }
        } catch (Throwable ex) {
        }
        shell.p6 = BitmapFactory.decodeFile(photoFile.getPath());
        shell.a1.edit().putBoolean("use_default_pfp", false).apply();
    } else if (accountPhoto == null || !accountPhoto.exists()) {
        photoFile.delete();
        shell.p6 = null;
        shell.a1.edit().putBoolean("use_default_pfp", account.f < 0).apply();
    }
    shell.B6();
    shell.z7 = null;
    shell.D7 = null;
    shell.g7 = false;
    shell.n7 = false;
    shell.v2 = null;
    shell.d8 = false;
    shell.g8 = -1;
    shell.b8 = false;
    shell.c8 = false;
    T4 social = shell.d1;
    if (social != null) {
        String accountId = account.a;
        boolean mainAccount = account.g;
        // smali: the body of a synchronized method of T4 (change of the social account), placed here by R8
        synchronized (social) {
            String suffix = mainAccount || accountId == null || accountId.isEmpty() || "admin".equals(accountId) ? "" : "_".concat(accountId);
            String uidPref = suffix.isEmpty() ? "social_uid" : "social_uid".concat(suffix);
            String uid = social.b.getString(uidPref, "");
            if (uid.isEmpty()) {
                uid = UUID.randomUUID().toString().replace("-", "").substring(0, 16);
                social.b.edit().putString(uidPref, uid).apply();
            }
            if (!uid.equals(social.d) || !suffix.equals(social.e)) {
                if (social.M || social.q != null || social.s != null) {
                    social.p();
                }
                social.e0();
                social.c0();
                String oldUid = social.d;
                P1 connection = social.D0;
                if (connection != null && connection.c() && oldUid != null) {
                    connection.g("metulas/v5/inbox/".concat(oldUid));
                }
                Iterator friends = social.f.values().iterator();
                while (friends.hasNext()) {
                    R4 friend = (R4) friends.next();
                    friend.i = false;
                    friend.j = false;
                    friend.k = false;
                }
                social.g.clear();
                social.h.clear();
                social.i.clear();
                social.k.clear();
                social.l.clear();
                social.z0.clear();
                social.J = null;
                social.K = null;
                social.p = null;
                social.d = uid;
                social.e = suffix;
                social.M();
                social.L();
                if (connection != null && connection.c()) {
                    connection.f("metulas/v5/inbox/" + social.d);
                    social.U();
                    social.T();
                    connection.d("metulas/v5/ping", "WHO|" + social.d, false);
                }
                social.i();
                social.c.g();
            } else {
                social.U();
                social.T();
            }
        }
    }
    shell.Y0.g("ui_success_01.ogg");
    shell.U6("Switched to " + account.b);
    shell.R4(1);
    for (int slot = 0; slot < 3; slot++) {
        shell.R4(J4.L9[slot]);
    }
}
