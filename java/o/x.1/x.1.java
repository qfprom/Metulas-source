package o;

// Small descriptor of one "around" picture (two halves), used by o.y, o.V5 and o.z5.c to compare it with earlier ones
// and to find stick turns and new places. Suggested name: PanoramaDescriptor.
// a = small colours, b and c = filter maps, d = valid points, e = mean brightness, f = orientation quaternion, g = time.
// The class name is o.x; the folder has the suffix .1 because Windows ignores the letter case.
public final class x {
    public final byte[] a;
    public final float[] b;
    public final float[] c;
    public final boolean[] d;
    public final float e;
    public float[] f;
    public long g;

    // Makes the descriptor from stored data.
    public x(w ow, byte[] bytes, float[] floats) {
        byte[] bytes2 = new byte[6534];
        this.a = bytes2;
        this.b = new float[16641];
        this.c = new float[16641];
        this.d = ow.c;
        System.arraycopy(bytes, 0, bytes2, 0, 6534);
        this.e = 0.0f;
        this.f = floats;
    }

    // Makes the descriptor from a picture: 33 x 33 colours for both sides and two filter maps.
    public x(w ow, int[] ints, int n, int n2) {
        this.a = new byte[6534];
        this.b = new float[16641];
        this.c = new float[16641];
        this.d = ow.c;
        float[] floats = new float[16641];
        double d = 0.0;
        int i = 0;
        int n3 = 0;
        for (; i < 2; i++) {
            for (int j = 0; j < 129; j++) {
                for (int k = 0; k < 129; k++) {
                    int n4 = (i * 129 + j) * 129 + k;
                    boolean flag = k % 4 == 0 && j % 4 == 0;
                    if (ow.c[n4] && (i != 1 || flag)) {
                        float f = (float) n;
                        float f2 = Math.max(0.0f, Math.min(f - 1.001f, ow.a[n4] * f - 0.5f));
                        float f3 = (float) n2;
                        float f4 = Math.max(0.0f, Math.min(f3 - 1.001f, ow.b[n4] * f3 - 0.5f));
                        int n5 = (int) f2;
                        int n6 = (int) f4;
                        float f5 = f2 - (float) n5;
                        float f6 = f4 - (float) n6;
                        int l = 0;
                        float f7 = 0.0f;
                        float f8 = 0.0f;
                        float f9 = 0.0f;
                        for (; l < 4; l++) {
                            int n7 = l >> 1;
                            int n8 = l & 1;
                            int n9 = ints[(n6 + n7) * n + n5 + n8];
                            float f10 = (n8 == 0 ? 1.0f - f5 : f5) * (n7 == 0 ? 1.0f - f6 : f6);
                            f7 += (float) (n9 >> 16 & 0xff) * f10;
                            f8 += (float) (n9 >> 8 & 0xff) * f10;
                            f9 = f10 * (float) (n9 & 0xff) + f9;
                        }
                        if (flag) {
                            int n10 = (k / 4 + (j / 4 + i * 33) * 33) * 3;
                            byte[] bytes = this.a;
                            bytes[n10] = (byte) (int) f7;
                            bytes[n10 + 1] = (byte) (int) f8;
                            bytes[n10 + 2] = (byte) (int) f9;
                        }
                        if (i == 0) {
                            double d2 = (double) (f9 * 0.1f + (f8 * 0.6f + f7 * 0.3f));
                            floats[j * 129 + k] = (float) Math.sqrt(d2);
                            d += d2;
                            n3++;
                        }
                    }
                }
            }
        }
        float f11 = n3 == 0 ? 0.0f : (float) (d / (double) n3);
        this.e = f11;
        float[] floats2 = new float[16900];
        float f12 = n3 == 0 ? 0.0f : (float) Math.sqrt((double) f11);
        for (int i2 = 0; i2 < 129; i2++) {
            int j2 = 0;
            float f13 = 0.0f;
            for (; j2 < 129; j2++) {
                int n11 = i2 * 129 + j2;
                if (this.d[n11]) {
                    f13 += floats[n11] - f12;
                }
                floats2[(i2 + 1) * 130 + j2 + 1] = floats2[i2 * 130 + j2 + 1] + f13;
            }
        }
        for (int i3 = 0; i3 < 129; i3++) {
            for (int j3 = 0; j3 < 129; j3++) {
                int n12 = i3 * 129 + j3;
                if (this.d[n12]) {
                    int[] ints2 = ow.e;
                    this.b[n12] = x.a(floats2, ints2, j3, i3, 1) - x.a(floats2, ints2, j3, i3, 9);
                    this.c[n12] = x.a(floats2, ints2, j3, i3, 4) - x.a(floats2, ints2, j3, i3, 18);
                }
            }
        }
    }

    // Mean value of a box from summed tables. Suggested name: boxMean.
    public static float a(float[] sums, int[] counts, int cx, int cy, int radius) {
        int n = Math.max(0, cx - radius);
        int n2 = Math.min(129, cx + radius + 1);
        int n3 = Math.max(0, cy - radius) * 130;
        int n4 = Math.min(129, cy + radius + 1) * 130;
        int n5 = n4 + n2;
        int n6 = n2 + n3;
        int n7 = n4 + n;
        int n8 = n3 + n;
        return (sums[n5] - sums[n6] - sums[n7] + sums[n8]) / (float) (counts[n5] - counts[n6] - counts[n7] + counts[n8]);
    }
}
