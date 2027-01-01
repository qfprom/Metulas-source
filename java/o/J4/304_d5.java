// FRAGMENT
// Height in pixels that is used of a panel: the full texture height for panels 1, 3 and 7, else G5.
// Suggested name: panelHeight
public final float d5(int panel) {
    return (float) (panel != 1 && panel != 3 && panel != 7 ? G5(panel) : J9[panel]);
}
