// FRAGMENT
// Gives an icon by name from the drawables "v57_" or "v40_" and keeps it in a cache.
// Suggested name: iconDrawable.
public final Drawable b4(String name) {
    String cacheKey = a.h(this.C4() ? "v57:" : "v40:", name);
    HashMap cache = this.j1;
    Drawable cached = (Drawable) cache.get(cacheKey);
    if (cached != null) {
        return cached;
    }
    Activity activity = this.X0;
    int resId = this.C4() ? activity.getResources().getIdentifier(a.m("v57_", name), "drawable", activity.getPackageName()) : 0;
    if (resId == 0) {
        resId = activity.getResources().getIdentifier(a.m("v40_", name), "drawable", activity.getPackageName());
    }
    if (resId == 0 && !this.C4()) {
        resId = activity.getResources().getIdentifier(a.m("v57_", name), "drawable", activity.getPackageName());
    }
    if (resId == 0) {
        return null;
    }
    Drawable loaded = activity.getDrawable(resId).mutate();
    cache.put(cacheKey, loaded);
    return loaded;
}
