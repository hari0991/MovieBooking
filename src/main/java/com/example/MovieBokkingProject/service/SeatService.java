package com.example.MovieBokkingProject.service;

import com.example.MovieBokkingProject.entity.Seat;
import com.example.MovieBokkingProject.entity.Show;
import com.example.MovieBokkingProject.repositery.SeatRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SeatService {
    private final SeatRepository seatRepository;

    public SeatService(SeatRepository seatRepository) {
        this.seatRepository = seatRepository;
    }

}
