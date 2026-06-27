package com.github.henrybanana.sepay.example;

import com.github.henrybanana.sepay.core.exception.SepayPayloadException;
import com.github.henrybanana.sepay.spring.autoconfigure.SepayWebhookAuthenticationException;
import com.github.henrybanana.sepay.spring.autoconfigure.SepayWebhookService;
import java.util.Map;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

/**
 * Example endpoint that receives SePay webhooks.
 */
@RestController
public class SepayWebhookController {

    private final SepayWebhookService sepayWebhookService;

    /**
     * Creates the sample webhook controller.
     *
     * @param sepayWebhookService SDK webhook service
     */
    public SepayWebhookController(SepayWebhookService sepayWebhookService) {
        this.sepayWebhookService = sepayWebhookService;
    }

    /**
     * Receives a raw SePay webhook body and returns the required ACK shape.
     *
     * @param rawBody raw HTTP request body
     * @param headers request headers
     * @return SePay ACK response
     */
    @PostMapping("/webhooks/sepay")
    public ResponseEntity<Map<String, Boolean>> receive(
            @RequestBody String rawBody,
            @RequestHeader HttpHeaders headers) {
        try {
            sepayWebhookService.verifyAndHandle(rawBody, headers);
            return ResponseEntity.ok(Map.of("success", true));
        } catch (SepayWebhookAuthenticationException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        } catch (SepayPayloadException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
}
