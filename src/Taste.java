/**
 * Defines the four taste categories used to compare apple varieties.
 * Each category was decided based on LaBonne's taste spectrum.
 */
public enum Taste {
    VERY_TART("Very Tart", 1, 4),
    BALANCED("Balanced (Sweet-Tart)", 2, 3),
    MILDLY_SWEET("Mildly Sweet", 3, 2),
    VERY_SWEET("Very Sweet", 4, 1);

    private final String label;
    private final int sweet;
    private final int tart;

    Taste(String label, int sweet, int tart) {
        this.label = label;
        this.sweet = sweet;
        this.tart = tart;
    }

    public String getLabel() {
        return label;
    }

    public int getSweet() {
        return sweet;
    }

    public int getTart() {
        return tart;
    }

    public static Taste fromMarkerPosition(int position) {
        if (position < 1 || position > 10) {
            throw new IllegalArgumentException("Marker position must be from 1 to 10.");
        }

        // Markers run from sweet (1) to tart (10) and are grouped into four taste categories
        if (position <= 2) {
            return VERY_SWEET;
        }

        if (position <= 4) {
            return MILDLY_SWEET;
        }

        if (position <= 6) {
            return BALANCED;
        }
        return VERY_TART;
    }
}
