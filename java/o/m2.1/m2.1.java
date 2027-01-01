package o;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.hardware.camera2.CameraCaptureSession;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraDevice;
import android.hardware.camera2.CameraManager;
import android.hardware.camera2.CaptureRequest;
import android.hardware.camera2.params.StreamConfigurationMap;
import android.media.ImageReader;
import android.os.Handler;
import android.os.HandlerThread;
import android.util.Range;
import android.util.Size;
import android.util.SizeF;
import android.view.Surface;
import com.stormwiwormpi.metulas.MainActivity;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.HashMap;
import org.tensorflow.lite.Interpreter;

/**
 * Hand tracking with the phone camera: Camera2 frames go through two TensorFlow Lite models (palm
 * detector 192x192 and hand landmarks 224x224) and become two hands for the menu.
 * Suggested name: CameraHands.
 */
public final class m2 {
    /** Point pairs of the 21 hand bones, for the preview. */
    public static final int[] k0 = {
        0, 1, 1, 2, 2, 3, 3, 4, 0, 5, 5, 6, 6, 7, 7, 8, 5, 9, 9, 10, 10, 11, 11, 12,
        9, 13, 13, 14, 14, 15, 15, 16, 13, 17, 0, 17, 17, 18, 18, 19, 19, 20
    };
    /** Points used for the crop of the next frame. */
    public static final int[] l0 = {0, 1, 2, 3, 5, 6, 9, 10, 13, 14, 17, 18};
    /** Point pairs of the palm used to measure the distance. */
    public static final int[] m0 = {0, 5, 0, 9, 0, 17, 5, 17};

    public final FloatBuffer A;       // z as floats
    public final float[] B;           // palm detector input, 192*192*3
    public final float[][][] C;       // palm detector boxes
    public final float[][][] D;       // palm detector scores
    public final ByteBuffer E;        // landmark model input
    public final FloatBuffer F;       // E as floats
    public final float[] G;           // landmark model input, 224*224*3
    public final float[][] H;         // landmarks in the crop
    public final float[][] I;         // hand score
    public final float[][] J;         // left/right score
    public final float[][] K;         // landmarks in metres
    public final float[] L;           // landmarks in metres, turned and relative to the wrist
    public final k2[] M;              // the two tracked hands
    public final float[] N;           // 63 zeros, sent for a missing hand
    public int O;                     // frame counter
    public int P;                     // frames in which left and right look swapped
    public final j2 Q;                // the camera frame
    public final Object R;            // lock for running (m) and for sending hands
    public float S;                   // tangent of half the view, long side
    public float T;                   // tangent of half the view, short side
    public boolean U;
    public Bitmap V;                  // preview, back
    public Canvas W;
    public int[] X;                   // preview pixels
    public float[] Y;                 // preview RGB
    public Bitmap Z;                  // preview, front
    public final Context a;
    public int a0;                    // preview width
    public final A1 b;                // receiver of the hands (b.a = MainActivity)
    public int b0;                    // preview height
    public volatile A1 c;             // receiver of the preview, or null
    public final Paint c0;            // bones
    public HandlerThread d;
    public final Paint d0;            // joints
    public Handler e;
    public final Paint e0;            // pinch ring
    public CameraDevice f;
    public final Paint f0;            // letter L or R
    public CameraCaptureSession g;
    public int g0;                    // number of reopen attempts
    public ImageReader h;
    public final float[] h0;          // 21 points in frame pixels
    public CameraCharacteristics i;
    public final float[] i0;          // hand position before filtering
    public volatile Surface j;        // surface for pass-through video
    public final float[] j0;          // distance before filtering
    public volatile boolean k;        // hands wanted
    public volatile boolean l;        // camera video wanted
    public volatile boolean m;        // running
    public volatile boolean n;        // use the measured distance; otherwise a fixed 0.44
    public volatile boolean o;        // draw the preview
    public volatile boolean p;        // front camera wanted
    public volatile int q;
    public boolean r;                 // the open camera is the front camera
    public int s;                     // sensor orientation
    public Interpreter t;             // palm detector
    public Interpreter u;             // landmark model
    public boolean v;                 // loading was tried
    public boolean w;                 // models are loaded
    public final float[] x;           // anchor centres x, 0..1
    public final float[] y;           // anchor centres y, 0..1
    public final ByteBuffer z;        // palm detector input

