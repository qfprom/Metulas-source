package o;

/**
 * Callback of a dragged or scrolled area. Suggested name: PointerListener.
 */
public interface C4 {

    // Scroll event: x, y and the scroll amount. Suggested name: onScroll.
    public abstract void a(float x, float y, float amount);

    // Pointer event: p1 is 0 down, 1 move, 2 up (see N0), 3 hover. Suggested name: onPointer.
    public abstract void b(int action, float x, float y);
}
