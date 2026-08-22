package strategy.payment;

import models.Booking;

public class CardPaymentStrategy implements PaymentStrategy {
    @Override
    public boolean pay(Booking booking) {
        System.out.println("Paid " + booking.getAmount() + "for the transaction with CARD for booking id: " + booking.getBookingId());
        return true;
    }
}
