package com.example.MovieBokkingProject.repositery;

import com.example.MovieBokkingProject.entity.Seat;
import com.example.MovieBokkingProject.entity.Show;
import com.example.MovieBokkingProject.entity.Theater;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SeatRepository extends JpaRepository<Seat, Long> {

    List<Seat> findByShow(Show show);
    List<Seat> findByShowId(Long showId);
    List<Seat> findByShowAndSeatNumberIn(Show show, List<String> seatNumbers);




}
