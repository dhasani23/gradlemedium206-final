package com.gradlemedium206.notification.service;

import com.gradlemedium206.notification.config.TwilioConfig;
import com.gradlemedium206.notification.model.Notification;
import com.gradlemedium206.notification.model.NotificationChannel;
import com.gradlemedium206.notification.model.SmsLog;
import com.gradlemedium206.notification.model.SmsStatus;
import com.gradlemedium206.notification.repository.SmsLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;

import java.time.LocalDateTime;
import java.util.regex.Pattern;

/**
 * Service for handling SMS notifications through Twilio integration 
 * including message formatting and delivery confirmation
 */
@Service
public class SmsService {
    
    private static final Logger logger = LoggerFactory.getLogger(SmsService.class);
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\+[1-9]\\d{1,14}$");
    
    private final TwilioConfig twilioConfig;
    private final SmsLogRepository smsLogRepository;
    
    @Autowired
    public SmsService(TwilioConfig twilioConfig, SmsLogRepository smsLogRepository) {
        this.twilioConfig = twilioConfig;
        this.smsLogRepository = smsLogRepository;
        
        // Initialize Twilio client with account credentials
        try {
            Twilio.init(twilioConfig.getAccountSid(), twilioConfig.getAuthToken());
            logger.info("Twilio client initialized successfully");
        } catch (Exception e) {
            logger.error("Failed to initialize Twilio client", e);
            // FIXME: Consider better exception handling strategy
        }
    }
    
    /**
     * Send an SMS notification based on a notification object
     * 
     * @param notification The notification to be sent as SMS
     * @return True if the SMS was sent successfully, false otherwise
     */
    public Boolean sendSms(Notification notification) {
        if (notification == null || notification.getRecipientId() == null) {
            logger.error("Invalid notification object for SMS delivery");
            return false;
        }
        
        // Ensure this is an SMS notification
        if (notification.getChannel() != NotificationChannel.SMS) {
            logger.error("Cannot send non-SMS notification through SMS service");
            return false;
        }
        
        // In a real application, we would lookup the phone number based on recipientId
        // TODO: Integrate with user service to get the recipient's phone number
        String phoneNumber = getPhoneNumberForUser(notification.getRecipientId());
        
        if (phoneNumber == null) {
            logger.error("Unable to find phone number for recipient: {}", notification.getRecipientId());
            return false;
        }
        
        // Send the SMS
        try {
            SmsLog smsLog = sendSmsToNumber(phoneNumber, notification.getContent());
            
            // Update notification with the delivery status
            if (smsLog != null && smsLog.getStatus() == SmsStatus.SENT) {
                notification.markAsSent();
                logger.info("SMS sent successfully to recipient: {}", notification.getRecipientId());
                return true;
            } else {
                logger.error("Failed to send SMS to recipient: {}", notification.getRecipientId());
                notification.markAsFailed("Failed to deliver SMS");
                return false;
            }
        } catch (Exception e) {
            logger.error("Exception while sending SMS to {}: {}", notification.getRecipientId(), e.getMessage());
            notification.markAsFailed(e.getMessage());
            return false;
        }
    }
    
    /**
     * Send an SMS to a specific phone number
     * 
     * @param phoneNumber The recipient's phone number (E.164 format)
     * @param message The message content to send
     * @return The SmsLog record of the delivery attempt
     */
    public SmsLog sendSmsToNumber(String phoneNumber, String message) {
        if (!validatePhoneNumber(phoneNumber)) {
            logger.error("Invalid phone number format: {}", phoneNumber);
            return createFailedSmsLog(phoneNumber, message, "Invalid phone number format");
        }
        
        if (message == null || message.trim().isEmpty()) {
            logger.error("Empty message content for SMS");
            return createFailedSmsLog(phoneNumber, message, "Empty message content");
        }
        
        try {
            // Create an SmsLog entry before sending
            SmsLog smsLog = new SmsLog();
            smsLog.setPhoneNumber(phoneNumber);
            smsLog.setMessage(message);
            smsLog.setSentAt(LocalDateTime.now());
            smsLog.setFromNumber(twilioConfig.getFromNumber());
            smsLog.setStatus(SmsStatus.PENDING);
            
            // Send message via Twilio
            Message twilioMessage = Message.creator(
                    new PhoneNumber(phoneNumber),
                    new PhoneNumber(twilioConfig.getFromNumber()),
                    message
            ).create();
            
            // Update log with Twilio message details
            smsLog.setTwilioMessageId(twilioMessage.getSid());
            smsLog.setStatus(mapTwilioStatus(twilioMessage.getStatus().toString()));
            
            // Save the updated log
            return smsLogRepository.save(smsLog);
            
        } catch (Exception e) {
            logger.error("Failed to send SMS to {}: {}", phoneNumber, e.getMessage(), e);
            return createFailedSmsLog(phoneNumber, message, e.getMessage());
        }
    }
    
