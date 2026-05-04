package org.jsp.smartautomationengine.mq;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class MQMonitoringService implements HealthIndicator {

    private static final Logger LOGGER = LoggerFactory.getLogger(MQMonitoringService.class);
    
    private static final String WORKFLOW_QUEUE = "workflow:queue";
    private static final String WORKFLOW_PRIORITY_QUEUE = "workflow:priority:queue";
    private static final String WORKFLOW_DLQ = "workflow:dlq";

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private WorkflowMessageProducer messageProducer;

    private final AtomicLong messagesProcessed = new AtomicLong(0);
    private final AtomicLong messagesFailed = new AtomicLong(0);
    private final AtomicLong messagesSentToDLQ = new AtomicLong(0);

    @Scheduled(fixedDelay = 60000) // Every minute
    public void collectMetrics() {
        try {
            long normalQueueSize = redisTemplate.opsForList().size(WORKFLOW_QUEUE);
            long priorityQueueSize = redisTemplate.opsForList().size(WORKFLOW_PRIORITY_QUEUE);
            long dlqSize = redisTemplate.opsForList().size(WORKFLOW_DLQ);

            Map<String, Object> metrics = new HashMap<>();
            metrics.put("normalQueueSize", normalQueueSize);
            metrics.put("priorityQueueSize", priorityQueueSize);
            metrics.put("deadLetterQueueSize", dlqSize);
            metrics.put("messagesProcessed", messagesProcessed.get());
            metrics.put("messagesFailed", messagesFailed.get());
            metrics.put("messagesSentToDLQ", messagesSentToDLQ.get());
            metrics.put("timestamp", LocalDateTime.now());

            LOGGER.info("MQ Metrics: {}", metrics);

            // Alert on queue sizes
            checkQueueSizes(normalQueueSize, priorityQueueSize, dlqSize);

        } catch (Exception e) {
            LOGGER.error("Error collecting MQ metrics", e);
        }
    }

    private void checkQueueSizes(long normalQueueSize, long priorityQueueSize, long dlqSize) {
        if (normalQueueSize > 500) {
            LOGGER.warn("Normal queue size is high: {} messages", normalQueueSize);
        }
        
        if (priorityQueueSize > 100) {
            LOGGER.warn("Priority queue size is high: {} messages", priorityQueueSize);
        }
        
        if (dlqSize > 25) {
            LOGGER.error("Dead letter queue size is critical: {} messages", dlqSize);
        }
    }

    @Scheduled(fixedDelay = 300000) // Every 5 minutes
    public void healthCheck() {
        try {
            // Test Redis connection
            redisTemplate.opsForValue().set("health:check", "ping", 10, java.util.concurrent.TimeUnit.SECONDS);
            String pong = redisTemplate.opsForValue().get("health:check");
            
            if (!"ping".equals(pong)) {
                LOGGER.error("Redis health check failed");
                return;
            }

            // Check queue accessibility
            long normalQueueSize = redisTemplate.opsForList().size(WORKFLOW_QUEUE);
            long priorityQueueSize = redisTemplate.opsForList().size(WORKFLOW_PRIORITY_QUEUE);
            
            LOGGER.info("MQ Health Check - Normal Queue: {}, Priority Queue: {}", 
                    normalQueueSize, priorityQueueSize);

        } catch (Exception e) {
            LOGGER.error("MQ health check failed", e);
        }
    }

    @Scheduled(cron = "0 0 */6 * * *") // Every 6 hours
    public void cleanupExpiredMessages() {
        try {
            LOGGER.info("Starting cleanup of expired messages");
            
            // Clean up delayed messages that are too old
            String pattern = "workflow:queue:delayed:*";
            long currentTime = System.currentTimeMillis();
            long sixHoursAgo = currentTime - (6 * 60 * 60 * 1000);
            
            redisTemplate.keys(pattern).stream()
                .filter(key -> {
                    try {
                        long timestamp = Long.parseLong(key.substring("workflow:queue:delayed:".length()));
                        return timestamp < sixHoursAgo;
                    } catch (NumberFormatException e) {
                        return true; // Clean up malformed keys
                    }
                })
                .forEach(key -> {
                    try {
                        redisTemplate.delete(key);
                        LOGGER.debug("Cleaned up expired delayed message: {}", key);
                    } catch (Exception e) {
                        LOGGER.error("Error cleaning up key: {}", key, e);
                    }
                });
            
            LOGGER.info("Completed cleanup of expired messages");
            
        } catch (Exception e) {
            LOGGER.error("Error during cleanup of expired messages", e);
        }
    }

    @Override
    public Health health() {
        try {
            Map<String, Object> details = new HashMap<>();
            
            // Check Redis connection
            redisTemplate.opsForValue().set("health:mq", "ok", 5, java.util.concurrent.TimeUnit.SECONDS);
            
            long normalQueueSize = redisTemplate.opsForList().size(WORKFLOW_QUEUE);
            long priorityQueueSize = redisTemplate.opsForList().size(WORKFLOW_PRIORITY_QUEUE);
            long dlqSize = redisTemplate.opsForList().size(WORKFLOW_DLQ);
            
            details.put("normalQueueSize", normalQueueSize);
            details.put("priorityQueueSize", priorityQueueSize);
            details.put("deadLetterQueueSize", dlqSize);
            details.put("messagesProcessed", messagesProcessed.get());
            details.put("messagesFailed", messagesFailed.get());
            details.put("messagesSentToDLQ", messagesSentToDLQ.get());
            
            // Determine health status
            if (dlqSize > 50) {
                return Health.down()
                        .withDetails(details)
                        .withDetail("reason", "Dead letter queue size is too high")
                        .build();
            }
            
            if (normalQueueSize > 1000 || priorityQueueSize > 200) {
                return Health.up()
                        .withDetails(details)
                        .withDetail("status", "Warning - Queue sizes are high")
                        .build();
            }
            
            return Health.up()
                    .withDetails(details)
                    .build();
                    
        } catch (Exception e) {
            LOGGER.error("MQ health check failed", e);
            return Health.down()
                    .withDetail("error", e.getMessage())
                    .build();
        }
    }

    // Metrics methods
    public void incrementMessagesProcessed() {
        messagesProcessed.incrementAndGet();
    }

    public void incrementMessagesFailed() {
        messagesFailed.incrementAndGet();
    }

    public void incrementMessagesSentToDLQ() {
        messagesSentToDLQ.incrementAndGet();
    }

    public Map<String, Object> getCurrentMetrics() {
        Map<String, Object> metrics = new HashMap<>();
        
        try {
            metrics.put("normalQueueSize", redisTemplate.opsForList().size(WORKFLOW_QUEUE));
            metrics.put("priorityQueueSize", redisTemplate.opsForList().size(WORKFLOW_PRIORITY_QUEUE));
            metrics.put("deadLetterQueueSize", redisTemplate.opsForList().size(WORKFLOW_DLQ));
            metrics.put("messagesProcessed", messagesProcessed.get());
            metrics.put("messagesFailed", messagesFailed.get());
            metrics.put("messagesSentToDLQ", messagesSentToDLQ.get());
            metrics.put("timestamp", LocalDateTime.now());
        } catch (Exception e) {
            LOGGER.error("Error getting current metrics", e);
            metrics.put("error", e.getMessage());
        }
        
        return metrics;
    }
}
