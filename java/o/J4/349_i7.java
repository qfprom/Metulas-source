// FRAGMENT
// Returns the icon of an app. Built-in panels get a drawn icon from the render thread (waits up to 3 seconds).
// Suggested name: appIcon
public final Bitmap i7(s app) {
    if (J4.N7(app) >= 0) {
        Bitmap bitmap = (Bitmap) this.O0.get(app.a);
        if (bitmap == null) {
            FutureTask futureTask = new FutureTask(new p4(this, app));
            if (Thread.currentThread().getName().equals("metulas-shell")) {
                futureTask.run();
            } else {
                P5(futureTask);
            }
            try {
                return (Bitmap) futureTask.get(3L, TimeUnit.SECONDS);
            } catch (Exception ignored) {
                return null;
            }
        }
        return bitmap;
    }
    Bitmap bitmap2 = app.k;
    if (bitmap2 != null && !bitmap2.isRecycled()) {
        return app.k;
    }
    return null;
}
