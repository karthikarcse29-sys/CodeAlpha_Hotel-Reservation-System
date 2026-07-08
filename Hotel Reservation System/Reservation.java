import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Represents a booking made by a guest for a specific room.
 */
public class Reservation {
    private String reservationId;
    private String guestName;
    private int roomNumber;
    private RoomCategory category;
    private LocalDate checkIn;
    private LocalDate checkOut;
    private double totalAmount;
    private ReservationStatus status;
    private String transactionId; // set after successful payment simulation

    public Reservation(String reservationId, String guestName, int roomNumber, RoomCategory category,
                        LocalDate checkIn, LocalDate checkOut, double totalAmount,
                        ReservationStatus status, String transactionId) {
        this.reservationId = reservationId;
        this.guestName = guestName;
        this.roomNumber = roomNumber;
        this.category = category;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.totalAmount = totalAmount;
        this.status = status;
        this.transactionId = transactionId;
    }

    public String getReservationId() {
        return reservationId;
    }

    public String getGuestName() {
        return guestName;
    }

    public int getRoomNumber() {
        return roomNumber;
    }

    public RoomCategory getCategory() {
        return category;
    }

    public LocalDate getCheckIn() {
        return checkIn;
    }

    public LocalDate getCheckOut() {
        return checkOut;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public void setStatus(ReservationStatus status) {
        this.status = status;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public long getNights() {
        return ChronoUnit.DAYS.between(checkIn, checkOut);
    }

    /**
     * Converts this reservation to a CSV line for file storage.
     * Format: id,guestName,roomNumber,category,checkIn,checkOut,totalAmount,status,transactionId
     */
    public String toCsv() {
        return reservationId + "," + guestName + "," + roomNumber + "," + category.name() + ","
                + checkIn + "," + checkOut + "," + totalAmount + "," + status.name() + "," + transactionId;
    }

    /**
     * Builds a Reservation object from a CSV line previously produced by toCsv().
     */
    public static Reservation fromCsv(String line) {
        String[] parts = line.split(",", -1);
        String id = parts[0].trim();
        String name = parts[1].trim();
        int roomNumber = Integer.parseInt(parts[2].trim());
        RoomCategory category = RoomCategory.valueOf(parts[3].trim());
        LocalDate checkIn = LocalDate.parse(parts[4].trim());
        LocalDate checkOut = LocalDate.parse(parts[5].trim());
        double amount = Double.parseDouble(parts[6].trim());
        ReservationStatus status = ReservationStatus.valueOf(parts[7].trim());
        String txn = parts[8].trim();
        return new Reservation(id, name, roomNumber, category, checkIn, checkOut, amount, status, txn);
    }

    @Override
    public String toString() {
        return String.format(
                "Reservation ID : %s%n" +
                "Guest Name     : %s%n" +
                "Room Number    : %d (%s)%n" +
                "Check-In       : %s%n" +
                "Check-Out      : %s%n" +
                "Nights Stayed  : %d%n" +
                "Total Amount   : Rs.%.2f%n" +
                "Status         : %s%n" +
                "Transaction ID : %s",
                reservationId, guestName, roomNumber, category, checkIn, checkOut,
                getNights(), totalAmount, status, transactionId
        );
    }
}
