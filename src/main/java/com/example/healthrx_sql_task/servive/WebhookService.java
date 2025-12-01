package com.example.healthrxsqltask.service;

import com.example.healthrxsqltask.dto.FinalQueryRequest;
import com.example.healthrxsqltask.dto.GenerateWebhookRequest;
import com.example.healthrxsqltask.dto.GenerateWebhookResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class WebhookService {

    private static final Logger log = LoggerFactory.getLogger(WebhookService.class);

    private static final String GENERATE_WEBHOOK_URL =
            "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

    private final RestTemplate restTemplate;

    public WebhookService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public void executeFlow() {
        try {
            GenerateWebhookResponse response = callGenerateWebhook();

            if (response == null || response.getWebhook() == null || response.getAccessToken() == null) {
                log.error("Invalid response from generateWebhook API");
                return;
            }

            String webhookUrl = response.getWebhook();
            String accessToken = response.getAccessToken();

            String finalQuery = buildFinalSqlQuery();

            submitFinalQuery(webhookUrl, accessToken, finalQuery);

        } catch (Exception e) {
            log.error("Error while executing flow", e);
        }
    }

    private GenerateWebhookResponse callGenerateWebhook() {

        GenerateWebhookRequest requestBody = new GenerateWebhookRequest(
                "Konduru Lithiksha",
                "22BCE3970",
                "konduru.lithikshs2022@vitstudent.ac.in"
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<GenerateWebhookRequest> entity = new HttpEntity<>(requestBody, headers);

        ResponseEntity<GenerateWebhookResponse> response =
                restTemplate.postForEntity(GENERATE_WEBHOOK_URL, entity, GenerateWebhookResponse.class);

        return response.getBody();
    }

    private String buildFinalSqlQuery() {

        String regNo = "YOUR_REG_NO";

        String digits = regNo.replaceAll("\\D+", "");
        String lastTwo = digits.substring(digits.length() - 2);
        int lastTwoNumber = Integer.parseInt(lastTwo);

        if (lastTwoNumber % 2 == 1) {
            return "SELECT ...";   // Question 1 SQL here
        } else {
            return "SELECT ...";   // Question 2 SQL here
        }
    }

    private void submitFinalQuery(String webhookUrl, String accessToken, String finalQuery) {

        FinalQueryRequest requestBody = new FinalQueryRequest(finalQuery);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Bearer " + accessToken);

        HttpEntity<FinalQueryRequest> entity = new HttpEntity<>(requestBody, headers);

        restTemplate.postForEntity(webhookUrl, entity, String.class);
    }
}
