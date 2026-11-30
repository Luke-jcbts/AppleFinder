/**
 * Holds the user's sweetness and tartness preferences, each from 1 to 4.
 */
public final class Preferences {
    private final int sweet;
    private final int tart;

    public Preferences(int sweet, int tart) {
        if (sweet < 1 || sweet > 4 || tart < 1 || tart > 4) {
            throw new IllegalArgumentException("Please enter a whole number from 1 to 4");
        }
        this.sweet = sweet;
        this.tart = tart;
    }

    public int getSweet() {
        return sweet;
    }

    public int getTart() {
        return tart;
    }
}
