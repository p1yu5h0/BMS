package service;

import enums.BookingStatus;
import enums.PaymentType;
import factory.PaymentStrategyFactory;
import lombok.AllArgsConstructor;
import models.Booking;
import models.Seat;
import models.Show;
import repository.BookingRepository;
import strategy.lock.LockProvider;
import strategy.payment.PaymentStrategy;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@AllArgsConstructor
public class BookingService {
    private final LockProvider lockProvider;
    private final BookingRepository bookingRepository;

    private static final long TTL = 5000L;

    public Booking createBooking(String userId, Show show, List<String> seatIds){
        List<String> lockedSeats = new ArrayList<>();

        for(String seatId : seatIds){
            String key = show.getId() + "+" + seatId;
            if(!lockProvider.tryLock(key, userId, TTL)){
                // Rollback: Unlock the seats we successfully locked in this loop
                //either all seats locked or none of the seats are locked
                for (String lockedSeatId : lockedSeats) {
                    lockProvider.unlock(show.getId() + "+" + lockedSeatId);
                }
                throw new RuntimeException("Failed to acquire lock for booking " + key);
            }
            lockedSeats.add(seatId);
        }
        double totalPrice = 0;
        for(Seat seat : show.getSeats()){
            if(seatIds.contains(seat.getId())){
                totalPrice += seat.getPrice();
            }
        }

        Booking booking = new Booking(
                UUID.randomUUID().toString(),
                userId,
                show.getId(),
                seatIds,
                BookingStatus.CREATED,
                null,
                totalPrice
        );
        bookingRepository.save(booking);
        System.out.println("Booking created with booking id: " + booking.getBookingId());
        return booking;
    }

    public void confirmBooking(Booking booking, PaymentType paymentType){
        if(!booking.getBookingStatus().equals(BookingStatus.CREATED)){
            throw new RuntimeException("Booking status is not in valid state for conformation");
        }
        for(String seatId : booking.getSeatIds()) {
            String key =  booking.getShowId() + "+" + seatId;
            if(!lockProvider.isLockValid(key) || !lockProvider.isLockedBy(key, booking.getUserId())){
                throw new RuntimeException("Seat is not avaiable for booking: " + key);
            }
        }
        booking.setPaymentType(paymentType);
        PaymentStrategy paymentStrategy = PaymentStrategyFactory.getPaymentStrategy(paymentType);
        paymentStrategy.pay(booking);

        for (String seatId : booking.getSeatIds()) {
            String key = booking.getShowId() + "+" + seatId;
            lockProvider.unlock(key);
        }

        booking.setBookingStatus(BookingStatus.CONFIRMED);
        System.out.println("Booking confirmed with booking id: " + booking.getBookingId());
    }
}
