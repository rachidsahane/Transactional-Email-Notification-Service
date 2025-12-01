package com.sahane.email.service;

import com.sahane.email.dto.EmailRequest;
import com.sahane.email.entity.EmailLog;
import com.sahane.email.entity.EmailStatus;
import com.sahane.email.repository.EmailLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailProducer {

    private final RabbitTemplate rabbitTemplate;
    private final EmailLogRepository emailLogRepository;

    @Value("${app.rabbitmq.exchange}")
    private String exchange;

    @Value("${app.rabbitmq.routing-key}")
    private String routingKey;

    public void sendEmail(EmailRequest emailRequest) {
        log.info("Received email request for: {}", emailRequest.getTo());

        // 1. Log initial request to DB
        EmailLog emailLog = EmailLog.builder()
                .recipient(emailRequest.getTo())
                .subject(emailRequest.getSubject())
                .status(EmailStatus.PENDING)
                .build();
        emailLogRepository.save(emailLog);

        // 2. Publish to RabbitMQ
        try {
            rabbitTemplate.convertAndSend(exchange, routingKey, emailRequest);
            log.info("Message published to queue for: {}", emailRequest.getTo());
        } catch (Exception e) {
            log.error("Failed to publish message to queue", e);
            emailLog.setStatus(EmailStatus.FAILED);
            emailLog.setErrorMessage("Failed to publish to queue: " + e.getMessage());
            emailLogRepository.save(emailLog);
            throw new RuntimeException("Failed to send email request", e);
        }
    }
}
