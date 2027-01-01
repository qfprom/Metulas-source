// FRAGMENT
// Returns the path of the ambient sound of an environment; 12 and up are custom environments.
// Suggested name: getAmbientPath. Classes, not J4 fields: o.J4, o.a.
public final String e0(int environment) {
    if (environment >= 12) {
        return a.h(this.T0(this.t3(environment)).getPath(), "/ambient.ogg");
    }
    return a.i("env/", J4.ca[environment], "/ambient.ogg");
}
