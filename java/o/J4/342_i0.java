// FRAGMENT
// Writes the avatar settings from an int array; 5 values, or 15 with the face details.
// Suggested name: applyAvatar
public final void i0(int[] values) {
    if (values != null && values.length >= 5) {
        SharedPreferences.Editor editor = a1.edit().putInt("av_id", Math.max(0, Math.min(31, values[0]))).putInt("av_skin_tone", Math.max(0, Math.min(sa.length - 1, values[1]))).putInt("av_hair_color", Math.max(0, Math.min(ta.length - 1, values[2]))).putInt("av_outfit_color", Math.max(0, Math.min(ua.length - 1, values[3]))).putFloat("av_scale", Math.max(0.84f, Math.min(1.18f, (float) values[4] / 100.0f)));
        if (values.length >= 15) {
            editor.putInt("av_face_shape", values[5]).putInt("av_brow_shape", values[6]).putInt("av_eye_shape", values[7]).putInt("av_eye_color", values[8]).putInt("av_nose_shape", values[9]).putInt("av_mouth_shape", values[10]).putInt("av_lash_style", values[11]).putInt("av_face_mark", values[12]).putInt("av_face_lines", values[13]).putInt("av_stubble", values[14]);
        }
        editor.apply();
    }
}
