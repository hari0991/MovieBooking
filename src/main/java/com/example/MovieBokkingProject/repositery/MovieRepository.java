package com.example.MovieBokkingProject.repositery;


import com.example.MovieBokkingProject.entity.Movie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;


public interface MovieRepository extends JpaRepository<Movie, Long> {
    @Query("SELECT DISTINCT m.genre FROM Movie m")
    List<String> findDistinctGenres();
}

