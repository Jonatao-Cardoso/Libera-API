package com.libera.app.email;

import java.util.List;
import java.util.Map;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import com.resend.Resend;
import com.resend.core.exception.ResendException;
import com.resend.services.emails.model.SendEmailRequest;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EmailService {

    // private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;

    @Async
    public void sendEmail(List<String> to, String subject, String templateName, Map<String, Object> variables)
            throws ResendException {
        Resend resend = new Resend("re_PdWcAqGc_LNykrApEYiKwwt6wY8Du7jAP");

        // Create a Thymeleaf context and set variables
        Context context = new Context();
        context.setVariables(variables);

        // Process the template into a String
        String htmlContent = templateEngine.process(templateName, context);

        resend.emails().send(SendEmailRequest.builder()
                .from("Libera App <no-reply@libera.ao>")
                .to(to)
                .subject(subject)
                .html(htmlContent)
                .build());

        /*
         * try {
         * 
         * 
         * // Create a MIME message
         * MimeMessage message = mailSender.createMimeMessage();
         * MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
         * 
         * // Set email details
         * helper.setFrom("mauro.mateus@selectservices.ao", "Libera App");
         * helper.setTo(to);
         * helper.setSubject(subject);
         * helper.setText(htmlContent, true);
         * 
         * // Send the email
         * mailSender.send(message);
         * } catch (MessagingException | UnsupportedEncodingException e) {
         * // Handle the exception (e.g., log it)
         * throw new RuntimeException("Failed to send email", e);
         * }
         */
    }

}
