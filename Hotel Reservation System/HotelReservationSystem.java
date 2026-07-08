import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

/**
 * HOTEL RESERVATION SYSTEM
 * ------------------------
 * Console-based Java application demonstrating:
 *  - OOP design (Room, Reservation, Hotel, PaymentSimulator, FileStorage)
 *  - Room categorization (Standard, Deluxe, Suite)
 *  - Search, book, and cancel reservations
 *  - Payment simulation
 *  - Booking details view
 *  - Persistent storage via File I/O (rooms.txt, reservations.txt)
 */
public class HotelReservationSystem {

    private static final Scanner scanner = new Scanner(System.in);
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final Hotel hotel = new Hotel();
    private static final PaymentSimulator paymentSimulator = new PaymentSimulator();

    public static void main(String[] args) {
        System.out.println("=================================================");
        System.out.println("        WELCOME TO GRAND JAVA HOTEL");
        System.out.println("=================================================");

        boolean running = true;
        while (running) {
            printMenu();
            int choice = readIntInput("Enter your choice: ");

            switch (choice) {
                case 1 -> viewAllRooms();
                case 2 -> searchAvailableRooms();
                case 3 -> bookRoom();
                case 4 -> cancelReservation();
                case 5 -> viewBookingDetails();
                case 6 -> viewAllReservations();
                case 7 -> {
                    System.out.println("\nThank you for using Grand Java Hotel. Goodbye!");
                    running = false;
                }
                default -> System.out.println("\nInvalid choice. Please select a number between 1 and 7.");
            }
        }
        scanner.close();
    }

    private static void printMenu() {
        System.out.println("\n-------------------- MAIN MENU --------------------");
        System.out.println("1. View All Rooms");
        System.out.println("2. Search Available Rooms (by category)");
        System.out.println("3. Book a Room");
        System.out.println("4. Cancel a Reservation");
        System.out.println("5. View Booking Details (by Reservation ID)");
        System.out.println("6. View All Reservations");
        System.out.println("7. Exit");
        System.out.println("-----------------------------------------------------");
    }

    // ---------- Menu option 1 ----------
    private static void viewAllRooms() {
        List<Room> rooms = hotel.getAllRooms();
        System.out.println("\n================ ALL ROOMS ================");
        for (Room room : rooms) {
            System.out.println(room);
        }
        System.out.println("=============================================");
    }

    // ---------- Menu option 2 ----------
    private static void searchAvailableRooms() {
        System.out.println("\nCategories: STANDARD, DELUXE, SUITE (leave blank for all)");
        System.out.print("Enter category to filter by: ");
        String input = scanner.nextLine().trim();

        RoomCategory category = null;
        if (!input.isEmpty()) {
            category = RoomCategory.fromString(input);
            if (category == null) {
                System.out.println("Unrecognized category. Showing all available rooms instead.");
            }
        }

        List<Room> available = hotel.searchAvailableRooms(category);

        System.out.println("\n============ AVAILABLE ROOMS ============");
        if (available.isEmpty()) {
            System.out.println("No available rooms match your search.");
        } else {
            for (Room room : available) {
                System.out.println(room);
            }
        }
        System.out.println("============================================");
    }

