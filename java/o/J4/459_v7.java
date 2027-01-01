// FRAGMENT
// Starts a party, invites a user to it, or opens the running party page.
// Name collision: o.a is a class here; J4 has a field with the same name.
// Suggested name: startPartyOrInvite
public final void v7(String username) {
    if (p4()) {
        this.Y0.g("ui_select_neg_m.ogg");
        U6("Sign in in Settings \u203a Accounts to use online features");
    } else {
        T4 objT4 = this.d1;
        R4 objR4 = objT4 == null ? null : objT4.q(username);
        if (this.A7 != null) {
            T4 objT42 = this.d1;
            boolean inParty = objR4 != null && !objR4.c() && objT42 != null && objR4.a != null && (objR4.a.equals(objT42.r) || objT42.G0.contains(objR4.a));
            if (inParty || username != null && !username.isEmpty() && username.equalsIgnoreCase(this.A7)) {
                this.g7 = true;
                this.D7 = null;
                this.C7 = null;
                this.i7 = false;
                p5(D4.n);
                R4(1);
                R4(this.N3);
                return;
            }
            if (objR4 != null && !objR4.c() && objT42 != null) {
                objT42.G(objR4);
                this.A7 = this.d1.q;
                this.Y0.f(0.75f, "oculus_parties_ringback_pn.ogg", false);
                String text2 = objR4.b;
                U6("Invited @" + text2 + " to Party");
                this.g7 = true;
                this.i7 = false;
                R4(1);
                R4(this.N3);
                return;
            }
        }
        q6();
        this.A7 = username;
        this.j7 = false;
        this.g7 = true;
        this.h7 = false;
        this.i7 = false;
        this.k7 = false;
        this.l7 = false;
        this.m7 = false;
        this.E7 = null;
        this.D7 = null;
        this.C7 = null;
        this.f7 = false;
        this.d7 = 0;
        T4 objT44 = this.d1;
        if (objT44 != null) {
            objT44.t = 0;
        }
        M6(false);
        String message;
        if (objR4 != null && !objR4.c()) {
            this.f1 = objR4.a;
            this.A7 = objR4.b;
            T4 objT45 = this.d1;
            if (!objT45.I()) {
                if (objT45.M && objT45.q != null && !objT45.u) {
                    objT45.G(objR4);
                } else {
                    objT45.G0.clear();
                    objT45.H0.clear();
                    objT45.I0 = T4.E0(objT45.d, objR4.a);
                    objT45.q = objR4.b;
                    objT45.r = objR4.a;
                    objT45.c(objR4.a, objR4.b);
                    objT45.u = false;
                    objT45.w = false;
                    objT45.P = objR4.a;
                    objT45.t = 0;
                    objT45.N = false;
                    PartyService.b(objT45.a);
                    PartyService.g(objT45.a);
                    String text3 = objT45.I0;
                    String text4 = a.j("CALL_INVITE|", objT45.d, "|", T4.b0(objT45.P()), "|party|hd24|").append(text3).toString();
                    String text5 = objT45.d;
                    long time = System.nanoTime();
                    String text6 = "mid_" + text5 + "_" + time;
                    objT45.n0(objR4, text4, text6);
                    new Thread(new N4(objT45, objR4.a, objR4, text4, text6, 1), "metulas-invite-retry").start();
                    objT45.u0(objR4.a, objR4.c, text3);
                }
            }
            this.Y0.f(0.85f, "oculus_parties_ringback_pn.ogg", false);
            Activity activity = this.X0;
            synchronized (NotifListener.class) {
                NotifListener.e(activity, "sounds/msgr_vr_ringback.ogg");
            }
            String text7 = objR4.b;
            message = "Inviting @" + text7 + "\u2026";
        } else {
            this.j7 = false;
            this.f1 = null;
            this.Y0.f(0.9f, "oculus_parties_join.ogg", false);
            T4 objT46 = this.d1;
            if (objT46 != null && !objT46.I()) {
                objT46.G0.clear();
                objT46.H0.clear();
                String text8 = objT46.d;
                long time2 = System.currentTimeMillis();
                objT46.I0 = "p_" + text8 + "_" + time2 % 100000L;
                objT46.q = "Open Party";
                objT46.r = null;
                objT46.u = false;
                objT46.w = true;
                objT46.t = 0;
                objT46.N = false;
                objT46.u0(objT46.d, null, objT46.I0);
                PartyService.b(objT46.a);
                PartyService.g(objT46.a);
                objT46.c.g();
            }
            message = "Party started";
        }
        U6(message);
        R4(1);
        R4(this.N3);
    }
}
