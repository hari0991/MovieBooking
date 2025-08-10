package com.example.MovieBokkingProject.controller;

import com.example.MovieBokkingProject.entity.*;
import com.example.MovieBokkingProject.repositery.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.*;

@Controller
@RequestMapping("/booking")
@PreAuthorize("hasRole('USER')")
public class BookingController {

    @Autowired
    private ShowRepository showRepository;

    @Autowired
    private SeatRepository seatRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/confirm")
    public String confirmBooking(@RequestParam(value = "selectedSeats", required = false) List<Long> selectedSeatIds,
                                 @RequestParam("showId") Long showId,
                                 Principal principal,
                                 RedirectAttributes redirectAttributes,
                                 Model model) {

        if (selectedSeatIds == null || selectedSeatIds.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Please select at least one seat to proceed.");
            return "redirect:/user/index";
        }

        // Fetch user
        User user = userRepository.findByEmail(principal.getName());
        if (user == null) {
            redirectAttributes.addFlashAttribute("error", "User not found.");
            return "redirect:/login";
        }

        // Fetch show
        Show show = showRepository.findById(showId).orElse(null);
        if (show == null) {
            redirectAttributes.addFlashAttribute("error", "Show not found.");
            return "redirect:/user/index";
        }

        // Fetch selected seats
        List<Seat> selectedSeats = seatRepository.findAllById(selectedSeatIds);
        if (selectedSeats.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Selected seats not available.");
            return "redirect:/user/index";
        }

        // Extract seat numbers
        List<String> seatNumbers = selectedSeats.stream().map(Seat::getSeatNumber).toList();

        // Calculate total amount
        double totalAmount = selectedSeats.size() * show.getPrice();

        // Add booking details to model
        model.addAttribute("user", user);
        model.addAttribute("show", show);
        model.addAttribute("seatNumbers", seatNumbers);
        model.addAttribute("seatIds", selectedSeatIds);  // Use original list
        model.addAttribute("totalAmount", totalAmount);

        return "user/payment";  // Simulated payment page
    }


}
