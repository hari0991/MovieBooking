package com.example.MovieBokkingProject.repositery;

import com.example.MovieBokkingProject.entity.Booking;
import com.example.MovieBokkingProject.entity.Payment;
import com.example.MovieBokkingProject.entity.Show;
import com.example.MovieBokkingProject.entity.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;

class PaymentRepositoryTest {

    @Mock
    private PaymentRepository paymentRepository;

    private Booking testBooking;
    private AutoCloseable closeable;

    @BeforeEach
    void setUp() {
        closeable = MockitoAnnotations.openMocks(this);

        // Create sample user
        User user = new User();
        user.setId(1L);
        user.setEmail("testuser@example.com");
        user.setPassword("password");

        // Create sample show
        Show show = new Show();
        show.setId(1L);
        show.setShowDateTime(LocalDateTime.now().plusDays(1));
        show.setPrice(100);

        // Create booking
        testBooking = new Booking();
        testBooking.setId(1L);
        testBooking.setUser(user);
        testBooking.setShow(show);

        // Create payment (now local variable ✅)
        Payment testPayment = new Payment();
        testPayment.setId(1L);
        testPayment.setAmount(200.0);
        testPayment.setPaymentMethod("Card");
        testPayment.setPaymentDate(LocalDateTime.now());
        testPayment.setBooking(testBooking);

        // Mock repository behavior
        when(paymentRepository.findByBookingId(testBooking.getId())).thenReturn(testPayment);
    }

    @AfterEach
    void tearDown() throws Exception {
        closeable.close();
    }

    @Test
    void testFindByBookingId() {
        Payment foundPayment = paymentRepository.findByBookingId(testBooking.getId());

        assertNotNull(foundPayment);
        assertEquals(200.0, foundPayment.getAmount());
        assertEquals("Card", foundPayment.getPaymentMethod());
        assertEquals(testBooking.getId(), foundPayment.getBooking().getId());
    }
}