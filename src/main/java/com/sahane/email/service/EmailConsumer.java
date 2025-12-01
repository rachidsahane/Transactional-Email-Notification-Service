package com.sahane.email.service;

import com.sahane.email.dto.EmailRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailConsumer {

    private final EmailService emailService;

    @RabbitListener(queues = "${app.rabbitmq.queue}")
    public void consumeEmailMessage(EmailRequest emailRequest) {
        log.info("Consumed message from queue: {}", emailRequest);
        emailService.processAndSendEmail(emailRequest);
    }
}