    /**
     * Check SMS delivery status from Twilio
     * 
     * @param twilioMessageId The Twilio message ID to check
     * @return The current delivery status
     */
    public SmsStatus checkDeliveryStatus(String twilioMessageId) {
        if (twilioMessageId == null || twilioMessageId.trim().isEmpty()) {
            logger.error("Invalid Twilio message ID provided");
            return SmsStatus.UNKNOWN;
        }
        
        try {
            // Fetch message status from Twilio API
            Message message = Message.fetcher(twilioMessageId).fetch();
            
            // Map Twilio status to our SmsStatus enum
            SmsStatus status = mapTwilioStatus(message.getStatus().toString());
            
            // Update our local record
            smsLogRepository.findByTwilioMessageId(twilioMessageId)
                    .ifPresent(smsLog -> {
                        smsLog.setStatus(status);
                        if (status == SmsStatus.DELIVERED) {
                            smsLog.setDeliveredAt(LocalDateTime.now());
                        } else if (status == SmsStatus.FAILED) {
                            smsLog.setErrorMessage(message.getErrorMessage());
                        }
                        smsLogRepository.save(smsLog);
                    });
            
            return status;
        } catch (Exception e) {
            logger.error("Failed to check status for message {}: {}", twilioMessageId, e.getMessage());
            return SmsStatus.UNKNOWN;
        }
    }
    
    /**
     * Validate phone number format (E.164 format)
     * 
     * @param phoneNumber The phone number to validate
     * @return True if phone number format is valid, false otherwise
     */
    public Boolean validatePhoneNumber(String phoneNumber) {
        if (phoneNumber == null) return false;
        
        // Basic E.164 format validation using regex
        return PHONE_PATTERN.matcher(phoneNumber).matches();
    }
    
    /**
     * Map Twilio message status to our SmsStatus enum
     */
    private SmsStatus mapTwilioStatus(String twilioStatus) {
        if (twilioStatus == null) return SmsStatus.UNKNOWN;
        
        switch (twilioStatus.toUpperCase()) {
            case "QUEUED":
            case "ACCEPTED":
                return SmsStatus.PENDING;
            case "SENDING":
                return SmsStatus.SENDING;
            case "SENT":
                return SmsStatus.SENT;
            case "DELIVERED":
                return SmsStatus.DELIVERED;
            case "UNDELIVERED":
            case "FAILED":
                return SmsStatus.FAILED;
            default:
                return SmsStatus.UNKNOWN;
        }
    }
    
    /**
     * Helper method to create a failed SmsLog entry
     */
    private SmsLog createFailedSmsLog(String phoneNumber, String message, String errorMessage) {
        SmsLog failedLog = new SmsLog();
        failedLog.setPhoneNumber(phoneNumber);
        failedLog.setMessage(message);
        failedLog.setFromNumber(twilioConfig.getFromNumber());
        failedLog.setSentAt(LocalDateTime.now());
        failedLog.setStatus(SmsStatus.FAILED);
        failedLog.setErrorMessage(errorMessage);
        
        return smsLogRepository.save(failedLog);
    }
    
    /**
     * Helper method to get phone number for a user ID
     * In a real application, this would call a user service or repository
     * 
     * TODO: Replace with actual user service integration
     */
    private String getPhoneNumberForUser(String userId) {
        // This is a placeholder - in a real app, would fetch from user service
        logger.warn("Using placeholder phone number lookup. This should be implemented properly.");
        return "+15551234567"; // Placeholder number
    }
}