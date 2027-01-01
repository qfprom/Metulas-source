// FRAGMENT
// Stores the refresh rate choice: 1 is 72 Hz, 2 is 80, 3 is 90, 4 is 120.
// Suggested name: saveRefreshRate
public final void n7(float hz) {
    this.a1.edit().putInt("refresh_rate", hz < 76.0f ? 1 : hz < 85.0f ? 2 : hz < 105.0f ? 3 : 4).apply();
}