    // Allocates all buffers, computes the 2016 anchors of the palm detector and sets the paints.
    public m2(MainActivity activity, A1 receiver) {
        this.k = false;
        this.l = false;
        this.m = false;
        this.n = true;
        this.o = false;
        this.p = false;
        this.q = 1;
        this.r = false;
        this.s = 90;
        this.v = false;
        this.w = false;
        this.x = new float[2016];
        this.y = new float[2016];
        this.z = ByteBuffer.allocateDirect(442368).order(ByteOrder.nativeOrder());
        this.A = this.z.asFloatBuffer();
        this.B = new float[110592];
        this.C = new float[1][2016][18];
        this.D = new float[1][2016][1];
        this.E = ByteBuffer.allocateDirect(602112).order(ByteOrder.nativeOrder());
        this.F = this.E.asFloatBuffer();
        this.G = new float[150528];
        this.H = new float[1][63];
        this.I = new float[1][1];
        this.J = new float[1][1];
        this.K = new float[1][63];
        this.L = new float[63];
        this.M = new k2[] {new k2(), new k2()};
        this.N = new float[63];
        this.O = 0;
        this.P = 0;
        // The constructor of j2 is inlined here in the original.
        j2 frame = new j2();
        frame.a = new byte[0];
        frame.b = new byte[0];
        frame.c = new byte[0];
        frame.r = 0.67f;
        frame.s = 0.5f;
        this.Q = frame;
        this.R = new Object();
        this.S = 0.67f;
        this.T = 0.5f;
        this.U = false;
        this.c0 = new Paint(1);
        this.d0 = new Paint(1);
        this.e0 = new Paint(1);
        this.f0 = new Paint(1);
        this.g0 = 0;
        this.h0 = new float[42];
        this.i0 = new float[2];
        this.j0 = new float[1];
        this.a = activity.getApplicationContext();
        this.b = receiver;

        int anchor = 0;
        for (int row = 0; row < 24; row++) {
            float cy = (row + 0.5f) / 24.0f;
            for (int column = 0; column < 24; column++) {
                float cx = (column + 0.5f) / 24.0f;
                for (int n = 0; n < 2; n++) {
                    this.x[anchor] = cx;
                    this.y[anchor] = cy;
                    anchor++;
                }
            }
        }
        for (int row = 0; row < 12; row++) {
            float cy = (row + 0.5f) / 12.0f;
            for (int column = 0; column < 12; column++) {
                float cx = (column + 0.5f) / 12.0f;
                for (int n = 0; n < 6; n++) {
                    this.x[anchor] = cx;
                    this.y[anchor] = cy;
                    anchor++;
                }
            }
        }
        this.c0.setStrokeWidth(2.2f);
        this.c0.setStyle(Paint.Style.STROKE);
        this.d0.setStyle(Paint.Style.FILL);
        this.e0.setStyle(Paint.Style.STROKE);
        this.e0.setStrokeWidth(2.8f);
        this.f0.setColor(-1);
        this.f0.setTextSize(11.0f);
        this.f0.setFakeBoldText(true);
    }

    // The camera was lost: forgets it, hides the hands and tries again after 900 ms, at most 8 times.
    // Suggested name: onCameraLost.
    public static void a(m2 self, CameraDevice camera) {
        if (self.f == camera) {
            self.f = null;
        }
        self.c();
        Handler handler = self.e;
        if (self.m && handler != null) {
            int tries = self.g0;
            self.g0 = tries + 1;
            if (tries < 8) {
                handler.postDelayed(new f2(self, 3), 900L);
            }
        }
    }

    // Limits a value to min..max. Suggested name: clamp.
    public static float b(float value, float min, float max) {
        if (value < min) {
            return min;
        }
        if (value > max) {
            return max;
        }
        return value;
    }

    // Copies an image plane into an array that is at least 4 bytes longer; reuses the given array
    // when it is big enough. Suggested name: copyPlane.
    public static byte[] d(ByteBuffer plane, byte[] target) {
        ByteBuffer copy = plane.duplicate();
        copy.rewind();
        int size = copy.remaining();
        if (target.length < size + 4) {
            target = new byte[size + 4];
        }
        copy.get(target, 0, size);
        return target;
    }

    // Length of a 2D vector. Suggested name: length.
    public static float f(float dx, float dy) {
        return (float) Math.sqrt(dy * dy + dx * dx);
    }

    // Distance from the wrist (point 0) to the base of the middle finger (point 9).
    // Suggested name: palmLength.
    public static float h(float[] points) {
        float dx = points[27] - points[0];
        float dy = points[28] - points[1];
        float dz = points[29] - points[2];
        return (float) Math.sqrt(dz * dz + (dy * dy + dx * dx));
    }

    // Resets both hands and tells MainActivity that they are gone. Suggested name: clearHands.
    public final void c() {
        synchronized (this.R) {
            for (int hand = 0; hand < 2; hand++) {
                this.M[hand].a();
                MainActivity.a(this.b.a, hand, false, 0.0f, 0.0f, 0.44f, this.N, 0.0f, this.n);
            }
        }
    }

    // Starts the capture session: frames for the hands, the video surface, or both; continuous
    // autofocus and the highest frame rate up to 30. Suggested name: startSession.
    public final void e(CameraDevice camera) {
        try {
            ArrayList targets = new ArrayList(2);
            if (this.h != null && (this.k || !this.l)) {
                targets.add(this.h.getSurface());
            }
            Surface video = this.j;
            if (this.l && video != null && video.isValid()) {
                targets.add(video);
            }
            if (targets.isEmpty() && this.h != null) {
                targets.add(this.h.getSurface());
            }
            if (targets.isEmpty()) {
                return;
            }
            CaptureRequest.Builder request = camera.createCaptureRequest(1); // TEMPLATE_PREVIEW
            for (Object target : targets) {
                request.addTarget((Surface) target);
            }
            try {
                if (this.i != null) {
                    int[] focusModes = this.i.get(CameraCharacteristics.CONTROL_AF_AVAILABLE_MODES);
                    if (focusModes != null) {
                        for (int mode : focusModes) {
                            if (mode == 3) { // CONTINUOUS_VIDEO
                                request.set(CaptureRequest.CONTROL_AF_MODE, Integer.valueOf(mode));
                                break;
                            }
                        }
                    }
                    Range<Integer>[] rates =
                        this.i.get(CameraCharacteristics.CONTROL_AE_AVAILABLE_TARGET_FPS_RANGES);
                    if (rates != null) {
                        Range<Integer> best = null;
                        for (Range<Integer> rate : rates) {
                            if (rate.getUpper().intValue() > 30) {
                                continue;
                            }
                            if (best == null
                                    || rate.getUpper().intValue() > best.getUpper().intValue()
                                    || (rate.getUpper().equals(best.getUpper())
                                        && rate.getLower().intValue() > best.getLower().intValue())) {
                                best = rate;
                            }
                        }
                        if (best != null) {
                            request.set(CaptureRequest.CONTROL_AE_TARGET_FPS_RANGE, best);
                        }
                    }
                }
                request.set(CaptureRequest.CONTROL_AWB_MODE, Integer.valueOf(1));
                request.set(CaptureRequest.CONTROL_AE_MODE, Integer.valueOf(1));
            } catch (Throwable t) {
                // go on with the defaults
            }
            camera.createCaptureSession(targets, new h2(this, request, camera), this.e);
        } catch (Throwable t) {
            // no session
        }
    }

