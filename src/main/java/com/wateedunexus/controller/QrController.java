package com.wateedunexus.controller;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.EnumMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * Generates a scannable QR code that points at a person's ID-card page, so
 * scanning the code on the card opens /id-card.html for that student, staff
 * member or parent.
 *
 * Deliberately public and non-sensitive: it encodes only an in-app URL (no
 * record data) into a PNG. That matters because the ID-card page loads this via
 * an &lt;img&gt; tag, and image requests don't carry the "Authorization: Bearer"
 * header that the fetch()-based API client uses — so an authenticated endpoint
 * would 401 here. The {@code type} allow-list keeps the encoded URL in-app.
 */
@RestController
@RequestMapping("/api/qr")
public class QrController {

    /** Types that map to an ID-card view; anything else is rejected. */
    private static final Set<String> ALLOWED_TYPES = Set.of("students", "teachers", "personnel", "parents");

    @GetMapping(produces = MediaType.IMAGE_PNG_VALUE)
    public ResponseEntity<byte[]> idCardQr(@RequestParam String type,
                                           @RequestParam long id,
                                           @RequestParam(defaultValue = "256") int size) {
        if (!ALLOWED_TYPES.contains(type)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unsupported ID-card type");
        }
        int dim = Math.max(120, Math.min(size, 1024));   // clamp to a sane pixel range

        // Absolute URL to this person's ID card, on the same origin the browser used
        // to request the QR (so a phone camera opens the right host).
        String target = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/id-card.html")
                .queryParam("type", type)
                .queryParam("id", id)
                .toUriString();

        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_PNG)
                .cacheControl(CacheControl.maxAge(1, TimeUnit.HOURS))
                .body(encode(target, dim));
    }

    private byte[] encode(String text, int dim) {
        Map<EncodeHintType, Object> hints = new EnumMap<>(EncodeHintType.class);
        // ECC level M (~15% recovery) survives a smudged/printed card while staying compact.
        hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M);
        hints.put(EncodeHintType.CHARACTER_SET, StandardCharsets.UTF_8.name());
        hints.put(EncodeHintType.MARGIN, 2);   // quiet zone so scanners lock on reliably
        try {
            BitMatrix matrix = new QRCodeWriter().encode(text, BarcodeFormat.QR_CODE, dim, dim, hints);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(matrix, "PNG", out);
            return out.toByteArray();
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "QR generation failed");
        }
    }
}
