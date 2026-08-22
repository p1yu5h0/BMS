package models;

import enums.BookingStatus;
import enums.PaymentType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@AllArgsConstructor
@Getter
@Setter
public class Booking {
    private final String bookingId;
    private final String userId;
    private String showId;
    private final List<String> seatIds;
    private BookingStatus bookingStatus;
    private PaymentType paymentType;
    private double amount;


}
