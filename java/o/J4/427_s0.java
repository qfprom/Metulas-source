// FRAGMENT
// Handles the back button: closes popups first, then sub pages, then the page or the menu.
// Suggested name: onBack
public final void s0() {
    if (!this.h5.b() && !this.i5.d() && !this.z4 && this.I1) {
        if (w4()) {
            if (this.D3) {
                E0();
            } else {
                this.g5.c();
            }
        } else if (D7() && this.J0 <= 100) {
            // LEFT OUT: Steam
        } else {
            this.Y0.g("sfx_back.ogg");
            I4 objI4 = this.M3[0];
            if (objI4.b && objI4.a == D4.p) {
                if (this.o8) {
                    this.o8 = false;
                    R4(4);
                } else if (this.n8) {
                    this.n8 = false;
                    R4(4);
                } else {
                    y3(true);
                }
            } else if (this.D3) {
                E0();
            } else if (this.w6 == null) {
                if (this.u2 == null && this.a2 == 0) {
                    if (this.R1 == D4.i) {
                        if (this.U8 != null) {
                            this.U8 = null;
                            R4(this.N3);
                            return;
                        }
                        if (this.V8 != null) {
                            this.V8 = null;
                            R4(this.N3);
                            return;
                        }
                        if (this.S8 != null || this.O8 != 0) {
                            this.S8 = null;
                            this.O8 = 0;
                            R4(this.N3);
                            return;
                        }
                        if (this.P3 >= 0) {
                            this.P3 = -1;
                            E7();
                            R4(this.N3);
                            return;
                        }
                        File externalStorageDirectory = Environment.getExternalStorageDirectory();
                        if (this.L8 == 4) {
                            File file = this.R8;
                            if (file != null && !file.equals(externalStorageDirectory) && this.R8.getParentFile() != null) {
                                this.R8 = this.R8.getParentFile();
                                this.h2 = 0.0f;
                                R4(this.N3);
                                return;
                            }
                        }
                    }
                    if (x4() && this.R1 == D4.o && this.z9 != null) {
                        // LEFT OUT: Steam
                    } else {
                        D4 objD4 = this.R1;
                        D4 objD42 = D4.c;
                        if (objD4 == objD42 && this.e2 != null) {
                            this.e2 = null;
                            R4(this.N3);
                        } else if (objD4 == objD42 && this.Q6 && this.S6 == null) {
                            this.Q6 = false;
                            R4(this.N3);
                        } else if (this.R1 == objD42 && this.W1 >= 0) {
                            this.W1 = -1;
                            R4(this.N3);
                        } else if (this.K1) {
                            F0(false);
                        } else {
                            V6(false);
                        }
                    }
                } else {
                    this.u2 = null;
                    this.a2 = 0;
                    R4(this.N3);
                }
            } else {
                this.w6 = null;
                R4(this.N3);
            }
        }
    }
}
