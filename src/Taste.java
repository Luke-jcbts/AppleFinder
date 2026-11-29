/**
 * Defines the four taste categories used to compare apple varieties.
 * Each category was decided based on LaBonne's taste spectrum.
 */
public enum Taste {
    // Each constant lists its display label, sweetness, and tartness. 
    VERY_TART("Very Tart", 1, 4),
    BALANCED("Balanced (Sweet-Tart)", 2, 3),
    MILDLY_SWEET("Mildly Sweet", 3, 2),
    VERY_SWEET("Very Sweet", 4, 1);

    private final String label;
    private final int sweetness;
    private final int tartness;

    Taste(String label, int sweetness, int tartness) {
        this.label = label;
        this.sweetness = sweetness;
        this.tartness = tartness;
    }

    public String getLabel() {
        return label;
    }

    public int getSweetness() {
        return sweetness;
    }

    public int getTartness() {
        return tartness;
    }

    public static Taste fromMarkerPosition(int position) {
        if (position < 1 || position > 10) {
            throw new IllegalArgumentException("Marker position must be from 1 to 10.");
        }
        
        // Markers run from sweet (1) to tart (10) and are grouped into four rating categories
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

    @Override
    public String toString() {
        return label;
    }
}
