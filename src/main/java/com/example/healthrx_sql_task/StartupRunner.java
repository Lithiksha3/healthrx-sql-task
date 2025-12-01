package com.example.healthrxsqltask;

import com.example.healthrxsqltask.service.WebhookService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class StartupRunner implements CommandLineRunner {

    private final WebhookService webhookService;

    public StartupRunner(WebhookService webhookService) {
        this.webhookService = webhookService;
    }

    @Override
    public void run(String... args) {
        // This method runs automatically when the Spring Boot app starts
        webhookService.executeFlow();
    }
}
