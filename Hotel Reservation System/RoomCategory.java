/**
 * Enum representing the categories of rooms available in the hotel.
 * Each category has a default base price per night.
 */
public enum RoomCategory {
    STANDARD(1500.0),
    DELUXE(2800.0),
    SUITE(5000.0);

    private final double basePrice;

    RoomCategory(double basePrice) {
        this.basePrice = basePrice;
    }

    public double getBasePrice() {
        return basePrice;
    }

    /**
     * Safely converts a String to a RoomCategory (case-insensitive).
     * Returns null if the text does not match any category.
     */
    public static RoomCategory fromString(String text) {
        for (RoomCategory category : RoomCategory.values()) {
            if (category.name().equalsIgnoreCase(text.trim())) {
                return category;
            }
        }
        return null;
    }
}
