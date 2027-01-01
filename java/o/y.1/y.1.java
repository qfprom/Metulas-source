package o;

import java.util.ArrayList;

/**
 * Chooses which camera pictures to keep as views of the room and corrects the yaw between them.
 * Suggested name: KeyframeStore. w = camera data; x = analysed picture (e = sharpness or detail value, f = rotation
 * after the yaw correction, g = time in ms); v = kept view (a = x, b = rotation, c = time in ms, d = HardwareBuffer).
 * z5.b = angle between two rotations in degrees. UNSURE: z5.k, z5.r, z5.D and z5.E are read only by their use here.
 */
public final class y {
    public final w a;
    public final ArrayList b;                    // kept views (v)
    public final W5 c;                           // receives the HardwareBuffer of a removed view
    public x d;                                  // reference picture
    public double e;                             // yaw correction in radians
    public int f;                                // pictures in a row that do not fit
    public int g;                                // number of large corrections
    public int h;                                // number of restarts
    public long i;                               // time of the last small correction

    public y(w camera, W5 release) {
        this.b = new ArrayList();
        this.a = camera;
        this.c = release;
    }

    // Removes all views and the reference picture. Suggested name: clear.
    public final void a() {
        for (Object item : this.b) {
            this.c.accept(((v) item).d);
        }
        this.b.clear();
        this.d = null;
        this.f = 0;
    }

    // Adds a view. Removes views closer than 11 degrees or older than 5 minutes; with more than 14 views it removes
    // the one with the highest age / 30 s - nearest angle / 18. Suggested name: add.
    public final void b(v view) {
        long now = view.c;
        for (int index = this.b.size() - 1; index >= 0; index--) {
            v other = (v) this.b.get(index);
            if (z5.b(other.b, view.b) < 11.0 || now - other.c > 300000L) {
                this.c.accept(((v) this.b.remove(index)).d);
            }
        }
        this.b.add(view);
        while (this.b.size() > 14) {
            double worst = -1.0E9;
            int worstIndex = 0;
            // The newest view is never a candidate.
            for (int index = 0; index < this.b.size() - 1; index++) {
                double nearest = 90.0;
                for (int next = index + 1; next < this.b.size(); next++) {
                    nearest = Math.min(nearest, z5.b(((v) this.b.get(index)).b, ((v) this.b.get(next)).b));
                }
                double score = (double) (now - ((v) this.b.get(index)).c) / 30000.0 - nearest / 18.0;
                if (score > worst) {
                    worstIndex = index;
                    worst = score;
                }
            }
            this.c.accept(((v) this.b.remove(worstIndex)).d);
        }
    }

    // Checks a new picture against the reference, corrects the yaw and returns true when it should be kept.
    // Suggested name: accept.
    public final boolean c(x picture, float[] rotation, long now) {
        picture.g = now;
        picture.f = this.d(rotation);
        float detail = picture.e;
        if (detail < 1.5f) {
            return false;
        }
        boolean makeReference = false;
        if (this.d == null) {
            makeReference = true;
        } else if (z5.r(this.a, this.d, picture, z5.k(this.a, picture, 4), false, 0.0) < 0.6f) {
            // D returns: 0 yaw in radians, 1 best score, 2 and 3 scores to compare with.
            double[] match = z5.D(this.a, this.d, picture, now - this.d.g > 2500L ? 180.0 : 80.0);
            if (match[1] > 0.7 && match[1] > match[2] + 0.35 && match[1] > match[3] + 0.12) {
                this.e += match[0];
                picture.f = this.d(rotation);
                this.f = 0;
                this.g++;
                makeReference = true;
            } else if (match[1] < 0.25
                    && Math.max(detail, this.d.e) > Math.min(detail, this.d.e) * 1.35f + 4.0f
                    && z5.b(picture.f, this.d.f) < 45.0) {
                this.f++;
                if (this.f >= 3) {
                    this.a();
                    this.h++;
                    makeReference = true;
                }
            } else if (now - this.d.g > 900L) {
                makeReference = true;
            }
        } else {
            this.f = 0;
            makeReference = now - this.d.g > 450L || z5.b(picture.f, this.d.f) > 20.0;
        }
        if (makeReference) {
            this.d = picture;
        }

        // Nearest view between 4 and 60 seconds old, closer than 30 degrees.
        v nearestView = null;
        double nearest = 30.0;
        for (Object item : this.b) {
            v view = (v) item;
            long age = now - view.c;
            if (age > 4000L && age < 60000L && z5.b(view.b, picture.f) < nearest) {
                nearest = z5.b(view.b, picture.f);
                nearestView = view;
            }
        }
        if (nearestView != null && now - this.i > 1000L) {
            this.i = now;
            double[] match = z5.D(this.a, nearestView.a, picture, 7.5);
            if (match[1] > 0.8 && Math.abs(match[0]) < Math.toRadians(6.0)) {
                this.e += match[0] * 0.5;
                picture.f = this.d(rotation);
            }
        }

        for (Object item : this.b) {
            v view = (v) item;
            double angle = z5.b(view.b, picture.f);
            if (angle < 10.0 && now - view.c < 4000L) {
                return false;
            }
            if (angle < 20.0 && now - view.c < 2000L) {
                return false;
            }
        }
        return true;
    }

    // Rotation with the yaw correction in front (quaternion x, y, z, w; z5.E multiplies). Suggested name: correct.
    public final float[] d(float[] rotation) {
        double half = this.e / 2.0;
        return z5.E(new float[] {0.0f, (float) Math.sin(half), 0.0f, (float) Math.cos(half)}, rotation);
    }
}
