package com.example.MovieBokkingProject.controller;

import com.example.MovieBokkingProject.entity.*;
import com.example.MovieBokkingProject.repositery.*;
import com.example.MovieBokkingProject.service.EmailService;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.security.Principal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/payment")
@PreAuthorize("hasRole('USER')")
public class PaymentController {
    @Autowired
    private EmailService emailService;
    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private PaymentRepository paymentRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ShowRepository showRepository;
    @Autowired
    private SeatRepository seatRepository;
    @PostMapping("/process")
    public String processPayment(@RequestParam("showId") Long showId,
                                 @RequestParam("seatIds") String seatIdsStr,
                                 @RequestParam("totalAmount") double totalAmount,
                                 @RequestParam("seatNumbers") String seatNumbersStr,
                                 Principal principal,
                                 RedirectAttributes redirectAttributes) {

        User user = userRepository.findByEmail(principal.getName());
        Show show = showRepository.findById(showId).orElseThrow();

        List<Long> seatIds = Arrays.stream(seatIdsStr.replaceAll("[\\[\\]\\s]", "").split(","))
                .map(Long::parseLong)
                .collect(Collectors.toList());

        List<Seat> selectedSeats = seatRepository.findAllById(seatIds);

        Booking booking = new Booking();
        booking.setUser(user);
        booking.setShow(show);
        booking.setBookingTime(LocalDateTime.now());
        booking.setSeatNumbers(Arrays.asList(seatNumbersStr.split(",")));
        booking.setTotalAmount(totalAmount);
        booking.setPaid(true);
        booking.setSeats(selectedSeats);

        for (Seat seat : selectedSeats) {
            seat.setBooked(true);
            seat.setBooking(booking);
        }

        Payment payment = new Payment();
        payment.setBooking(booking);
        payment.setAmount(totalAmount);
        payment.setPaymentDate(LocalDateTime.now());
        payment.setPaymentMethod("Card");

        booking.setPayment(payment);
        bookingRepository.save(booking);

        // Format details
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("hh:mm a");

        String qrText = String.format("""
        Booking ID: %d
        Name: %s
        Movie: %s
        Theater: %s
        Date: %s
        Time: %s
        Seats: %s
        Amount Paid: ₹%.2f
        """,
                booking.getId(),
                user.getName(),
                show.getMovie().getTitle(),
                show.getTheater().getName(),
                show.getShowDate().format(dateFormatter),
                show.getShowTime().format(timeFormatter),
                seatNumbersStr,
                totalAmount
        );

        try {
            // Generate QR Code
            ByteArrayOutputStream stream = new ByteArrayOutputStream();
            BitMatrix matrix = new MultiFormatWriter().encode(qrText, BarcodeFormat.QR_CODE, 300, 300);
            MatrixToImageWriter.writeToStream(matrix, "PNG", stream);
            byte[] qrBytes = stream.toByteArray();

            // Send email with QR attached
                emailService.sendBookingConfirmationWithQR(
                        user.getEmail(),
                        "🎟️ Booking Confirmation - MovieBooking",
                        "Hello " + user.getName() + ",\n\nPlease find your ticket QR attached.\n\nEnjoy your movie!",
                        qrBytes
                );

        } catch (Exception e) {
            e.printStackTrace();
            // fallback to text email
            String fallbackBody = String.format("""
        Hello %s,

        ✅ Your booking has been confirmed!

        🎬 Movie: %s
        🏢 Theater: %s
        📅 Date: %s
        ⏰ Time: %s
        💺 Seats: %s
        💳 Amount Paid: ₹%.2f

        Thank you for booking with MovieBooking!
        Enjoy your show! 🍿
        """,
                    user.getName(),
                    show.getMovie().getTitle(),
                    show.getTheater().getName(),
                    show.getShowDate().format(dateFormatter),
                    show.getShowTime().format(timeFormatter),
                    seatNumbersStr,
                    totalAmount
            );

            emailService.sendBookingConfirmation(user.getEmail(), "🎟️ Booking Confirmation - MovieBooking", fallbackBody);
        }

        redirectAttributes.addFlashAttribute("message", "Payment successful! Your booking has been confirmed and email sent.");
        return "redirect:/user/my-bookings?success=true";
    }


}
