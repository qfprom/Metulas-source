// FRAGMENT
// Returns the profile photo of a user id: first from the friends service (T4.j), then from the cache G7.
// Suggested name: getProfilePhoto
public final Bitmap J5(String id) {
    T4 social = this.d1;
    Bitmap photo = social == null ? null : (Bitmap) social.j.get(id);
    if (photo != null) {
        return photo;
    }
    synchronized (this.G7) {
        return (Bitmap) this.G7.get(id);
    }
}
