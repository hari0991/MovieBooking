package com.example.MovieBokkingProject.services;



import com.example.MovieBokkingProject.service.EmailService;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.mail.javamail.JavaMailSender;


import static org.mockito.Mockito.*;

class EmailServiceTest {

    @Mock
    private JavaMailSender mailSender;

    @InjectMocks
    private EmailService emailService;

    @Mock
    private MimeMessage mimeMessage;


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
    void testSendBookingConfirmation(){
        // Arrange
        String toEmail = "test@example.com";
        String subject = "Booking Confirmation";
        String body = "Your booking is confirmed.";

        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);

        // Act
        emailService.sendBookingConfirmation(toEmail, subject, body);

        // Assert
        verify(mailSender, times(1)).send(any(MimeMessage.class));
    }

    @Test
    void testSendBookingConfirmationWithQR(){
        // Arrange
        String toEmail = "test@example.com";
        String subject = "Booking with QR";
        String body = "Here is your QR code";
        byte[] qrBytes = new byte[]{1, 2, 3};

        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);

        // Act
        emailService.sendBookingConfirmationWithQR(toEmail, subject, body, qrBytes);

        // Assert
        verify(mailSender, times(1)).send(any(MimeMessage.class));
    }
}
