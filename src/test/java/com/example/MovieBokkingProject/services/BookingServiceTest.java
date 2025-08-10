package com.example.MovieBokkingProject.services;

import com.example.MovieBokkingProject.entity.Booking;
import com.example.MovieBokkingProject.repositery.BookingRepository;
import com.example.MovieBokkingProject.service.BookingService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class BookingServiceTest {

    @Mock
    private BookingRepository bookingRepository;

    @InjectMocks
    private BookingService bookingService;

    private AutoCloseable mocks;

    @BeforeEach
    void setUp() {
        mocks = MockitoAnnotations.openMocks(this);
    }

    @AfterEach
    void tearDown() throws Exception {
        mocks.close();
    }


    @Test
    void testGetBookingsByEmail() {
        // Arrange
        String email = "test@example.com";
        Booking booking1 = new Booking();
        Booking booking2 = new Booking();
        List<Booking> bookings = Arrays.asList(booking1, booking2);

        when(bookingRepository.findByUserEmail(email)).thenReturn(bookings);

        // Act
        List<Booking> result = bookingService.getBookingsByEmail(email);

        // Assert
        assertEquals(2, result.size());
        verify(bookingRepository, times(1)).findByUserEmail(email);
    }
}

