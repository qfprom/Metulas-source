package o;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.res.AssetFileDescriptor;
import android.graphics.Typeface;
import android.hardware.HardwareBuffer;
import android.os.SystemClock;
import android.util.Log;
import com.stormwiwormpi.metulas.MainActivity;
import com.stormwiwormpi.metulas.PhoneVr;
import com.stormwiwormpi.metulas.WindowLink;
import java.io.BufferedOutputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.RandomAccessFile;
import java.lang.reflect.Array;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.IntBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Packed assets, glTF home loader, and the calibration of the still picture for the area around the view. Suggested name: AssetsAndHomes. a/b=state and
 * number of the still picture thread, c=calibration tries, d=state for class b1, e=masked certificate fingerprint for the signature check in
 * MainActivity.onCreate, f/g=check done and its result, h=lock, i=pack checked, j=pack in use, k=pack file, l=pack offset in the APK, m=name hashes,
 * n=offsets, o=sizes, p=seeds, q=largest error in pixels, r=dot counts, s=glTF JSON, t=glTF buffer.
 * Same name for a field and a method: a, b, c, d, e, f, g, h, i, j, k, l, m, n, o, p, q, r, s, t. Name conflict: a., f. without "this." is the class
 * o.a/f, not the field.
 */
public abstract class z5 {
    public static volatile int a;
    public static volatile int b;
    public static int c;
    public static volatile int d;
    public static final byte[] e;
    public static volatile boolean f;
    public static volatile boolean g;
    public static final Object h;
    public static volatile boolean i;
    public static volatile boolean j;
    public static RandomAccessFile k;
    public static long l;
    public static long[] m;
    public static long[] n;
    public static int[] o;
    public static int[] p;
    public static double q;
    public static final String[] r;
    public static JSONObject s;
    public static ByteBuffer t;

    // Sets the start values.
    static {
        z5.e = new byte[32]; // original: masked signing certificate; not used in this port
        z5.f = false;
        z5.g = false;
        z5.h = new Object();
        z5.i = false;
        z5.j = false;
        z5.r = new String[6];
    }

    // Loads a font from the packed assets through a file in the cache folder, or null. Suggested name: loadTypeface.
    public static Typeface A(Context context, String name) {
        try {
            byte[] data = z5.K(context, name);
            File cached = new File(context.getCacheDir(), "m4f_" + Long.toHexString(z5.s(name)) + ".ttf");
            if (!cached.isFile() || cached.length() != (long) data.length) {
                FileOutputStream out = new FileOutputStream(cached);
                try {
                    out.write(data);
                } catch (Throwable th) {
                    try {
                        out.close();
                    } catch (Throwable th2) {
                        th.addSuppressed(th2);
                    }
                    throw th;
                }
                out.close();
            }
            return Typeface.createFromFile(cached);
        } catch (Throwable ignored) {
            return null;
        }
    }

    // Local matrix of a glTF node, row by row, from "matrix" or from translation, rotation and scale. Suggested name: nodeMatrix.
    public static double[] B(JSONObject node) throws org.json.JSONException {
        double[] m = new double[16];
        if (node.has("matrix")) {
            JSONArray values = node.getJSONArray("matrix");
            for (int row = 0; row < 4; row++) {
                for (int col = 0; col < 4; col++) {
                    m[row * 4 + col] = values.getDouble(col * 4 + row);
                }
            }
            return m;
        }
        double[] q = z5.S(node.optJSONArray("rotation"), new double[]{0.0, 0.0, 0.0, 1.0});
        double[] scale = z5.S(node.optJSONArray("scale"), new double[]{1.0, 1.0, 1.0});
        double[] translation = z5.S(node.optJSONArray("translation"), new double[]{0.0, 0.0, 0.0});
        double x = q[0];
        double y = q[1];
        double z = q[2];
        double w = q[3];
        double d5 = y * y;
        double d6 = z * z;
        double d7 = x * y;
        double d8 = z * w;
        double d9 = x * z;
        double d10 = y * w;
        double d11 = x * x;
        double d12 = y * z;
        double d13 = x * w;
        double[][] rot = new double[][]{new double[]{1.0 - (d5 + d6) * 2.0, (d7 - d8) * 2.0, (d9 + d10) * 2.0}, new double[]{(d7 + d8) * 2.0, 1.0 - (d11 + d6) * 2.0, (d12 - d13) * 2.0}, new double[]{(d9 - d10) * 2.0, (d12 + d13) * 2.0, 1.0 - (d11 + d5) * 2.0}};
        for (int i3 = 0; i3 < 3; i3++) {
            for (int i4 = 0; i4 < 3; i4++) {
                m[i3 * 4 + i4] = rot[i3][i4] * scale[i4];
            }
            m[i3 * 4 + 3] = translation[i3];
        }
        m[15] = 1.0;
        return m;
    }

    // Rotation vector (axis times angle) of a quaternion x, y, z, w. Suggested name: quatToRotVec.
    public static float[] C(float[] q) {
        float x = q[0];
        float y = q[1];
        float z = q[2];
        double len = Math.sqrt((double) (z * z + (y * y + x * x)));
        float w = q[3];
        double sign = w < 0.0f ? -1.0 : 1.0;
        double factor = len < 1E-09 ? sign * 2.0 : sign * (Math.atan2(len, (double) w * sign) * 2.0 / len);
        return new float[]{(float) ((double) q[0] * factor), (float) ((double) q[1] * factor), (float) ((double) q[2] * factor)};
    }

    // Finds the yaw between two pictures: steps of 2.5 degrees, then 0.8 and 0.25. Returns yaw, best score, score near 0 and best score more than 12 degrees
    // away. Suggested name: matchYaw.
    public static double[] D(w lens, x ref, x cur, double rangeDeg) {
        float[][] coarseRays = z5.k(lens, cur, 4);
        int steps = (int) Math.ceil(rangeDeg / 2.5);
        double[] scores = new double[steps * 2 + 1];
        int k2 = -steps;
        int k = k2;
        double nearZero = -1.0;
        double best = -1.0;
        double bestDeg = 0.0;
        while (k <= steps) {
            double deg = (double) k * 2.5;
            double score = (double) z5.r(lens, ref, cur, coarseRays, false, Math.toRadians(deg));
            scores[k + steps] = score;
            if (Math.abs(k) <= 1) {
                nearZero = Math.max(nearZero, score);
            }
            if (score > best) {
                best = score;
                bestDeg = deg;
            }
            k++;
        }
        double second = -1.0;
        while (k2 <= steps) {
            if (Math.abs((double) k2 * 2.5 - bestDeg) > 12.0) {
                second = Math.max(second, scores[k2 + steps]);
            }
            k2++;
        }
        if (best < 0.1) {
            double d7 = Math.max(0.0, best);
            double d8 = Math.max(0.0, nearZero);
            return new double[]{0.0, d7, d8, Math.max(0.0, second)};
        }
        float[][] fineRays = z5.k(lens, cur, 2);
        double fineBest = -1.0;
        double[] stepSizes = new double[]{0.8, 0.25};
        for (int pass = 0; pass < 2; pass++) {
            double step = stepSizes[pass];
            double passBest = -1.0;
            double passDeg = bestDeg;
            for (int j = -4; j <= 4; j++) {
                double testDeg = (double) j * step + bestDeg;
                double testScore = (double) z5.r(lens, ref, cur, fineRays, true, Math.toRadians(testDeg));
                if (testScore > passBest) {
                    passBest = testScore;
                    passDeg = testDeg;
                }
            }
            fineBest = passBest;
            bestDeg = passDeg;
        }
        double d15 = Math.toRadians(bestDeg);
        double d16 = Math.max(best, fineBest);
        double d17 = Math.max(0.0, nearZero);
        return new double[]{d15, d16, d17, Math.max(0.0, second)};
    }

    // Product of two quaternions. Suggested name: quatMul.
    public static float[] E(float[] a_, float[] b_) {
        float f = a_[3];
        float f2 = b_[0];
        float f3 = a_[0];
        float f4 = b_[3];
        float f5 = a_[1];
        float f6 = b_[2];
        float f7 = a_[2];
        float f8 = b_[1];
        return new float[]{f5 * f6 + (f3 * f4 + f * f2) - f7 * f8, f7 * f2 + (f5 * f4 + (f * f8 - f3 * f6)), f7 * f4 + (f3 * f8 + f * f6 - f5 * f2), f * f4 - f3 * f2 - f5 * f8 - f7 * f6};
    }

    // Lens calibration for the still picture: takes a stored net, or shows a dot grid, photographs it and measures it. Suggested name: calibrationNet.
    public static float[] F(Context context, boolean closeMatchOk) {
        synchronized (z5.class) {
            float[] eyes = new float[22];
            int ipd = z5.z(eyes);
            float[] stored = z5.N(context, ipd, closeMatchOk ? 100 : 3);
            if (stored != null || ipd < 80 || ipd > 180) {
                return stored;
            }
            File file = new File(context.getFilesDir(), "still_b" + ipd + ".net");
            if (!WindowLink.f() || z5.c >= 3) {
                return null;
            }
            MainActivity.nativeStillGrid(true);
            int tries = 0;
            int n = 0;
            U5 photo;
            L1: {
                try {
                    while (tries < 60) {
                        n = MainActivity.nativeStillEyes(eyes);
                        if (n >= 12) {
                            break;
                        }
                        SystemClock.sleep(25L);
                        tries++;
                    }
                    if (n >= 12) {
                        z5.c = z5.c + 1;
                        photo = WindowLink.d(null);
                        break L1;
                    }
                } catch (Throwable th) {
                    MainActivity.nativeStillGrid(false);
                    throw th;
                }
                MainActivity.nativeStillGrid(false);
                return null;
            }
            MainActivity.nativeStillGrid(false);
            if (photo == null) {
                Log.w("MetulasStill", "couldn\'t photograph the grid");
                return null;
            }
            long now = SystemClock.uptimeMillis();
            float[] net = z5.G(photo.c, photo.a, photo.b);
            photo.close();
            String result = net == null ? "not found" : String.format(Locale.US, "measured, %.2f px off", new Object[]{Double.valueOf(z5.q)});
            String dots = String.join(" ", z5.r);
            Log.i("MetulasStill", "grid " + result + ", dots " + dots + " (" + (float) ipd / 2.0f + " mm, " + (SystemClock.uptimeMillis() - now) + " ms)");
            if (net == null) {
                return null;
            }
            ByteBuffer bytes = ByteBuffer.allocate(338000);
            bytes.asFloatBuffer().put(net);
            try {
                DataOutputStream out = new DataOutputStream(new FileOutputStream(file));
                try {
                    out.write(bytes.array());
                } catch (Throwable th2) {
                    try {
                        out.close();
                    } catch (Throwable th3) {
                        th2.addSuppressed(th3);
                    }
                    throw th2;
                }
                out.close();
                return net;
            } catch (IOException iOException) {
                Log.w("MetulasStill", "can\'t keep the net: " + String.valueOf(iOException));
                return net;
            }
        }
    }

