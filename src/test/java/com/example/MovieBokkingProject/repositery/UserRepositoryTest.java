package com.example.MovieBokkingProject.repositery;

import com.example.MovieBokkingProject.entity.Role;
import com.example.MovieBokkingProject.entity.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserRepositoryTest {

    @Mock
    private UserRepository userRepository;

    private User testUser;

    private AutoCloseable closeable;

    @BeforeEach
    void setUp() {
        closeable = MockitoAnnotations.openMocks(this);

        testUser = new User();
        testUser.setName("John Doe");
        testUser.setEmail("john@example.com");
        testUser.setPassword("password");
        testUser.setPhone("1234567890");
        testUser.setAddress("123 Main St");
        testUser.setRole(Role.USER);
    }

    @AfterEach
    void tearDown() throws Exception {
        closeable.close();
    }


    @Test
    void testFindByEmail() {
        when(userRepository.findByEmail("john@example.com")).thenReturn(testUser);

        User user = userRepository.findByEmail("john@example.com");

        assertNotNull(user);
        assertEquals(testUser.getEmail(), user.getEmail());
        assertEquals(testUser.getName(), user.getName());
        verify(userRepository, times(1)).findByEmail("john@example.com");
    }

    @Test
    void testFindByEmail_NotFound() {
        when(userRepository.findByEmail("nonexistent@example.com")).thenReturn(null);

        User user = userRepository.findByEmail("nonexistent@example.com");

        assertNull(user);
        verify(userRepository, times(1)).findByEmail("nonexistent@example.com");
    }
}
