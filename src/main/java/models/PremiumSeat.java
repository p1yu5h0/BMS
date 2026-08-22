package models;

import enums.SeatType;

public class PremiumSeat extends Seat {

    public PremiumSeat(String id, double price) {
        super(id, price);
    }

    @Override
    public SeatType getSeatType() {
        return SeatType.PREMIUM;
    }
}