    // Measures the dot grid in a photo with the two eyes side by side. Finds the dots of each colour, fits the lens and returns 2 x 65 x 65 x 10 numbers:
    // direction (3), place of red, green and blue (6), edge value. Null when it fails. Suggested name: measureGrid.
    public static float[] G(ByteBuffer pixels, int width, int height) {
        int eyeW = width / 2;
        float[] net = new float[84500];
        z5.q = 0.0;
        long axisOffset = (long) 1000;
        long centerKey = axisOffset << 32 | axisOffset;
        int eye = 0;
        while (true) {
            if (eye >= 2) {
                return net;
            }
            double[][][] fits = new double[3][][];
            double[][][] hulls = new double[3][][];
            for (int channel = 0; channel < 3; channel++) {
                int eyeX = eye * eyeW;
                byte[] row = new byte[eyeW * 4];
                int area = eyeW * height;
                byte[] gray = new byte[area];
                int peak = 0;
                for (int y = 0; y < height; y++) {
                    ByteBuffer byteBuffer = pixels.duplicate();
                    byteBuffer.position((y * width + eyeX) * 4);
                    byteBuffer.get(row);
                    for (int x = 0; x < eyeW; x++) {
                        byte value = row[x * 4 + channel];
                        gray[y * eyeW + x] = value;
                        int v = value & 0xff;
                        if (v > peak) {
                            peak = v;
                        }
                    }
                }
                ArrayList blobs = new ArrayList();
                if (peak >= 60) {
                    double peakD = (double) peak;
                    int threshold = (int) (0.4 * peakD);
                    int dark = (int) (peakD * 0.08);
                    boolean[] seen = new boolean[area];
                    int[] stack = new int[4096];
                    for (int start = 0; start < area; start++) {
                        L1: {
                            if (!seen[start]) {
                                if ((gray[start] & 0xff) >= threshold) {
                                    stack[0] = start;
                                    seen[start] = true;
                                    int minX = eyeW;
                                    int count = 0;
                                    int maxX = 0;
                                    int maxY = 0;
                                    int sp = 1;
                                    int minY = height;
                                    while (sp > 0) {
                                        int top = sp - 1;
                                        int at = stack[top];
                                        int px = at % eyeW;
                                        int py = at / eyeW;
                                        int count2 = count + 1;
                                        minX = Math.min(minX, px);
                                        int maxX2 = Math.max(maxX, px);
                                        minY = Math.min(minY, py);
                                        maxY = Math.max(maxY, py);
                                        if (sp + 3 > stack.length) {
                                            stack = Arrays.copyOf(stack, stack.length * 2);
                                        }
                                        L2: {
                                            if (px > 0) {
                                                int leftPx = at - 1;
                                                if (!seen[leftPx] && (gray[leftPx] & 0xff) >= threshold) {
                                                    seen[leftPx] = true;
                                                    stack[top] = leftPx;
                                                    break L2;
                                                }
                                            }
                                            sp = top;
                                        }
                                        if (px < eyeW - 1) {
                                            int rightPx = at + 1;
                                            if (!seen[rightPx] && (gray[rightPx] & 0xff) >= threshold) {
                                                seen[rightPx] = true;
                                                stack[sp] = rightPx;
                                                sp++;
                                            }
                                        }
                                        if (py > 0) {
                                            int upPx = at - eyeW;
                                            if (!seen[upPx] && (gray[upPx] & 0xff) >= threshold) {
                                                seen[upPx] = true;
                                                stack[sp] = upPx;
                                                sp++;
                                            }
                                        }
                                        if (py < height - 1) {
                                            int downPx = at + eyeW;
                                            if (!seen[downPx] && (gray[downPx] & 0xff) >= threshold) {
                                                seen[downPx] = true;
                                                stack[sp] = downPx;
                                                sp++;
                                            }
                                        }
                                        count = count2;
                                        maxX = maxX2;
                                    }
                                    if (count < 12 || maxX - minX > 120 || maxY - minY > 120 || minX <= 1 || minY <= 1 || maxX >= eyeW - 2 || maxY >= height - 2) {
                                        break L1;
                                    }
                                    int wy = Math.max(0, minY - 3);
                                    double sumX = 0.0;
                                    double sum = 0.0;
                                    double sumY = 0.0;
                                    while (wy <= Math.min(height - 1, maxY + 3)) {
                                        for (int wx = Math.max(0, minX - 3); wx <= Math.min(eyeW - 1, maxX + 3); wx++) {
                                            double weight = (double) Math.max(0, (gray[wy * eyeW + wx] & 0xff) - dark);
                                            sumX = (double) wx * weight + sumX;
                                            sumY = (double) wy * weight + sumY;
                                            sum += weight;
                                        }
                                        wy++;
                                    }
                                    blobs.add(new double[]{sumX / sum, sumY / sum, (double) count});
                                }
                            }
                        }
                    }
                }
                HashMap dots;
                L3: {
                    L4: {
                        if (blobs.size() >= 80) {
                            blobs.sort(new n(19));
                            if (!(((double[]) blobs.get(2))[2] < ((double[]) blobs.get(3))[2] * 1.6)) {
                                double longest = 0.0;
                                int corner = 0;
                                int side = 0;
                                while (side < 3) {
                                    int nextSide = side + 1;
                                    double sideLen = z5.l((double[]) blobs.get(nextSide % 3), (double[]) blobs.get((side + 2) % 3));
                                    if (sideLen > longest) {
                                        longest = sideLen;
                                        corner = side;
                                    }
                                    side = nextSide;
                                }
                                double[] origin = (double[]) blobs.get(corner);
                                double[] armX = (double[]) blobs.get((corner + 1) % 3);
                                double[] armY = (double[]) blobs.get((corner + 2) % 3);
                                if (z5.l(origin, armX) < z5.l(origin, armY)) {
                                    double[] swap = armX;
                                    armX = armY;
                                    armY = swap;
                                }
                                double stepX = z5.l(origin, armX) / 3.0;
                                double stepY = z5.l(origin, armY) / 2.0;
                                if (stepX < 8.0 || stepY < 8.0 || stepX / stepY > 1.3 || stepY / stepX > 1.3) {
                                    break L4;
                                }
                                dots = new HashMap();
                                HashMap axes = new HashMap();
                                ArrayDeque open = new ArrayDeque();
                                dots.put(Long.valueOf(centerKey), origin);
                                Long centerBox = Long.valueOf(centerKey);
                                double originX = origin[0];
                                double originY = origin[1];
                                axes.put(centerBox, new double[]{(armX[0] - originX) / 3.0, (armX[1] - originY) / 3.0, (armY[0] - originX) / 2.0, (armY[1] - originY) / 2.0});
                                open.add(Long.valueOf(centerKey));
                                while (!open.isEmpty()) {
                                    Long key = (Long) open.poll();
                                    long keyValue = key.longValue();
                                    double[] dot = (double[]) dots.get(key);
                                    double[] axis = (double[]) axes.get(key);
                                    for (int dir = 0; dir < 4; dir++) {
                                        int dx = dir == 0 ? 1 : dir == 1 ? -1 : 0;
                                        int dy = dir == 2 ? 1 : dir == 3 ? -1 : 0;
                                        long nextKey = (long) ((int) (keyValue >> 32) - 1000 + dx + 1000) << 32 | (long) ((int) keyValue - 1000 + dy + 1000);
                                        if (!dots.containsKey(Long.valueOf(nextKey))) {
                                            double d12 = axis[0];
                                            double d13 = (double) dx;
                                            double d14 = axis[2];
                                            double d15 = (double) dy;
                                            double wantX = d14 * d15 + (d12 * d13 + dot[0]);
                                            double d17 = axis[1];
                                            double d18 = axis[3];
                                            double wantY = d18 * d15 + (d17 * d13 + dot[1]);
                                            double limit = (dx != 0 ? Math.hypot(d12, d17) : Math.hypot(d14, d18)) * 0.33;
                                            int size = blobs.size();
                                            double[] nearest = null;
                                            int i37 = 0;
                                            while (i37 < size) {
                                                Object obj = blobs.get(i37);
                                                i37++;
                                                double[] blob = (double[]) obj;
                                                double oldLimit = limit;
                                                limit = Math.hypot(blob[0] - wantX, blob[1] - wantY);
                                                if (limit < oldLimit) {
                                                    nearest = blob;
                                                } else {
                                                    limit = oldLimit;
                                                }
                                            }
                                            if (nearest != null) {
                                                double[] newAxis = (double[]) axis.clone();
                                                if (dx != 0) {
                                                    newAxis[0] = (nearest[0] - dot[0]) * d13;
                                                    newAxis[1] = (nearest[1] - dot[1]) * d13;
                                                } else {
                                                    newAxis[2] = (nearest[0] - dot[0]) * d15;
                                                    newAxis[3] = (nearest[1] - dot[1]) * d15;
                                                }
                                                dots.put(Long.valueOf(nextKey), nearest);
                                                axes.put(Long.valueOf(nextKey), newAxis);
                                                open.add(Long.valueOf(nextKey));
                                            }
                                        }
                                    }
                                }
                                break L3;
                            }
                        }
                    }
                    dots = null;
                }
                if (dots == null || dots.size() < 80) {
                    return null;
                }
                int firstCount = dots.size();
                double[][] fit = null;
                for (double soft = 60.0; soft > 1.5; soft *= 0.6) {
                    fit = z5.q(dots, fit, soft);
                    if (fit == null) {
                        return null;
                    }
                }
                for (int round = 0; round < 2; round++) {
                    double maxDist = round == 0 ? 6.0 : 4.0;
                    HashMap dots2 = new HashMap();
                    double[][] hull = z5.u(dots);
                    for (int gy = -20; gy <= 20; gy++) {
                        for (int gx = -20; gx <= 20; gx++) {
                            L5: {
                                double tanX = (double) ((float) gx * 0.1f);
                                double tanY = (double) ((float) gy * 0.1f);
                                if (z5.w(hull, tanX, tanY, 0.15000000223517418)) {
                                    double[] place = z5.I(fit, tanX, tanY);
                                    double d26 = place[0];
                                    if (!(d26 < 0.0)) {
                                        double d27 = place[1];
                                        if (!(d27 < 0.0) && !(d26 >= (double) eyeW) && !(d27 >= (double) height)) {
                                            int size3 = blobs.size();
                                            double d28 = maxDist;
                                            double[] found = null;
                                            int i41 = 0;
                                            while (i41 < size3) {
                                                int i42 = i41 + 1;
                                                double[] cand = (double[]) blobs.get(i41);
                                                double d29 = Math.hypot(cand[0] - place[0], cand[1] - place[1]);
                                                if (d29 < d28) {
                                                    d28 = d29;
                                                    found = cand;
                                                }
                                                i41 = i42;
                                            }
                                            if (found == null) {
                                                break L5;
                                            }
                                            dots2.put(Long.valueOf((long) (gx + 1000) << 32 | (long) (gy + 1000)), found);
                                        }
                                    }
                                }
                            }
                        }
                    }
                    if (dots2.size() < 80) {
                        return null;
                    }
                    double[][] newFit = z5.q(dots2, null, 0.0);
                    if (newFit == null) {
                        return null;
                    }
                    dots = dots2;
                    fit = newFit;
                }
                Iterator it = dots.entrySet().iterator();
                double errSum = 0.0;
                while (it.hasNext()) {
                    errSum = errSum + Math.pow(z5.n(fit, (Map.Entry) it.next()), 2.0);
                }
                double rms = Math.sqrt(errSum / (double) dots.size());
                if (rms > 1.6) {
                    return null;
                }
                z5.q = Math.max(z5.q, rms);
                String[] report = z5.r;
                report[eye * 3 + channel] = firstCount + ">" + dots.size();
                fits[channel] = fit;
                hulls[channel] = z5.u(dots);
            }
            boolean[] valid = new boolean[4225];
            double[][] uv = new double[4225][];
            for (int ny = 0; ny < 65; ny++) {
                for (int nx = 0; nx < 65; nx++) {
                    double tx = (double) ((float) (nx - 32) * 0.05f);
                    double ty = (double) ((float) (ny - 32) * 0.05f);
                    if (z5.w(hulls[0], tx, ty, 0.05000000074505806) && z5.w(hulls[1], tx, ty, 0.05000000074505806) && z5.w(hulls[2], tx, ty, 0.05000000074505806)) {
                        boolean allOk = true;
                        double[] uv6 = new double[6];
                        for (int ch = 0; ch < 3; ch++) {
                            double[] pos;
                            double u;
                            boolean inside;
                            L6: {
                                pos = z5.I(fits[ch], tx, ty);
                                u = pos[0];
                                if (u >= 0.0) {
                                    if (u <= (double) (eyeW - 1)) {
                                        double v2 = pos[1];
                                        if (v2 >= 0.0 && v2 <= (double) (height - 1)) {
                                            inside = true;
                                            break L6;
                                        }
                                    }
                                }
                                inside = false;
                            }
                            allOk &= inside;
                            int at2 = ch * 2;
                            uv6[at2] = ((double) (eye * eyeW) + u + 0.5) / (double) width;
                            uv6[at2 + 1] = (pos[1] + 0.5) / (double) height;
                        }
                        int idx = ny * 65 + nx;
                        valid[idx] = allOk;
                        uv[idx] = uv6;
                    }
                }
            }
            for (int vy = 0; vy < 65; vy++) {
                for (int vx = 0; vx < 65; vx++) {
                    int rowStart = vy * 65;
                    int outAt = (eye * 4225 + rowStart + vx) * 10;
                    int idx2 = rowStart + vx;
                    if (!valid[idx2]) {
                        net[outAt + 9] = -1.0f;
                    } else {
                        double dirX = (double) ((float) (vx - 32) * 0.05f);
                        double dirY = (double) ((float) (vy - 32) * 0.05f);
                        double norm = Math.sqrt(dirY * dirY + dirX * dirX + 1.0);
                        net[outAt] = (float) (dirX / norm);
                        net[outAt + 1] = (float) (dirY / norm);
                        net[outAt + 2] = (float) (-1.0 / norm);
                        for (int k = 0; k < 6; k++) {
                            net[outAt + 3 + k] = (float) uv[idx2][k];
                        }
                        int edge = 4;
                        for (int oy = -3; oy <= 3; oy++) {
                            for (int ox = -3; ox <= 3; ox++) {
                                L7: {
                                    int ny2 = vy + oy;
                                    int nx2 = vx + ox;
                                    if (ny2 >= 0 && nx2 >= 0) {
                                        if (ny2 < 65 && nx2 < 65 && valid[ny2 * 65 + nx2]) {
                                            break L7;
                                        }
                                    }
                                    edge = Math.min(edge, Math.max(Math.abs(ox), Math.abs(oy)));
                                }
                            }
                        }
                        net[outAt + 9] = (float) (edge - 1) / 3.0f;
                    }
                }
            }
            eye++;
        }
    }

