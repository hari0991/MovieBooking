package com.example.MovieBokkingProject.repositery;

import com.example.MovieBokkingProject.entity.Movie;
import com.example.MovieBokkingProject.entity.Show;
import com.example.MovieBokkingProject.entity.Theater;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ShowRepositoryTest {

    @Mock
    private ShowRepository showRepository;
    private AutoCloseable mocks;

    private Movie testMovie;
    private Theater testTheater;
    private Show testShow;

    @BeforeEach
    void setUp() {
        mocks = MockitoAnnotations.openMocks(this);

        testMovie = new Movie();
        testMovie.setId(1L);
        testMovie.setTitle("Test Movie");
        testMovie.setGenre("Action");

        testTheater = new Theater();
        testTheater.setId(1L);
        testTheater.setName("Test Theater");

        testShow = new Show();
        testShow.setMovie(testMovie);
        testShow.setTheater(testTheater);
        testShow.setShowDate(LocalDate.now());
        testShow.setShowDateTime(LocalDateTime.now().plusDays(1));
        testShow.setPrice(200.0);
    }
    @AfterEach
    void tearDown() throws Exception {
        mocks.close(); // close AutoCloseable to avoid leaks
    }

    @Test
    void testFindByMovie() {
        when(showRepository.findByMovie(testMovie)).thenReturn(Collections.singletonList(testShow));

        List<Show> shows = showRepository.findByMovie(testMovie);

        assertFalse(shows.isEmpty());
        assertEquals(testMovie.getId(), shows.get(0).getMovie().getId());
        verify(showRepository, times(1)).findByMovie(testMovie);
    }

    @Test
    void testFindByShowDate() {
        LocalDate date = LocalDate.now();
        when(showRepository.findByShowDate(date)).thenReturn(Collections.singletonList(testShow));

        List<Show> shows = showRepository.findByShowDate(date);

        assertFalse(shows.isEmpty());
        assertEquals(date, shows.get(0).getShowDate());
        verify(showRepository, times(1)).findByShowDate(date);
    }

    @Test
    void testFindByGenreOrTheater() {
        String keyword = "action";
        when(showRepository.findByGenreOrTheater(keyword)).thenReturn(Collections.singletonList(testShow));

        List<Show> shows = showRepository.findByGenreOrTheater(keyword);

        assertFalse(shows.isEmpty());
        verify(showRepository, times(1)).findByGenreOrTheater(keyword);
    }

    @Test
    void testFindByTheater() {
        when(showRepository.findByTheater(testTheater)).thenReturn(Collections.singletonList(testShow));

        List<Show> shows = showRepository.findByTheater(testTheater);

        assertFalse(shows.isEmpty());
        assertEquals(testTheater.getId(), shows.get(0).getTheater().getId());
        verify(showRepository, times(1)).findByTheater(testTheater);
    }
}
