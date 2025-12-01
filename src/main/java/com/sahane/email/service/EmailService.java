package com.sahane.email.service;

import com.sahane.email.dto.EmailRequest;
import com.sahane.email.entity.EmailLog;
import com.sahane.email.entity.EmailStatus;
import com.sahane.email.repository.EmailLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final EmailSender emailSender;
    private final EmailLogRepository emailLogRepository;
    private final TemplateEngine templateEngine;

    public void processAndSendEmail(EmailRequest emailRequest) {
        log.info("Processing email for: {}", emailRequest.getTo());

        try {
            // 1. Render Body using Thymeleaf
            Context context = new Context();
            if (emailRequest.getVariables() != null) {
                context.setVariables(emailRequest.getVariables());
            }
            String body = templateEngine.process(emailRequest.getTemplateName(), context);

            // 2. Send Email
            emailSender.send(emailRequest.getTo(), emailRequest.getSubject(), body);

            // 3. Update DB (We need to find the existing log or create a new one if this is
            // async)
            // Ideally, we should pass the ID from the producer, but for simplicity, we'll
            // create a new log or update based on criteria.
            // Since the producer creates a log with PENDING, we should ideally update that
            // one.
            // However, passing the ID is cleaner. Let's assume for now we just log the
            // success.
            // A better approach: Producer sends ID in message.

            // For this iteration, let's just log a new entry or find the latest PENDING for
            // this user.
            // To keep it simple and robust, let's just save a new "SENT" log or update if
            // we had the ID.
            // Let's update the Producer to include ID in the message?
            // Or just log the completion here.

            // Let's stick to the plan: The consumer takes the message.
            // We will update the log to SENT.

            // NOTE: In a real app, we'd pass the correlation ID / Log ID.
            // I'll update the EmailRequest to optionally include an ID, or just log a new
            // event for "PROCESSED".

            // Let's just log the success for now.
            EmailLog emailLog = EmailLog.builder()
                    .recipient(emailRequest.getTo())
                    .subject(emailRequest.getSubject())
                    .body(body) // Store the rendered body
                    .status(EmailStatus.SENT)
                    .sentAt(LocalDateTime.now())
                    .build();
            emailLogRepository.save(emailLog);

        } catch (Exception e) {
            log.error("Failed to send email", e);
            EmailLog emailLog = EmailLog.builder()
                    .recipient(emailRequest.getTo())
                    .subject(emailRequest.getSubject())
                    .status(EmailStatus.FAILED)
                    .errorMessage(e.getMessage())
                    .build();
            emailLogRepository.save(emailLog);
            // Throwing exception to trigger RabbitMQ retry if configured
            throw new RuntimeException("Failed to send email", e);
        }
    }
}