    // Opens a packed asset as a stream. Suggested name: openStream.
    public static ByteArrayInputStream H(Context context, String name) throws java.io.IOException {
        return new ByteArrayInputStream(z5.K(context, name));
    }

    // Value of the fitted lens function at p1, p3: pixel x and y. Suggested name: project.
    public static double[] I(double[][] fit, double tanX, double tanY) {
        double[] terms = z5.P(tanX, tanY);
        double x = 0.0;
        double y = 0.0;
        for (int k = 0; k < 36; k++) {
            double term = terms[k];
            x = x + fit[0][k] * term;
            y = y + fit[1][k] * term;
        }
        return new double[]{x, y};
    }

    // Reads a whole file. Suggested name: readFile.
    public static byte[] J(File file) throws java.io.IOException {
        int size = (int) file.length();
        byte[] data = new byte[size];
        FileInputStream in = new FileInputStream(file);
        int pos = 0;
        try {
            while (pos < size) {
                int n = in.read(data, pos, size - pos);
                if (n < 0) {
                    break;
                }
                pos += n;
            }
            in.close();
            return data;
        } catch (Throwable th) {
            try {
                in.close();
            } catch (Throwable th2) {
                th.addSuppressed(th2);
            }
            throw th;
        }
    }

    // Reads an asset: from m.pak when it is in use, else from the APK, where files with the head "M4X1" are changed back. Suggested name: readAsset.
    public static byte[] K(Context context, String name) throws java.io.IOException {
        z5.m(context);
        if (z5.j) {
            long hash = z5.s(name);
            int index = z5.p(hash);
            if (index < 0) {
                throw new IOException("Asset not found: ".concat(name));
            }
            int size = z5.o[index];
            long offset = z5.l + z5.n[index];
            int seed = z5.p[index];
            byte[] data = new byte[size];
            if (size <= 0) {
                return data;
            }
            z5.L(z5.k.getChannel(), data, offset);
            z5.V(data, size, hash ^ (4294967295L & (long) seed) * 0x9e3779b97f4a7c15L ^ -0x5ab00ac5a0e2c90fL /* fixed 64-bit key */);
            return data;
        }
        InputStream in = context.getAssets().open(name);
        byte[] bytes;
        try {
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream(16384);
            byte[] buf = new byte[32768];
            while (true) {
                int n = in.read(buf);
                if (n == -1) {
                    break;
                }
                byteArrayOutputStream.write(buf, 0, n);
            }
            bytes = byteArrayOutputStream.toByteArray();
            if (bytes != null && bytes.length >= 8 && bytes[0] == (byte) 77 && bytes[1] == (byte) 52 && bytes[2] == (byte) 88 && bytes[3] == (byte) 49) {
                int fileSeed = ByteBuffer.wrap(bytes, 4, 4).order(ByteOrder.LITTLE_ENDIAN).getInt();
                int bodySize = bytes.length - 8;
                byte[] body = new byte[bodySize];
                long key = ((long) fileSeed & 4294967295L) * 0x9e3779b97f4a7c15L ^ z5.s(name) ^ -0x5ab00ac5a0e2c90fL /* fixed 64-bit key */;
                System.arraycopy(bytes, 8, body, 0, bodySize);
                z5.V(body, bodySize, key);
                bytes = body;
            }
        } catch (Throwable th) {
            if (in != null) {
                try {
                    in.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
            }
            throw th;
        }
        in.close();
        return bytes;
    }

    // Fills the array from a file position. Suggested name: readFully.
    public static void L(FileChannel channel, byte[] target, long position) throws java.io.IOException {
        ByteBuffer byteBuffer = ByteBuffer.wrap(target);
        while (byteBuffer.hasRemaining()) {
            int n = channel.read(byteBuffer, position);
            if (n <= 0) {
                throw new IOException("Unexpected EOF in m.pak");
            }
            position = position + (long) n;
        }
    }

    // True when the area around the view can use app windows (WindowLink) and the device is no phone. Suggested name: canUseStill.
    public static boolean M(Context context) {
        if (!WindowLink.f()) {
            return false;
        }
        return !PhoneVr.b(context);
    }

    // Loads the stored calibration "still_b<ipd>.net" that is nearest to p1 and nearer than p2; deletes old formats. Suggested name: loadNet.
    public static float[] N(Context context, int ipd, int maxDiff) {
        if (ipd < 80) {
            return null;
        }
        if (ipd > 180) {
            return null;
        }
        File[] files = context.getFilesDir().listFiles(new y0(1));
        File best;
        if (files != null) {
            int count = files.length;
            best = null;
            for (int n = 0; n < count; n++) {
                File f = files[n];
                try {
                    if (!f.getName().startsWith("still_b")) {
                        f.delete();
                    } else {
                        int diff = Math.abs(Integer.parseInt(f.getName().substring(7, f.getName().length() - 4)) - ipd);
                        if (f.length() == 338000L && diff < maxDiff) {
                            best = f;
                            maxDiff = diff;
                        }
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        } else {
            best = null;
        }
        if (best == null) {
            return null;
        }
        try {
            DataInputStream in = new DataInputStream(new FileInputStream(best));
            float[] net;
            try {
                byte[] bytes = new byte[338000];
                in.readFully(bytes);
                net = new float[84500];
                ByteBuffer.wrap(bytes).asFloatBuffer().get(net);
            } catch (Throwable th) {
                try {
                    in.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
                throw th;
            }
            in.close();
            return net;
        } catch (IOException ignored) {
            return null;
        }
    }

    // Starts a new still picture thread; older threads see a changed number. Suggested name: startStill.
    public static void O(J4 menu, String env) {
        int generation = z5.b + 1;
        z5.b = generation;
        if (PhoneVr.b(menu.X0)) {
            return;
        }
        z5.a = WindowLink.f() ? 1 : 0;
        (new Thread(new h(generation, env, menu), "metulas-still")).start();
    }

    // The 36 terms of a polynomial of degree 7 in 0.8 x and 0.8 y. Suggested name: polyTerms.
    public static double[] P(double x, double y) {
        double sx = x * 0.8;
        double sy = 0.8 * y;
        double powX = 1.0;
        int n = 0;
        double[] terms = new double[36];
        for (int ix = 0; ix <= 7; ix++) {
            double powY = 1.0;
            for (int iy = 0; ix + iy <= 7; iy++) {
                terms[n] = powX * powY;
                powY *= sy;
                n++;
            }
            powX *= sx;
        }
        return terms;
    }

    // Turns a vector by a quaternion. Suggested name: quatRotate.
    public static float[] Q(float[] q, float x, float y, float z) {
        float qy = q[1];
        float qz = q[2];
        float tx = (qy * z - qz * y) * 2.0f;
        float qx = q[0];
        float ty = (qz * x - qx * z) * 2.0f;
        float tz = (qx * y - qy * x) * 2.0f;
        float qw = q[3];
        return new float[]{qy * tz + (qw * tx + x) - qz * ty, qz * tx + (qw * ty + y) - qx * tz, qx * ty + (qw * tz + z) - qy * tx};
    }

    // Scales the array to length 1. Suggested name: normalize.
    public static void R(float[] v) {
        int count = v.length;
        double sum = 0.0;
        int k = 0;
        for (int n = 0; n < count; n++) {
            float x = v[n];
            sum = sum + (double) (x * x);
        }
        double len = Math.sqrt(sum);
        while (k < v.length) {
            v[k] = v[k] / (float) len;
            k++;
        }
    }

    // JSON array as doubles, or the default p1. Suggested name: doubles.
    public static double[] S(JSONArray array, double[] def) throws org.json.JSONException {
        if (array == null) {
            return def;
        }
        int count = array.length();
        double[] out = new double[count];
        for (int n = 0; n < count; n++) {
            out[n] = array.getDouble(n);
        }
        return out;
    }

    // World matrix of node p0 with a cache in p3. Suggested name: worldMatrix.
    public static double[] T(int node, JSONArray nodes, int[] parents, double[][] cache) throws org.json.JSONException {
        if (cache[node] == null) {
            double[] m = z5.B(nodes.getJSONObject(node));
            int parent = parents[node];
            if (parent >= 0) {
                double[] parentM = z5.T(parent, nodes, parents, cache);
                double[] product = new double[16];
                for (int row = 0; row < 4; row++) {
                    for (int col = 0; col < 4; col++) {
                        double sum = 0.0;
                        for (int k = 0; k < 4; k++) {
                            sum = sum + parentM[row * 4 + k] * m[k * 4 + col];
                        }
                        product[row * 4 + col] = sum;
                    }
                }
                m = product;
            }
            cache[node] = m;
        }
        return cache[node];
    }

    // Converts the loaded glTF into scene.bin ("V40S", version 2): radius, nodes, meshes, materials, pictures, skins and animations; copies the pictures.
    // Suggested name: writeScene.
    public static void U(File srcDir, File outDir) throws Throwable {
        JSONArray nodes = z5.s.getJSONArray("nodes");
        int length = nodes.length();
        int[] parents = new int[length];
        Arrays.fill(parents, -1);
        for (int i = 0; i < length; i++) {
            JSONArray children = nodes.getJSONObject(i).optJSONArray("children");
            if (children != null) {
                for (int i2 = 0; i2 < children.length(); i2++) {
                    parents[children.getInt(i2)] = i;
                }
            }
        }
        double[][] world = new double[length][];
        for (int i3 = 0; i3 < length; i3++) {
            z5.T(i3, nodes, parents, world);
        }
        JSONArray meshes = z5.s.getJSONArray("meshes");
        JSONArray accessors = z5.s.getJSONArray("accessors");
        double radius = 1.0;
        for (int i4 = 0; i4 < length; i4++) {
            JSONObject jSONObject = nodes.getJSONObject(i4);
            if (jSONObject.optInt("mesh", -1) >= 0) {
                JSONArray primitives = meshes.getJSONObject(jSONObject.getInt("mesh")).getJSONArray("primitives");
                for (int i5 = 0; i5 < primitives.length(); i5++) {
                    JSONObject jSONObject2 = accessors.getJSONObject(primitives.getJSONObject(i5).getJSONObject("attributes").getInt("POSITION"));
                    double[] dArr2 = z5.S(jSONObject2.optJSONArray("min"), new double[]{0.0, 0.0, 0.0});
                    double[] dArr3 = z5.S(jSONObject2.optJSONArray("max"), new double[]{0.0, 0.0, 0.0});
                    for (int i6 = 0; i6 < 2; i6++) {
                        for (int i7 = 0; i7 < 2; i7++) {
                            double d2 = radius;
                            for (int i8 = 0; i8 < 2; i8++) {
                                double d3 = i6 == 0 ? dArr2[0] : dArr3[0];
                                double d4 = i7 == 0 ? dArr2[1] : dArr3[1];
                                double d5 = i8 == 0 ? dArr2[2] : dArr3[2];
                                double[] dArr4 = world[i4];
                                double d6 = dArr4[2] * d5 + (dArr4[1] * d4 + dArr4[0] * d3) + dArr4[3];
                                double d7 = dArr4[6] * d5 + (dArr4[5] * d4 + dArr4[4] * d3) + dArr4[7];
                                double d8 = dArr4[10] * d5 + (dArr4[9] * d4 + dArr4[8] * d3) + dArr4[11];
                                d2 = Math.max(d2, Math.sqrt(d8 * d8 + (d7 * d7 + d6 * d6)));
                            }
                            radius = d2;
                        }
                    }
                }
            }
        }
        Z0 out = new Z0(new File(outDir, "scene.bin"));
        Throwable th;
        L1: {
            byte[] uSASCII;
            try {
                uSASCII = "V40S".getBytes("US-ASCII");
            } catch (Throwable ex) {
                th = ex;
                break L1;
            }
            BufferedOutputStream bufferedOutputStream = out.a;
            try {
                bufferedOutputStream.write(uSASCII);
                out.c(2L);
                out.a((float) radius);
                out.c((long) length);
                for (int i9 = 0; i9 < length; i9++) {
                    JSONObject jSONObject3 = nodes.getJSONObject(i9);
                    float[] fArr;
                    if (jSONObject3.has("matrix")) {
                        fArr = z5.i(z5.B(jSONObject3));
                    } else {
                        double[] dArr5 = z5.S(jSONObject3.optJSONArray("translation"), new double[]{0.0, 0.0, 0.0});
                        double[] dArr6 = z5.S(jSONObject3.optJSONArray("rotation"), new double[]{0.0, 0.0, 0.0, 1.0});
                        double[] dArr7 = z5.S(jSONObject3.optJSONArray("scale"), new double[]{1.0, 1.0, 1.0});
                        fArr = new float[]{(float) dArr5[0], (float) dArr5[1], (float) dArr5[2], (float) dArr6[0], (float) dArr6[1], (float) dArr6[2], (float) dArr6[3], (float) dArr7[0], (float) dArr7[1], (float) dArr7[2]};
                    }
                    out.b(parents[i9]);
                    int i10 = fArr.length;
                    for (int i11 = 0; i11 < i10; i11++) {
                        out.a(fArr[i11]);
                    }
                    out.b(jSONObject3.optInt("mesh", -1));
                    out.b(jSONObject3.optInt("skin", -1));
                }
                out.c((long) meshes.length());
                for (int i12 = 0; i12 < meshes.length(); i12++) {
                    JSONArray primitives2 = meshes.getJSONObject(i12).getJSONArray("primitives");
                    ArrayList list = new ArrayList();
                    for (int i13 = 0; i13 < primitives2.length(); i13++) {
                        if (primitives2.getJSONObject(i13).optInt("mode", 4) == 4) {
                            list.add(primitives2.getJSONObject(i13));
                        }
                    }
                    out.c((long) list.size());
                    int size = list.size();
                    int i14 = 0;
                    while (i14 < size) {
                        Object obj = list.get(i14);
                        i14++;
                        JSONObject json = (JSONObject) obj;
                        JSONObject attributes = json.getJSONObject("attributes");
                        float[] fArr2 = z5.a(attributes.getInt("POSITION"));
                        int i15 = fArr2.length / 3;
                        float[] fArr3 = attributes.has("TEXCOORD_0") ? z5.a(attributes.getInt("TEXCOORD_0")) : new float[i15 * 2];
                        boolean flag = attributes.has("JOINTS_0") && attributes.has("WEIGHTS_0");
                        float[] fArr4 = flag ? z5.a(attributes.getInt("JOINTS_0")) : null;
                        float[] fArr5 = flag ? z5.a(attributes.getInt("WEIGHTS_0")) : null;
                        float[] fArr6;
                        if (json.has("indices")) {
                            fArr6 = z5.a(json.getInt("indices"));
                        } else {
                            fArr6 = new float[i15];
                            for (int i16 = 0; i16 < i15; i16++) {
                                fArr6[i16] = (float) i16;
                            }
                        }
                        out.c((long) json.optInt("material", 0));
                        out.c((long) i15);
                        out.c((long) fArr6.length);
                        out.c(flag ? 1L : 0L);
                        for (int i17 = 0; i17 < i15; i17++) {
                            int i18 = i17 * 3;
                            out.a(fArr2[i18]);
                            out.a(fArr2[i18 + 1]);
                            out.a(fArr2[i18 + 2]);
                            int i19 = i17 * 2;
                            out.a(fArr3[i19]);
                            out.a(fArr3[i19 + 1]);
                            if (flag) {
                                for (int i20 = 0; i20 < 4; i20++) {
                                    out.a(fArr4[i17 * 4 + i20]);
                                }
                                int i21 = i17 * 4;
                                float f = Math.max(fArr5[i21] + fArr5[i21 + 1] + fArr5[i21 + 2] + fArr5[i21 + 3], 1E-06f);
                                for (int i22 = 0; i22 < 4; i22++) {
                                    out.a(fArr5[i21 + i22] / f);
                                }
                            }
                        }
                        int i23 = fArr6.length;
                        for (int i24 = 0; i24 < i23; i24++) {
                            out.c((long) fArr6[i24]);
                        }
                    }
                }
                JSONArray materials = z5.s.optJSONArray("materials");
                if (materials == null) {
                    materials = (new JSONArray()).put(new JSONObject());
                }
                JSONArray textures = z5.s.optJSONArray("textures");
                out.c((long) materials.length());
                for (int i25 = 0; i25 < materials.length(); i25++) {
                    JSONObject jSONObject4 = materials.getJSONObject(i25);
                    JSONObject pbrMetallicRoughness = jSONObject4.optJSONObject("pbrMetallicRoughness");
                    if (pbrMetallicRoughness == null) {
                        pbrMetallicRoughness = new JSONObject();
                    }
                    JSONObject baseColorTexture;
                    boolean flag2;
                    L2: {
                        baseColorTexture = pbrMetallicRoughness.optJSONObject("baseColorTexture");
                        if (baseColorTexture == null) {
                            baseColorTexture = jSONObject4.optJSONObject("emissiveTexture");
                            if (baseColorTexture != null) {
                                flag2 = true;
                                break L2;
                            }
                        }
                        flag2 = false;
                    }
                    int source;
                    L3: {
                        if (baseColorTexture != null && textures != null) {
                            int source2;
                            L4: {
                                JSONObject jSONObject5 = textures.getJSONObject(baseColorTexture.getInt("index"));
                                source2 = jSONObject5.optInt("source", -1);
                                if (source2 < 0) {
                                    JSONObject extensions = jSONObject5.optJSONObject("extensions");
                                    if (extensions != null) {
                                        if (!extensions.has("KHR_texture_basisu")) {
                                            break L4;
                                        }
                                        source = extensions.getJSONObject("KHR_texture_basisu").optInt("source", -1);
                                        break L3;
                                    }
                                }
                            }
                            source = source2;
                        } else {
                            source = -1;
                        }
                    }
                    String oPAQUE = jSONObject4.optString("alphaMode", "OPAQUE");
                    double[] dArr8 = flag2 ? z5.S(jSONObject4.optJSONArray("emissiveFactor"), new double[]{1.0, 1.0, 1.0, 1.0}) : z5.S(pbrMetallicRoughness.optJSONArray("baseColorFactor"), new double[]{1.0, 1.0, 1.0, 1.0});
                    if (dArr8.length == 3) {
                        dArr8 = new double[]{dArr8[0], dArr8[1], dArr8[2], 1.0};
                    }
                    if (source >= 0) {
                        if (dArr8[0] == 0.0 && dArr8[1] == 0.0 && dArr8[2] == 0.0) {
                            dArr8[2] = 1.0;
                            dArr8[1] = 1.0;
                            dArr8[0] = 1.0;
                        }
                    }
                    out.b(source);
                    out.c(oPAQUE.equals("BLEND") ? 1L : oPAQUE.equals("MASK") ? 2L : 0L);
                    int i26 = dArr8.length;
                    for (int i27 = 0; i27 < i26; i27++) {
                        out.a((float) dArr8[i27]);
                    }
                }
                JSONArray images = z5.s.optJSONArray("images");
                int length2 = images == null ? 0 : images.length();
                out.c((long) length2);
                for (int i28 = 0; i28 < length2; i28++) {
                    String name = (new File(images.getJSONObject(i28).optString("uri", ""))).getName();
                    byte[] uTF8 = name.getBytes("UTF-8");
                    out.c((long) uTF8.length);
                    bufferedOutputStream.write(uTF8);
                    File file = new File(srcDir, name);
                    if (file.exists() && !name.isEmpty()) {
                        z5.e(new FileInputStream(file), new File(outDir, name));
                    }
                }
                JSONArray skins = z5.s.optJSONArray("skins");
                int length3 = skins == null ? 0 : skins.length();
                out.c((long) length3);
                for (int i29 = 0; i29 < length3; i29++) {
                    JSONObject jSONObject6 = skins.getJSONObject(i29);
                    JSONArray joints = jSONObject6.getJSONArray("joints");
                    float[] fArr7 = jSONObject6.has("inverseBindMatrices") ? z5.a(jSONObject6.getInt("inverseBindMatrices")) : null;
                    out.c((long) joints.length());
                    for (int i30 = 0; i30 < joints.length(); i30++) {
                        out.b(joints.getInt(i30));
                        for (int i31 = 0; i31 < 16; i31++) {
                            float f2;
                            if (fArr7 != null) {
                                f2 = fArr7[i30 * 16 + i31];
                            } else {
                                int i32 = i31 % 5 == 0 ? 1 : 0;
                                f2 = (float) i32;
                            }
                            out.a(f2);
                        }
                    }
                }
                LinkedHashMap linkedHashMap = new LinkedHashMap();
                JSONArray animations = z5.s.optJSONArray("animations");
                if (animations != null) {
                    for (int i33 = 0; i33 < animations.length(); i33++) {
                        JSONObject jSONObject7 = animations.getJSONObject(i33);
                        JSONArray samplers = jSONObject7.getJSONArray("samplers");
                        JSONArray channels = jSONObject7.getJSONArray("channels");
                        float f3 = 0.0f;
                        for (int i34 = 0; i34 < samplers.length(); i34++) {
                            float[] fArr8 = z5.a(samplers.getJSONObject(i34).getInt("input"));
                            int i35 = fArr8.length;
                            float f4 = f3;
                            for (int i36 = 0; i36 < i35; i36++) {
                                f4 = Math.max(f4, fArr8[i36]);
                            }
                            f3 = f4;
                        }
                        for (int i37 = 0; i37 < channels.length(); i37++) {
                            JSONObject target = channels.getJSONObject(i37).getJSONObject("target");
                            String path = target.optString("path");
                            int i38 = path.equals("translation") ? 0 : path.equals("rotation") ? 1 : path.equals("scale") ? 2 : -1;
                            L5: {
                                if (target.has("node")) {
                                    if (i38 < 0) {
                                        break L5;
                                    }
                                    JSONObject jSONObject8 = samplers.getJSONObject(channels.getJSONObject(i37).getInt("sampler"));
                                    float[] fArr9 = z5.a(jSONObject8.getInt("input"));
                                    float[] fArr10 = z5.a(jSONObject8.getInt("output"));
                                    String lINEAR = jSONObject8.optString("interpolation", "LINEAR");
                                    int i39 = i38 == 1 ? 4 : 3;
                                    float[] fArr11;
                                    if (lINEAR.equals("CUBICSPLINE")) {
                                        float[] fArr12 = new float[fArr9.length * i39];
                                        for (int i40 = 0; i40 < fArr9.length; i40++) {
                                            System.arraycopy(fArr10, (i40 * 3 + 1) * i39, fArr12, i40 * i39, i39);
                                        }
                                        fArr11 = fArr12;
                                    } else {
                                        fArr11 = fArr10;
                                    }
                                    linkedHashMap.put(target.getInt("node") + ":" + i38, new Object[]{Integer.valueOf(target.getInt("node")), Integer.valueOf(i38), Integer.valueOf((lINEAR.equals("STEP") ? 1 : 0)), Float.valueOf(f3), fArr9, fArr11});
                                }
                            }
                        }
                    }
                }
                out.c((long) linkedHashMap.size());
                Iterator it = linkedHashMap.values().iterator();
                while (it.hasNext()) {
                    Object[] objArr = (Object[]) it.next();
                    float[] fArr13 = (float[]) objArr[4];
                    float[] fArr14 = (float[]) objArr[5];
                    out.b(((Integer) objArr[0]).intValue());
                    out.c((long) ((Integer) objArr[1]).intValue());
                    out.c((long) ((Integer) objArr[2]).intValue());
                    out.a(((Float) objArr[3]).floatValue());
                    out.c((long) fArr13.length);
                    int i41 = fArr13.length;
                    for (int i42 = 0; i42 < i41; i42++) {
                        out.a(fArr13[i42]);
                    }
                    int i43 = fArr14.length;
                    for (int i44 = 0; i44 < i43; i44++) {
                        out.a(fArr14[i44]);
                    }
                }
            } catch (Throwable ex) {
                th = ex;
                break L1;
            }
            out.close();
            return;
        }
        try {
            out.close();
        } catch (Throwable th2) {
            th.addSuppressed(th2);
        }
        throw th;
    }

    // Changes data of the pack with the SplitMix64 number stream of key p2; the same call changes it back. Suggested name: xorStream.
    public static void V(byte[] data, int length, long state) {
        int pos = 0;
        while (pos < length) {
            state += 0x9e3779b97f4a7c15L;
            long z1 = (state >>> 30 ^ state) * 0xbf58476d1ce4e5b9L;
            long z2 = (z1 ^ z1 >>> 27) * 0x94d049bb133111ebL;
            long word = z2 ^ z2 >>> 31;
            int n = Math.min(8, length - pos);
            for (int k = 0; k < n; k++) {
                int at = pos + k;
                data[at] = (byte) (data[at] ^ (byte) (int) (word >>> k * 8 & 255L));
            }
            pos += n;
        }
    }

    // Reads a glTF accessor as floats; normalized integers become 0 to 1 or -1 to 1. Suggested name: readAccessor.
    public static float[] a(int index) throws org.json.JSONException {
        int comps = 3;
        int compSize = 2;
        JSONObject accessor = z5.s.getJSONArray("accessors").getJSONObject(index);
        JSONObject view = z5.s.getJSONArray("bufferViews").getJSONObject(accessor.getInt("bufferView"));
        int componentType = accessor.getInt("componentType");
        String type = accessor.getString("type");
        type.getClass();
        switch (type) {
            case "MAT4":
                comps = 16;
                break;
            case "VEC2":
                comps = 2;
                break;
            case "VEC3":
                break;
            case "VEC4":
                comps = 4;
                break;
            default:
                comps = 1;
                break;
        }
        int count = accessor.getInt("count");
        if (componentType != 5126 && componentType != 5125) {
            if (componentType != 5122 && componentType != 5123) {
                compSize = 1;
            }
        } else {
            compSize = 4;
        }
        int byteStride = view.optInt("byteStride", 0);
        if (byteStride == 0) {
            byteStride = compSize * comps;
        }
        int byteOffset = view.optInt("byteOffset", 0);
        int i3 = accessor.optInt("byteOffset", 0) + byteOffset;
        boolean normalized = accessor.optBoolean("normalized", false);
        float[] out = new float[count * comps];
        for (int base = 0; base < count; base++) {
            int n = base * byteStride + i3;
            for (int elem = 0; elem < comps; elem++) {
                float v;
                L1: {
                    float maxU;
                    L2: {
                        int c = elem * compSize + n;
                        float maxS;
                        switch (componentType) {
                            case 5121:
                                v = (float) (z5.t.get(c) & 0xff);
                                if (!normalized) {
                                    break L1;
                                }
                                maxU = 255.0f;
                                break L2;
                            case 5122:
                                v = (float) z5.t.getShort(c);
                                if (!normalized) {
                                    break L1;
                                }
                                maxS = 32767.0f;
                                break;
                            case 5123:
                                v = (float) (z5.t.getShort(c) & 65535);
                                if (!normalized) {
                                    break L1;
                                }
                                maxU = 65535.0f;
                                break L2;
                            case 5125:
                                v = (float) ((long) z5.t.getInt(c) & 4294967295L);
                                break L1;
                            case 5126:
                                v = z5.t.getFloat(c);
                                break L1;
                            default:
                                v = (float) z5.t.get(c);
                                if (!normalized) {
                                    break L1;
                                }
                                maxS = 127.0f;
                                break;
                        }
                        v = Math.max(v / maxS, -1.0f);
                        break L1;
                    }
                    v /= maxU;
                }
                out[base * comps + elem] = v;
            }
        }
        return out;
    }

    // Angle between two view directions in degrees. Suggested name: viewAngle.
    public static double b(float[] a_, float[] b_) {
        float[] dirA = z5.Q(a_, 0.0f, 0.0f, -1.0f);
        float[] dirB = z5.Q(b_, 0.0f, 0.0f, -1.0f);
        return Math.toDegrees(Math.acos((double) Math.max(-1.0f, Math.min(1.0f, dirA[2] * dirB[2] + (dirA[1] * dirB[1] + dirA[0] * dirB[0])))));
    }

    // Makes the 96 x 48 colour picture around the view from a photo and saved pictures, fills the holes from coarse to fine, and sends it to the native part.
    // Suggested name: updateAround.
    public static void c(U5 photo, S5 memory, float[] net) {
        long now = SystemClock.uptimeMillis();
        float[] eyes = new float[22];
        z5.z(eyes);
        w lens = new w(net, eyes);
        int w2 = photo.a;
        int smallW = w2 / 8;
        int smallH = photo.b / 8;
        int[] small = new int[smallW * smallH];
        IntBuffer pixels = photo.c.duplicate().order(ByteOrder.BIG_ENDIAN).asIntBuffer();
        for (int sy = 0; sy < smallH; sy++) {
            for (int sx = 0; sx < smallW; sx++) {
                int r = 0;
                int g = 0;
                int b = 0;
                for (int k = 0; k < 4; k++) {
                    int argb = pixels.get((k & 1) * 4 + (sx * 8 + ((k >> 1) * 4 + (sy * 8 + 2)) * w2 + 2));
                    r = r + (argb >>> 24);
                    g = g + (argb >> 16 & 0xff);
                    b = b + (argb >> 8 & 0xff);
                }
                small[sy * smallW + sx] = r / 4 << 16 | g / 4 << 8 | b / 4;
            }
        }
        ArrayList views = new ArrayList();
        int count = memory == null ? 0 : memory.e.size();
        float[] poses = new float[count * 4];
        for (int n = 0; n < count; n++) {
            views.add(new x(lens, (byte[]) memory.d.get(n), (float[]) memory.c.get(n)));
            System.arraycopy(memory.b.get(n), 0, poses, n * 4, 4);
        }
        x current = new x(lens, small, smallW, smallH);
        float[] pose;
        if (memory == null) {
            pose = new float[4];
            pose[0] = 0.0f;
            pose[1] = 0.0f;
            pose[2] = 0.0f;
            pose[3] = 1.0f;
        } else {
            pose = memory.a;
        }
        current.f = pose;
        views.add(current);
        float[] colors = new float[13824];
        boolean[] filled = new boolean[4608];
        int viewCount = views.size();
        int at = 0;
        while (at < viewCount) {
            Object viewObj = views.get(at);
            at++;
            x view = (x) viewObj;
            float[] sums = new float[18432];
            for (int eye = 0; eye < 2; eye++) {
                float[] eyePose = z5.E(view.f, lens.d[eye]);
                for (int gy = 0; gy < 33; gy++) {
                    for (int gx = 0; gx < 33; gx++) {
                        int lensY = gy * 4;
                        int lensX = gx * 4;
                        if (lens.c[(eye * 129 + lensY) * 129 + lensX]) {
                            float tx = (float) lensX * 0.025f - 1.6f;
                            float ty = (float) lensY * 0.025f - 1.6f;
                            float inv = (float) (1.0 / Math.sqrt((double) a.a(ty, ty, tx * tx, 1.0f)));
                            float[] dir = z5.Q(eyePose, tx * inv, ty * inv, -inv);
                            double turn = Math.atan2((double) dir[0], (double) -dir[2]) / 6.283185307179586;
                            int rowStart = Math.min(47, (int) ((Math.asin((double) Math.max(-1.0f, Math.min(1.0f, dir[1]))) / 3.141592653589793 + 0.5) * 48.0)) * 96;
                            int cell = Math.floorMod((int) Math.floor(turn * 96.0), 96) + rowStart;
                            int src = ((eye * 33 + gy) * 33 + gx) * 3;
                            for (int c2 = 0; c2 < 3; c2++) {
                                int sumAt = cell * 4 + c2;
                                sums[sumAt] = sums[sumAt] + (float) (view.a[src + c2] & 0xff);
                            }
                            int hitAt = cell * 4 + 3;
                            sums[hitAt] = sums[hitAt] + 1.0f;
                        }
                    }
                }
            }
            for (int cell2 = 0; cell2 < 4608; cell2++) {
                int sumAt2 = cell2 * 4;
                int hitAt2 = sumAt2 + 3;
                if (sums[hitAt2] > 0.0f) {
                    filled[cell2] = true;
                    for (int c3 = 0; c3 < 3; c3++) {
                        colors[cell2 * 3 + c3] = sums[sumAt2 + c3] / sums[hitAt2];
                    }
                }
            }
        }
        double[] mean = new double[4];
        for (int cell3 = 0; cell3 < 4608; cell3++) {
            if (filled[cell3]) {
                mean[3] = mean[3] + 1.0;
                for (int c4 = 0; c4 < 3; c4++) {
                    mean[c4] = mean[c4] + (double) colors[cell3 * 3 + c4];
                }
            }
        }
        double total = mean[3];
        byte[] rgba;
        if (total == 0.0) {
            rgba = null;
        } else {
            float[] coarse = new float[3];
            coarse[0] = (float) (mean[0] / total);
            coarse[1] = (float) (mean[1] / total);
            coarse[2] = (float) (mean[2] / total);
            int block = 16;
            int coarseW = 1;
            int coarseH = 1;
            while (block >= 1) {
                int gridW = 96 / block;
                int gridH = 48 / block;
                int cells = gridW * gridH;
                float[] grid = new float[cells * 3];
                boolean[] known = new boolean[cells];
                for (int gy2 = 0; gy2 < gridH; gy2++) {
                    for (int gx2 = 0; gx2 < gridW; gx2++) {
                        float hits = 0.0f;
                        float[] acc = new float[3];
                        for (int by = 0; by < block; by++) {
                            for (int bx = 0; bx < block; bx++) {
                                int cell4 = gx2 * block + (gy2 * block + by) * 96 + bx;
                                if (filled[cell4]) {
                                    hits += 1.0f;
                                    for (int c5 = 0; c5 < 3; c5++) {
                                        acc[c5] = acc[c5] + colors[cell4 * 3 + c5];
                                    }
                                }
                            }
                        }
                        int out = gy2 * gridW + gx2;
                        boolean enough = hits > (float) (block * block) * 0.2f;
                        known[out] = enough;
                        int coarseRow = Math.min(coarseH - 1, gy2 * coarseH / gridH) * coarseW;
                        int coarseAt = Math.min(coarseW - 1, gx2 * coarseW / gridW) + coarseRow;
                        for (int c6 = 0; c6 < 3; c6++) {
                            int outAt = out * 3 + c6;
                            grid[outAt] = known[out] ? acc[c6] / hits : coarse[coarseAt * 3 + c6];
                        }
                    }
                }
                for (int pass = 0; pass < 8; pass++) {
                    for (int gy3 = 0; gy3 < gridH; gy3++) {
                        for (int gx3 = 0; gx3 < gridW; gx3++) {
                            int gridRow = gy3 * gridW;
                            int gridAt = gridRow + gx3;
                            if (!known[gridAt]) {
                                int nextY = gy3 + 1;
                                int down = nextY < gridH ? nextY * gridW + gx3 : (gridW / 2 + gx3) % gridW + gridRow;
                                int up = gy3 > 0 ? (gy3 - 1) * gridW + gx3 : (gridW / 2 + gx3) % gridW + gridRow;
                                int right = (gx3 + 1) % gridW + gridRow;
                                int left = (gx3 + gridW - 1) % gridW + gridRow;
                                for (int c7 = 0; c7 < 3; c7++) {
                                    grid[gridAt * 3 + c7] = (grid[down * 3 + c7] + grid[up * 3 + c7] + grid[right * 3 + c7] + grid[left * 3 + c7]) / 4.0f;
                                }
                            }
                        }
                    }
                }
                block /= 2;
                coarseH = gridH;
                coarse = grid;
                coarseW = gridW;
            }
            rgba = new byte[18432];
            for (int cell5 = 0; cell5 < 4608; cell5++) {
                for (int c8 = 0; c8 < 3; c8++) {
                    rgba[cell5 * 4 + c8] = (byte) (int) Math.max(0.0f, Math.min(255.0f, coarse[cell5 * 3 + c8]));
                }
                rgba[cell5 * 4 + 3] = (byte) -1;
            }
        }
        if (rgba != null) {
            HardwareBuffer[] buffers = memory == null ? null : (HardwareBuffer[]) memory.e.toArray(new HardwareBuffer[0]);
            MainActivity.nativeAround(rgba, 96, 48, buffers, poses);
        }
        Log.i("MetulasStill", "around: " + (memory == null ? "only colours" : count + " pictures, the oldest from " + memory.f / 1000 + " s ago; " + memory.g) + "; " + (SystemClock.uptimeMillis() - now) + " ms");
    }

    // Converts an unpacked home: reads the .gltf and its first buffer, then writes scene.bin. Suggested name: convertHome.
    public static void d(File srcDir, File outDir) throws Exception, Throwable {
        File[] files = srcDir.listFiles();
        File gltf;
        if (files != null) {
            int count = files.length;
            gltf = null;
            for (int n = 0; n < count; n++) {
                File f = files[n];
                if (f.getName().endsWith(".gltf")) {
                    gltf = f;
                }
            }
        } else {
            gltf = null;
        }
        if (gltf == null) {
            throw new IOException("The environment\'s 3D scene is missing.");
        }
        z5.s = new JSONObject(new String(z5.J(gltf), "UTF-8"));
        z5.t = ByteBuffer.wrap(z5.J(new File(srcDir, (new File(z5.s.getJSONArray("buffers").getJSONObject(0).getString("uri"))).getName()))).order(ByteOrder.LITTLE_ENDIAN);
        try {
            z5.U(srcDir, outDir);
            z5.s = null;
            z5.t = null;
            return;
        } catch (Throwable th) {
            z5.s = null;
            z5.t = null;
            throw th;
        }
    }

    // Copies a stream to a file and closes both. Suggested name: copyToFile.
    public static void e(InputStream in, File target) throws java.io.IOException {
        try {
            FileOutputStream out = new FileOutputStream(target);
            try {
                byte[] buf = new byte[65536];
                while (true) {
                    int n = in.read(buf);
                    if (n <= 0) {
                        break;
                    }
                    out.write(buf, 0, n);
                }
            } catch (Throwable th) {
                try {
                    out.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
                throw th;
            }
            out.close();
        } catch (Throwable th3) {
            if (in != null) {
                try {
                    in.close();
                } catch (Throwable th4) {
                    th3.addSuppressed(th4);
                }
            }
            throw th3;
        }
        in.close();
    }

    // True while the still picture is possible. Suggested name: isStillActive.
    public static boolean f() {
        return z5.a != 0;
    }

    // Opens a packed asset as a media source (class z). Suggested name: openMedia.
    public static z g(Context context, String name) throws java.io.IOException {
        return new z(z5.K(context, name));
    }

    // Cross product of p0p1 and p0p2, for the convex hull. Suggested name: cross.
    public static double h(double[] a_, double[] b_, double[] c_) {
        double ax = a_[0];
        double ay = a_[1];
        return (c_[1] - ay) * (b_[0] - ax) - (c_[0] - ax) * (b_[1] - ay);
    }

    // Splits a matrix into translation, quaternion and scale (10 floats); a mirrored matrix gets a negative x scale. Suggested name: decompose.
    public static float[] i(double[] m) {
        double[] scale = new double[3];
        int[] dims = new int[2];
        dims[1] = 3;
        dims[0] = 3;
        double[][] rot = (double[][]) Array.newInstance(Double.TYPE, dims);
        for (int col = 0; col < 3; col++) {
            double d = m[col];
            double d2 = m[col + 4];
            double d3 = m[col + 8];
            scale[col] = Math.sqrt(d3 * d3 + (d2 * d2 + d * d));
            for (int row = 0; row < 3; row++) {
                double[] dArr3 = rot[row];
                double d4 = m[row * 4 + col];
                double d5 = scale[col];
                if (d5 == 0.0) {
                    d5 = 1.0;
                }
                dArr3[col] = d4 / d5;
            }
        }
        double[] dArr4 = rot[0];
        double[] dArr5 = rot[1];
        double d6 = dArr5[1];
        double[] dArr6 = rot[2];
        double d7 = dArr6[2];
        double d8 = dArr5[2];
        double d9 = dArr6[1];
        double d10 = dArr5[0];
        double d11 = dArr6[0];
        if ((d10 * d9 - d6 * d11) * dArr4[2] + ((d6 * d7 - d8 * d9) * dArr4[0] - (d7 * d10 - d8 * d11) * dArr4[1]) < 0.0) {
            scale[0] = -scale[0];
            for (int i3 = 0; i3 < 3; i3++) {
                double[] dArr7 = rot[i3];
                dArr7[0] = -dArr7[0];
            }
        }
        double d12 = Math.sqrt(Math.max(0.0, rot[0][0] + 1.0 + rot[1][1] + rot[2][2])) / 2.0;
        double d13 = Math.sqrt(Math.max(0.0, rot[0][0] + 1.0 - rot[1][1] - rot[2][2])) / 2.0;
        double d14 = Math.sqrt(Math.max(0.0, 1.0 - rot[0][0] + rot[1][1] - rot[2][2])) / 2.0;
        double d15 = Math.sqrt(Math.max(0.0, 1.0 - rot[0][0] - rot[1][1] + rot[2][2])) / 2.0;
        double d16 = Math.copySign(d13, rot[2][1] - rot[1][2]);
        double d17 = Math.copySign(d14, rot[0][2] - rot[2][0]);
        double d18 = Math.copySign(d15, rot[1][0] - rot[0][1]);
        return new float[]{(float) m[3], (float) m[7], (float) m[11], (float) d16, (float) d17, (float) d18, (float) d12, (float) scale[0], (float) scale[1], (float) scale[2]};
    }

    // Deletes a file or folder with its contents. Suggested name: deleteTree.
    public static void j(File file) {
        if (file == null) {
            return;
        }
        if (!file.exists()) {
            return;
        }
        File[] files = file.listFiles();
        if (files != null) {
            int count = files.length;
            for (int n = 0; n < count; n++) {
                z5.j(files[n]);
            }
        }
        file.delete();
    }

    // Directions of the valid lens points of the left eye, every p2 points, with their index. Suggested name: viewRays.
    public static float[][] k(w lens, x view, int step) {
        ArrayList rays = new ArrayList();
        float[] pose = z5.E(view.f, lens.d[0]);
        for (int gy = 0; gy < 129; gy += step) {
            for (int gx = 0; gx < 129; gx += step) {
                int index = gy * 129 + gx;
                if (lens.c[index]) {
                    float tx = (float) gx * 0.025f - 1.6f;
                    float ty = (float) gy * 0.025f - 1.6f;
                    float inv = (float) (1.0 / Math.sqrt((double) a.a(ty, ty, tx * tx, 1.0f)));
                    float[] dir = z5.Q(pose, tx * inv, ty * inv, -inv);
                    rays.add(new float[]{dir[0], dir[1], dir[2], (float) index});
                }
            }
        }
        return (float[][]) rays.toArray(new float[0][]);
    }

    // Distance of two points. Suggested name: dist.
    public static double l(double[] a_, double[] b_) {
        return Math.hypot(a_[0] - b_[0], a_[1] - b_[1]);
    }

    // Opens m.pak inside the APK once and reads its table: head "M4P1", count, seed, then 24 bytes per file. Suggested name: openPack.
    public static void m(Context context) {
        if (z5.i) {
            return;
        }
        Object lock = z5.h;
        synchronized (lock) {
            if (z5.i) {
                return;
            }
            L1: {
                RandomAccessFile apk;
                try {
                    AssetFileDescriptor fd = context.getAssets().openFd("m.pak");
                    long startOffset;
                    try {
                        startOffset = fd.getStartOffset();
                    } catch (Throwable th) {
                        if (fd != null) {
                            try {
                                fd.close();
                            } catch (Throwable th2) {
                                th.addSuppressed(th2);
                            }
                        }
                        throw th;
                    }
                    fd.close();
                    apk = new RandomAccessFile(context.getApplicationInfo().sourceDir, "r");
                    FileChannel channel = apk.getChannel();
                    byte[] head = new byte[16];
                    z5.L(channel, head, startOffset);
                    if (head[0] == (byte) 77 && head[1] == (byte) 52 && head[2] == (byte) 80 && head[3] == (byte) 49) {
                        ByteBuffer byteBuffer = ByteBuffer.wrap(head);
                        ByteOrder byteOrder = ByteOrder.LITTLE_ENDIAN;
                        ByteBuffer headBuf = byteBuffer.order(byteOrder);
                        int count = headBuf.getInt(4);
                        int seed = headBuf.getInt(8);
                        if (count > 0 && count < 65536) {
                            int tableSize = count * 24;
                            byte[] table = new byte[tableSize];
                            z5.L(channel, table, 16L + startOffset);
                            z5.V(table, tableSize, ((long) seed & 4294967295L) * 0x9e3779b97f4a7c15L ^ 0x51a7f3c9d2e8b401L /* fixed 64-bit key */);
                            ByteBuffer tableBuf = ByteBuffer.wrap(table).order(byteOrder);
                            long[] hashes = new long[count];
                            long[] offsets = new long[count];
                            int[] sizes = new int[count];
                            int[] seeds = new int[count];
                            for (int n = 0; n < count; n++) {
                                int at = n * 24;
                                hashes[n] = tableBuf.getLong(at);
                                offsets[n] = tableBuf.getLong(at + 8);
                                sizes[n] = tableBuf.getInt(at + 16);
                                seeds[n] = tableBuf.getInt(at + 20);
                            }
                            z5.k = apk;
                            z5.l = startOffset;
                            z5.m = hashes;
                            z5.n = offsets;
                            z5.o = sizes;
                            z5.p = seeds;
                            z5.j = true;
                        }
                    }
                    if (z5.j) {
                        break L1;
                    }
                } catch (Throwable ignored) {
                    z5.j = false;
                    break L1;
                }
                try {
                    apk.close();
                } catch (Throwable ignored) {
                }
            }
            z5.i = true;
            return;
        }
    }

    // Distance between the fitted place and the measured place of a dot. Suggested name: fitError.
    public static double n(double[][] fit, Map.Entry dot) {
        double[] place = z5.I(fit, (double) ((float) ((int) (((Long) dot.getKey()).longValue() >> 32) - 1000) * 0.1f), (double) ((float) ((int) ((Long) dot.getKey()).longValue() - 1000) * 0.1f));
        return Math.hypot(place[0] - ((double[]) dot.getValue())[0], place[1] - ((double[]) dot.getValue())[1]);
    }

    // Quaternion of a rotation vector. Suggested name: rotVecToQuat.
    public static float[] o(float x, float y, float z) {
        double angle = Math.sqrt((double) (z * z + (y * y + x * x)));
        double factor = angle < 1E-09 ? 0.5 : Math.sin(angle / 2.0) / angle;
        return new float[]{(float) ((double) x * factor), (float) ((double) y * factor), (float) ((double) z * factor), (float) Math.cos(angle / 2.0)};
    }

    // Binary search for a name hash; unsigned order. Returns the index or -1. Suggested name: findEntry.
    public static int p(long hash) {
        long[] hashes = z5.m;
        if (hashes == null) {
            return -1;
        }
        int high = hashes.length - 1;
        int low = 0;
        while (low <= high) {
            int mid = low + high >>> 1;
            int cmp = Long.compareUnsigned(hashes[mid], hash);
            if (cmp == 0) {
                return mid;
            }
            if (cmp < 0) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return -1;
    }

    // Least squares fit of the lens polynomial to the dots; with an old fit p1 far dots count less (softness p2). Null when it cannot be solved. Suggested
    // name: fitLens.
    public static double[][] q(HashMap dots, double[][] oldFit, double soft) {
        z5.P(0.0, 0.0);
        int[] dims = new int[2];
        dims[1] = 38;
        dims[0] = 36;
        Class doubleType = Double.TYPE;
        double[][] eq = (double[][]) Array.newInstance(doubleType, dims);
        Iterator it = dots.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry entry = (Map.Entry) it.next();
            double[] terms = z5.P((double) ((float) ((int) (((Long) entry.getKey()).longValue() >> 32) - 1000) * 0.1f), (double) ((float) ((int) ((Long) entry.getKey()).longValue() - 1000) * 0.1f));
            double[] place = (double[]) entry.getValue();
            double err = oldFit == null ? 0.0 : z5.n(oldFit, entry) / soft;
            double w1 = err * err + 1.0;
            double weight = 1.0 / (w1 * w1);
            for (int row = 0; row < 36; row++) {
                for (int col = 0; col < 36; col++) {
                    double[] dArr4 = eq[row];
                    dArr4[col] = terms[row] * weight * terms[col] + dArr4[col];
                }
                double[] dArr5 = eq[row];
                dArr5[36] = terms[row] * weight * place[0] + dArr5[36];
                dArr5[37] = terms[row] * weight * place[1] + dArr5[37];
            }
        }
        for (int diag = 0; diag < 36; diag++) {
            double[] dArr6 = eq[diag];
            dArr6[diag] = dArr6[diag] + 1E-09;
        }
        int col2 = 0;
        while (col2 < 36) {
            int nextCol = col2 + 1;
            int pivot = col2;
            for (int r = nextCol; r < 36; r++) {
                if (Math.abs(eq[r][col2]) > Math.abs(eq[pivot][col2])) {
                    pivot = r;
                }
            }
            if (Math.abs(eq[pivot][col2]) < 1E-12) {
                return null;
            }
            double[] swap = eq[col2];
            eq[col2] = eq[pivot];
            eq[pivot] = swap;
            for (int r2 = 0; r2 < 36; r2++) {
                if (r2 != col2) {
                    double factor = eq[r2][col2] / eq[col2][col2];
                    if (factor != 0.0) {
                        for (int c = col2; c < 38; c++) {
                            double[] dArr8 = eq[r2];
                            dArr8[c] = dArr8[c] - eq[col2][c] * factor;
                        }
                    }
                }
            }
            col2 = nextCol;
        }
        int[] dims2 = new int[2];
        dims2[1] = 36;
        dims2[0] = 2;
        double[][] fit = (double[][]) Array.newInstance(doubleType, dims2);
        for (int k = 0; k < 36; k++) {
            double[] dArr10 = eq[k];
            fit[0][k] = dArr10[36] / dArr10[k];
            fit[1][k] = dArr10[37] / dArr10[k];
        }
        return fit;
    }

    // Similarity (-1 to 1) of two pictures for a yaw angle; -1 when fewer than 22 percent of the points meet. Suggested name: score.
    public static float r(w lens, x ref, x cur, float[][] rays, boolean fine, double yaw) {
        float sin = (float) Math.sin(yaw);
        float cos = (float) Math.cos(yaw);
        float[] refData = fine ? ref.b : ref.c;
        float[] curData = fine ? cur.b : cur.c;
        int hits = 0;
        float[] inv = z5.x(z5.E(ref.f, lens.d[0]));
        float[] ax = z5.Q(inv, 1.0f, 0.0f, 0.0f);
        float[] ay = z5.Q(inv, 0.0f, 1.0f, 0.0f);
        float[] az = z5.Q(inv, 0.0f, 0.0f, 1.0f);
        int count = rays.length;
        double sumAB = 0.0;
        double sumAA = 0.0;
        double sumBB = 0.0;
        int total = 0;
        for (int n = 0; n < count; n++) {
            L1: {
                float[] ray = rays[n];
                total++;
                float rx = ray[0];
                float rz = ray[2];
                float wx = sin * rz + cos * rx;
                float ry = ray[1];
                float wz = rz * cos - rx * sin;
                float depth = -(az[2] * wz + (ay[2] * ry + ax[2] * wx));
                if (!(depth < 0.4f)) {
                    float gx = ((az[0] * wz + (ay[0] * ry + ax[0] * wx)) / depth + 1.6f) / 0.025f;
                    float gy = ((az[1] * wz + (ay[1] * ry + ax[1] * wx)) / depth + 1.6f) / 0.025f;
                    if (!(gx < 0.0f) && !(gy < 0.0f) && !(gx >= 128.0f) && !(gy >= 128.0f)) {
                        int ix = (int) gx;
                        int iy = (int) gy;
                        int at = iy * 129 + ix;
                        boolean[] valid = ref.d;
                        if (!valid[at]) {
                            break L1;
                        }
                        int atRight = at + 1;
                        if (!valid[atRight]) {
                            break L1;
                        }
                        int atDown = at + 129;
                        if (!valid[atDown]) {
                            break L1;
                        }
                        int atBoth = at + 130;
                        if (!valid[atBoth]) {
                            break L1;
                        }
                        float fx = gx - (float) ix;
                        float fy = gy - (float) iy;
                        float fx1 = 1.0f - fx;
                        float a_ = (refData[atBoth] * fx + refData[atDown] * fx1) * fy + (1.0f - fy) * (refData[atRight] * fx + refData[at] * fx1);
                        float b_ = curData[(int) ray[3]];
                        sumAB = sumAB + (double) (a_ * b_);
                        sumAA = sumAA + (double) (a_ * a_);
                        sumBB = sumBB + (double) (b_ * b_);
                        hits++;
                    }
                }
            }
        }
        if ((float) hits < (float) total * 0.22f) {
            return -1.0f;
        }
        double hitsD = (double) hits;
        return (float) (sumAB / Math.sqrt(0.001 * hitsD * hitsD + sumAA * sumBB));
    }

    // 64-bit FNV-1a hash of a name. Suggested name: hashName.
    public static long s(String name) {
        byte[] bytes = name.getBytes(StandardCharsets.UTF_8);
        int count = bytes.length;
        long hash = 0xcbf29ce484222325L;
        for (int n = 0; n < count; n++) {
            hash = (hash ^ (long) bytes[n] & 255L) * 1099511628211L;
        }
        return hash;
    }

    // True when a packed asset exists. Suggested name: assetExists.
    public static boolean t(Context context, String name) {
        if (name == null) {
            return false;
        }
        if (name.isEmpty()) {
            return false;
        }
        z5.m(context);
        if (z5.j) {
            return z5.p(z5.s(name)) >= 0;
        }
        try {
            InputStream in = context.getAssets().open(name);
            if (in == null) {
                return true;
            }
            in.close();
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    // Convex hull of the dot places in tangent units. Suggested name: hull.
    public static double[][] u(HashMap dots) {
        ArrayList points = new ArrayList();
        Iterator it = dots.keySet().iterator();
        while (it.hasNext()) {
            long key = ((Long) it.next()).longValue();
            points.add(new double[]{(double) ((float) ((int) (key >> 32) - 1000) * 0.1f), (double) ((float) ((int) key - 1000) * 0.1f)});
        }
        points.sort(new n(20));
        double[][] out = new double[points.size() * 2 + 1][];
        int n2 = 0;
        int limit = 1;
        for (int pass = 0; pass < 2; pass++) {
            for (int k = 0; k < points.size(); k++) {
                int index = pass == 0 ? k : points.size() - 1 - k;
                double[] point = (double[]) points.get(index);
                while (n2 > limit && z5.h(out[n2 - 2], out[n2 - 1], point) <= 0.0) {
                    n2--;
                }
                out[n2] = point;
                n2++;
            }
            limit = n2;
            n2--;
        }
        return (double[][]) Arrays.copyOf(out, n2);
    }

    // Installs a home from an APK: unpacks scene.zip, the 3D scene and the sound, converts it and returns folder name and label. Suggested name: installHome.
    public static String[] v(Context context, File apk) throws Exception, Throwable, java.io.IOException {
        String label = apk.getName().replaceAll("(?i)\\.apk$", "");
        try {
            PackageManager pm = context.getPackageManager();
            PackageInfo info = pm.getPackageArchiveInfo(apk.getPath(), 0);
            if (info != null) {
                ApplicationInfo app = info.applicationInfo;
                if (app != null) {
                    String path = apk.getPath();
                    app.publicSourceDir = path;
                    app.sourceDir = path;
                    CharSequence text = app.loadLabel(pm);
                    if (text != null && text.length() > 0 && !text.toString().contains(".")) {
                        label = text.toString();
                    }
                }
            }
        } catch (Exception ignored) {
        }
        String folder = "custom_" + System.currentTimeMillis();
        File envs = new File(context.getFilesDir(), "envs");
        File tmp = new File(envs, a.h(folder, ".tmp"));
        z5.j(tmp);
        if (!tmp.mkdirs()) {
            throw new IOException("Couldn\'t create a folder for the environment.");
        }
        try {
            File src = new File(tmp, "src");
            src.mkdirs();
            ZipFile apkZip = new ZipFile(apk);
            try {
                ZipEntry sceneEntry = apkZip.getEntry("assets/scene.zip");
                if (sceneEntry == null) {
                    throw new IOException("This APK doesn\'t contain a home environment.");
                }
                File sceneZip = new File(tmp, "scene.zip");
                z5.e(apkZip.getInputStream(sceneEntry), sceneZip);
                ZipFile sceneFile = new ZipFile(sceneZip);
                try {
                    ZipEntry modelEntry = sceneFile.getEntry("_WORLD_MODEL.gltf.ovrscene");
                    if (modelEntry == null) {
                        throw new IOException("The environment\'s 3D scene is missing.");
                    }
                    File modelFile = new File(tmp, "world.ovrscene");
                    z5.e(sceneFile.getInputStream(modelEntry), modelFile);
                    ZipEntry soundEntry = sceneFile.getEntry("_BACKGROUND_LOOP.ogg");
                    if (soundEntry != null && soundEntry.getSize() > 65536L) {
                        z5.e(sceneFile.getInputStream(soundEntry), new File(tmp, "ambient.ogg"));
                    }
                    ZipFile modelZip = new ZipFile(modelFile);
                    try {
                        Enumeration enumeration = modelZip.entries();
                        while (enumeration.hasMoreElements()) {
                            ZipEntry zipEntry = (ZipEntry) enumeration.nextElement();
                            if (!zipEntry.isDirectory()) {
                                String name = (new File(zipEntry.getName())).getName();
                                if (!name.isEmpty() && !name.startsWith(".")) {
                                    z5.e(modelZip.getInputStream(zipEntry), new File(src, name));
                                }
                            }
                        }
                    } catch (Throwable th) {
                        try {
                            modelZip.close();
                        } catch (Throwable th2) {
                            th.addSuppressed(th2);
                        }
                        throw th;
                    }
                    modelZip.close();
                    modelFile.delete();
                } catch (Throwable th3) {
                    try {
                        sceneFile.close();
                    } catch (Throwable th4) {
                        th3.addSuppressed(th4);
                    }
                    throw th3;
                }
                sceneFile.close();
                sceneZip.delete();
            } catch (Throwable th5) {
                try {
                    apkZip.close();
                } catch (Throwable th6) {
                    th5.addSuppressed(th6);
                }
                throw th5;
            }
            apkZip.close();
            z5.d(src, tmp);
            z5.j(src);
            FileOutputStream fileOutputStream = new FileOutputStream(new File(tmp, "name.txt"));
            try {
                fileOutputStream.write(label.getBytes("UTF-8"));
            } catch (Throwable th7) {
                try {
                    fileOutputStream.close();
                } catch (Throwable th8) {
                    th7.addSuppressed(th8);
                }
                throw th7;
            }
            fileOutputStream.close();
            if (tmp.renameTo(new File(envs, folder))) {
                return new String[]{folder, label};
            }
            throw new IOException("Couldn\'t save the environment.");
        } catch (Exception exception) {
            z5.j(tmp);
            throw exception;
        }
    }

    // True when a point is in the hull, or outside by less than p5. Suggested name: inHull.
    public static boolean w(double[][] hull, double x, double y, double margin) {
        int k = 0;
        double[] point = new double[]{x, y};
        while (k < hull.length) {
            double[] from = hull[k];
            k++;
            double[] to = hull[k % hull.length];
            if (z5.h(from, to, point) < z5.l(from, to) * -(1E-06 + margin)) {
                return false;
            }
        }
        return hull.length > 2;
    }

    // Opposite rotation. Suggested name: quatInverse.
    public static float[] x(float[] q) {
        return new float[]{-q[0], -q[1], -q[2], q[3]};
    }

    // True when an APK has assets/scene.zip, so it is a home environment. Suggested name: isHomeApk.
    public static boolean y(File apk) {
        try {
            ZipFile zip = new ZipFile(apk);
            boolean found;
            try {
                found = zip.getEntry("assets/scene.zip") != null;
            } catch (Throwable th) {
                try {
                    zip.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
                throw th;
            }
            zip.close();
            return found;
        } catch (Exception ignored) {
            return false;
        }
    }

    // Waits up to 1 s for the eye data and returns the eye distance in half millimetres. Suggested name: eyeDistance.
    public static int z(float[] eyes) {
        for (int n = 0; n < 20 && MainActivity.nativeStillEyes(eyes) < 0; n++) {
            SystemClock.sleep(50L);
        }
        return Math.round((eyes[19] - eyes[8]) * 2000.0f);
    }
}