    // Loads both models once, each with 4 threads; w tells if it worked. Suggested name: loadModels.
    public final void g() {
        if (this.v) {
            return;
        }
        this.v = true;
        try {
            ByteBuffer detector = i("ml/hand_detector.tflite");
            ByteBuffer landmarks = i("ml/hand_landmarks_detector.tflite");
            if (detector == null || landmarks == null) {
                return;
            }
            Interpreter.Options detectorOptions = new Interpreter.Options();
            detectorOptions.setNumThreads(4);
            this.t = new Interpreter(detector, detectorOptions);
            Interpreter.Options landmarkOptions = new Interpreter.Options();
            landmarkOptions.setNumThreads(4);
            this.u = new Interpreter(landmarks, landmarkOptions);
            this.w = true;
        } catch (Throwable t) {
            this.w = false;
        }
    }

    // Reads an asset (through z5.H) into a direct buffer, or null on an error. Suggested name: loadAsset.
    public final ByteBuffer i(String name) {
        try (InputStream in = z5.H(this.a, name)) {
            ByteArrayOutputStream out = new ByteArrayOutputStream(0x100000);
            byte[] buffer = new byte[0x4000];
            int count;
            while ((count = in.read(buffer)) > 0) {
                out.write(buffer, 0, count);
            }
            byte[] data = out.toByteArray();
            ByteBuffer direct = ByteBuffer.allocateDirect(data.length).order(ByteOrder.nativeOrder());
            direct.put(data);
            direct.rewind();
            return direct;
        } catch (Throwable t) {
            return null;
        }
    }

    // Chooses the camera and a YUV size near 640x480, and opens it. Stops on an error.
    // Suggested name: openCamera.
    public final void j() {
        if (!this.m) {
            return;
        }
        if (this.k) {
            g();
        }
        try {
            CameraManager manager = (CameraManager) this.a.getSystemService("camera");
            if (manager == null) {
                o();
                return;
            }
            // 0 = front, 1 = back. Camera video always uses the back camera.
            int wanted = this.p && !this.l ? 0 : 1;
            String id = null;
            CameraCharacteristics info = null;
            for (String candidate : manager.getCameraIdList()) {
                CameraCharacteristics candidateInfo = manager.getCameraCharacteristics(candidate);
                Integer facing = candidateInfo.get(CameraCharacteristics.LENS_FACING);
                if (facing != null && facing.intValue() == wanted) {
                    this.r = facing.intValue() == 0;
                    id = candidate;
                    info = candidateInfo;
                    break;
                }
            }
            if (id == null) {
                String[] all = manager.getCameraIdList();
                if (all.length > 0) {
                    id = all[0];
                    info = manager.getCameraCharacteristics(id);
                    Integer facing = info.get(CameraCharacteristics.LENS_FACING);
                    this.r = facing != null && facing.intValue() == 0;
                }
            }
            if (id == null || info == null) {
                o();
                return;
            }
            this.i = info;
            Integer orientation = info.get(CameraCharacteristics.SENSOR_ORIENTATION);
            this.s = orientation != null ? orientation.intValue() : 90;

            Size size = new Size(640, 480);
            StreamConfigurationMap map = info.get(CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP);
            if (map != null) {
                Size[] sizes = map.getOutputSizes(35); // YUV_420_888
                if (sizes != null && sizes.length > 0) {
                    Size best = null;
                    int bestCost = Integer.MAX_VALUE;
                    for (Size candidate : sizes) {
                        int width = candidate.getWidth();
                        int height = candidate.getHeight();
                        if (width < 320 || height < 240) {
                            continue;
                        }
                        int cost = Math.abs(width * height - 307200)
                            + Math.round(Math.abs((float) width / (float) height - 1.3333334f) * 200000.0f);
                        if (cost < bestCost) {
                            best = candidate;
                            bestCost = cost;
                        }
                    }
                    size = best != null ? best : sizes[sizes.length - 1];
                }
            }
            l(info, size);
            ImageReader reader = ImageReader.newInstance(size.getWidth(), size.getHeight(), 35, 2);
            this.h = reader;
            reader.setOnImageAvailableListener(new R1(this, 1), this.e);
            manager.openCamera(id, new g2(this), this.e);
        } catch (Throwable t) {
            o();
        }
    }

