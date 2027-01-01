package o;

// Camera frame (Y, U, V planes) with rotation and mirror; samples RGB patches. Suggested name: YuvFrameSampler.
// The class name is o.j2; the folder has the suffix .1 because Windows ignores the letter case.
public final class j2 {
    public byte[] a;
    public byte[] b;
    public byte[] c;
    public int d;
    public int e;
    public int f;
    public int g;
    public int h;
    public int i;
    public int j;
    public int k;
    public float l;
    public float m;
    public float n;
    public float o;
    public float p;
    public float q;
    public float r;
    public float s;
    public long t;

    // Samples a columns by rows RGB patch (0 to 1) with bilinear luma. Suggested name: sample.
    public final void a(float[] out, int columns, int rows, float x0, float y0, float dxColumn, float dyColumn, float dxRow, float dyRow) {
        float f = this.m * dyColumn + this.l * dxColumn;
        float f2 = this.p * dyColumn + this.o * dxColumn;
        float f3 = (float) this.d - 1.001f;
        float f4 = (float) this.e - 1.001f;
        int i = 0;
        int n = 0;
        for (; i < rows; i++) {
            float f5 = (float) i;
            float f6 = dxRow * f5 + x0;
            float f7 = f5 * dyRow + y0;
            float f8 = this.m * f7 + this.l * f6 + this.n;
            float f9 = this.p * f7 + this.o * f6 + this.q;
            int n2 = 0;
            while (n2 < columns) {
                if (!(f8 < 0.0f) && !(f9 < 0.0f) && !(f8 > f3) && !(f9 > f4)) {
                    int n3 = (int) f8;
                    int n4 = (int) f9;
                    float f10 = f8 - (float) n3;
                    int n5 = this.f;
                    int n6 = this.g;
                    int n7 = n3 * n6 + n4 * n5;
                    int n8 = n7 + n5;
                    byte[] bytes = this.a;
                    float f11 = 1.0f - f10;
                    float f12 = (float) (bytes[n7 + n6] & 0xff) * f10 + (float) (bytes[n7] & 0xff) * f11;
                    float f13 = ((float) (bytes[n8 + n6] & 0xff) * f10 + (float) (bytes[n8] & 0xff) * f11 - f12) * (f9 - (float) n4) + f12;
                    int n9 = (n3 >> 1) * this.i + (n4 >> 1) * this.h;
                    float f14 = (float) (this.b[n9] & 0xff) - 128.0f;
                    float f15 = (float) (this.c[n9] & 0xff) - 128.0f;
                    float f16 = (1.402f * f15 + f13) * 0.003921569f;
                    float f17 = (f13 - 0.344f * f14 - f15 * 0.714f) * 0.003921569f;
                    float f18 = (f14 * 1.772f + f13) * 0.003921569f;
                    int n10 = n + 1;
                    if (f16 < 0.0f) {
                        f16 = 0.0f;
                    } else if (f16 > 1.0f) {
                        f16 = 1.0f;
                    }
                    out[n] = f16;
                    int n11 = n + 2;
                    if (f17 < 0.0f) {
                        f17 = 0.0f;
                    } else if (f17 > 1.0f) {
                        f17 = 1.0f;
                    }
                    out[n10] = f17;
                    n += 3;
                    if (f18 < 0.0f) {
                        f18 = 0.0f;
                    } else if (f18 > 1.0f) {
                        f18 = 1.0f;
                    }
                    out[n11] = f18;
                } else {
                    out[n] = 0.0f;
                    int n12 = n + 2;
                    out[n + 1] = 0.0f;
                    n += 3;
                    out[n12] = 0.0f;
                }
                n2++;
                f8 += f;
                f9 += f2;
            }
        }
    }

    // Sets the transform for a rotation and mirror. Suggested name: setRotation.
    public final void b(int rotation, boolean mirror) {
        boolean flag = rotation == 90 || rotation == 270;
        int n = flag ? this.e : this.d;
        this.j = n;
        this.k = flag ? this.d : this.e;
        float f = mirror ? -1.0f : 1.0f;
        float f2 = mirror ? (float) (n - 1) : 0.0f;
        if (rotation == 90) {
            this.l = 0.0f;
            this.m = 1.0f;
            this.n = 0.0f;
            this.o = -f;
            this.p = 0.0f;
            this.q = (float) (this.e - 1) - f2;
            return;
        }
        if (rotation == 180) {
            this.l = -f;
            this.m = 0.0f;
            this.n = (float) (this.d - 1) - f2;
            this.o = 0.0f;
            this.p = -1.0f;
            this.q = (float) (this.e - 1);
            return;
        }
        if (rotation == 270) {
            this.l = 0.0f;
            this.m = -1.0f;
            this.n = (float) (this.d - 1);
            this.o = f;
            this.p = 0.0f;
            this.q = f2;
            return;
        }
        this.l = f;
        this.m = 0.0f;
        this.n = f2;
        this.o = 0.0f;
        this.p = 1.0f;
        this.q = 0.0f;
    }
}
