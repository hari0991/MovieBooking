package com.example.MovieBokkingProject.controller;

import com.example.MovieBokkingProject.entity.*;
import com.example.MovieBokkingProject.repositery.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;


@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    @Autowired
    private MovieRepository movieRepo;
    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private ShowRepository showRepo;
    @Autowired
    private TheaterRepository theaterRepo;
    @Autowired
    private SeatRepository seatRepo;

    @GetMapping("/dashboard")
    public String dashboard() {
        return "admin/dashboard";
    }

    @GetMapping("/manage-movies")
    public String hello(Model model) {
        model.addAttribute("movies", movieRepo.findAll());
        return "admin/manage-movies";
    }

    @GetMapping("/movies/add")
    public String showAddMovieForm(Model model) {
        model.addAttribute("movie", new Movie());
        return "admin/add-movie";
    }
    @PostMapping("/movies/save")
        public String saveMovie(@RequestParam("title") String title,
                                @RequestParam("description") String description,
                                @RequestParam("genre") String genre,
                                @RequestParam("duration") int duration,
                                @RequestParam("imageFile") MultipartFile imageFile) throws IOException {

            Movie movie = new Movie();
            movie.setTitle(title);
            movie.setDescription(description);
            movie.setGenre(genre);
            movie.setDuration(duration);
            movie.setImage(imageFile.getBytes());

            movieRepo.save(movie);
            return "redirect:/admin/manage-movies";
        }

        @GetMapping("/image/{id}")
        @ResponseBody
        public byte[] showImage(@PathVariable Long id) {
            return movieRepo.findById(id).map(Movie::getImage).orElse(null);
        }

        @GetMapping("/edit/{id}")
        public String editMovie(@PathVariable Long id, Model model) {
            Movie movie = movieRepo.findById(id).orElseThrow(() -> new RuntimeException("Movie not found"));
            model.addAttribute("movie", movie);
            return "admin/edit-movie";
        }

        @PostMapping("/movie/update")
        public String updateMovie(@ModelAttribute Movie movie,
                                  @RequestParam("imageFile") MultipartFile imageFile) throws IOException {
            Movie existing = movieRepo.findById(movie.getId()).orElseThrow();

            existing.setTitle(movie.getTitle());
            existing.setDescription(movie.getDescription());
            existing.setGenre(movie.getGenre());
            existing.setDuration(movie.getDuration());

            if (!imageFile.isEmpty()) {
                existing.setImage(imageFile.getBytes());
            }

            movieRepo.save(existing);
            return "redirect:/admin/manage-movies";
        }

    @GetMapping("/delete/{id}")
    public String deleteMovie(@PathVariable Long id) {
        movieRepo.deleteById(id); // Hibernate will handle cascading
        return "redirect:/admin/manage-movies";
    }


    @GetMapping("/manage-shows")
        public String manageShows(Model model) {
            model.addAttribute("shows", showRepo.findAll());
            return "admin/manage-shows";
        }
    @GetMapping("/shows/add")
    public String showAddShowForm(Model model) {
        model.addAttribute("show", new Show());
        model.addAttribute("movies", movieRepo.findAll());
        model.addAttribute("theaters", theaterRepo.findAll());
        return "admin/add-show";
    }

    @PostMapping("/shows/save")
    public String saveShow(@ModelAttribute Show show, RedirectAttributes redirectAttributes) {
        // Ensure theater and movie are fully loaded
        Long theaterId = show.getTheater().getId();
        Long movieId = show.getMovie().getId();

        Theater theater = theaterRepo.findById(theaterId).orElse(null);
        Movie movie = movieRepo.findById(movieId).orElse(null);

        if (theater == null || movie == null) {
            redirectAttributes.addFlashAttribute("error", "Invalid Theater or Movie");
            return "redirect:/admin/add-show";
        }

        show.setTheater(theater);
        show.setMovie(movie);

        Show savedShow = showRepo.save(show);

        // ✅ Allocate seats
        int rows = theater.getTotalRows();
        int seatsPerRow = theater.getSeatsPerRow();

        for (int i = 0; i < rows; i++) {
            char rowChar = (char) ('A' + i); // A, B, C, ...
            for (int j = 1; j <= seatsPerRow; j++) {
                String seatNumber = rowChar + String.valueOf(j);
                Seat seat = new Seat();
                seat.setSeatNumber(seatNumber);
                seat.setBooked(false);
                seat.setShow(savedShow);
                seat.setTheater(theater);
                seatRepo.save(seat);
            }
        }

        redirectAttributes.addFlashAttribute("success", "Show added and seats allocated!");
        return "redirect:/admin/manage-shows";
    }
    @GetMapping("/shows/edit/{id}")
        public String editShowForm(@PathVariable Long id, Model model) {
            Show show = showRepo.findById(id)
                    .orElseThrow(() -> new RuntimeException("Show not found"));

            if (show.getShowDateTime() != null) {
                show.setShowDate(show.getShowDateTime().toLocalDate());
                show.setShowTime(show.getShowDateTime().toLocalTime());
            }

            model.addAttribute("show", show);
            model.addAttribute("movies", movieRepo.findAll());
            model.addAttribute("theaters", theaterRepo.findAll());
            return "admin/edit-show";
        }

        @PostMapping("/shows/update/{id}")
        public String updateShow(@PathVariable Long id,
                                 @ModelAttribute("show") Show updatedShow) {

            Show existingShow = showRepo.findById(id)
                    .orElseThrow(() -> new RuntimeException("Show not found"));

            // Set datetime
            if (updatedShow.getShowDate() != null && updatedShow.getShowTime() != null) {
                LocalDateTime dateTime = LocalDateTime.of(updatedShow.getShowDate(), updatedShow.getShowTime());
                existingShow.setShowDateTime(dateTime);
            }

            // Update associations
            existingShow.setMovie(updatedShow.getMovie());
            existingShow.setTheater(updatedShow.getTheater());
            existingShow.setPrice(updatedShow.getPrice());

            showRepo.save(existingShow);
            return "redirect:/admin/manage-shows";
        }

        @GetMapping("/shows/delete/{id}")
        public String deleteShow(@PathVariable Long id) {
            showRepo.deleteById(id);
            return "redirect:/admin/manage-shows";
        }

        // --- Theater Management ---
        @GetMapping("/manage-theaters")
        public String manageTheaters(Model model) {
            model.addAttribute("theaters", theaterRepo.findAll());
            return "admin/manage-theaters";
        }

        @GetMapping("/theaters/add")
        public String showAddForm(Model model) {
            model.addAttribute("theater", new Theater());
            return "admin/add-theater";
        }

        @PostMapping("/theaters/save")
        public String saveTheater(@ModelAttribute("theater") Theater theater) {
            theaterRepo.save(theater);
            return "redirect:/admin/manage-theaters";
        }

        @GetMapping("/theaters/edit/{id}")
        public String editTheater(@PathVariable Long id, Model model) {
            model.addAttribute("theater", theaterRepo.findById(id).orElseThrow());
            return "admin/edit-theater";
        }

        @GetMapping("/theaters/delete/{id}")
        public String deleteTheater(@PathVariable Long id, RedirectAttributes redirectAttributes) {
            Optional<Theater> theaterOptional = theaterRepo.findById(id);

            if (theaterOptional.isPresent()) {
                Theater theater = theaterOptional.get();

                // Step 1: Get all shows for this theater
                List<Show> shows = showRepo.findByTheater(theater);

                for (Show show : shows) {
                    // Step 2: Delete all bookings related to this show's seats
                    List<Seat> seats = seatRepo.findByShow(show);
                    for (Seat seat : seats) {
                        List<Booking> bookings = bookingRepository.findBySeatsContaining(seat);
                        for (Booking booking : bookings) {
                            booking.getSeatNumbers().remove(seat);
                            bookingRepository.save(booking);
                        }
                        seatRepo.delete(seat);
                    }

                    // Step 3: Delete the show itself
                    showRepo.delete(show);
                }

                // Step 4: Delete the theater
                theaterRepo.delete(theater);
                redirectAttributes.addFlashAttribute("success", "Theater deleted successfully.");
            } else {
                redirectAttributes.addFlashAttribute("error", "Theater not found.");
            }

            return "redirect:/admin/manage-theaters";
        }
    }
