package com.gradlemedium206.paymentgateway.service;

import com.gradlemedium206.paymentgateway.dto.ComplianceReport;
import com.gradlemedium206.paymentgateway.entity.Payment;
import com.gradlemedium206.paymentgateway.entity.PaymentAudit;
import com.gradlemedium206.paymentgateway.repository.PaymentAuditRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for maintaining payment audit trails and compliance logging with comprehensive audit capabilities.
 * Responsible for recording payment events, retrieving audit trails, and generating compliance reports.
 * 
 * @author GradleMedium206 PaymentGateway Team
 * @version 1.0
 */
@Service
public class PaymentAuditService {

    private static final Logger logger = LoggerFactory.getLogger(PaymentAuditService.class);
    
    // Common event types
    public static final String EVENT_PAYMENT_CREATED = "PAYMENT_CREATED";
    public static final String EVENT_PAYMENT_UPDATED = "PAYMENT_UPDATED";
    public static final String EVENT_PAYMENT_COMPLETED = "PAYMENT_COMPLETED";
    public static final String EVENT_PAYMENT_FAILED = "PAYMENT_FAILED";
    public static final String EVENT_PAYMENT_REFUNDED = "PAYMENT_REFUNDED";
    public static final String EVENT_MANUAL_ADJUSTMENT = "MANUAL_ADJUSTMENT";
    
    private final PaymentAuditRepository auditRepository;

    /**
     * Constructor for dependency injection
     * 
     * @param auditRepository repository for payment audit operations
     */
    @Autowired
    public PaymentAuditService(PaymentAuditRepository auditRepository) {
        this.auditRepository = auditRepository;
    }

    /**
     * Records a payment audit event with the provided details.
     * 
     * @param payment the payment entity associated with this audit event
     * @param eventType the type of audit event (e.g., "PAYMENT_CREATED")
     * @param description detailed description of the audit event
     */
    @Transactional
    public void auditPaymentEvent(Payment payment, String eventType, String description) {
        if (payment == null) {
            logger.warn("Attempted to audit event for null payment: {}", eventType);
            return;
        }
        
        try {
            // Create audit record with basic information
            PaymentAudit audit = PaymentAudit.create(payment, eventType, description);
            
            // Try to add user information if available from request context
            addUserInfoIfAvailable(audit);
            
            // Save the audit record
            auditRepository.save(audit);
            
            logger.debug("Audit event recorded: {} for payment {}", eventType, payment.getId());
        } catch (Exception e) {
            // Log error but don't fail the calling operation due to audit failure
            logger.error("Failed to record audit event: {} for payment {}", eventType, payment.getId(), e);
        }
    }
    
    /**
     * Records a payment audit event with value change tracking.
     * 
     * @param payment the payment entity associated with this audit event
     * @param eventType the type of audit event
     * @param description detailed description of the audit event
     * @param oldValue the previous value before change
     * @param newValue the new value after change
     */
    @Transactional
    public void auditPaymentValueChange(Payment payment, String eventType, 
            String description, String oldValue, String newValue) {
        if (payment == null) {
            logger.warn("Attempted to audit value change for null payment: {}", eventType);
            return;
        }
        
        try {
            // Create audit record with value change tracking
            PaymentAudit audit = PaymentAudit.create(payment, eventType, description)
                    .withValueChange(oldValue, newValue);
            
            // Try to add user information if available from request context
            addUserInfoIfAvailable(audit);
            
            // Save the audit record
            auditRepository.save(audit);
            
            logger.debug("Audit value change recorded: {} for payment {}", eventType, payment.getId());
        } catch (Exception e) {
            // Log error but don't fail the calling operation due to audit failure
            logger.error("Failed to record audit value change: {} for payment {}", 
                    eventType, payment.getId(), e);
        }
    }

