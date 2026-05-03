package com.bank.service;

import com.bank.config.BankProperties;
import com.bank.config.MailProperties;
import com.bank.enums.EmailStatus;
import com.bank.model.EmailLog;
import com.bank.repository.EmailLogRepository;
import java.util.UUID;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EmailService {

    private final EmailLogRepository emailLogRepository;
    private final JavaMailSender mailSender;
    private final MailProperties mailProperties;
    private final BankProperties bankProperties;

    public EmailService(
            EmailLogRepository emailLogRepository,
            JavaMailSender mailSender,
            MailProperties mailProperties,
            BankProperties bankProperties
    ) {
        this.emailLogRepository = emailLogRepository;
        this.mailSender = mailSender;
        this.mailProperties = mailProperties;
        this.bankProperties = bankProperties;
    }

    /**
     * Records the outbound email attempt first, then sends mail asynchronously when mail is enabled.
     */
    @Async("applicationTaskExecutor")
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void sendTextEmail(String recipient, String subject, String body) {
        String referenceId = "MAIL" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
        EmailLog log = emailLogRepository.save(new EmailLog(recipient, subject, body, referenceId));
        if (!mailProperties.isEnable() || recipient == null || recipient.isBlank()) {
            log.setStatus(EmailStatus.PENDING);
            log.setErrorMessage("Mail disabled or recipient missing");
            return;
        }
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(bankProperties.getEmail());
            message.setTo(recipient);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
            log.markSent();
        } catch (RuntimeException ex) {
            log.setStatus(EmailStatus.FAILED);
            log.setErrorMessage(ex.getMessage());
        }
    }
}
