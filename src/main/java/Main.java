import enums.PaymentType;
import models.*;
import repository.*;
import service.*;
import strategy.lock.InMemoryLockProvider;

import java.util.*;
import java.util.concurrent.CountDownLatch;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        // --- 1. SETUP & DEPENDENCY INJECTION ---
        MovieRepository movieRepo = new MovieRepository();
        TheatreRepository theatreRepo = new TheatreRepository();
        ShowRepository showRepo = new ShowRepository();
        BookingRepository bookingRepo = new BookingRepository();
        InMemoryLockProvider lockProvider = new InMemoryLockProvider();

        MovieService movieService = new MovieService(movieRepo);
        ShowService showService = new ShowService(showRepo, theatreRepo, movieRepo);
        BookingService bookingService = new BookingService(lockProvider, bookingRepo);

        // --- 2. SEED DATA ---
        Map<String, Seat> seats = new HashMap<>();
        seats.put("S1", new RegularSeat("S1", 150.0));
        seats.put("S2", new RegularSeat("S2", 150.0));
        seats.put("S3", new RegularSeat("S3", 150.0));
        seats.put("S4", new RegularSeat("S4", 150.0));
        seats.put("S5", new RegularSeat("S5", 150.0));
        seats.put("S6", new PremiumSeat("S6", 300.0));
        seats.put("S7", new PremiumSeat("S7", 300.0));

        Screen screen1 = new Screen("Screen-1", seats);
        Theatre theatre1 = new Theatre("T1", "PVR Cinemas");
        theatre1.getScreens().put(screen1.getId(), screen1);

        Movie movie1 = movieService.createMovie("M1", "Interstellar", 160);
        Show show1 = showService.createShow("SHOW1", movie1, new Date(), new Date(System.currentTimeMillis() + 7200000), theatre1, screen1);

        System.out.println("=== SYSTEM INITIALIZED IN Switch ===\n");

        // ---------------------------------------------------------
        // SCENARIO 1: Search shows for the movies
        // ---------------------------------------------------------
        System.out.println("=== SCENARIO 1: Search Shows ===");
        List<Show> searchResults = showService.getAllShowsByMovieTitle("Interstellar");
        System.out.println("Found " + searchResults.size() + " show(s) for Interstellar.");
        System.out.println("Show ID: " + searchResults.get(0).getId() + " at " + searchResults.get(0).getTheatre().getTheatreName() + "\n");

        // ---------------------------------------------------------
        // SCENARIO 2: 1 user books the seats
        // ---------------------------------------------------------
        System.out.println("=== SCENARIO 2: Single User Booking ===");
        Booking booking1 = bookingService.createBooking("User1", show1, Arrays.asList("S1", "S2"));
        bookingService.confirmBooking(booking1, PaymentType.CARD);
        System.out.println();

        // ---------------------------------------------------------
        // SCENARIO 3: 2 users simultaneously book the seats (Clash)
        // ---------------------------------------------------------
        System.out.println("=== SCENARIO 3: Concurrent Booking Clash ===");
        // User 2 wants S3, S4. User 3 wants S4, S5. (S4 is the overlap)
        CountDownLatch latch = new CountDownLatch(2);

        Runnable task1 = () -> {
            try {
                Booking b2 = bookingService.createBooking("User2", show1, Arrays.asList("S3", "S4"));
                System.out.println("SUCCESS: User2 locked seats S3, S4");
            } catch (Exception e) {
                System.out.println("FAILED: User2 booking rejected -> " + e.getMessage());
            } finally {
                latch.countDown();
            }
        };

        Runnable task2 = () -> {
            try {
                Booking b3 = bookingService.createBooking("User3", show1, Arrays.asList("S4", "S5"));
                System.out.println("SUCCESS: User3 locked seats S4, S5");
            } catch (Exception e) {
                System.out.println("FAILED: User3 booking rejected -> " + e.getMessage());
            } finally {
                latch.countDown();
            }
        };

        Thread t1 = new Thread(task1);
        Thread t2 = new Thread(task2);

        t1.start();
        t2.start();
        latch.await(); // Wait for both threads to finish
        System.out.println();

        // ---------------------------------------------------------
        // SCENARIO 4: Booking expires after TTL, someone else takes it
        // ---------------------------------------------------------
        System.out.println("=== SCENARIO 4: TTL Expiry & Lock Steal ===");

        // User 4 locks seats but goes to get a coffee
        Booking booking4 = bookingService.createBooking("User4", show1, Arrays.asList("S6", "S7"));
        System.out.println("User4 has locked S6, S7. Waiting 6 seconds for TTL to expire...");

        // Simulate TTL expiry (Wait 6 seconds. TTL in BookingService is 5000ms)
        Thread.sleep(6000);

        // User 5 comes in and steals the expired lock
        Booking booking5 = bookingService.createBooking("User5", show1, Arrays.asList("S6", "S7"));
        System.out.println("User5 successfully locked S6, S7 after User4's lock naturally expired.");

        System.out.println("\nUser4 returns with coffee and attempts to pay...");
        try {
            bookingService.confirmBooking(booking4, PaymentType.UPI);
        } catch (Exception e) {
            System.out.println("EXPECTED FAILURE: User4 payment rejected -> " + e.getMessage());
        }

        System.out.println("\nUser5 proceeds to checkout...");
        bookingService.confirmBooking(booking5, PaymentType.CARD);
    }
}