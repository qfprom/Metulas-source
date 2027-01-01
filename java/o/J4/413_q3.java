// FRAGMENT
// Loads the preview pictures of the menu versions into z0 once (index = menu version 0..6).
// The last part only decodes a Rift belt picture and drops the result.
// Suggested name: loadMenuPreviews
public final void q3() {
    if (A0) {
        return;
    }
    A0 = true;
    String[] paths = new String[]{"menu_previews/v44.jpg", "menu_previews/v57.jpg", "menu_previews/v17.jpg", "menu_previews/v1.jpg", "menu_previews/home1.jpg", "menu_previews/rift2.jpg", "menu_previews/menu_steam.jpg"};
    for (int index = 0; index < 7; index++) {
        Bitmap[] previews = z0;
        if (index >= previews.length) {
            break;
        }
        try {
            byte[] data = z5.K(X0, paths[index]);
            if (data != null && data.length > 0) {
                previews[index] = BitmapFactory.decodeByteArray(data, 0, data.length);
            }
        } catch (Throwable ignored) {
        }
    }
    try {
        byte[] belt = z5.K(X0, "rift2/tex/vrBelt_stripnscroll_color.png");
        if (belt == null || belt.length == 0) {
            belt = z5.K(X0, "rift2/strip_texture.png");
        }
        if (belt != null && belt.length > 0) {
            BitmapFactory.decodeByteArray(belt, 0, belt.length);
        }
    } catch (Throwable ignored) {
    }
}
