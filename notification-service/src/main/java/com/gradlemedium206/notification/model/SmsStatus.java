package com.gradlemedium206.notification.model;

/**
 * Enum representing the possible statuses of an SMS message.
 */
public enum SmsStatus {
    PENDING,   // Message has been accepted for delivery but not yet sent
    SENDING,   // Message is currently being sent
    SENT,      // Message has been sent to the carrier
    DELIVERED, // Message has been confirmed delivered to the recipient
    FAILED,    // Message failed to be delivered
    UNKNOWN    // Status could not be determined
}