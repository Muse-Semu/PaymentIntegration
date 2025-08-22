package payment.integration.controller;

import com.stripe.exception.StripeException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import payment.integration.dto.PaymentRequest;
import payment.integration.service.PaymentService;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/stripe/create-payment-intent")
    public ResponseEntity<Map<String, String>> createStripePaymentIntent(@Valid @RequestBody PaymentRequest request) {
        try {
            Map<String, String> response = paymentService.createStripePaymentIntent(request);
            return ResponseEntity.ok(response);
        } catch (StripeException e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }

    @GetMapping("/stripe/retrieve/{paymentIntentId}")
    public ResponseEntity<Map<String, String>> retrieveStripePaymentIntent(@PathVariable String paymentIntentId) {
        try {
            Map<String, String> response = paymentService.retrieveStripePaymentIntent(paymentIntentId);
            return ResponseEntity.ok(response);
        } catch (StripeException e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }

    @PostMapping("/stripe/confirm/{paymentIntentId}")
    public ResponseEntity<Map<String, String>> confirmStripePaymentIntent(
            @PathVariable String paymentIntentId,
            @RequestBody Map<String, String> paymentMethodDetails) {
        try {
            String paymentMethodId = paymentMethodDetails.getOrDefault("paymentMethodId", "pm_card_visa");
            Map<String, String> response = paymentService.attachAndConfirmPaymentIntent(paymentIntentId, paymentMethodId);
            return ResponseEntity.ok(response);
        } catch (StripeException e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }

    @PostMapping("/chapa/initialize")
    public ResponseEntity<Map<String, Object>> initializeChapaPayment(@Valid @RequestBody PaymentRequest request) {
        try {
            Map<String, Object> response = paymentService.initializeChapaPayment(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }

    @PostMapping("/chapa/callback")
    public ResponseEntity<String> chapaCallback(@RequestBody Map<String, Object> callbackData) {
        try {
            String response = paymentService.processChapaCallback(callbackData);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Error processing webhook: " + e.getMessage());
        }
    }

    @GetMapping("/chapa/verify/{txRef}")
    public ResponseEntity<Map<String, Object>> verifyChapaPayment(@PathVariable String txRef) {
        try {
            Map<String, Object> response = paymentService.verifyChapaPayment(txRef);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }

    @GetMapping("/payment/success")
    public ResponseEntity<Map<String, String>> handlePaymentSuccess(@RequestParam Map<String, String> queryParams) {
        Map<String, String> response = new HashMap<>();
        response.put("message", "Payment successful");
        response.put("tx_ref", queryParams.getOrDefault("tx_ref", "N/A"));
        response.put("status", "success");
        return ResponseEntity.ok(response);
    }
}
