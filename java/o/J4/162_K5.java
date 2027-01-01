// FRAGMENT
// Gives a version number 1..254 of the avatar picture of a friend, so that a cached file name changes with the picture.
// Suggested name: avatarVersion.
public final int K5(R4 friend) {
    Bitmap avatar = this.J5(friend.a);
    return ((friend.f + 1) * 31 + (avatar == null ? 0 : System.identityHashCode(avatar) >>> 3)) % 254 + 1;
}
