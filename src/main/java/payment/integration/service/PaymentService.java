package payment.integration.service;

import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.param.PaymentIntentCreateParams;
import com.stripe.param.PaymentIntentConfirmParams;
import io.github.cdimascio.dotenv.Dotenv;
import jakarta.validation.Valid;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import payment.integration.dto.PaymentRequest;

import java.util.HashMap;
import java.util.Map;

@Service
public class PaymentService {

    private final Dotenv dotenv = Dotenv.load();
    private final String chapaSecretKey = dotenv.get("CHAPA_API_SECRET_KEY");
    private final String baseUrl = dotenv.get("BASE_URL");
    private final RestTemplate restTemplate;

    public PaymentService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
        System.out.println("Chapa Secret Key: " + chapaSecretKey); // Debug log
        System.out.println("Base URL: " + baseUrl); // Debug log
    }

    public Map<String, String> createStripePaymentIntent(@Valid PaymentRequest request) throws StripeException {
        PaymentIntentCreateParams params = PaymentIntentCreateParams.builder()
                .setAmount(request.getAmount())
                .setCurrency(request.getCurrency())
                .setReceiptEmail(request.getEmail())
                .setDescription(request.getProductName())
                .build();

        PaymentIntent paymentIntent = PaymentIntent.create(params);
        Map<String, String> response = new HashMap<>();
        response.put("clientSecret", paymentIntent.getClientSecret());
        response.put("paymentIntentId", paymentIntent.getId());
        response.put("status", paymentIntent.getStatus());
        return response;
    }

    public Map<String, String> retrieveStripePaymentIntent(String paymentIntentId) throws StripeException {
        PaymentIntent paymentIntent = PaymentIntent.retrieve(paymentIntentId);
        Map<String, String> response = new HashMap<>();
        response.put("paymentIntentId", paymentIntent.getId());
        response.put("status", paymentIntent.getStatus());
        response.put("amount", String.valueOf(paymentIntent.getAmount()));
        response.put("currency", paymentIntent.getCurrency());
        return response;
    }

    public Map<String, String> attachAndConfirmPaymentIntent(String paymentIntentId, String paymentMethodId) throws StripeException {
        // Attach payment method to PaymentIntent
        PaymentIntent paymentIntent = PaymentIntent.retrieve(paymentIntentId);
        PaymentIntent updatedIntent = paymentIntent.update(
                Map.of("payment_method", paymentMethodId)
        );

        // Confirm the PaymentIntent
        PaymentIntentConfirmParams confirmParams = PaymentIntentConfirmParams.builder()
                .setPaymentMethod(paymentMethodId)
                .setReturnUrl(baseUrl + "/payment/success")
                .build();
        PaymentIntent confirmedIntent = updatedIntent.confirm(confirmParams);

        Map<String, String> response = new HashMap<>();
        response.put("paymentIntentId", confirmedIntent.getId());
        response.put("status", confirmedIntent.getStatus());
        return response;
    }

    public Map<String, Object> initializeChapaPayment(PaymentRequest request) {
        String chapaUrl = "https://api.chapa.co/v1/transaction/initialize";
        Map<String, Object> chapaRequest = new HashMap<>();
        chapaRequest.put("amount", request.getAmount() / 100.0);
        chapaRequest.put("currency", request.getCurrency());
        chapaRequest.put("email", request.getEmail());
        chapaRequest.put("tx_ref", "tx-" + System.currentTimeMillis());
        chapaRequest.put("callback_url", baseUrl + "/api/payments/chapa/callback");
        chapaRequest.put("return_url", baseUrl + "/payment/success");

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + chapaSecretKey);
        headers.set("Content-Type", "application/json");

        System.out.println("Chapa Request: " + chapaRequest); // Debug log
        System.out.println("Headers: " + headers); // Debug log

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(chapaRequest, headers);
        try {
            ResponseEntity<Map> response = restTemplate.postForEntity(chapaUrl, entity, Map.class);
            return response.getBody();
        } catch (Exception e) {
            System.err.println("Chapa Error: " + e.getMessage()); // Debug log
            throw e;
        }
    }

    public Map<String, Object> verifyChapaPayment(String txRef) {
        String verifyUrl = "https://api.chapa.co/v1/transaction/verify/" + txRef;
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + chapaSecretKey);

        HttpEntity<String> entity = new HttpEntity<>(headers);
        return restTemplate.exchange(verifyUrl, HttpMethod.GET, entity, Map.class).getBody();
    }

    public String processChapaCallback(Map<String, Object> callbackData) {
        String txRef = (String) callbackData.get("tx_ref");
        String status = (String) callbackData.get("status");
        return "Webhook received for tx_ref: " + txRef + ", status: " + status;
    }
}
