package payment.integration.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class PaymentRequest {
    @NotNull
    @Min(100) // Minimum amount in cents for Stripe, adjust for Chapa if needed
    private Long amount;

    @Email
    private String email;

    @NotBlank
    private String productName;

    @NotBlank
    private String currency;

    // Getters and Setters
    public Long getAmount() { return amount; }
    public void setAmount(Long amount) { this.amount = amount; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
}