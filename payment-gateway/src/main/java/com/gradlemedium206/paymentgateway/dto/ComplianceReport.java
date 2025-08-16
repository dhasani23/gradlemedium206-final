package com.gradlemedium206.paymentgateway.dto;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Data Transfer Object representing a compliance report generated from payment audit data.
 * Contains summarized audit information for compliance monitoring and reporting purposes.
 *
 * @author GradleMedium206 PaymentGateway Team
 * @version 1.0
 */
public class ComplianceReport {

    private String reportId;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private LocalDateTime generatedAt;
    private int totalEventCount;
    private Map<String, Integer> eventTypeDistribution;
    private Map<String, Integer> paymentMethodDistribution;
    private List<String> failedTransactions;
    private List<String> manuallyAdjustedTransactions;
    private List<String> potentialFraudEvents;
    private String generatedBy;

    /**
     * Default constructor
     */
    public ComplianceReport() {
        this.generatedAt = LocalDateTime.now();
        this.eventTypeDistribution = new HashMap<>();
        this.paymentMethodDistribution = new HashMap<>();
    }

    /**
     * Constructor with required parameters
     *
     * @param reportId unique identifier for the report
     * @param startDate start date for the reporting period
     * @param endDate end date for the reporting period
     */
    public ComplianceReport(String reportId, LocalDateTime startDate, LocalDateTime endDate) {
        this();
        this.reportId = reportId;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    /**
     * Adds event type count to the distribution map
     * 
     * @param eventType type of event
     * @param count number of occurrences
     */
    public void addEventTypeCount(String eventType, int count) {
        this.eventTypeDistribution.put(eventType, count);
    }

    /**
     * Adds payment method count to the distribution map
     * 
     * @param paymentMethod payment method
     * @param count number of occurrences
     */
    public void addPaymentMethodCount(String paymentMethod, int count) {
        this.paymentMethodDistribution.put(paymentMethod, count);
    }

    /**
     * Checks if the report contains any potential fraud events
     * 
     * @return true if potential fraud events were detected
     */
    public boolean hasPotentialFraudEvents() {
        return potentialFraudEvents != null && !potentialFraudEvents.isEmpty();
    }

    /**
     * Checks if the report contains any manually adjusted transactions
     * 
     * @return true if manual adjustments were detected
     */
    public boolean hasManualAdjustments() {
        return manuallyAdjustedTransactions != null && !manuallyAdjustedTransactions.isEmpty();
    }

    // Getters and Setters

    public String getReportId() {
        return reportId;
    }

    public void setReportId(String reportId) {
        this.reportId = reportId;
    }

    public LocalDateTime getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDateTime startDate) {
        this.startDate = startDate;
    }

    public LocalDateTime getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDateTime endDate) {
        this.endDate = endDate;
    }

    public LocalDateTime getGeneratedAt() {
        return generatedAt;
    }

    public void setGeneratedAt(LocalDateTime generatedAt) {
        this.generatedAt = generatedAt;
    }

    public int getTotalEventCount() {
        return totalEventCount;
    }

    public void setTotalEventCount(int totalEventCount) {
        this.totalEventCount = totalEventCount;
    }

    public Map<String, Integer> getEventTypeDistribution() {
        return eventTypeDistribution;
    }

    public void setEventTypeDistribution(Map<String, Integer> eventTypeDistribution) {
        this.eventTypeDistribution = eventTypeDistribution;
    }

    public Map<String, Integer> getPaymentMethodDistribution() {
        return paymentMethodDistribution;
    }

    public void setPaymentMethodDistribution(Map<String, Integer> paymentMethodDistribution) {
        this.paymentMethodDistribution = paymentMethodDistribution;
    }

    public List<String> getFailedTransactions() {
        return failedTransactions;
    }

    public void setFailedTransactions(List<String> failedTransactions) {
        this.failedTransactions = failedTransactions;
    }

    public List<String> getManuallyAdjustedTransactions() {
        return manuallyAdjustedTransactions;
    }

    public void setManuallyAdjustedTransactions(List<String> manuallyAdjustedTransactions) {
        this.manuallyAdjustedTransactions = manuallyAdjustedTransactions;
    }

    public List<String> getPotentialFraudEvents() {
        return potentialFraudEvents;
    }

    public void setPotentialFraudEvents(List<String> potentialFraudEvents) {
        this.potentialFraudEvents = potentialFraudEvents;
    }

    public String getGeneratedBy() {
        return generatedBy;
    }

    public void setGeneratedBy(String generatedBy) {
        this.generatedBy = generatedBy;
    }

    @Override
    public String toString() {
        return "ComplianceReport{" +
                "reportId='" + reportId + '\'' +
                ", startDate=" + startDate +
                ", endDate=" + endDate +
                ", generatedAt=" + generatedAt +
                ", totalEventCount=" + totalEventCount +
                ", eventTypes=" + eventTypeDistribution.size() +
                ", paymentMethods=" + paymentMethodDistribution.size() +
                ", failedTransactions=" + (failedTransactions != null ? failedTransactions.size() : 0) +
                ", manualAdjustments=" + (manuallyAdjustedTransactions != null ? manuallyAdjustedTransactions.size() : 0) +
                ", potentialFraud=" + (potentialFraudEvents != null ? potentialFraudEvents.size() : 0) +
                '}';
    }
}