package o;

// Steps of the headset camera (class m2): 0 = close the session and start again on the open camera,
// 1 = close everything and reopen if it is still wanted, 2 = open, other = post step 1.
public final /* synthetic */ class f2 implements Runnable {
    public final /* synthetic */ int a;
    public final /* synthetic */ m2 b;

    // Stores camera and step.
    public /* synthetic */ f2(m2 camera, int action) {
        this.a = action;
        this.b = camera;
    }

    // m2.g = session, f = camera device, h = image reader, m = wanted, e = handler. Errors are ignored.
    @Override
    public final void run() {
        m2 camera = this.b;
        switch (this.a) {
            case 0:
                try {
                    if (camera.g != null) {
                        camera.g.close();
                    }
                } catch (Throwable ignored) {
                }
                camera.g = null;
                if (camera.f != null && camera.m) {
                    camera.e(camera.f);
                }
                return;
            case 1:
                try {
                    if (camera.g != null) {
                        camera.g.close();
                    }
                } catch (Throwable ignored) {
                }
                camera.g = null;
                try {
                    if (camera.f != null) {
                        camera.f.close();
                    }
                } catch (Throwable ignored) {
                }
                camera.f = null;
                try {
                    if (camera.h != null) {
                        camera.h.close();
                    }
                } catch (Throwable ignored) {
                }
                camera.h = null;
                if (camera.m) {
                    camera.j();
                }
                return;
            case 2:
                camera.j();
                return;
            default:
                if (camera.e != null && camera.m) {
                    camera.e.post(new f2(camera, 1));
                }
                return;
        }
    }
}
