// FRAGMENT
// Returns the picture file of a friend in files/friends.
// Suggested name: getFriendPictureFile. Class, not J4 field: o.a.
public final File K3(String friendId) {
    File dir = new File(this.X0.getFilesDir(), "friends");
    dir.mkdirs();
    return new File(dir, a.h(friendId.replaceAll("[^a-zA-Z0-9._-]", "_"), ".png"));
}
