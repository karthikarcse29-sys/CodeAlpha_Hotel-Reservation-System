/**
 * Represents a single hotel room.
 */
public class Room {
    private int roomNumber;
    private RoomCategory category;
    private double pricePerNight;
    private boolean available;

    public Room(int roomNumber, RoomCategory category, double pricePerNight, boolean available) {
        this.roomNumber = roomNumber;
        this.category = category;
        this.pricePerNight = pricePerNight;
        this.available = available;
    }

    public int getRoomNumber() {
        return roomNumber;
    }

    public RoomCategory getCategory() {
        return category;
    }

    public double getPricePerNight() {
        return pricePerNight;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    /**
     * Converts this room to a CSV line for file storage.
     * Format: roomNumber,category,pricePerNight,available
     */
    public String toCsv() {
        return roomNumber + "," + category.name() + "," + pricePerNight + "," + available;
    }

    /**
     * Builds a Room object from a CSV line previously produced by toCsv().
     */
    public static Room fromCsv(String line) {
        String[] parts = line.split(",");
        int roomNumber = Integer.parseInt(parts[0].trim());
        RoomCategory category = RoomCategory.valueOf(parts[1].trim());
        double price = Double.parseDouble(parts[2].trim());
        boolean available = Boolean.parseBoolean(parts[3].trim());
        return new Room(roomNumber, category, price, available);
    }

    @Override
    public String toString() {
        return String.format("Room #%-4d | %-8s | Rs.%-8.2f/night | %s",
                roomNumber, category, pricePerNight, available ? "AVAILABLE" : "BOOKED");
    }
}