    /**
     * Retrieves the complete audit trail for a specific payment.
     * 
     * @param paymentId the ID of the payment
     * @return a list of audit records for the specified payment, ordered by timestamp (most recent first)
     */
    @Transactional(readOnly = true)
    public List<PaymentAudit> getAuditTrail(String paymentId) {
        if (paymentId == null || paymentId.trim().isEmpty()) {
            logger.warn("Attempted to retrieve audit trail with null or empty payment ID");
            return Collections.emptyList();
        }
        
        List<PaymentAudit> auditTrail = auditRepository.findByPaymentId(paymentId);
        
        logger.debug("Retrieved {} audit records for payment {}", 
                auditTrail != null ? auditTrail.size() : 0, paymentId);
                
        return auditTrail != null ? auditTrail : Collections.emptyList();
    }
    
    /**
     * Retrieves the audit trail for a specific payment filtered by event type.
     * 
     * @param paymentId the ID of the payment
     * @param eventType the type of audit event to filter by
     * @return a list of matching audit records
     */
    @Transactional(readOnly = true)
    public List<PaymentAudit> getAuditTrailByEventType(String paymentId, String eventType) {
        if (paymentId == null || paymentId.trim().isEmpty()) {
            logger.warn("Attempted to retrieve audit trail with null or empty payment ID");
            return Collections.emptyList();
        }
        
        List<PaymentAudit> auditTrail = auditRepository.findByPaymentIdAndEventType(paymentId, eventType);
        
        logger.debug("Retrieved {} audit records of type {} for payment {}", 
                auditTrail != null ? auditTrail.size() : 0, eventType, paymentId);
                
        return auditTrail != null ? auditTrail : Collections.emptyList();
    }
    
