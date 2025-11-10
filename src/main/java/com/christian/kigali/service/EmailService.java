package com.christian.kigali.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Value("${spring.mail.username:}")
    private String smtpUserFrom;

    public boolean sendToLandlord(String landlordEmail, String fromEmail, String subject, String messageBody) {
        SimpleMailMessage msg = new SimpleMailMessage();
        msg.setTo(landlordEmail);
        // Many SMTP providers require the From to match the authenticated username
        String fromAddress = (smtpUserFrom != null && !smtpUserFrom.isBlank()) ? smtpUserFrom : fromEmail;
        msg.setFrom(fromAddress);
        if (fromEmail != null && !fromEmail.isBlank()) {
            msg.setReplyTo(fromEmail);
        }
        msg.setSubject(subject != null && !subject.isBlank() ? subject : "New inquiry about your property");
        msg.setText(messageBody != null ? messageBody : "");
        try {
            mailSender.send(msg);
            return true;
        } catch (MailException ex) {
            // Log and return false; caller can show a clear error
            System.err.println("Mail send failed: " + ex.getMessage());
            return false;
        }
    }
}