    // Handles one frame: follows known hands, looks for new ones, decides left and right, sends both
    // hands to MainActivity, and draws the preview every second frame. mirrored = p3 of p().
    // Suggested name: processFrame.
    public final void k(j2 frame, boolean flag) {
        this.O++;
        // 1. Follow the hands of the previous frame.
        for (k2 hand : this.M) {
            hand.c = false;
            if (hand.a) {
                hand.c = p(hand, frame, flag, hand.h, hand.i, hand.j, hand.k);
            }
        }
        // Two slots on the same hand: drop the one with the lower score.
        if (this.M[0].c && this.M[1].c
                && f(this.M[0].h - this.M[1].h, this.M[0].i - this.M[1].i)
                    < Math.max(this.M[0].j, this.M[1].j) * 0.2f) {
            k2 weaker = this.M[0];
            if (this.M[0].l >= this.M[1].l) {
                weaker = this.M[1];
            }
            weaker.a();
        }

        // 2. Look for palms when a hand is missing: always with no hand or a lost one, else every 5th frame.
        int found = (this.M[0].c ? 1 : 0) + (this.M[1].c ? 1 : 0);
        boolean lost = (this.M[0].a && !this.M[0].c) || (this.M[1].a && !this.M[1].c);
        if (found < 2 && (found == 0 || lost || this.O % 5 == 0)) {
            float scale = (float) Math.max(frame.j, frame.k) / 192.0f;
            float left = ((float) frame.j - scale * 192.0f) * 0.5f;
            float top = ((float) frame.k - scale * 192.0f) * 0.5f;
            float half = scale * 0.5f;
            frame.a(this.B, 192, 192, left + half, half + top, scale, 0.0f, 0.0f, scale);
            this.A.rewind();
            this.A.put(this.B);
            this.z.rewind();
            HashMap outputs = new HashMap(2);
            outputs.put(Integer.valueOf(0), this.C);
            outputs.put(Integer.valueOf(1), this.D);
            this.t.runForMultipleInputsOutputs(new Object[] {this.z}, outputs);

            ArrayList palms = new ArrayList(8);
            for (int n = 0; n < 2016; n++) {
                float score = this.D[0][n][0];
                // The register here holds 0.2f, not 1.0f.
                if (score < 0.2f) {
                    continue;
                }
                float[] box = this.C[0][n];
                float cx = o.a.l(box[0], this.x[n] * 192.0f, scale, left);
                float cy = o.a.l(box[1], this.y[n] * 192.0f, scale, top);
                float size = Math.max(box[2], box[3]) * scale;
                float angle = (float) (Math.atan2((double) (box[9] - box[5]), (double) (box[8] - box[4]))
                    + 1.5707963267948966);
                l2 palm = new l2();
                palm.a = score;
                palm.e = angle;
                float shift = size * 0.5f;
                palm.b = shift * (float) Math.sin((double) angle) + cx;
                palm.c = cy - shift * (float) Math.cos((double) angle);
                palm.d = size * 2.6f;
                if (palm.d > 24.0f) {
                    palms.add(palm);
                }
            }
            palms.sort(new n(7)); // highest score first

            // Keep the best two that are not the same palm.
            ArrayList kept = new ArrayList(2);
            for (Object item : palms) {
                l2 palm = (l2) item;
                boolean same = false;
                for (Object other : kept) {
                    l2 keptPalm = (l2) other;
                    if (f(palm.b - keptPalm.b, palm.c - keptPalm.c) < Math.max(palm.d, keptPalm.d) * 0.28f) {
                        same = true;
                        break;
                    }
                }
                if (same) {
                    continue;
                }
                kept.add(palm);
                if (kept.size() >= 2) {
                    break;
                }
            }

            for (Object item : kept) {
                l2 palm = (l2) item;
                boolean known = false;
                for (k2 hand : this.M) {
                    if (hand.c && f(hand.h - palm.b, hand.i - palm.c) < Math.max(hand.j, palm.d) * 0.35f) {
                        known = true;
                    }
                }
                if (known) {
                    continue;
                }
                // Prefer the lost hand nearest to it, otherwise a free slot.
                k2 slot = null;
                float nearest = 1.0E9f;
                for (k2 hand : this.M) {
                    if (!hand.a || hand.c) {
                        continue;
                    }
                    float distance = f(hand.h - palm.b, hand.i - palm.c)
                        / Math.max(1.0f, Math.max(hand.j, palm.d));
                    if (distance < 0.9f && distance < nearest) {
                        slot = hand;
                        nearest = distance;
                    }
                }
                if (slot == null) {
                    for (k2 hand : this.M) {
                        if (!hand.a) {
                            hand.a();
                            slot = hand;
                            break;
                        }
                    }
                }
                if (slot != null) {
                    slot.c = p(slot, frame, flag, palm.b, palm.c, palm.d, palm.e);
                }
            }
        }

        // 3. Forget hands that are lost: at once when not confirmed, otherwise after 320 ms.
        for (k2 hand : this.M) {
            if (hand.a && !hand.c && (!hand.b || frame.t - hand.n > 320000000L)) {
                hand.a();
            }
        }

        // 4. Left (q = 0) and right (q = 1).
        k2 first = this.M[0];
        k2 second = this.M[1];
        if (first.b && second.b) {
            float evidence = b((second.z[0] - first.z[0]) / 0.18f, -1.0f, 1.0f) * 0.9f + (second.m - first.m);
            boolean undecided = first.q < 0 || second.q < 0 || first.q == second.q;
            int wanted = evidence >= 0.0f ? 1 : 0;
            int current = second.q == 1 ? 1 : 0;
            int result;
            if (undecided) {
                this.P = 0;
                result = wanted;
            } else if (wanted != current && Math.abs(evidence) > 0.6f && !first.d && !second.d) {
                this.P++;
                if (this.P > 10) {
                    this.P = 0;
                    result = wanted;
                } else {
                    result = current;
                }
            } else {
                this.P = 0;
                result = current;
            }
            second.q = result;
            first.q = 1 - result;
        } else {
            for (k2 hand : this.M) {
                if (!hand.b) {
                    continue;
                }
                int wanted;
                if (Math.abs(hand.m) > 0.25f) {
                    wanted = hand.m > 0.0f ? 1 : 0;
                } else {
                    wanted = hand.z[0] >= 0.5f ? 1 : 0;
                }
                if (hand.q < 0) {
                    hand.q = wanted;
                } else if (wanted != hand.q && Math.abs(hand.m) > 0.6f && !hand.d) {
                    hand.r++;
                    if (hand.r > 12) {
                        hand.q = wanted;
                        hand.r = 0;
                    }
                } else {
                    hand.r = 0;
                }
            }
        }

        // 5. Send both hands.
        synchronized (this.R) {
            if (!this.m) {
                return;
            }
            for (int side = 0; side < 2; side++) {
                k2 hand = null;
                if (this.M[0].b && this.M[0].q == side) {
                    hand = this.M[0];
                } else if (this.M[1].b && this.M[1].q == side) {
                    hand = this.M[1];
                }
                if (hand != null) {
                    MainActivity.a(this.b.a, side, true, hand.E, hand.F, hand.G, hand.D, hand.x, this.n);
                } else {
                    MainActivity.a(this.b.a, side, false, 0.0f, 0.0f, 0.44f, this.N, 0.0f, this.n);
                }
            }
        }

        // 6. Preview picture, long side 176 pixels.
        if (!this.o || this.c == null || (this.O & 1) != 0) {
            return;
        }
        int width = frame.j < frame.k ? frame.j * 176 / frame.k : 176;
        int height = frame.j < frame.k ? 176 : frame.k * 176 / frame.j;
        if (this.V == null || this.a0 != width || this.b0 != height) {
            this.a0 = width;
            this.b0 = height;
            this.V = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            this.Z = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            this.X = new int[width * height];
            this.Y = new float[width * height * 3];
            this.W = new Canvas();
        }
        Bitmap picture = this.Z;
        this.Z = this.V;
        this.V = picture;
        float w = (float) width;
        float h = (float) height;
        float step = (float) frame.j / w;
        frame.a(this.Y, width, height, step * 0.5f, step * 0.5f, step, 0.0f, 0.0f, step);
        for (int n = 0, rgb = 0; n < this.X.length; n++, rgb += 3) {
            this.X[n] = ((int) (this.Y[rgb] * 255.0f) << 16) | 0xff000000
                | ((int) (this.Y[rgb + 1] * 255.0f) << 8)
                | (int) (this.Y[rgb + 2] * 255.0f);
        }
        picture.setPixels(this.X, 0, width, 0, 0, width, height);
        this.W.setBitmap(picture);
        for (k2 hand : this.M) {
            if (!hand.b) {
                continue;
            }
            this.c0.setColor(hand.q == 0 ? 0xee4de2ff : 0xee4cff96);
            this.c0.setAlpha(hand.c ? 238 : 90);
            this.d0.setColor(hand.e ? 0xffff9f43 : hand.d ? 0xffffd54f : -1);
            for (int n = 0; n < 42; n += 2) {
                this.W.drawLine(
                    hand.z[k0[n] * 2] * w, hand.z[k0[n] * 2 + 1] * h,
                    hand.z[k0[n + 1] * 2] * w, hand.z[k0[n + 1] * 2 + 1] * h, this.c0);
            }
            for (int n = 0; n < 21; n++) {
                // Bigger dots on the tips of the thumb (4) and the index finger (8).
                this.W.drawCircle(hand.z[n * 2] * w, hand.z[n * 2 + 1] * h,
                    n == 4 || n == 8 ? 3.2f : 2.0f, this.d0);
            }
            this.W.drawText(hand.q == 0 ? "L" : "R",
                b(hand.z[0] * w - 4.0f, 4.0f, w - 14.0f),
                b(hand.z[1] * h + 12.0f, 14.0f, h - 4.0f), this.f0);
            if (hand.d) {
                this.e0.setColor(0xff0a84ff);
                this.W.drawCircle((hand.z[8] + hand.z[16]) * 0.5f * w,
                    (hand.z[9] + hand.z[17]) * 0.5f * h, 8.0f, this.e0);
            }
        }
        A1 viewer = this.c;
        if (viewer != null) {
            // A method of A1 is inlined here; the original also reads the static MainActivity.X.
            MainActivity activity = viewer.a;
            activity.runOnUiThread(new O(activity, picture, 14));
        }
    }

