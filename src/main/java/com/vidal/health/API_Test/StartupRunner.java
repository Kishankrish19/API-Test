package com.vidal.health.API_Test;

import java.util.Map;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.HttpEntity;
import org.springframework.http.ResponseEntity;

@Component
public class StartupRunner implements CommandLineRunner {

    @Override
    public void run(String... args) throws Exception {
        RestTemplate restTemplate = new RestTemplate();

        String url = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

        Map<String, String> requestBody = Map.of(
                "name", "Kishan",
                "regNo", "REG12347",
                "email", "kishankrish7892@gmail.com"
        );

        ResponseEntity<Map> response = restTemplate.postForEntity(url, requestBody, Map.class);
        
        Map<String, String> responseBody = response.getBody();
        String webhookUrl = responseBody.get("webhook");
        String accessToken = responseBody.get("accessToken");

        System.out.println("Webhook URL: " + webhookUrl);
        System.out.println("Access Token: " + accessToken);

        String sqlSolution = """
            SELECT
                d.DEPARTMENT_NAME,
                calc.TOTAL_SALARY AS SALARY,
                e.FIRST_NAME || ' ' || e.LAST_NAME AS EMPLOYEE_NAME,
                TRUNC(MONTHS_BETWEEN(SYSDATE, e.DOB)/12) AS AGE
            FROM (
                SELECT
                    p.EMP_ID,
                    SUM(p.AMOUNT) AS TOTAL_SALARY,
                    RANK() OVER (PARTITION BY e.DEPARTMENT ORDER BY SUM(p.AMOUNT) DESC) as RN
                FROM
                    PAYMENTS p
                JOIN
                    EMPLOYEE e ON p.EMP_ID = e.EMP_ID
                WHERE
                    EXTRACT(DAY FROM p.PAYMENT_TIME) <> 1
                GROUP BY
                    p.EMP_ID, e.DEPARTMENT
            ) calc
            JOIN
                EMPLOYEE e ON calc.EMP_ID = e.EMP_ID
            JOIN
                DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID
            WHERE
                calc.RN = 1
            """;

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", accessToken);

        Map<String, String> submitBody = Map.of("finalQuery", sqlSolution);

        HttpEntity<Map<String, String>> entity = new HttpEntity<>(submitBody, headers);

        try {
            ResponseEntity<String> submissionResponse = restTemplate.postForEntity(webhookUrl, entity, String.class);
            System.out.println("Submission Status: " + submissionResponse.getStatusCode());
            System.out.println("Server Response: " + submissionResponse.getBody());
        } catch (Exception e) {
            System.err.println("Error during submission: " + e.getMessage());
            e.printStackTrace();
        }
    }
}