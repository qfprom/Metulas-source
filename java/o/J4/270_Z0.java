// FRAGMENT
// Returns whether the Steam (g0 == 0) or Rift (U) menu is in a special state. Always false for the Quest menus.
// Suggested name: UNSURE, the meaning of g0 and U is not visible here.
public final boolean Z0() {
    return this.x4() && this.g0 == 0 || this.u4() && this.U;
}
