package com.sahane.email;

import com.sahane.email.dto.EmailRequest;
import com.sahane.email.entity.EmailLog;
import com.sahane.email.entity.EmailStatus;
import com.sahane.email.repository.EmailLogRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static java.util.concurrent.TimeUnit.SECONDS;

@Import(TestcontainersConfiguration.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class EmailServiceIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private EmailLogRepository emailLogRepository;

    @Test
    void shouldSendEmailSuccessfully() {
        // Given
        Map<String, Object> variables = new HashMap<>();
        variables.put("name", "John Doe");

        EmailRequest emailRequest = new EmailRequest(
                "test@example.com",
                "Welcome!",
                "welcome",
                variables);

        // When
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/email/send",
                emailRequest,
                String.class);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains("Email request received and queued successfully");

        // Wait for async processing
        await().atMost(10, SECONDS).untilAsserted(() -> {
            List<EmailLog> logs = emailLogRepository.findAll();
            assertThat(logs).isNotEmpty();

            // Should have at least one SENT status
            boolean hasSentEmail = logs.stream()
                    .anyMatch(log -> log.getStatus() == EmailStatus.SENT
                            && log.getRecipient().equals("test@example.com"));
            assertThat(hasSentEmail).isTrue();
        });
    }

    @Test
    void shouldHandleInvalidEmailRequest() {
        // Given - invalid email format
        EmailRequest emailRequest = new EmailRequest(
                "invalid-email",
                "Test Subject",
                "welcome",
                null);

        // When
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/email/send",
                emailRequest,
                String.class);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }
}
