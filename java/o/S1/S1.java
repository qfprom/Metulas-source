package o;

// Work on a virtual display U1: 0 = close display and thread, 1 = full shutdown, other = apply a new size.
public final /* synthetic */ class S1 implements Runnable {
    public final /* synthetic */ int a;
    public final /* synthetic */ U1 b;

    // Stores target and action.
    public /* synthetic */ S1(U1 target, int action) {
        this.a = action;
        this.b = target;
    }

    // Runs the action; every error is ignored.
    @Override
    public final void run() {
        U1 target = this.b;
        switch (this.a) {
            case 0:
                try {
                    target.f.close();
                } catch (Exception ignored) {
                }
                target.e.quitSafely();
                return;
            case 1:
                try {
                    if (target.h != null) {
                        target.h.dismiss();
                    }
                } catch (Exception ignored) {
                }
                target.h = null;
                try {
                    target.g.release();
                } catch (Exception ignored) {
                }
                try {
                    target.f.close();
                } catch (Exception ignored) {
                }
                target.e.quitSafely();
                return;
            default:
                if (target.o) {
                    return;
                }
                try {
                    target.g.resize(target.a, target.b, 240);
                    target.g.setSurface(target.f.getSurface());
                    if (target.h != null && target.h.getWindow() != null) {
                        target.h.getWindow().setLayout(target.a, target.b);
                        target.h.getWindow().getDecorView().invalidate();
                    }
                } catch (Throwable ignored) {
                }
                return;
        }
    }
}
