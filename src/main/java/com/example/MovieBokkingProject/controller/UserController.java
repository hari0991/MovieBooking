package com.example.MovieBokkingProject.controller;

import com.example.MovieBokkingProject.entity.*;
import com.example.MovieBokkingProject.repositery.*;
import com.example.MovieBokkingProject.service.BookingService;
import jakarta.servlet.http.HttpSession;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/user")
@PreAuthorize("hasRole('USER')")
public class UserController {

    @Autowired
    private MovieRepository movieRepo;

    @Autowired
    private ShowRepository showRepo;

    @Autowired
    private BookingService bookingService;


    @Autowired
    private BookingRepository bookingRepo;

    @Autowired
    private SeatRepository seatRepo;

    @Autowired
    private UserRepository userRepo;
    @Autowired
    private TheaterRepository theaterRepo;

    @GetMapping("/index")
    public String browseMovies(@RequestParam(required = false) String query, Model model) {
        List<Show> shows;

        if (query != null && !query.trim().isEmpty()) {
            String lowerQuery = query.toLowerCase().trim();
            LocalDate parsedDate = null;

            try {
                parsedDate = LocalDate.parse(lowerQuery);
            } catch (Exception ignored) {}

            if (parsedDate != null) {
                shows = showRepo.findByShowDate(parsedDate);
            } else {
                shows = showRepo.findByGenreOrTheater(lowerQuery);
            }
        } else {
            shows = showRepo.findAll();
        }

        // ✅ Get distinct movies from shows
        List<Movie> movies = shows.stream()
                .map(Show::getMovie)
                .distinct()
                .toList();

        List<String> genres = movieRepo.findDistinctGenres();
        List<Theater> theaters = theaterRepo.findAll();

        model.addAttribute("movies", movies);
        model.addAttribute("genres", genres);
        model.addAttribute("theaters", theaters);

        return "user/index";
    }


    @GetMapping("/movie-details/{id}")
    public String movieDetails(@PathVariable Long id, Model model) {
        Optional<Movie> movieOptional = movieRepo.findById(id);
        if (movieOptional.isPresent()) {
            Movie movie = movieOptional.get();
            model.addAttribute("movie", movie);

            List<Show> shows = showRepo.findByMovie(movie);
            model.addAttribute("shows", shows);

            return "user/movie-details";
        } else {
            return "redirect:/user/index";
        }
    }
    @GetMapping("/seat-selection/{showId}")
    public String selectSeats(@PathVariable Long showId, Model model) {
        Show show = showRepo.findById(showId).orElse(null);
        List<Seat> seats = seatRepo.findByShowId(showId);

        model.addAttribute("show", show);
        model.addAttribute("seats", seats);
        return "user/seat-selection"; // your Thymeleaf page
    }
    @GetMapping("/my-bookings")
    public String viewMyBookings(Principal principal, Model model) {
        String email = principal.getName(); // assuming email is the unique identifier
        List<Booking> bookings = bookingService.getBookingsByEmail(email);
        model.addAttribute("bookings", bookings);
        return "user/my-bookings";
    }
    @GetMapping("/profile")
    public String userProfile(Principal principal, Model model) {
        String email = principal.getName();
        User user = userRepo.findByEmail(email);
        model.addAttribute("user", user);
        return "user/profile";
    }

    @PostMapping("/profile")
    @Transactional
    public String updateUserProfile(@ModelAttribute("user") User updatedUser,
                                    Principal principal,
                                    RedirectAttributes redirectAttributes) {
        String email = principal.getName();
        User existingUser = userRepo.findByEmail(email);

        // Only update editable fields
        existingUser.setName(updatedUser.getName());
        existingUser.setPhone(updatedUser.getPhone());
        existingUser.setAddress(updatedUser.getAddress());

        userRepo.save(existingUser);
        redirectAttributes.addFlashAttribute("success", "Profile updated successfully.");
        return "redirect:/user/profile";
    }



}
