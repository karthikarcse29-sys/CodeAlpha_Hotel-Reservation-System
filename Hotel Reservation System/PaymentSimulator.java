import java.util.Random;

/**
 * Simulates a payment gateway. No real transaction takes place —
 * this exists purely to demonstrate a "payment simulation" step
 * in the booking workflow, as required by the project brief.
 */
public class PaymentSimulator {
    private final Random random = new Random();

    /**
     * Simulates processing a payment for the given amount.
     * Returns a generated transaction ID on success, or null on
     * simulated failure.
     */
    public String processPayment(double amount, String cardNumber) {
        System.out.println("\nProcessing payment of Rs." + String.format("%.2f", amount) + " ...");

        // Simulate a brief processing delay
        try {
            Thread.sleep(400);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        if (amount <= 0) {
            System.out.println("Payment failed: invalid amount.");
            return null;
        }

        if (cardNumber == null || cardNumber.replaceAll("\\s", "").length() < 12) {
            System.out.println("Payment failed: invalid card number.");
            return null;
        }

        // Simulated success rate of 95% to make the flow feel realistic
        boolean success = random.nextInt(100) < 95;

        if (!success) {
            System.out.println("Payment declined by simulated gateway. Please try again.");
            return null;
        }

        String transactionId = "TXN" + (100000 + random.nextInt(900000));
        System.out.println("Payment successful! Transaction ID: " + transactionId);
        return transactionId;
    }

    /**
     * Masks a card number for display purposes, e.g. **** **** **** 1234
     */
    public String maskCard(String cardNumber) {
        String digitsOnly = cardNumber.replaceAll("\\s", "");
        if (digitsOnly.length() < 4) {
            return "****";
        }
        String lastFour = digitsOnly.substring(digitsOnly.length() - 4);
        return "**** **** **** " + lastFour;
    }
}
