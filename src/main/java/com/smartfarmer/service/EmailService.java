package com.smartfarmer.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class EmailService {
    private final JavaMailSender mailSender;

    @Value("${app.mail.from:no-reply@smartfarmer.local}")
    private String from;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public boolean sendPdf(String to, String subject, String textBody, byte[] pdfBytes, String filename) {
        if (to == null || to.isBlank()) return false;
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);
            helper.setFrom(from);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(textBody, false);
            helper.addAttachment(filename == null ? "report.pdf" : filename, new org.springframework.core.io.ByteArrayResource(pdfBytes));
            mailSender.send(message);
            return true;
        } catch (MessagingException | RuntimeException e) {
            return false;
        }
    }
}