    // ---------- Menu option 3 ----------
    private static void bookRoom() {
        System.out.println("\n--------- BOOK A ROOM ---------");

        List<Room> available = hotel.searchAvailableRooms(null);
        if (available.isEmpty()) {
            System.out.println("Sorry, there are no available rooms at the moment.");
            return;
        }

        System.out.println("Available rooms:");
        for (Room room : available) {
            System.out.println(room);
        }

        int roomNumber = readIntInput("\nEnter the room number you want to book: ");

        System.out.print("Enter guest name: ");
        String guestName = scanner.nextLine().trim();
        while (guestName.isEmpty()) {
            System.out.print("Name cannot be empty. Enter guest name: ");
            guestName = scanner.nextLine().trim();
        }

        LocalDate checkIn = readDateInput("Enter check-in date (yyyy-MM-dd): ");
        LocalDate checkOut = readDateInput("Enter check-out date (yyyy-MM-dd): ");

        Room selectedRoom = null;
        for (Room room : available) {
            if (room.getRoomNumber() == roomNumber) {
                selectedRoom = room;
                break;
            }
        }

        if (selectedRoom == null) {
            System.out.println("That room number is not available. Booking cancelled.");
            return;
        }

        if (!checkOut.isAfter(checkIn)) {
            System.out.println("Check-out date must be after check-in date. Booking cancelled.");
            return;
        }

        long nights = java.time.temporal.ChronoUnit.DAYS.between(checkIn, checkOut);
        double totalAmount = nights * selectedRoom.getPricePerNight();

        System.out.printf("%nRoom %d (%s) x %d night(s) = Rs.%.2f%n",
                selectedRoom.getRoomNumber(), selectedRoom.getCategory(), nights, totalAmount);

        // ---- Payment Simulation ----
        System.out.print("Enter card number for payment simulation (e.g. 4111 1111 1111 1111): ");
        String cardNumber = scanner.nextLine().trim();

        String transactionId = paymentSimulator.processPayment(totalAmount, cardNumber);
        if (transactionId == null) {
            System.out.println("Booking cancelled because payment was not successful.");
            return;
        }

        try {
            Reservation reservation = hotel.bookRoom(roomNumber, guestName, checkIn, checkOut, transactionId);
            System.out.println("\nBooking confirmed!");
            System.out.println("-------------------------------------------");
            System.out.println(reservation);
            System.out.println("-------------------------------------------");
        } catch (RoomNotAvailableException e) {
            System.out.println("Booking failed: " + e.getMessage());
        }
    }

    // ---------- Menu option 4 ----------
    private static void cancelReservation() {
        System.out.print("\nEnter Reservation ID to cancel: ");
        String reservationId = scanner.nextLine().trim();

        boolean cancelled = hotel.cancelReservation(reservationId);
        if (cancelled) {
            System.out.println("Reservation " + reservationId + " has been cancelled. The room is now available.");
        } else {
            System.out.println("Could not cancel: reservation not found, or already cancelled.");
        }
    }

    // ---------- Menu option 5 ----------
    private static void viewBookingDetails() {
        System.out.print("\nEnter Reservation ID: ");
        String reservationId = scanner.nextLine().trim();

        Reservation reservation = hotel.findReservation(reservationId);
        if (reservation == null) {
            System.out.println("No reservation found with ID: " + reservationId);
        } else {
            System.out.println("\n--------- BOOKING DETAILS ---------");
            System.out.println(reservation);
            System.out.println("------------------------------------");
        }
    }

    // ---------- Menu option 6 ----------
    private static void viewAllReservations() {
        List<Reservation> reservations = hotel.getAllReservations();

        System.out.println("\n=========================== ALL RESERVATIONS ===========================");
        if (reservations.isEmpty()) {
            System.out.println("No reservations have been made yet.");
        } else {
            System.out.printf("%-8s %-15s %-6s %-10s %-12s %-12s %-10s %-10s%n",
                    "ID", "Guest", "Room", "Category", "Check-In", "Check-Out", "Amount", "Status");
            System.out.println("--------------------------------------------------------------------------------------");
            for (Reservation r : reservations) {
                System.out.printf("%-8s %-15s %-6d %-10s %-12s %-12s Rs.%-7.2f %-10s%n",
                        r.getReservationId(), r.getGuestName(), r.getRoomNumber(), r.getCategory(),
                        r.getCheckIn(), r.getCheckOut(), r.getTotalAmount(), r.getStatus());
            }
        }
        System.out.println("==========================================================================");
    }

    // ---------- Input helpers ----------
    private static int readIntInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a whole number.");
            }
        }
    }

    private static LocalDate readDateInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return LocalDate.parse(scanner.nextLine().trim(), DATE_FORMAT);
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date format. Please use yyyy-MM-dd (e.g. 2026-07-20).");
            }
        }
    }
}
