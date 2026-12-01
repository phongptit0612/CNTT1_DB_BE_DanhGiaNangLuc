package vn.rikkei.cinemabox;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import vn.rikkei.cinemabox.booking.BookingRepository;
import vn.rikkei.cinemabox.booking.BookingService;
import vn.rikkei.cinemabox.booking.CreateBookingRequest;
import vn.rikkei.cinemabox.booking.NotEnoughSeatsException;
import vn.rikkei.cinemabox.payment.PaymentFailedException;
import vn.rikkei.cinemabox.showtime.Showtime;
import vn.rikkei.cinemabox.showtime.ShowtimeRepository;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class BookingServiceTest {

    @Autowired
    private BookingService bookingService;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private ShowtimeRepository showtimeRepository;

    private ExecutorService executor;

    @AfterEach
    void closeExecutor() {
        if (executor != null) {
            executor.shutdownNow();
        }
    }

    @Test
    void paymentFailureRollsBackSeatsAndBooking() {
        Showtime before = showtimeRepository.findById(14L).orElseThrow();
        int seatsBefore = before.getAvailableSeats();
        long bookingsBefore = bookingRepository.count();

        assertThrows(PaymentFailedException.class,
                () -> bookingService.create(new CreateBookingRequest(2L, 14L, 5)));

        assertEquals(seatsBefore, showtimeRepository.findById(14L).orElseThrow().getAvailableSeats());
        assertEquals(bookingsBefore, bookingRepository.count());
    }

    @Test
    void concurrentBookingsCannotSellMoreSeatsThanAvailable() throws Exception {
        Showtime showtime = showtimeRepository.findById(7L).orElseThrow();
        showtime.setAvailableSeats(3);
        showtimeRepository.saveAndFlush(showtime);
        long bookingsBefore = bookingRepository.count();

        executor = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<Boolean>> results = new ArrayList<>();
        for (int i = 0; i < 2; i++) {
            results.add(executor.submit(() -> {
                ready.countDown();
                start.await();
                try {
                    bookingService.create(new CreateBookingRequest(2L, 7L, 3));
                    return true;
                } catch (NotEnoughSeatsException ex) {
                    return false;
                }
            }));
        }

        ready.await();
        start.countDown();
        long successfulBookings = 0;
        for (Future<Boolean> result : results) {
            if (result.get()) {
                successfulBookings++;
            }
        }

        assertEquals(1, successfulBookings);
        assertEquals(0, showtimeRepository.findById(7L).orElseThrow().getAvailableSeats());
        assertEquals(bookingsBefore + 1, bookingRepository.count());
    }
}
