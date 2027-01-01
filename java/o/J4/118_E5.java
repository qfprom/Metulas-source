// FRAGMENT
// Returns the window title for the current page (D4 R1). Some titles differ in v57.
// Suggested name: currentPageTitle
public final String E5() {
    boolean isV57 = C4();
    switch (this.R1.ordinal()) {
        case 0: {
            return "App Library";
        }
        case 1: {
            if (!isV57) {
                return "Quick settings";
            }
            return "Quick Settings";
        }
        case 2: {
            return "Settings";
        }
        case 4: {
            if (!isV57) {
                return "Sharing";
            }
            return "Camera";
        }
        case 5: {
            return "Profile";
        }
        case 6: {
            if (!isV57) {
                s objs = D3(this.v2);
                if (objs != null) {
                    return objs.b;
                }
                return "";
            }
            return "";
        }
        case 7: {
            return "Welcome";
        }
        case 8: {
            return "Files";
        }
        case 9: {
            return "Notifications";
        }
        case 10: {
            if (!isV57) {
                return "Explore";
            }
            return "Horizon Feed";
        }
        case 11: {
            return "Browser";
        }
        case 12: {
            if (!isV57) {
                return "Guardian";
            }
            return "Boundary";
        }
        case 13: {
            return "People";
        }
        case 14: {
            if (!isV57) {
                return "Store";
            }
            return "Meta Quest Store";
        }
        case 15: {
            if (!isV57) {
                return "Personalize Avatar";
            }
            return "Avatars";
        }
        case 16: {
            if (this.l4 == null) {
                return "App";
            }
            return this.l4.a;
        }
        case 17: {
            return "Connections";
        }
        case 18: {
            return "PC screen";
        }
        default: {
            z4 objz4 = this.S1;
            if (objz4 != null) {
                return (String) objz4.c;
            }
            return "";
        }
    }
}
