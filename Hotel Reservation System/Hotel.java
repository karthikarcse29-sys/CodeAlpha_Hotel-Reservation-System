import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Core class that manages the collection of Rooms and Reservations.
 * Encapsulates all the business rules (searching, booking, cancelling)
 * and delegates persistence to FileStorage.
 */
public class Hotel {
    private List<Room> rooms;
    private List<Reservation> reservations;
    private final FileStorage storage;
    private final Random random = new Random();

    public Hotel() {
        storage = new FileStorage();
        rooms = storage.loadRooms();
        reservations = storage.loadReservations();

        // First run: no rooms.txt exists yet, so seed some default rooms.
        if (rooms.isEmpty()) {
            initializeDefaultRooms();
            storage.saveRooms(rooms);
        }
    }

    /**
     * Creates a starter set of rooms so the system is usable immediately
     * on first run, before any manual setup.
     */
    private void initializeDefaultRooms() {
        rooms = new ArrayList<>();
        int roomNumber = 101;

        for (int i = 0; i < 4; i++) {
            rooms.add(new Room(roomNumber++, RoomCategory.STANDARD, RoomCategory.STANDARD.getBasePrice(), true));
        }
        for (int i = 0; i < 3; i++) {
            rooms.add(new Room(roomNumber++, RoomCategory.DELUXE, RoomCategory.DELUXE.getBasePrice(), true));
        }
        for (int i = 0; i < 2; i++) {
            rooms.add(new Room(roomNumber++, RoomCategory.SUITE, RoomCategory.SUITE.getBasePrice(), true));
        }
    }

    public List<Room> getAllRooms() {
        return rooms;
    }

    public List<Reservation> getAllReservations() {
        return reservations;
    }

    /**
     * Returns all rooms that are currently available, optionally
     * filtered by category (pass null to skip the category filter).
     */
    public List<Room> searchAvailableRooms(RoomCategory category) {
        List<Room> results = new ArrayList<>();
        for (Room room : rooms) {
            boolean matchesCategory = (category == null) || (room.getCategory() == category);
            if (room.isAvailable() && matchesCategory) {
                results.add(room);
            }
        }
        return results;
    }

    private Room findRoom(int roomNumber) {
        for (Room room : rooms) {
            if (room.getRoomNumber() == roomNumber) {
                return room;
            }
        }
        return null;
    }

    /**
     * Books a room for a guest across the given date range.
     * Throws RoomNotAvailableException if the room doesn't exist or is booked.
     */
    public Reservation bookRoom(int roomNumber, String guestName, LocalDate checkIn, LocalDate checkOut,
                                 String transactionId) throws RoomNotAvailableException {
        Room room = findRoom(roomNumber);

        if (room == null) {
            throw new RoomNotAvailableException("Room " + roomNumber + " does not exist.");
        }
        if (!room.isAvailable()) {
            throw new RoomNotAvailableException("Room " + roomNumber + " is already booked.");
        }
        if (!checkOut.isAfter(checkIn)) {
            throw new RoomNotAvailableException("Check-out date must be after check-in date.");
        }

        long nights = java.time.temporal.ChronoUnit.DAYS.between(checkIn, checkOut);
        double totalAmount = nights * room.getPricePerNight();

        String reservationId = generateReservationId();
        Reservation reservation = new Reservation(reservationId, guestName, roomNumber, room.getCategory(),
                checkIn, checkOut, totalAmount, ReservationStatus.CONFIRMED, transactionId);

        room.setAvailable(false);
        reservations.add(reservation);

        storage.saveRooms(rooms);
        storage.saveReservations(reservations);

        return reservation;
    }

    /**
     * Cancels an existing, currently-confirmed reservation and frees up its room.
     * Returns true if the cancellation succeeded, false if not found or already cancelled.
     */
    public boolean cancelReservation(String reservationId) {
        for (Reservation reservation : reservations) {
            if (reservation.getReservationId().equalsIgnoreCase(reservationId)) {
                if (reservation.getStatus() == ReservationStatus.CANCELLED) {
                    return false;
                }
                reservation.setStatus(ReservationStatus.CANCELLED);

                Room room = findRoom(reservation.getRoomNumber());
                if (room != null) {
                    room.setAvailable(true);
                }

                storage.saveRooms(rooms);
                storage.saveReservations(reservations);
                return true;
            }
        }
        return false;
    }

    /**
     * Finds a single reservation by its ID, or null if not found.
     */
    public Reservation findReservation(String reservationId) {
        for (Reservation reservation : reservations) {
            if (reservation.getReservationId().equalsIgnoreCase(reservationId)) {
                return reservation;
            }
        }
        return null;
    }

    private String generateReservationId() {
        String id;
        do {
            id = "RES" + (1000 + random.nextInt(9000));
        } while (findReservation(id) != null);
        return id;
    }
}
