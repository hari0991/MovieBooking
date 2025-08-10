package com.example.MovieBokkingProject.service;

import jakarta.activation.FileTypeMap;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

//    public void sendBookingConfirmation(String toEmail, String subject, String body) {
//        SimpleMailMessage message = new SimpleMailMessage();
//        message.setFrom("basha01code@gmail.com");
//        message.setTo(toEmail);
//        message.setSubject(subject);
//        message.setText(body);
//        mailSender.send(message);
//    }
public void sendBookingConfirmation(String toEmail, String subject, String body) {
    try {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, false, "UTF-8");

        helper.setTo(toEmail);
        helper.setSubject(subject);
        helper.setText(body, false); // Send plain text email

        mailSender.send(message);

        System.out.println("📧 Fallback confirmation email sent to: " + toEmail);
    } catch (Exception e) {
        e.printStackTrace();
        System.err.println("❌ Failed to send fallback booking confirmation email.");
    }
}
    public void sendBookingConfirmationWithQR(String toEmail, String subject, String body, byte[] qrBytes) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true); // true enables multipart

            helper.setTo(toEmail);
            helper.setSubject(subject);
            helper.setText(body); // Plain text or change to HTML with 'true' as second argument

            // Add QR code attachment
            ByteArrayResource qrResource = new ByteArrayResource(qrBytes);
            helper.addAttachment("TicketQRCode.png", qrResource, "image/png");

            mailSender.send(message);

            System.out.println("📧 Booking confirmation with QR sent to: " + toEmail);
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("❌ Failed to send booking confirmation with QR code.");
        }
    }


}
