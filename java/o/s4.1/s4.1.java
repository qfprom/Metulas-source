package o;

/**
 * Three steps of a job of q4. Suggested name: LoginStepB. a=step, b=owner.
 */
public final class s4 implements Runnable {
    public final int a;
    public final q4 b;

    // Stores the captured values.
    public s4(q4 owner, int step) {
        this.a = step;
        this.b = owner;
    }

    // 0 posts step 2 to the main thread; 1 calls V1.d for the activity; other calls J4.b0. Suggested name: run.
    public final void run() {
        switch (this.a) {
            case 0: {
                q4 owner = this.b;
                owner.b.P5(new s4(owner, 2));
                return;
            }
            case 1:
                V1.d(this.b.b.X0);
                return;
            default:
                J4.b0(this.b.b);
                return;
        }
    }
}
