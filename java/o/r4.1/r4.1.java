package o;

/**
 * Two steps of a job of q4. Suggested name: LoginStepA. a=step, b=owner.
 */
public final class r4 implements Runnable {
    public final int a;
    public final q4 b;

    // Stores the captured values.
    public r4(q4 owner, int step) {
        this.a = step;
        this.b = owner;
    }

    // Step 0 posts step 1 to the main thread; step 1 calls J4.b0. Suggested name: run.
    public final void run() {
        switch (this.a) {
            case 0: {
                q4 owner = this.b;
                owner.b.P5(new r4(owner, 1));
                return;
            }
            default:
                J4.b0(this.b.b);
                return;
        }
    }
}
