// FRAGMENT
// Selects the home environment by index, saves it and tells the friends.
// Suggested name: setHomeEnvironment
public final void K6(int index) {
    this.a1.edit().putString("home_env", this.t3(index)).putInt("env_mode", 0).apply();
    T4 social = this.d1;
    if (social != null) {
        String envName = this.w3(index);
        if (envName == null) {
            envName = "";
        }
        if (!envName.equals(social.d0)) {
            social.d0 = envName;
            social.U();
        }
    }
    this.Y0.g("sv_select.ogg");
    this.R4(this.N3);
}
