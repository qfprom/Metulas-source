// FRAGMENT
// True for the image file endings jpg, jpeg, png and webp (case sensitive). Suggested name: isImageFileName
public static boolean r4(String name) {
    return name.endsWith(".jpg") || name.endsWith(".jpeg") || name.endsWith(".png") || name.endsWith(".webp");
}
