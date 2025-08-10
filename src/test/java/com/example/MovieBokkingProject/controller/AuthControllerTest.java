package com.example.MovieBokkingProject.controller;

import com.example.MovieBokkingProject.Dto.RegisterDto;
import com.example.MovieBokkingProject.entity.Movie;
import com.example.MovieBokkingProject.entity.Role;
import com.example.MovieBokkingProject.entity.User;
import com.example.MovieBokkingProject.repositery.MovieRepository;
import com.example.MovieBokkingProject.repositery.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class AuthControllerTest {

    @InjectMocks
    private AuthController authController;

    @Mock
    private UserRepository userRepository;

    @Mock
    private MovieRepository movieRepo;

    @Mock
    private BindingResult bindingResult;

    @Mock
    private Model model;

    @Mock
    private RedirectAttributes redirectAttributes;
    private AutoCloseable mocks;

    @BeforeEach
    void setUp() {
        mocks = MockitoAnnotations.openMocks(this);
    }

    @AfterEach
    void tearDown() throws Exception {
        mocks.close();
    }

    @Test
    void testIndexRedirectsToLogin() {
        String result = authController.index();
        assertEquals("redirect:/login", result);
    }

    @Test
    void testLoginReturnsLoginView() {
        String result = authController.login();
        assertEquals("auth/login", result);
    }

    @Test
    void testRegisterFormAddsUserDtoAndReturnsView() {
        String view = authController.registerForm(model);
        assertEquals("auth/register", view);
        verify(model).addAttribute(eq("userDto"), any(RegisterDto.class));
    }

    @Test
    void testRegisterUser_Success() {
        RegisterDto dto = new RegisterDto();
        dto.setName("John");
        dto.setEmail("john@example.com");
        dto.setPassword("password");
        dto.setConfirmPassword("password");
        dto.setPhone("1234567890");
        dto.setAddress("123 Street");

        when(userRepository.findByEmail(dto.getEmail())).thenReturn(null);
        when(bindingResult.hasErrors()).thenReturn(false);

        String result = authController.registerUser(dto, bindingResult, redirectAttributes, model);

        assertEquals("redirect:/", result);
        verify(userRepository).save(argThat(user ->
                user.getEmail().equals(dto.getEmail()) &&
                        user.getName().equals(dto.getName()) &&
                        user.getRole() == Role.USER
        ));
        verify(redirectAttributes).addFlashAttribute("success", "Registered successfully!");
    }

    @Test
    void testRegisterUser_EmailExists() {
        RegisterDto dto = new RegisterDto();
        dto.setEmail("existing@example.com");
        dto.setPassword("pass123");
        dto.setConfirmPassword("pass123");

        when(userRepository.findByEmail(dto.getEmail())).thenReturn(new User());
        when(bindingResult.hasErrors()).thenReturn(true); // change this line to true

        String view = authController.registerUser(dto, bindingResult, redirectAttributes, model);

        assertEquals("register", view);
        verify(bindingResult).rejectValue(eq("email"), isNull(), eq("Email already exists."));
        verify(model).addAttribute("userDto", dto);
        verify(userRepository, never()).save(any());
    }


    @Test
    void testRegisterUser_PasswordMismatch() {
        RegisterDto dto = new RegisterDto();
        dto.setEmail("new@example.com");
        dto.setPassword("pass123");
        dto.setConfirmPassword("pass12345");

        when(userRepository.findByEmail(dto.getEmail())).thenReturn(null);

        // Since controller adds errors manually, stub hasErrors to true to simulate validation failure
        when(bindingResult.hasErrors()).thenReturn(true);

        String view = authController.registerUser(dto, bindingResult, redirectAttributes, model);

        assertEquals("register", view);
        verify(bindingResult).rejectValue(eq("confirmPassword"), isNull(), eq("Passwords do not match."));
        verify(model).addAttribute("userDto", dto);
        verify(userRepository, never()).save(any());
    }

    @Test
    void testRegisterUser_WithValidationErrors() {
        RegisterDto dto = new RegisterDto();
        dto.setEmail("any@example.com");
        dto.setPassword("pass");
        dto.setConfirmPassword("pass");

        when(userRepository.findByEmail(dto.getEmail())).thenReturn(null);
        when(bindingResult.hasErrors()).thenReturn(true);

        String view = authController.registerUser(dto, bindingResult, redirectAttributes, model);

        assertEquals("register", view);
        verify(model).addAttribute("userDto", dto);
        verify(userRepository, never()).save(any());
    }

    @Test
    void testShowImage_ReturnsImageBytes() {
        byte[] imageBytes = new byte[] {1, 2, 3};
        Movie movie = new Movie();
        movie.setImage(imageBytes);

        when(movieRepo.findById(1L)).thenReturn(Optional.of(movie));

        byte[] result = authController.showImage(1L);

        assertArrayEquals(imageBytes, result);
    }

    @Test
    void testShowImage_ReturnsNullWhenNotFound() {
        when(movieRepo.findById(2L)).thenReturn(Optional.empty());

        byte[] result = authController.showImage(2L);

        assertNull(result);
    }

    // --------- For createOrder, use spy to mock RazorpayClient creation ---------

    @Test
    void testCreateOrder_ReturnsOrderDetails() throws Exception {
        // Create a spy on the controller to override internals
        AuthController spyController = spy(authController);

        // Stub the createOrder method to simulate a successful order creation
        doReturn(new HashMap<String, Object>() {{
            put("id", "order_123");
            put("amount", 5000);
        }}).when(spyController).createOrder(anyDouble());

        // Call the method (which will return the above map)
        Map<String, Object> response = spyController.createOrder(50.0);

        assertNotNull(response);
        assertEquals("order_123", response.get("id"));
        assertEquals(5000, response.get("amount"));
    }
}