    // Computes half the view angle (as a tangent) of the chosen picture size from the lens data.
    // Keeps 0.67 and 0.5 when the result is not between 0.3 and 1.6. Suggested name: measureView.
    public final void l(CameraCharacteristics info, Size size) {
        this.S = 0.67f;
        this.T = 0.5f;
        try {
            float[] lenses = info.get(CameraCharacteristics.LENS_INFO_AVAILABLE_FOCAL_LENGTHS);
            SizeF sensor = info.get(CameraCharacteristics.SENSOR_INFO_PHYSICAL_SIZE);
            if (lenses == null || lenses.length == 0 || sensor == null || lenses[0] <= 0.0f) {
                return;
            }
            float longHalf = Math.max(sensor.getWidth(), sensor.getHeight()) * 0.5f / lenses[0];
            float shortHalf = Math.min(sensor.getWidth(), sensor.getHeight()) * 0.5f / lenses[0];
            float aspect = (float) Math.max(size.getWidth(), size.getHeight())
                / (float) Math.min(size.getWidth(), size.getHeight());
            if (aspect > longHalf / shortHalf) {
                shortHalf = longHalf / aspect;
            } else {
                longHalf = shortHalf * aspect;
            }
            if (longHalf > 0.3f && longHalf < 1.6f) {
                this.S = longHalf;
                this.T = shortHalf;
            }
        } catch (Throwable t) {
            // keep what is set
        }
    }

