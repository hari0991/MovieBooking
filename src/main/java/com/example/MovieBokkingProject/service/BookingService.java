package com.example.MovieBokkingProject.service;

import com.example.MovieBokkingProject.entity.Booking;
import com.example.MovieBokkingProject.entity.Seat;
import com.example.MovieBokkingProject.entity.Show;
import com.example.MovieBokkingProject.entity.User;
import com.example.MovieBokkingProject.repositery.BookingRepository;
import com.example.MovieBokkingProject.repositery.SeatRepository;
import com.example.MovieBokkingProject.repositery.ShowRepository;
import com.example.MovieBokkingProject.repositery.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class BookingService {
    @Autowired
    private BookingRepository bookingRepo;
    @Autowired
    private SeatRepository seatRepo;
    @Autowired
    private UserRepository userRepo;
    @Autowired
    private ShowRepository showRepo;

    @Autowired
    private EmailService emailService;


    public List<Booking> getBookingsByEmail(String email) {
        return bookingRepo.findByUserEmail(email);
    }

}

