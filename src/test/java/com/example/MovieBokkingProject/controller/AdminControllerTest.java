package com.example.MovieBokkingProject.controller;

import com.example.MovieBokkingProject.repositery.MovieRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Collections;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AdminControllerTest {

    private MockMvc mockMvc;

    @Mock
    private MovieRepository movieRepository;

    @InjectMocks
    private AdminController adminController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this); // Initialize mocks
        mockMvc = MockMvcBuilders.standaloneSetup(adminController).build(); // Manual MockMvc
    }

    @Test
    void testDashboard() throws Exception {
        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/dashboard"));
    }

    @Test
    void testManageMovies() throws Exception {
        when(movieRepository.findAll()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/admin/manage-movies"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/manage-movies"))
                .andExpect(model().attributeExists("movies"));
    }
}
