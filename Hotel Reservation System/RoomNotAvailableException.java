/**
 * Thrown when a booking is attempted on a room that is not available.
 */
public class RoomNotAvailableException extends Exception {
    public RoomNotAvailableException(String message) {
        super(message);
    }
}
