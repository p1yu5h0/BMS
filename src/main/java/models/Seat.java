package models;

import enums.SeatType;
import lombok.Getter;

@Getter
public abstract class Seat {
    private String id;
    private double price;

    public Seat(String id, double price) {
        this.id = id;
        this.price = price;
    }
    public abstract SeatType getSeatType();
}