    // Chooses the front (true) or back camera and reopens when running. Suggested name: setFront.
    public final void m(boolean front) {
        if (this.p == front) {
            return;
        }
        this.p = front;
        c();
        if (this.m && this.e != null) {
            if (!this.m) { // second check, as in the original
                return;
            }
            this.e.post(new f2(this, 1));
        }
    }

    // Turns hand tracking and camera video on or off; starts, changes or stops the camera.
    // Suggested name: setWanted.
    public final void n(boolean hands, boolean video) {
        boolean changed = this.k != hands || this.l != video;
        this.k = hands;
        this.l = video;
        if (!hands) {
            c();
        }
        if (!this.k && !this.l) {
            o();
            return;
        }
        if (!this.m) {
            if (this.m) { // second check, as in the original
                return;
            }
            if (this.a.checkSelfPermission("android.permission.CAMERA") != 0) {
                return;
            }
            this.m = true;
            this.O = 0;
            HandlerThread thread = new HandlerThread("metulas-ml-hands");
            this.d = thread;
            thread.start();
            Handler handler = new Handler(this.d.getLooper());
            this.e = handler;
            handler.post(new f2(this, 2));
            return;
        }
        if (changed && this.e != null) {
            if (!this.m) {
                return;
            }
            this.e.post(new f2(this, 0));
        }
    }

    // Stops: closes the session, camera, reader and thread, and hides the hands. Suggested name: stop.
    public final void o() {
        synchronized (this.R) {
            this.m = false;
        }
        try {
            if (this.g != null) {
                this.g.close();
            }
        } catch (Throwable t) {
            // go on
        }
        this.g = null;
        try {
            if (this.f != null) {
                this.f.close();
            }
        } catch (Throwable t) {
            // go on
        }
        this.f = null;
        try {
            if (this.h != null) {
                this.h.close();
            }
        } catch (Throwable t) {
            // go on
        }
        this.h = null;
        if (this.d != null) {
            this.d.quitSafely();
            this.d = null;
        }
        this.e = null;
        c();
    }

