// FRAGMENT
// Makes a 320 x 320 profile photo from the chosen avatar picture, saves it to V5() and shares it with the social service.
// The success sound and toast also come when it fails. Suggested name: setPhotoFromAvatar
public static void m(J4 self) {
    self.getClass();
    try {
        int avatarId = Math.max(0, Math.min(31, self.a1.getInt("av_id", 0)));
        Bitmap avatar = self.w8[avatarId];
        if (avatar == null) {
            try (ByteArrayInputStream in = z5.H(self.X0, String.format(Locale.US, "avatars/thumb_%02d.png", new Object[]{Integer.valueOf(avatarId)}))) {
                avatar = BitmapFactory.decodeStream(in);
            }
        }
        if (avatar != null) {
            Bitmap photo = Bitmap.createBitmap(320, 320, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(photo);
            Paint background = new Paint(1);
            background.setShader(new LinearGradient(0.0f, 0.0f, 320.0f, 320.0f, 0xFF78909E, 0xFF4F616D, Shader.TileMode.CLAMP));
            canvas.drawRect(0.0f, 0.0f, 320.0f, 320.0f, background);
            Paint picture = new Paint(3);
            canvas.drawBitmap(avatar, null, new RectF(0.0f, 0.0f, 320.0f, 320.0f), picture);
            try (FileOutputStream out = new FileOutputStream(self.V5())) {
                photo.compress(Bitmap.CompressFormat.PNG, 100, out);
            }
            self.a1.edit().putBoolean("use_default_pfp", false).apply();
            self.p6 = photo;
            if (self.d1 != null) {
                self.d1.T();
                self.d1.U();
            }
            self.R4(1);
            int[] surfaces = J4.L9;
            for (int slot = 0; slot < 3; slot++) {
                self.R4(surfaces[slot]);
            }
        }
    } catch (Throwable ignored) {
    }
    self.Y0.g("ui_success_01.ogg");
    self.U6("Profile photo updated from Avatar");
}
