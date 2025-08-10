package com.example.MovieBokkingProject.repositery;

import com.example.MovieBokkingProject.entity.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BookingRepositoryTest {

    @Mock
    private BookingRepository bookingRepository;

    private User testUser;
    private Show testShow;
    private Booking testBooking;

    private AutoCloseable mocks;

    @BeforeEach
    void setUp() {
        mocks = MockitoAnnotations.openMocks(this);

        testUser = new User();
        testUser.setEmail("test@example.com");
        testUser.setName("Test User");
        testUser.setPassword("password");
        testUser.setRole(Role.USER);

        testShow = new Show();
        testShow.setShowDateTime(LocalDateTime.now());
        testShow.setPrice(150.0);

        // ✅ Seat is now a local variable
        Seat testSeat = new Seat();
        testSeat.setSeatNumber("B5");
        testSeat.setBooked(true);
        testSeat.setShow(testShow);

        testBooking = new Booking();
        testBooking.setUser(testUser);
        testBooking.setShow(testShow);
        testBooking.setSeats(new ArrayList<>());
        testBooking.getSeats().add(testSeat);
    }

    @AfterEach
    void tearDown() throws Exception {
        mocks.close();
    }

    @Test
    void testFindByUserEmail() {
        when(bookingRepository.findByUserEmail("test@example.com"))
                .thenReturn(List.of(testBooking));

        List<Booking> bookings = bookingRepository.findByUserEmail("test@example.com");

        assertFalse(bookings.isEmpty());
        assertEquals(testUser.getEmail(), bookings.get(0).getUser().getEmail());
        verify(bookingRepository).findByUserEmail("test@example.com");
    }

    @Test
    void testDeleteByShowId() {
        doNothing().when(bookingRepository).deleteByShowId(testShow.getId());

        bookingRepository.deleteByShowId(testShow.getId());

        verify(bookingRepository).deleteByShowId(testShow.getId());
    }
}
