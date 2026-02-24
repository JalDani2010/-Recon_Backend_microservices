package com.tekion.recon.shared.util;

public class Constants {
    
    // Kafka Topics
    public static final String TOPIC_VEHICLE_STAGE_CHANGED = "vehicle.stage.changed";
    public static final String TOPIC_TASK_COMPLETED = "task.completed";
    public static final String TOPIC_APPROVAL_REQUESTED = "approval.requested";
    public static final String TOPIC_APPROVAL_DECIDED = "approval.decided";
    
    // Kafka Consumer Groups
    public static final String GROUP_TASK_SERVICE = "task-service-group";
    public static final String GROUP_AUDIT_SERVICE = "audit-service-group";
    public static final String GROUP_APPROVAL_SERVICE = "approval-service-group";
    
    // SLA Thresholds (in hours)
    public static final int SLA_ACQUISITION = 24;
    public static final int SLA_INTERNAL_WORK = 48;
    public static final int SLA_VENDOR_WORK = 72;
    public static final int SLA_APPROVAL_PENDING = 12;
    public static final int SLA_READY_FOR_SALE = 24;
    
    // Bottleneck Detection Thresholds
    public static final int BOTTLENECK_THRESHOLD_HOURS = 48;
    public static final int BOTTLENECK_MIN_VEHICLES = 3;
    
    // AI Model Configuration
    public static final String GROQ_MODEL = "mixtral-8x7b-32768";
    public static final int GROQ_MAX_TOKENS = 1024;
    public static final double GROQ_TEMPERATURE = 0.7;
    
    // Pagination
    public static final int DEFAULT_PAGE_SIZE = 20;
    public static final int MAX_PAGE_SIZE = 100;
    
    // Date/Time Formats
    public static final String DATE_FORMAT = "yyyy-MM-dd";
    public static final String DATETIME_FORMAT = "yyyy-MM-dd'T'HH:mm:ss";
    
    private Constants() {
        // Utility class, prevent instantiation
    }
}

