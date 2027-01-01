// FRAGMENT
// Recenters the view: sets J1 and plays the system gesture sound.
// Suggested name: resetView
public final void f6() {
    J1 = true;
    Y0.g("sfx_system_gesture.ogg");
    if (D7()) {
        // LEFT OUT: Steam (tells the 3D room d0 to latch its position)
    }
}
