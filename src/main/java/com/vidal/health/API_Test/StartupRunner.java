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
                "name", "Kishan H M",
                "regNo", "4VM21EC040",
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
                dt.DEPARTMENT_NAME,
                ROUND(dt.AVG_AGE, 2) AS AVERAGE_AGE,
                LISTAGG(dt.FIRST_NAME || ' ' || dt.LAST_NAME, ', ') 
                    WITHIN GROUP (ORDER BY dt.FIRST_NAME, dt.LAST_NAME) AS EMPLOYEE_LIST
            FROM (
                SELECT
                    d.DEPARTMENT_ID,
                    d.DEPARTMENT_NAME,
                    e.FIRST_NAME,
                    e.LAST_NAME,
                    AVG(TRUNC(MONTHS_BETWEEN(SYSDATE, e.DOB)/12)) 
                        OVER (PARTITION BY d.DEPARTMENT_ID) AS AVG_AGE,
                    ROW_NUMBER() 
                        OVER (PARTITION BY d.DEPARTMENT_ID ORDER BY e.FIRST_NAME, e.LAST_NAME) AS RN
                FROM
                    EMPLOYEE e
                JOIN
                    DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID
                WHERE
                    e.EMP_ID IN (SELECT DISTINCT EMP_ID FROM PAYMENTS WHERE AMOUNT > 70000)
            ) dt
            WHERE
                dt.RN <= 10
            GROUP BY
                dt.DEPARTMENT_ID, dt.DEPARTMENT_NAME, dt.AVG_AGE
            ORDER BY
                dt.DEPARTMENT_ID DESC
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