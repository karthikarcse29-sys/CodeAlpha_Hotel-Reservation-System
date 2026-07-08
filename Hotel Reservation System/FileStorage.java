import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles reading and writing Room and Reservation data to plain text
 * CSV files on disk. This gives the project persistent storage without
 * needing an external database.
 */
public class FileStorage {
    private static final String ROOMS_FILE = "rooms.txt";
    private static final String RESERVATIONS_FILE = "reservations.txt";

    /**
     * Loads all rooms from rooms.txt. If the file does not exist,
     * returns an empty list (caller can then initialize default rooms).
     */
    public List<Room> loadRooms() {
        List<Room> rooms = new ArrayList<>();
        File file = new File(ROOMS_FILE);

        if (!file.exists()) {
            return rooms;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    rooms.add(Room.fromCsv(line));
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading rooms file: " + e.getMessage());
        }

        return rooms;
    }

    /**
     * Overwrites rooms.txt with the current in-memory list of rooms.
     */
    public void saveRooms(List<Room> rooms) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(ROOMS_FILE))) {
            for (Room room : rooms) {
                writer.write(room.toCsv());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving rooms file: " + e.getMessage());
        }
    }

    /**
     * Loads all reservations from reservations.txt. Returns an empty
     * list if the file does not yet exist.
     */
    public List<Reservation> loadReservations() {
        List<Reservation> reservations = new ArrayList<>();
        File file = new File(RESERVATIONS_FILE);

        if (!file.exists()) {
            return reservations;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    reservations.add(Reservation.fromCsv(line));
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading reservations file: " + e.getMessage());
        }

        return reservations;
    }

    /**
     * Overwrites reservations.txt with the current in-memory list of reservations.
     */
    public void saveReservations(List<Reservation> reservations) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(RESERVATIONS_FILE))) {
            for (Reservation reservation : reservations) {
                writer.write(reservation.toCsv());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving reservations file: " + e.getMessage());
        }
    }
}
