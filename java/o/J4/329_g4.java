// FRAGMENT
// Creates the SurfaceTexture (2048 x 1024) and Surface for a GL texture of the video background.
// Suggested name: createVideoSurface
public final void g4(int textureId) {
    if (textureId != 0) {
        try {
            Surface oldSurface = B4;
            if (oldSurface != null) {
                oldSurface.release();
                B4 = null;
            }
            SurfaceTexture oldTexture = A4;
            if (oldTexture != null) {
                oldTexture.release();
                A4 = null;
            }
            SurfaceTexture newTexture = new SurfaceTexture(textureId);
            A4 = newTexture;
            newTexture.setDefaultBufferSize(2048, 1024);
            A4.setOnFrameAvailableListener(new h1(this, 2), new Handler(Looper.getMainLooper()));
            B4 = new Surface(A4);
        } catch (Throwable ignored) {
        }
    }
}
