package o;

import java.util.Arrays;

// Decompiled from o/w.1 (the folder suffix only keeps class names apart). Names are the obfuscated ones.
// Lens distortion table: 2 eyes, 129 x 129 points, from a 65 x 65 grid.
public final class w {
    public final float[] a; // u
    public final float[] b; // v
    public final boolean[] c; // point is valid
    public final float[][] d; // 4 projection values per eye
    public final int[] e; // running sums of valid points, 130 x 130

    // Doubles the grid with linear interpolation and builds the sums.
    public w(float[] grid, float[] header) {
        this.a = new float[33282]; // 2 * 129 * 129
        this.b = new float[33282];
        this.c = new boolean[33282];
        this.d = new float[2][];
        this.e = new int[16900]; // 130 * 130
        for (int eye = 0; eye < 2; eye++) {
            int from = eye * 11 + 4;
            this.d[eye] = Arrays.copyOfRange(header, from, from + 4);
            for (int y = 0; y < 129; y++) {
                for (int x = 0; x < 129; x++) {
                    int cellX = Math.min(63, x / 2);
                    int cellY = Math.min(63, y / 2);
                    float partX = (float) x / 2.0f - (float) cellX;
                    float partY = (float) y / 2.0f - (float) cellY;
                    float u = 0.0f;
                    float v = 0.0f;
                    boolean valid = true;
                    for (int corner = 0; corner < 4; corner++) {
                        int addY = corner >> 1;
                        int addX = corner & 1;
                        int index = (((eye * 65 + cellY + addY) * 65 + cellX) + addX) * 10;
                        float weight = (addX == 0 ? 1.0f - partX : partX) * (addY == 0 ? 1.0f - partY : partY);
                        if (weight > 0.0f) {
                            valid = valid & grid[index + 9] >= 0.0f;
                            u = grid[index + 5] * weight + u;
                            v = weight * grid[index + 6] + v;
                        }
                    }
                    int point = (eye * 129 + y) * 129 + x;
                    this.a[point] = u;
                    this.b[point] = v;
                    this.c[point] = valid;
                }
            }
        }
        // only the first eye is counted
        for (int y = 0; y < 129; y++) {
            for (int x = 0; x < 129; x++) {
                int index = (y + 1) * 130 + x;
                this.e[index + 1] = this.e[index] + this.e[index - 129] - this.e[index - 130] + (this.c[y * 129 + x] ? 1 : 0);
            }
        }
    }
}
