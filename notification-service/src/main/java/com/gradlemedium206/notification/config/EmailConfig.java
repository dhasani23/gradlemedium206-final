package com.gradlemedium206.notification.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.spring5.SpringTemplateEngine;
import org.thymeleaf.templatemode.TemplateMode;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;
import org.thymeleaf.templateresolver.ITemplateResolver;

import java.util.Collections;
import java.util.Properties;

/**
 * Configuration class for email-related beans and properties.
 * This includes SMTP settings for JavaMailSender and configuration for the Thymeleaf template engine.
 */
@Configuration
public class EmailConfig {

    @Value("${spring.mail.host:smtp.gmail.com}")
    private String host;

    @Value("${spring.mail.port:587}")
    private int port;

    @Value("${spring.mail.username:}")
    private String username;

    @Value("${spring.mail.password:}")
    private String password;

    @Value("${spring.mail.properties.mail.smtp.auth:true}")
    private String auth;

    @Value("${spring.mail.properties.mail.smtp.starttls.enable:true}")
    private String starttls;

    @Value("${spring.mail.default-encoding:UTF-8}")
    private String defaultEncoding;

    /**
     * Creates and configures a JavaMailSender bean for sending emails.
     * 
     * @return Configured JavaMailSender instance
     */
    @Bean
    public JavaMailSender javaMailSender() {
        JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
        mailSender.setHost(host);
        mailSender.setPort(port);
        
        // Set username and password if provided
        if (username != null && !username.isEmpty()) {
            mailSender.setUsername(username);
        }
        
        if (password != null && !password.isEmpty()) {
            mailSender.setPassword(password);
        }

        Properties props = mailSender.getJavaMailProperties();
        props.put("mail.transport.protocol", "smtp");
        props.put("mail.smtp.auth", auth);
        props.put("mail.smtp.starttls.enable", starttls);
        props.put("mail.debug", "false"); // Set to true for debugging
        
        // Set default encoding
        mailSender.setDefaultEncoding(defaultEncoding);

        return mailSender;
    }

    /**
     * Creates and configures a Thymeleaf template engine for email templates.
     * 
     * @return Configured TemplateEngine instance
     */
    @Bean
    public TemplateEngine emailTemplateEngine() {
        SpringTemplateEngine templateEngine = new SpringTemplateEngine();
        templateEngine.addTemplateResolver(htmlTemplateResolver());
        
        // TODO: Add more template resolvers for different template types if needed
        
        return templateEngine;
    }

    /**
     * Creates a HTML template resolver for Thymeleaf.
     * 
     * @return Configured template resolver for HTML templates
     */
    private ITemplateResolver htmlTemplateResolver() {
        ClassLoaderTemplateResolver templateResolver = new ClassLoaderTemplateResolver();
        templateResolver.setPrefix("templates/email/");
        templateResolver.setSuffix(".html");
        templateResolver.setTemplateMode(TemplateMode.HTML);
        templateResolver.setCharacterEncoding(defaultEncoding);
        templateResolver.setCacheable(false); // Set to true in production
        templateResolver.setOrder(1);
        templateResolver.setCheckExistence(true);
        
        return templateResolver;
    }
    
    /**
     * Returns email configuration properties for use in other components.
     * 
     * @return Properties containing email configuration
     */
    @Bean
    public Properties emailProperties() {
        Properties properties = new Properties();
        properties.put("mail.smtp.host", host);
        properties.put("mail.smtp.port", port);
        properties.put("mail.smtp.auth", auth);
        properties.put("mail.smtp.starttls.enable", starttls);
        
        // FIXME: Add more sophisticated configuration options as needed
        
        return properties;
    }
}