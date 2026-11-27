package com.university.attendance.util;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.qrcode.QRCodeWriter;

import java.io.ByteArrayOutputStream;
import java.util.Base64;
import java.util.Map;

/** Generates PNG QR codes for live attendance URLs. */
public final class QRGenerator {
    private QRGenerator() {
    }

    /**
     * Creates a base64 data URI that can be used directly as an image source.
     *
     * @param content URL encoded in the QR matrix
     * @param size image width and height in pixels
     * @return a PNG data URI
     */
    public static String dataUri(String content, int size) {
        if (content == null || content.isBlank()) {
            throw new IllegalArgumentException("QR content is required.");
        }
        if (size < 64 || size > 2048) {
            throw new IllegalArgumentException("QR size must be between 64 and 2048 pixels.");
        }
        try {
            QRCodeWriter writer = new QRCodeWriter();
            var matrix = writer.encode(content, BarcodeFormat.QR_CODE, size, size,
                    Map.of(EncodeHintType.MARGIN, 4));
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(matrix, "PNG", output);
            String base64 = Base64.getEncoder().encodeToString(output.toByteArray());
            return "data:image/png;base64," + base64;
        } catch (Exception ex) {
            throw new IllegalStateException("Unable to generate QR code.", ex);
        }
    }
}
