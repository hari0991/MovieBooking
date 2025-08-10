package com.example.MovieBokkingProject.controller;

import com.example.MovieBokkingProject.entity.*;
import com.example.MovieBokkingProject.repositery.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BookingControllerTest {

    @InjectMocks
    private BookingController bookingController;

    @Mock
    private ShowRepository showRepository;

    @Mock
    private SeatRepository seatRepository;



    @Mock
    private UserRepository userRepository;

    @Mock
    private Principal principal;

    @Mock
    private RedirectAttributes redirectAttributes;

    @Mock
    private Model model;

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
    void testConfirmBooking_NoSeatsSelected() {
        String view = bookingController.confirmBooking(null, 1L, principal, redirectAttributes, model);
        verify(redirectAttributes).addFlashAttribute(eq("error"), eq("Please select at least one seat to proceed."));
        assertEquals("redirect:/user/index", view);
    }

    @Test
    void testConfirmBooking_UserNotFound() {
        when(principal.getName()).thenReturn("test@example.com");
        when(userRepository.findByEmail("test@example.com")).thenReturn(null);

        String view = bookingController.confirmBooking(List.of(1L, 2L), 1L, principal, redirectAttributes, model);
        verify(redirectAttributes).addFlashAttribute(eq("error"), eq("User not found."));
        assertEquals("redirect:/login", view);
    }

    @Test
    void testConfirmBooking_ShowNotFound() {
        User user = new User();
        when(principal.getName()).thenReturn("user@example.com");
        when(userRepository.findByEmail("user@example.com")).thenReturn(user);
        when(showRepository.findById(1L)).thenReturn(Optional.empty());

        String view = bookingController.confirmBooking(List.of(1L, 2L), 1L, principal, redirectAttributes, model);
        verify(redirectAttributes).addFlashAttribute(eq("error"), eq("Show not found."));
        assertEquals("redirect:/user/index", view);
    }

    @Test
    void testConfirmBooking_SeatsNotFound() {
        User user = new User();
        Show show = new Show();
        show.setPrice(200.0);

        when(principal.getName()).thenReturn("user@example.com");
        when(userRepository.findByEmail("user@example.com")).thenReturn(user);
        when(showRepository.findById(1L)).thenReturn(Optional.of(show));
        when(seatRepository.findAllById(List.of(1L, 2L))).thenReturn(Collections.emptyList());

        String view = bookingController.confirmBooking(List.of(1L, 2L), 1L, principal, redirectAttributes, model);
        verify(redirectAttributes).addFlashAttribute(eq("error"), eq("Selected seats not available."));
        assertEquals("redirect:/user/index", view);
    }

    @Test
    void testConfirmBooking_Success() {
        User user = new User();
        user.setName("Test User");

        Show show = new Show();
        show.setId(1L);
        show.setPrice(250.0);

        Seat seat1 = new Seat();
        seat1.setId(1L);
        seat1.setSeatNumber("A1");

        Seat seat2 = new Seat();
        seat2.setId(2L);
        seat2.setSeatNumber("A2");

        List<Seat> selectedSeats = List.of(seat1, seat2);
        List<Long> seatIds = List.of(1L, 2L);

        when(principal.getName()).thenReturn("user@example.com");
        when(userRepository.findByEmail("user@example.com")).thenReturn(user);
        when(showRepository.findById(1L)).thenReturn(Optional.of(show));
        when(seatRepository.findAllById(seatIds)).thenReturn(selectedSeats);

        String view = bookingController.confirmBooking(seatIds, 1L, principal, redirectAttributes, model);

        verify(model).addAttribute("user", user);
        verify(model).addAttribute("show", show);
        verify(model).addAttribute("seatNumbers", List.of("A1", "A2"));
        verify(model).addAttribute("seatIds", seatIds);
        verify(model).addAttribute("totalAmount", 500.0);

        assertEquals("user/payment", view);
    }
}
