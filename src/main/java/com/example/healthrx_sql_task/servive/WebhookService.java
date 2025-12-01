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

       return "WITH qualified AS ( " +
           "SELECT d.DEPARTMENT_ID, d.DEPARTMENT_NAME, e.EMP_ID, e.FIRST_NAME, e.LAST_NAME, " +
           "TIMESTAMPDIFF(YEAR, e.DOB, DATE(p.PAYMENT_TIME)) AS age_years, " +
           "ROW_NUMBER() OVER (PARTITION BY d.DEPARTMENT_ID ORDER BY p.PAYMENT_TIME, e.EMP_ID) AS rn " +
           "FROM DEPARTMENT d " +
           "JOIN EMPLOYEE e ON e.DEPARTMENT = d.DEPARTMENT_ID " +
           "JOIN PAYMENTS p ON p.EMP_ID = e.EMP_ID " +
           "WHERE p.AMOUNT > 70000 " +
           ") " +
           "SELECT DEPARTMENT_NAME, AVG(age_years) AS AVERAGE_AGE, " +
           "GROUP_CONCAT(CASE WHEN rn <= 10 THEN CONCAT(FIRST_NAME, ' ', LAST_NAME) END ORDER BY rn SEPARATOR ', ') AS EMPLOYEE_LIST " +
           "FROM qualified " +
           "GROUP BY DEPARTMENT_ID, DEPARTMENT_NAME " +
           "ORDER BY DEPARTMENT_ID DESC";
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
