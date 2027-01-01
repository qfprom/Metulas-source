// FRAGMENT
// Returns the 15 avatar settings as an array.
// Suggested name: getAvatarConfig. Classes, not J4 fields: o.J4, o.a.
public final int[] O0() {
    SharedPreferences prefs = this.a1;
    return new int[]{a.b(prefs, "av_id", 0, 31, 0), a.b(prefs, "av_skin_tone", 0, J4.sa.length - 1, 0), a.b(prefs, "av_hair_color", 0, J4.ta.length - 1, 0), a.b(prefs, "av_outfit_color", 0, J4.ua.length - 1, 0), Math.round(prefs.getFloat("av_scale", 1.0f) * 100.0f), a.b(prefs, "av_face_shape", 0, 8, 0), a.b(prefs, "av_brow_shape", 0, 8, 0), a.b(prefs, "av_eye_shape", 0, 8, 0), a.b(prefs, "av_eye_color", 0, 9, 0), a.b(prefs, "av_nose_shape", 0, 7, 0), a.b(prefs, "av_mouth_shape", 0, 7, 0), a.b(prefs, "av_lash_style", 0, 5, 0), a.b(prefs, "av_face_mark", 0, 5, 0), a.b(prefs, "av_face_lines", 0, 4, 0), a.b(prefs, "av_stubble", 0, 4, 0)};
}
