package com.example.MovieBokkingProject.repositery;


import com.example.MovieBokkingProject.entity.Booking;
import com.example.MovieBokkingProject.entity.Seat;
import com.example.MovieBokkingProject.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByUserEmail(String email);
    List<Booking> findBySeatsContaining(Seat seat);
    void deleteByShowId(Long showId);

}

