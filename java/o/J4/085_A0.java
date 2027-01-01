// FRAGMENT
// Opens the date dialog when the automatic time is off and the clock shows 1 January 2021.
// Suggested name: checkWrongDate.
public final void A0() {
    if (!this.K5 && !this.a1.getBoolean("auto_time", true)) {
        Calendar calendar = Calendar.getInstance(this.l3());
        calendar.setTime(this.j3());
        if (calendar.get(1) == 2021 && calendar.get(2) == 0 && calendar.get(5) == 1) {
            this.K5 = true;
            this.L5 = false;
            this.N5 = 0.0;
            this.O5 = -1.0;
            this.P5 = 0;
            this.e2 = null;
            this.D3 = false;
            this.R4(0);
        }
    }
}
