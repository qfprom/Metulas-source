package o;

import java.io.File;
import java.util.ArrayList;

/**
 * Passes a file with its list to J4.u5. Suggested name: OpenMediaTask. a=menu, b=file, c=use the list, d=list, e=position.
 */
public final class c4 implements Runnable {
    public final J4 a;
    public final File b;
    public final boolean c;
    public final ArrayList d;
    public final int e;

    // Stores the captured values.
    public c4(J4 menu, File file, boolean useList, ArrayList files, int index) {
        this.a = menu;
        this.b = file;
        this.c = useList;
        this.d = files;
        this.e = index;
    }

    // Calls u5 with the list or with null. Suggested name: run.
    public final void run() {
        ArrayList list = this.d;
        J4 menu = this.a;
        menu.getClass();
        if (!this.c) {
            list = null;
        }
        menu.u5(this.b, list, this.e);
    }
}
