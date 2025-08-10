package com.example.MovieBokkingProject.repositery;

import com.example.MovieBokkingProject.entity.Movie;
import com.example.MovieBokkingProject.entity.Show;
import com.example.MovieBokkingProject.entity.Theater;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface ShowRepository extends JpaRepository<Show, Long> {

    List<Show> findByMovie(Movie movie);

    @Query("SELECT s FROM Show s WHERE s.showDate = :date")
    List<Show> findByShowDate(@Param("date") LocalDate date);

    @Query("SELECT s FROM Show s " +
            "WHERE LOWER(s.movie.genre) LIKE %:keyword% " +
            "OR LOWER(s.theater.name) LIKE %:keyword%")
    List<Show> findByGenreOrTheater(@Param("keyword") String keyword);

    List<Show> findByTheater(Theater theater);

}
