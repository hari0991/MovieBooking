package com.example.MovieBokkingProject.services;


import com.example.MovieBokkingProject.service.QRCodeService;
import com.google.zxing.WriterException;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

class QRCodeServiceTest {

    private final QRCodeService qrCodeService = new QRCodeService();

    @Test
    void testGenerateQRCodeBase64_success() throws WriterException, IOException {
        // Arrange
        String text = "Test QR Code";
        int width = 200;
        int height = 200;

        // Act
        String base64QRCode = qrCodeService.generateQRCodeBase64(text, width, height);

        // Assert
        assertNotNull(base64QRCode, "QR Code Base64 string should not be null");
        assertFalse(base64QRCode.isEmpty(), "QR Code Base64 string should not be empty");

        // Check if it's valid Base64
        assertDoesNotThrow(() -> Base64.getDecoder().decode(base64QRCode));
    }

    @Test
    void testGenerateQRCodeBase64_invalidSize() {
        // Arrange
        String text = "QR";
        int width = -100; // Invalid width
        int height = 200;

        // Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> qrCodeService.generateQRCodeBase64(text, width, height));
    }
}