    /**
     * Generates a compliance report for payments within the specified date range.
     * The report contains various audit statistics and compliance indicators.
     * 
     * @param startDate the beginning of the date range for the report
     * @param endDate the end of the date range for the report
     * @return a compliance report containing audit statistics and compliance information
     */
    @Transactional(readOnly = true)
    public ComplianceReport generateComplianceReport(LocalDateTime startDate, LocalDateTime endDate) {
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("Start and end dates cannot be null");
        }
        
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("Start date cannot be after end date");
        }
        
        logger.info("Generating compliance report from {} to {}", startDate, endDate);
        
        // Create report with basic information
        String reportId = UUID.randomUUID().toString();
        ComplianceReport report = new ComplianceReport(reportId, startDate, endDate);
        report.setGeneratedBy("PaymentAuditService");
        
        try {
            // Fetch all audit records for the specified period
            List<PaymentAudit> auditRecords = auditRepository.findByTimestampBetween(startDate, endDate);
            
            if (CollectionUtils.isEmpty(auditRecords)) {
                logger.info("No audit records found for compliance report period");
                report.setTotalEventCount(0);
                return report;
            }
            
            // Set total event count
            report.setTotalEventCount(auditRecords.size());
            
            // Calculate event type distribution
            Map<String, Integer> eventTypeDistribution = new HashMap<>();
            for (PaymentAudit audit : auditRecords) {
                String eventType = audit.getEventType();
                eventTypeDistribution.put(eventType, 
                        eventTypeDistribution.getOrDefault(eventType, 0) + 1);
            }
            report.setEventTypeDistribution(eventTypeDistribution);
            
            // Find failed transactions
            List<String> failedTransactions = auditRecords.stream()
                    .filter(audit -> EVENT_PAYMENT_FAILED.equals(audit.getEventType()))
                    .map(audit -> audit.getPayment().getId())
                    .distinct()
                    .collect(Collectors.toList());
            report.setFailedTransactions(failedTransactions);
            
            // Find manually adjusted transactions
            List<String> manualAdjustments = auditRecords.stream()
                    .filter(audit -> EVENT_MANUAL_ADJUSTMENT.equals(audit.getEventType()))
                    .map(audit -> audit.getPayment().getId())
                    .distinct()
                    .collect(Collectors.toList());
            report.setManuallyAdjustedTransactions(manualAdjustments);
            
            // Find potential fraud events - looking for suspicious patterns
            // This is a simple implementation that could be enhanced with more sophisticated fraud detection
            List<String> potentialFraudEvents = findPotentialFraudEvents(auditRecords);
            report.setPotentialFraudEvents(potentialFraudEvents);
            
            // Calculate payment method distribution (requires joining with payment entity)
            // This would be more efficient with a dedicated query, but for simplicity, we'll process in memory
            Map<String, Integer> paymentMethodCounts = new HashMap<>();
            Set<String> processedPaymentIds = new HashSet<>();
            
            for (PaymentAudit audit : auditRecords) {
                String paymentId = audit.getPayment().getId();
                
                // Process each payment only once
                if (!processedPaymentIds.contains(paymentId)) {
                    String paymentMethod = audit.getPayment().getPaymentMethod().toString();
                    paymentMethodCounts.put(paymentMethod, 
                            paymentMethodCounts.getOrDefault(paymentMethod, 0) + 1);
                    processedPaymentIds.add(paymentId);
                }
            }
            report.setPaymentMethodDistribution(paymentMethodCounts);
            
            logger.info("Compliance report generated with ID: {}, containing {} events", 
                    reportId, report.getTotalEventCount());
            
            return report;
            
        } catch (Exception e) {
            logger.error("Error generating compliance report", e);
            throw new RuntimeException("Failed to generate compliance report", e);
        }
    }
    
    /**
     * Helper method to identify potential fraud events based on audit patterns.
     * This is a simplified implementation that could be enhanced with more sophisticated fraud detection.
     *
     * @param auditRecords the list of audit records to analyze
     * @return a list of payment IDs with potential fraud indicators
     */
    private List<String> findPotentialFraudEvents(List<PaymentAudit> auditRecords) {
        // This is a simplified implementation - in a real system this would be much more sophisticated
        Set<String> suspiciousPaymentIds = new HashSet<>();
        
        // Group audits by payment ID
        Map<String, List<PaymentAudit>> auditsByPayment = auditRecords.stream()
                .collect(Collectors.groupingBy(audit -> audit.getPayment().getId()));
        
        // Look for suspicious patterns in each payment's audit trail
        for (Map.Entry<String, List<PaymentAudit>> entry : auditsByPayment.entrySet()) {
            String paymentId = entry.getKey();
            List<PaymentAudit> paymentAudits = entry.getValue();
            
            // Multiple failed attempts followed by success might be suspicious
            long failedCount = paymentAudits.stream()
                    .filter(audit -> EVENT_PAYMENT_FAILED.equals(audit.getEventType()))
                    .count();
                    
            boolean hasSuccess = paymentAudits.stream()
                    .anyMatch(audit -> EVENT_PAYMENT_COMPLETED.equals(audit.getEventType()));
                    
            // If there were 3+ failures followed by success, flag as suspicious
            if (failedCount >= 3 && hasSuccess) {
                suspiciousPaymentIds.add(paymentId);
            }
            
            // Look for multiple IP addresses in a short time period
            Set<String> distinctIpAddresses = paymentAudits.stream()
                    .map(PaymentAudit::getIpAddress)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());
                    
            // If 3+ different IPs were used for the same payment, that's suspicious
            if (distinctIpAddresses.size() >= 3) {
                suspiciousPaymentIds.add(paymentId);
            }
            
            // TODO: Add more sophisticated fraud detection patterns
        }
        
        return new ArrayList<>(suspiciousPaymentIds);
    }
    
    /**
     * Helper method to add user information to an audit record if available from the current request.
     * This extracts user ID from authenticated principal and IP address from request.
     *
     * @param audit the audit record to update with user information
     */
    private void addUserInfoIfAvailable(PaymentAudit audit) {
        try {
            // Try to get request attributes if we're in a web request context
            ServletRequestAttributes requestAttributes = 
                    (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            
            if (requestAttributes != null) {
                // Extract IP address
                String ipAddress = requestAttributes.getRequest().getRemoteAddr();
                
                // Extract user ID from security context - simplified implementation
                // In a real app, you would get this from the SecurityContextHolder
                String userId = "system"; // Default to system if no authenticated user
                
                // Update the audit record with user information
                audit.withUserInfo(userId, ipAddress);
            } else {
                // No request context available (e.g., background process)
                audit.withUserInfo("system", null);
            }
        } catch (Exception e) {
            logger.debug("Could not add user information to audit record", e);
            // Default to system user if there was an error
            audit.withUserInfo("system", null);
        }
    }
}