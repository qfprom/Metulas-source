package o;

import android.view.View;
import android.view.WindowInsets;

/** Keeps a view out of the camera cutout. The build tool removed the constructor. Suggested name: CutoutPadding. */
public final class z1 implements View.OnApplyWindowInsetsListener {
    // Sets the cutout insets as padding, 0 without a cutout.
    @Override
    public final WindowInsets onApplyWindowInsets(View view, WindowInsets insets) {
        try {
            int left = 0;
            int top = 0;
            int right = 0;
            int bottom = 0;
            if (insets.getDisplayCutout() != null) {
                bottom = insets.getDisplayCutout().getSafeInsetBottom();
                left = insets.getDisplayCutout().getSafeInsetLeft();
                top = insets.getDisplayCutout().getSafeInsetTop();
                right = insets.getDisplayCutout().getSafeInsetRight();
            }
            view.setPadding(left, top, right, bottom);
        } catch (Throwable t) {
            // The padding stays.
        }
        return insets;
    }
}
