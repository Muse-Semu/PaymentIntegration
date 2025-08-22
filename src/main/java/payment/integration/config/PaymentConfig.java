package payment.integration.config;

import com.stripe.Stripe;
import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

import jakarta.annotation.PostConstruct;

@Configuration
public class PaymentConfig {

    private final Dotenv dotenv = Dotenv.load();

    @PostConstruct
    public void init() {
        Stripe.apiKey = dotenv.get("STRIPE_API_SECRET_KEY");
    }

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
