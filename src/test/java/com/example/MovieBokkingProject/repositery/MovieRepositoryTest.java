package com.example.MovieBokkingProject.repositery;

import com.example.MovieBokkingProject.entity.Movie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class MovieRepositoryTest {

    @Autowired
    private MovieRepository movieRepository; // real repo, not mock

    @BeforeEach
    void setUp() {
        movieRepository.deleteAll();

        Movie m1 = new Movie();
        m1.setTitle("Movie A");
        m1.setGenre("Action");
        movieRepository.save(m1);

        Movie m2 = new Movie();
        m2.setTitle("Movie B");
        m2.setGenre("Comedy");
        movieRepository.save(m2);

        Movie m3 = new Movie();
        m3.setTitle("Movie C");
        m3.setGenre("Action"); // same genre to test distinct
        movieRepository.save(m3);
    }

    @Test
    void testFindDistinctGenres() {
        List<String> genres = movieRepository.findDistinctGenres();

        assertNotNull(genres);
        assertEquals(2, genres.size());
        assertTrue(genres.contains("Action"));
        assertTrue(genres.contains("Comedy"));
    }
}