    // Runs the landmark model on one turned crop and updates the hand: points, next crop, pinch, fist,
    // position and the 21 joints for the menu. False when there is no good hand.
    // flag turns the depth sign and the left/right score around and uses a smaller pinch limit.
    // Suggested name: trackHand.
    public final boolean p(k2 hand, j2 frame, boolean flag, float cropX, float cropY, float cropSize,
            float cropAngle) {
        float cos = (float) Math.cos((double) cropAngle);
        float sin = (float) Math.sin((double) cropAngle);
        float scale = cropSize / 224.0f;
        frame.a(this.G, 224, 224,
            (sin * 111.5f + cos * -111.5f) * scale + cropX,
            (-111.5f * sin - 111.5f * cos) * scale + cropY,
            cos * scale, sin * scale, -sin * scale, cos * scale);
        this.F.rewind();
        this.F.put(this.G);
        this.E.rewind();
        HashMap outputs = new HashMap(4);
        outputs.put(Integer.valueOf(0), this.H);
        outputs.put(Integer.valueOf(1), this.I);
        outputs.put(Integer.valueOf(2), this.J);
        outputs.put(Integer.valueOf(3), this.K);
        this.u.runForMultipleInputsOutputs(new Object[] {this.E}, outputs);
        float score = this.I[0][0];
        if (score < (hand.b ? 0.4f : 0.6f)) {
            return false;
        }

        // Points in frame pixels.
        float[] points = this.h0;
        for (int n = 0; n < 21; n++) {
            float px = (this.H[0][n * 3] - 112.0f) * scale;
            float py = (this.H[0][n * 3 + 1] - 112.0f) * scale;
            points[n * 2] = px * cos + cropX - py * sin;
            points[n * 2 + 1] = py * cos + (px * sin + cropY);
        }
        // Points in metres, relative to the wrist, y up.
        float[] metres = this.K[0];
        for (int n = 20; n >= 0; n--) {
            float dx = metres[n * 3] - metres[0];
            float dy = metres[n * 3 + 1] - metres[1];
            float dz = metres[n * 3 + 2] - metres[2];
            this.L[n * 3] = dx * cos - dy * sin;
            this.L[n * 3 + 1] = -(dy * cos + dx * sin);
            this.L[n * 3 + 2] = flag ? dz : -dz;
        }
        float palm = h(this.L);
        if (palm < 0.03f || palm > 0.16f) {
            return false;
        }

        // Distance: size of the palm in metres against its size in the picture.
        float perPixelX = frame.r * 2.0f / (float) frame.j;
        float perPixelY = frame.s * 2.0f / (float) frame.k;
        float seen = 0.0f;
        float real = 0.0f;
        for (int n = 0; n < 8; n += 2) {
            int from = m0[n];
            int to = m0[n + 1];
            real += f(this.L[from * 3] - this.L[to * 3], this.L[from * 3 + 1] - this.L[to * 3 + 1]);
            seen += f((points[from * 2] - points[to * 2]) * perPixelX,
                (points[from * 2 + 1] - points[to * 2 + 1]) * perPixelY);
        }
        if (seen < 0.02f) {
            return false;
        }
        float depth = b(0.088f / palm * real / seen, 0.22f, 0.62f);

        // Middle of the hand, 0..1: between the wrist and the mean of the finger bases 5, 9, 13, 17.
        float handX = (points[0] + (points[10] + points[18] + points[26] + points[34]) * 0.25f)
            * 0.5f / (float) frame.j;
        float handY = (points[1] + (points[11] + points[19] + points[27] + points[35]) * 0.25f)
            * 0.5f / (float) frame.k;
        float seconds = hand.a ? b((float) (frame.t - hand.o) * 1.0E-9f, 0.008f, 0.15f) : 0.033f;
        hand.n = frame.t;
        hand.o = frame.t;
        hand.l = score;
        for (int n = 0; n < 21; n++) {
            hand.z[n * 2] = points[n * 2] / (float) frame.j;
            hand.z[n * 2 + 1] = points[n * 2 + 1] / (float) frame.k;
        }

        // Crop for the next frame.
        float upX = ((points[10] + points[26]) * 0.5f + points[18]) * 0.5f;
        float upY = ((points[11] + points[27]) * 0.5f + points[19]) * 0.5f;
        float angle = (float) (Math.atan2((double) (upY - points[1]), (double) (upX - points[0]))
            + 1.5707963267948966);
        float turnCos = (float) Math.cos((double) angle);
        float turnSin = (float) Math.sin((double) angle);
        float minA = 1.0E9f;
        float minB = 1.0E9f;
        float maxA = -1.0E9f;
        float maxB = -1.0E9f;
        for (int n = 0; n < 12; n++) {
            float px = points[l0[n] * 2];
            float py = points[l0[n] * 2 + 1];
            float along = py * turnSin + px * turnCos;
            float across = py * turnCos + -px * turnSin;
            minA = Math.min(minA, along);
            maxA = Math.max(maxA, along);
            minB = Math.min(minB, across);
            maxB = Math.max(maxB, across);
        }
        float middleA = (minA + maxA) * 0.5f;
        float spanB = maxB - minB;
        float middleB = (minB + maxB) * 0.5f - spanB * 0.1f;
        hand.h = middleA * turnCos - middleB * turnSin;
        hand.i = middleB * turnCos + middleA * turnSin;
        hand.j = b(Math.max(maxA - minA, spanB) * 2.0f, 32.0f, (float) Math.max(frame.j, frame.k) * 1.6f);
        hand.k = angle;

        // Left (negative) or right (positive), smoothed.
        float side = flag ? 1.0f - this.J[0][0] * 2.0f : this.J[0][0] * 2.0f - 1.0f;
        if (hand.a) {
            side = o.a.o(side, hand.m, 0.15f, hand.m);
        }
        hand.m = side;

        // Distance thumb tip (4) to index tip (8), in metres and in the picture, per hand size.
        float pinchX = this.L[24] - this.L[12];
        float pinchY = this.L[25] - this.L[13];
        float pinchZ = (this.L[26] - this.L[14]) * 0.6f;
        float pinch3d = (float) Math.sqrt((double) (pinchZ * pinchZ + (pinchY * pinchY + pinchX * pinchX))) / palm;
        float handPixels = Math.max(
            f(points[18] - points[0], points[19] - points[1]),
            f(points[34] - points[10], points[35] - points[11]) * 1.15f);
        float pinch2d = f(points[16] - points[8], points[17] - points[9]) / Math.max(8.0f, handPixels);

        // Distance of the finger tips from the middle of the palm.
        float palmX = this.L[27] * 0.5f;
        float palmY = this.L[28] * 0.5f;
        float palmZ = this.L[29] * 0.5f;
        float others = 0.0f; // mean of the middle, ring and little finger
        float index = 0.0f;
        for (int n = 8; n <= 20; n += 4) {
            float dx = this.L[n * 3] - palmX;
            float dy = this.L[n * 3 + 1] - palmY;
            float dz = this.L[n * 3 + 2] - palmZ;
            float reach = (float) Math.sqrt((double) (dz * dz + (dy * dy + dx * dx))) / palm;
            if (n == 8) {
                index = reach;
            } else {
                others = reach / 3.0f + others;
            }
        }

        // Fist (e): after 4 frames closed, until 3 frames open.
        boolean closed = others < 0.78f && index < 1.0f && (pinch2d < 0.6f || index < 0.62f);
        boolean open = others > 0.95f || index > 1.15f;
        hand.u = closed && !hand.d ? hand.u + 1 : 0;
        hand.v = open ? hand.v + 1 : 0;
        if (!hand.e && hand.u >= 4) {
            hand.e = true;
        } else if (hand.e && hand.v >= 3) {
            hand.e = false;
        }
        hand.y = hand.a ? o.a.o(others, hand.y, 0.1f, hand.y) : others;
        boolean closing = others < hand.y - 0.22f && others < 0.95f;

        // Pinch (d).
        boolean pinched = pinch2d < (flag ? 0.38f : 0.44f) && pinch3d < 0.8f;
        boolean released = pinch2d > 0.56f || pinch3d > 1.0f;
        hand.s = pinched && !closed && !closing ? hand.s + (pinch2d < 0.26f ? 2 : 1) : 0;
        hand.t = released ? hand.t + 1 : 0;
        if (hand.e) {
            hand.d = false;
        } else if (!hand.d && hand.s >= 2) {
            hand.d = true;
        } else if (hand.d) {
            if (hand.t >= 2) {
                hand.d = false;
            } else {
                hand.w = closed ? hand.w + 1 : 0;
                if (hand.w >= 5) {
                    hand.d = false;
                }
            }
        }
        // Strength of the pinch for the menu.
        if (hand.d) {
            hand.x = 1.0f;
        } else if (hand.e || closed) {
            hand.x = 0.0f;
        } else {
            hand.x = 0.55f * b((0.9f - pinch2d) / 0.46f, 0.0f, 1.0f);
        }
        hand.f = hand.d || (pinch2d < 0.7f && !hand.e);
        hand.g = hand.e || closed || closing;

        // Filtered distance and position; slower while pinching.
        this.j0[0] = this.n ? depth : 0.44f;
        hand.B.f = hand.f || hand.g ? 0.06f : 1.0f;
        hand.B.a(this.j0, 1, seconds);
        float distance = hand.B.a[0];
        if (this.n) {
            this.i0[0] = b((handX * 2.0f - 1.0f) * frame.r * distance, -0.46f, 0.46f);
            this.i0[1] = b((1.0f - handY * 2.0f) * frame.s * distance - 0.04f, -0.36f, 0.3f);
        } else {
            this.i0[0] = b(0.36f * (handX * 2.0f - 1.0f), -0.32f, 0.32f);
            this.i0[1] = b((1.0f - handY * 2.0f) * 0.26f - 0.05f, -0.28f, 0.22f);
        }
        hand.A.f = hand.f ? 0.45f : 1.0f;
        hand.A.a(this.i0, 2, seconds);
        hand.C.a(this.L, 3, seconds);
        float[] joints = hand.C.a;
        System.arraycopy(joints, 0, hand.D, 0, 63);

        // The middle, ring and little finger get a clean pose: straight, or curled in a fist.
        float length = Math.max(1.0E-4f, h(joints));
        float upDirX = (joints[27] - joints[0]) / length;
        float upDirY = (joints[28] - joints[1]) / length;
        float upDirZ = (joints[29] - joints[2]) / length;
        float acrossX = joints[15] - joints[51];
        float acrossY = joints[16] - joints[52];
        float acrossZ = joints[17] - joints[53];
        float sign = hand.q == 0 ? 1.0f : -1.0f;
        float normalX = (upDirY * acrossZ - upDirZ * acrossY) * sign;
        float normalY = (upDirZ * acrossX - acrossZ * upDirX) * sign;
        float normalZ = (acrossY * upDirX - acrossX * upDirY) * sign;
        float normal = (float) Math.sqrt(
            (double) (normalZ * normalZ + (normalY * normalY + normalX * normalX)));
        for (int base = 9; base <= 17; base += 4) {
            float baseX = joints[base * 3];
            float baseY = joints[base * 3 + 1];
            float baseZ = joints[base * 3 + 2];
            for (int joint = 1; joint <= 3; joint++) {
                float forward;
                float inward;
                if (hand.e && normal > 0.001f) {
                    forward = joint == 1 ? 0.012f : joint == 2 ? -0.013f : -0.023f;
                    inward = joint == 3 ? 0.023f : 0.038f;
                } else {
                    forward = joint == 1 ? 0.042f : joint == 2 ? 0.068f : 0.09f;
                    inward = 0.0f;
                }
                float bend = normal > 0.001f ? inward / normal : 0.0f;
                int at = (base + joint) * 3;
                hand.D[at] = bend * normalX + (forward * upDirX + baseX);
                hand.D[at + 1] = bend * normalY + (forward * upDirY + baseY);
                hand.D[at + 2] = bend * normalZ + (forward * upDirZ + baseZ);
            }
        }

        // Wrist position; a fast free hand is moved ahead by up to 0.09 s of its speed.
        float speed = f(hand.A.b[0], hand.A.b[1]);
        float ahead = hand.f || !hand.b ? 0.0f : b((speed - 0.03f) / 0.12f, 0.0f, 1.0f) * 0.09f;
        hand.G = hand.B.a[0];
        hand.E = b(hand.A.b[0] * ahead, -0.05f, 0.05f) + hand.A.a[0] - (joints[27] - joints[0]) * 0.5f;
        hand.F = b(hand.A.b[1] * ahead, -0.05f, 0.05f) + hand.A.a[1] - (joints[28] - joints[1]) * 0.5f;
        hand.G = o.a.o(joints[29], joints[2], 0.5f, hand.G);

        // Confirmed (b) after 2 good frames with a high score, otherwise after 3.
        if (!hand.a) {
            hand.a = true;
            hand.p = 0;
        }
        hand.p++;
        if (hand.p >= (score > 0.85f ? 2 : 3)) {
            hand.b = true;
        }
        return true;
    }
}
