// FRAGMENT
// v50 only: replaces a v44 grey by the matching teal colour, other colours stay.
// Suggested name: mapV50Color.
public final int Q7(int color) {
    if (this.B4()) {
        switch (color) {
            case 0xFF19191B:
                return 0xFF15222A;
            case 0xFF1F1F1F:
                return 0xFF1B2632;
            case 0xFF232323:
                return 0xFF18222D;
            case 0xFF2D2D2D:
                return 0xFF1E2B36;
            case 0xFF35373C:
                return 0xFF2D3A47;
            case 0xFF3B3B3B:
                return 0xFF313F4A;
            case 0xFF4B4E56:
            case 0xFF515151:
                break;
            case 0xFF60646E:
                return 0xFF53636D;
            case 0xFFB8B8B8:
                return 0xFFC5CFD8;
            case 0xFFC5C5C5:
            case 0xFFC7C7C7:
                return 0xFFD9E0E7;
            case 0xFFE0E0E0:
            case 0xFFEBEBEB:
                return 0xFFE9EEF2;
            default:
                return color;
        }
        return 0xFF3E4E5C;
    }
    return color;
}
