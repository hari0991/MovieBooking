package com.example.MovieBokkingProject.controller;



import com.example.MovieBokkingProject.entity.*;
import com.example.MovieBokkingProject.repositery.*;
import com.example.MovieBokkingProject.service.BookingService;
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

class UserControllerTest {

    @InjectMocks
    private UserController userController;

    @Mock private MovieRepository movieRepo;
    @Mock private ShowRepository showRepo;

    @Mock private SeatRepository seatRepo;
    @Mock private UserRepository userRepo;
    @Mock private TheaterRepository theaterRepo;
    @Mock private BookingService bookingService;

    @Mock private Principal principal;
    @Mock private Model model;
    @Mock private RedirectAttributes redirectAttributes;

    private AutoCloseable mocks;

    @BeforeEach
    void setup() {
        mocks = MockitoAnnotations.openMocks(this);
    }

    @AfterEach
    void tearDown() throws Exception {
        mocks.close();
    }

    @Test
    void testBrowseMovies_NoQuery() {
        List<Show> shows = List.of(mock(Show.class));
        List<Movie> movies = List.of(mock(Movie.class));
        List<String> genres = List.of("Action", "Drama");
        List<Theater> theaters = List.of(mock(Theater.class));

        when(showRepo.findAll()).thenReturn(shows);
        when(movieRepo.findDistinctGenres()).thenReturn(genres);
        when(theaterRepo.findAll()).thenReturn(theaters);
        when(shows.get(0).getMovie()).thenReturn(movies.get(0));

        String view = userController.browseMovies(null, model);

        verify(model).addAttribute("movies", movies);
        verify(model).addAttribute("genres", genres);
        verify(model).addAttribute("theaters", theaters);
        assertEquals("user/index", view);
    }

    @Test
    void testMovieDetails_Found() {
        Movie movie = new Movie();
        movie.setId(1L);
        List<Show> shows = List.of(new Show());

        when(movieRepo.findById(1L)).thenReturn(Optional.of(movie));
        when(showRepo.findByMovie(movie)).thenReturn(shows);

        String view = userController.movieDetails(1L, model);

        verify(model).addAttribute("movie", movie);
        verify(model).addAttribute("shows", shows);
        assertEquals("user/movie-details", view);
    }

    @Test
    void testMovieDetails_NotFound() {
        when(movieRepo.findById(999L)).thenReturn(Optional.empty());

        String view = userController.movieDetails(999L, model);
        assertEquals("redirect:/user/index", view);
    }

    @Test
    void testSeatSelection() {
        Show show = new Show();
        List<Seat> seats = List.of(new Seat());

        when(showRepo.findById(1L)).thenReturn(Optional.of(show));
        when(seatRepo.findByShowId(1L)).thenReturn(seats);

        String view = userController.selectSeats(1L, model);

        verify(model).addAttribute("show", show);
        verify(model).addAttribute("seats", seats);
        assertEquals("user/seat-selection", view);
    }

    @Test
    void testViewMyBookings() {
        List<Booking> bookings = List.of(new Booking());

        when(principal.getName()).thenReturn("john@example.com");
        when(bookingService.getBookingsByEmail("john@example.com")).thenReturn(bookings);

        String view = userController.viewMyBookings(principal, model);

        verify(model).addAttribute("bookings", bookings);
        assertEquals("user/my-bookings", view);
    }

    @Test
    void testUserProfile() {
        User user = new User();
        user.setEmail("john@example.com");

        when(principal.getName()).thenReturn("john@example.com");
        when(userRepo.findByEmail("john@example.com")).thenReturn(user);

        String view = userController.userProfile(principal, model);

        verify(model).addAttribute("user", user);
        assertEquals("user/profile", view);
    }

    @Test
    void testUpdateUserProfile() {
        User existingUser = new User();
        existingUser.setEmail("john@example.com");

        User updatedUser = new User();
        updatedUser.setName("New Name");
        updatedUser.setPhone("1234567890");
        updatedUser.setAddress("New Address");

        when(principal.getName()).thenReturn("john@example.com");
        when(userRepo.findByEmail("john@example.com")).thenReturn(existingUser);

        String view = userController.updateUserProfile(updatedUser, principal, redirectAttributes);

        assertEquals("New Name", existingUser.getName());
        assertEquals("1234567890", existingUser.getPhone());
        assertEquals("New Address", existingUser.getAddress());

        verify(userRepo).save(existingUser);
        verify(redirectAttributes).addFlashAttribute("success", "Profile updated successfully.");
        assertEquals("redirect:/user/profile", view);
    }
}
