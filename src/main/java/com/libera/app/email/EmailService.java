package com.libera.app.email;

import java.io.UnsupportedEncodingException;
import java.util.Map;


import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;

    @Async
    public void sendEmail(String to, String subject, String templateName, Map<String, Object> variables) {
        try{
            // Create a Thymeleaf context and set variables
            Context context = new Context();
            context.setVariables(variables);
    
            // Process the template into a String
            String htmlContent = templateEngine.process(templateName, context);
    
            // Create a MIME message
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
    
            // Set email details
            helper.setFrom("mauro.mateus@selectservices.ao", "Libera App");
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlContent, true);
    
            // Send the email
            mailSender.send(message);
        } catch (MessagingException | UnsupportedEncodingException e) {
            // Handle the exception (e.g., log it)
            throw new RuntimeException("Failed to send email", e);
        }
    }

}
