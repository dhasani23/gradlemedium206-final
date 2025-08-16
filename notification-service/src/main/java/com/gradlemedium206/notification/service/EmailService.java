package com.gradlemedium206.notification.service;

import com.gradlemedium206.notification.config.EmailConfig;
import com.gradlemedium206.notification.model.EmailTemplate;
import com.gradlemedium206.notification.model.Notification;
import com.gradlemedium206.notification.repository.EmailTemplateRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.MailException;
import org.springframework.mail.MailSendException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import javax.mail.MessagingException;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import java.io.UnsupportedEncodingException;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Service for handling email notifications including template processing, 
 * SMTP configuration, and delivery tracking.
 * 
 * This service provides methods for sending emails, validating email addresses,
 * and processing email templates.
 */
@Service
public class EmailService {
    
    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);
    
    // Regular expression for basic email validation
    private static final Pattern EMAIL_PATTERN = 
        Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$");
    
    private final JavaMailSender javaMailSender;
    private final EmailTemplateRepository emailTemplateRepository;
    private final TemplateEngine templateEngine;
    
    /**
     * Constructor for EmailService with required dependencies.
     * 
     * @param javaMailSender Spring mail sender for sending emails
     * @param emailTemplateRepository Repository for email templates
     * @param templateEngine Template engine for processing email content
     */
    @Autowired
    public EmailService(JavaMailSender javaMailSender, 
                        EmailTemplateRepository emailTemplateRepository,
                        TemplateEngine templateEngine) {
        this.javaMailSender = javaMailSender;
        this.emailTemplateRepository = emailTemplateRepository;
        this.templateEngine = templateEngine;
    }
    
    /**
     * Sends an email notification using the notification entity.
     * 
     * @param notification The notification entity containing recipient and content
     * @return true if the email was sent successfully, false otherwise
     */
    public Boolean sendEmail(Notification notification) {
        try {
            logger.debug("Sending email notification to recipient: {}", notification.getRecipientId());
            
            if (!validateEmailAddress(notification.getRecipientId())) {
                String errorMsg = "Invalid email address format: " + notification.getRecipientId();
                logger.error(errorMsg);
                notification.markAsFailed(errorMsg);
                return false;
            }
            
            MimeMessage message = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setTo(notification.getRecipientId());
            helper.setSubject(notification.getSubject());
            helper.setText(notification.getContent(), true); // true indicates HTML content
            
            javaMailSender.send(message);
            notification.markAsSent();
            
            logger.info("Email notification sent successfully to: {}", notification.getRecipientId());
            return true;
        } catch (MailException | MessagingException e) {
            String errorMsg = "Failed to send email notification: " + e.getMessage();
            logger.error(errorMsg, e);
            notification.markAsFailed(errorMsg);
            return false;
        }
    }
    
    /**
     * Sends an HTML email to the specified recipient.
     * 
     * @param to The recipient email address
     * @param subject The email subject
     * @param htmlContent The HTML content of the email
     * @return true if the email was sent successfully, false otherwise
     */
    public Boolean sendHtmlEmail(String to, String subject, String htmlContent) {
        try {
            if (!validateEmailAddress(to)) {
                logger.error("Invalid email address format: {}", to);
                return false;
            }
            
            MimeMessage message = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlContent, true); // true indicates HTML content
            
            javaMailSender.send(message);
            logger.info("HTML email sent successfully to: {}", to);
            return true;
        } catch (MailException | MessagingException e) {
            logger.error("Failed to send HTML email: {}", e.getMessage(), e);
            return false;
        }
    }
    
    /**
     * Sends an email using a template with variable substitution.
     * 
     * @param to The recipient email address
     * @param templateName The name of the template to use
     * @param variables The variables to substitute in the template
     * @return true if the email was sent successfully, false otherwise
     */
    public Boolean sendTemplatedEmail(String to, String templateName, Map<String, Object> variables) {
        try {
            if (!validateEmailAddress(to)) {
                logger.error("Invalid email address format: {}", to);
                return false;
            }
            
            // Find the template
            Optional<EmailTemplate> templateOpt = emailTemplateRepository.findByTemplateId(
                emailTemplateRepository.findBySubjectContaining(templateName)
                    .stream()
                    .findFirst()
                    .map(EmailTemplate::getTemplateId)
                    .orElse(null)
            );
            
            if (!templateOpt.isPresent()) {
                logger.error("Email template not found: {}", templateName);
                return false;
            }
            
            EmailTemplate template = templateOpt.get();
            
            // Process template content with Thymeleaf
            Context context = new Context();
            variables.forEach(context::setVariable);
            
            String htmlContent;
            if (template.getHtmlContent().contains("th:")) {
                // If the template contains Thymeleaf expressions, process it
                htmlContent = templateEngine.process(template.getHtmlContent(), context);
            } else {
                // Otherwise use the simple variable replacement method
                htmlContent = template.processContent(variables);
            }
            
            MimeMessage message = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setTo(to);
            
            // Process subject with variables too if needed
            String subject = template.getSubject();
            for (Map.Entry<String, Object> entry : variables.entrySet()) {
                subject = subject.replace("${" + entry.getKey() + "}", 
                    entry.getValue() == null ? "" : entry.getValue().toString());
            }
            helper.setSubject(subject);
            
            // Set from address and name if available
            if (template.getFromName() != null && !template.getFromName().isEmpty()) {
                helper.setFrom(new InternetAddress(template.getFromAddress(), template.getFromName()));
            } else {
                helper.setFrom(template.getFromAddress());
            }
            
            helper.setText(htmlContent, true);
            
            // If text version is available, set it as alternative
            // TODO: Add proper text version handling with a separate template
            
            javaMailSender.send(message);
            logger.info("Templated email '{}' sent successfully to: {}", templateName, to);
            return true;
        } catch (MailException | MessagingException e) {
            logger.error("Failed to send templated email: {}", e.getMessage(), e);
            return false;
        } catch (UnsupportedEncodingException e) {
            logger.error("Failed to set sender name: {}", e.getMessage(), e);
            return false;
        }
    }
    
    /**
     * Validates an email address format using regex pattern matching.
     * This is a basic validation and does not check if the email actually exists.
     * 
     * @param email The email address to validate
     * @return true if the email format is valid, false otherwise
     */
    public Boolean validateEmailAddress(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        
        return EMAIL_PATTERN.matcher(email).matches();
    }
    
    /**
     * Internal method to create a notification tracking record for an email.
     * 
     * @param to Recipient email address
     * @param subject Email subject
     * @param content Email content
     * @return A new Notification entity
     */
    // FIXME: This method needs integration with the notification repository
    private Notification createEmailNotificationRecord(String to, String subject, String content) {
        // Create a new notification record
        Notification notification = new Notification();
        notification.setRecipientId(to);
        notification.setChannel(com.gradlemedium206.notification.model.NotificationChannel.EMAIL);
        notification.setSubject(subject);
        notification.setContent(content);
        
        // TODO: Save the notification to repository and return
        return notification;
    }
    
    /**
     * Processes an email template with the given variables using Thymeleaf.
     * 
     * @param templateContent The HTML template content
     * @param variables The variables to substitute in the template
     * @return Processed HTML content
     */
    public String processTemplateWithThymeleaf(String templateContent, Map<String, Object> variables) {
        Context context = new Context();
        variables.forEach(context::setVariable);
        return templateEngine.process(templateContent, context);
    }
}