package com.sahane.email.service.impl;

import com.sahane.email.service.EmailSender;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class ConsoleEmailSender implements EmailSender {

    @Override
    public void send(String to, String subject, String body) {
        log.info("--- SIMULATING EMAIL SEND ---");
        log.info("To: {}", to);
        log.info("Subject: {}", subject);
        log.info("Body: {}", body);
        log.info("--- EMAIL SENT SUCCESSFULLY ---");
    }
}
