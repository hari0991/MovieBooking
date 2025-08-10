package com.example.MovieBokkingProject.controller;



import com.example.MovieBokkingProject.entity.*;
import com.example.MovieBokkingProject.repositery.*;
import com.example.MovieBokkingProject.service.EmailService;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;


import java.security.Principal;
import java.time.LocalDate;
import java.time.LocalTime;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PaymentControllerTest {

    @InjectMocks
    private PaymentController paymentController;

    @Mock
    private EmailService emailService;

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ShowRepository showRepository;

    @Mock
    private SeatRepository seatRepository;

    @Mock
    private Principal principal;

    @Mock
    private RedirectAttributes redirectAttributes;

    private User user;
    private Show show;

    private AutoCloseable mocks;

    @BeforeEach
    void setUp() {
        mocks = MockitoAnnotations.openMocks(this);

        user = new User();
        user.setName("John Doe");
        user.setEmail("john@example.com");

        Movie movie = new Movie();
        movie.setTitle("Inception");

        Theater theater = new Theater();
        theater.setName("Cineplex");

        show = new Show();
        show.setMovie(movie);
        show.setTheater(theater);
        show.setShowDate(LocalDate.of(2025, 8, 5));
        show.setShowTime(LocalTime.of(18, 30));
        show.setPrice(250.0);
    }
    @AfterEach
    void tearDown() throws Exception {
        mocks.close();
    }

    @Test
    void testProcessPayment_Success(){
        // Setup
        List<Long> seatIds = List.of(1L, 2L);
        String seatIdsStr = "[1, 2]";
        String seatNumbersStr = "A1,A2";
        double totalAmount = 500.0;

        Seat seat1 = new Seat();
        seat1.setId(1L);
        seat1.setSeatNumber("A1");

        Seat seat2 = new Seat();
        seat2.setId(2L);
        seat2.setSeatNumber("A2");

        when(principal.getName()).thenReturn(user.getEmail());
        when(userRepository.findByEmail(user.getEmail())).thenReturn(user);
        when(showRepository.findById(1L)).thenReturn(Optional.of(show));
        when(seatRepository.findAllById(seatIds)).thenReturn(List.of(seat1, seat2));

        // Act
        String view = paymentController.processPayment(
                1L, seatIdsStr, totalAmount, seatNumbersStr, principal, redirectAttributes
        );

        // Assert
        verify(bookingRepository).save(any(Booking.class));
        verify(emailService).sendBookingConfirmationWithQR(
                eq("john@example.com"),
                contains("Booking Confirmation"),
                contains("ticket QR"),
                any(byte[].class)
        );
        verify(redirectAttributes).addFlashAttribute(eq("message"), contains("Payment successful"));
        assertEquals("redirect:/user/my-bookings?success=true", view);
    }

    @Test
    void testProcessPayment_QRCodeFails_FallbackEmailSent(){
        // Same setup
        List<Long> seatIds = List.of(1L, 2L);
        String seatIdsStr = "[1, 2]";
        String seatNumbersStr = "A1,A2";
        double totalAmount = 500.0;

        Seat seat1 = new Seat();
        seat1.setId(1L);
        seat1.setSeatNumber("A1");

        Seat seat2 = new Seat();
        seat2.setId(2L);
        seat2.setSeatNumber("A2");

        when(principal.getName()).thenReturn(user.getEmail());
        when(userRepository.findByEmail(user.getEmail())).thenReturn(user);
        when(showRepository.findById(1L)).thenReturn(Optional.of(show));
        when(seatRepository.findAllById(seatIds)).thenReturn(List.of(seat1, seat2));

        // Force QR code failure
        doThrow(new RuntimeException("QR failed"))
                .when(emailService).sendBookingConfirmationWithQR(anyString(), anyString(), anyString(), any());

        // Act
        String view = paymentController.processPayment(
                1L, seatIdsStr, totalAmount, seatNumbersStr, principal, redirectAttributes
        );

        // Fallback email sent
        verify(emailService).sendBookingConfirmation(
                eq("john@example.com"),
                contains("Booking Confirmation"),
                contains("confirmed")
        );

        verify(redirectAttributes).addFlashAttribute(eq("message"), contains("Payment successful"));
        assertEquals("redirect:/user/my-bookings?success=true", view);
    }
}

