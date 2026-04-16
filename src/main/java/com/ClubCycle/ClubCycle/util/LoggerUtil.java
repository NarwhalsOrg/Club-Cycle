package com.ClubCycle.ClubCycle.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

import java.util.Map;
import java.util.UUID;

/**
 * Centralized logging utility for the ClubCycle application.
 * Provides methods for consistent logging across all layers.
 */
public class LoggerUtil {

    private static final String TRACE_ID = "traceId";
    private static final String USER_ID = "userId";
    private static final String SESSION_ID = "sessionId";

    /**
     * Generate and set a unique trace ID for request tracking
     */
    public static String generateTraceId() {
        String traceId = UUID.randomUUID().toString();
        MDC.put(TRACE_ID, traceId);
        return traceId;
    }

    /**
     * Set trace ID manually
     */
    public static void setTraceId(String traceId) {
        MDC.put(TRACE_ID, traceId);
    }

    /**
     * Get current trace ID
     */
    public static String getTraceId() {
        return MDC.get(TRACE_ID);
    }

    /**
     * Set user ID in MDC for request context
     */
    public static void setUserId(String userId) {
        MDC.put(USER_ID, userId);
    }

    /**
     * Set session ID in MDC
     */
    public static void setSessionId(String sessionId) {
        MDC.put(SESSION_ID, sessionId);
    }

    /**
     * Clear MDC context
     */
    public static void clearContext() {
        MDC.clear();
    }

    /**
     * Log data flow information
     */
    public static void logDataFlow(Logger logger, String stage, String data) {
        logger.info("[DATA FLOW] Stage: {}, Data: {}", stage, data);
    }

    /**
     * Log method entry with parameters
     */
    public static void logMethodEntry(Logger logger, String methodName, Map<String, Object> params) {
        logger.debug("[METHOD ENTRY] {}: Parameters = {}", methodName, params);
    }

    /**
     * Log method exit with result
     */
    public static void logMethodExit(Logger logger, String methodName, Object result, long duration) {
        logger.debug("[METHOD EXIT] {}: Result = {}, Duration = {}ms", methodName, result, duration);
    }

    /**
     * Log connection information
     */
    public static void logConnection(Logger logger, String connectionType, String connectionInfo) {
        logger.info("[CONNECTION] Type: {}, Info: {}", connectionType, connectionInfo);
    }

    /**
     * Log database operation
     */
    public static void logDatabaseOperation(Logger logger, String operation, String query) {
        logger.debug("[DATABASE] Operation: {}, Query: {}", operation, query);
    }

    /**
     * Log API endpoint access
     */
    public static void logEndpointAccess(Logger logger, String endpoint, String method) {
        logger.info("[API ENDPOINT] {} {}", method, endpoint);
    }

    /**
     * Log error with context
     */
    public static void logError(Logger logger, String errorType, String errorMessage, Throwable exception) {
        logger.error("[ERROR] Type: {}, Message: {}", errorType, errorMessage, exception);
    }

    /**
     * Log performance metric
     */
    public static void logPerformance(Logger logger, String operation, long duration) {
        logger.info("[PERFORMANCE] Operation: {}, Duration: {}ms", operation, duration);
    }
}
