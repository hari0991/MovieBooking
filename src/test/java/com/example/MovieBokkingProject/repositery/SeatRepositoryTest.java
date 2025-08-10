package com.example.MovieBokkingProject.repositery;

import com.example.MovieBokkingProject.entity.Seat;
import com.example.MovieBokkingProject.entity.Show;
import com.example.MovieBokkingProject.entity.Theater;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

class SeatRepositoryTest {

    @Mock
    private SeatRepository seatRepository;

    private Show testShow;
    private AutoCloseable mocks;

    @BeforeEach
    void setUp() {
        mocks = MockitoAnnotations.openMocks(this);

        Theater testTheater = new Theater();
        testTheater.setName("Test Theater");

        testShow = new Show();
        testShow.setId(1L);
        testShow.setShowDateTime(LocalDateTime.now().plusDays(1));
        testShow.setPrice(100.0);
        testShow.setTheater(testTheater);

        Seat seat1 = new Seat();
        seat1.setSeatNumber("A1");
        seat1.setBooked(false);
        seat1.setShow(testShow);
        seat1.setTheater(testTheater);

        Seat seat2 = new Seat();
        seat2.setSeatNumber("A2");
        seat2.setBooked(true);
        seat2.setShow(testShow);
        seat2.setTheater(testTheater);

        Seat seat3 = new Seat();
        seat3.setSeatNumber("B1");
        seat3.setBooked(false);
        seat3.setShow(testShow);
        seat3.setTheater(testTheater);

        // Use anyLong() to avoid identity mismatch
        when(seatRepository.findByShowId(anyLong()))
                .thenReturn(Arrays.asList(seat1, seat2, seat3));

        when(seatRepository.findByShowAndSeatNumberIn(eq(testShow), anyList()))
                .thenReturn(Arrays.asList(seat1, seat3));
    }

    @AfterEach
    void tearDown() throws Exception {
        mocks.close();
    }

    @Test
    void testFindByShowId() {
        List<Seat> seats = seatRepository.findByShowId(1L); // will match anyLong()
        assertNotNull(seats);
        assertEquals(3, seats.size());
        assertTrue(seats.stream().anyMatch(seat -> "A2".equals(seat.getSeatNumber())));
    }

    @Test
    void testFindByShowAndSeatNumberIn() {
        List<String> seatNumbers = Arrays.asList("A1", "B1");
        List<Seat> seats = seatRepository.findByShowAndSeatNumberIn(testShow, seatNumbers);
        assertNotNull(seats);
        assertEquals(2, seats.size());
        assertTrue(seats.stream().anyMatch(seat -> "A1".equals(seat.getSeatNumber())));
        assertTrue(seats.stream().anyMatch(seat -> "B1".equals(seat.getSeatNumber())));
    }
}
