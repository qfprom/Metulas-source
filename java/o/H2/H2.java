package o;

import android.animation.ValueAnimator;

// Animation listener of view I2.
public final class H2 implements ValueAnimator.AnimatorUpdateListener {
    public final I2 a;

    // Constructor: stores the view.
    public H2(I2 view) {
        this.a = view;
    }

    // Stores the animated value and redraws.
    public final void onAnimationUpdate(ValueAnimator animator) {
        I2 i2 = this.a;
        i2.getClass();
        i2.c = ((Float) animator.getAnimatedValue()).floatValue();
        i2.invalidate();
    }
}
