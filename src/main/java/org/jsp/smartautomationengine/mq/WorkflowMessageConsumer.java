package org.jsp.smartautomationengine.mq;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.jsp.smartautomationengine.dto.WorkflowMessage;
import org.jsp.smartautomationengine.service.WorkFlowService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

@Service
public class WorkflowMessageConsumer {

    private static final Logger LOGGER = LoggerFactory.getLogger(WorkflowMessageConsumer.class);
    
    private static final String WORKFLOW_QUEUE = "workflow:queue";
    private static final String WORKFLOW_PRIORITY_QUEUE = "workflow:priority:queue";
    private static final String WORKFLOW_DLQ = "workflow:dlq";
    private static final String DELAYED_QUEUE_PREFIX = "workflow:queue:delayed:";

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private WorkFlowService workFlowService;

    @Autowired
    private WorkflowMessageProducer messageProducer;

    @Async
    public CompletableFuture<Void> processMessagesAsync() {
        return CompletableFuture.runAsync(() -> {
            while (true) {
                try {
                    // Process priority queue first
                    processQueue(WORKFLOW_PRIORITY_QUEUE);
                    
                    // Then process normal queue
                    processQueue(WORKFLOW_QUEUE);
                    
                    // Small delay to prevent CPU spinning
                    Thread.sleep(100);
                    
                } catch (InterruptedException e) {
                    LOGGER.info("Message consumer interrupted");
                    Thread.currentThread().interrupt();
                    break;
                } catch (Exception e) {
                    LOGGER.error("Error in message consumer loop", e);
                    try {
                        Thread.sleep(1000); // Wait before retry
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }
        });
    }

    private void processQueue(String queueName) {
        try {
            String messageJson = redisTemplate.opsForList().leftPop(queueName, 1, TimeUnit.SECONDS);
            
            if (messageJson != null) {
                WorkflowMessage message = parseMessage(messageJson);
                if (message != null) {
                    processMessage(message, queueName);
                }
            }
        } catch (Exception e) {
            LOGGER.error("Error processing queue: {}", queueName, e);
        }
    }

    private void processMessage(WorkflowMessage message, String queueName) {
        LOGGER.info("Processing message {} from queue {} for workflow: {}", 
                message.getMessageId(), queueName, message.getWorkflowCode());
        
        try {
            switch (message.getMessageType()) {
                case "WORKFLOW_PROCESS":
                    processWorkflowMessage(message);
                    break;
                case "WORKFLOW_STATUS_UPDATE":
                    processStatusUpdateMessage(message);
                    break;
                case "WORKFLOW_DELETE":
                    processDeleteMessage(message);
                    break;
                default:
                    LOGGER.warn("Unknown message type: {} for message: {}", 
                            message.getMessageType(), message.getMessageId());
            }
            
            LOGGER.info("Successfully processed message: {}", message.getMessageId());
            
        } catch (Exception e) {
            LOGGER.error("Error processing message: {} for workflow: {}", 
                    message.getMessageId(), message.getWorkflowCode(), e);
            
            handleProcessingError(message, e);
        }
    }

    private void processWorkflowMessage(WorkflowMessage message) {
        LOGGER.debug("Processing workflow message for: {}", message.getWorkflowCode());
        
        // Here you can implement the actual workflow processing logic
        // For now, we'll just log and simulate processing
        
        if (message.getSourceData() != null) {
            // Process BPMN data, create nodes, etc.
            LOGGER.debug("Processing BPMN data for workflow: {}", message.getWorkflowCode());
            
            // Simulate processing time
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        
        LOGGER.info("Workflow processing completed for: {}", message.getWorkflowCode());
    }

    private void processStatusUpdateMessage(WorkflowMessage message) {
        LOGGER.debug("Processing status update for workflow: {}", message.getWorkflowCode());
        
        // Implement status update logic
        // This could involve updating workflow status, notifying users, etc.
        
        LOGGER.info("Status update completed for workflow: {}", message.getWorkflowCode());
    }

    private void processDeleteMessage(WorkflowMessage message) {
        LOGGER.debug("Processing delete request for workflow: {}", message.getWorkflowCode());
        
        // Implement workflow deletion logic
        try {
            boolean deleted = workFlowService.deleteWorkflow(message.getWorkflowCode(), message.getTenantId());
            if (deleted) {
                LOGGER.info("Workflow {} deleted successfully", message.getWorkflowCode());
            } else {
                LOGGER.warn("Workflow {} not found for deletion", message.getWorkflowCode());
            }
        } catch (Exception e) {
            LOGGER.error("Error deleting workflow: {}", message.getWorkflowCode(), e);
            throw e; // Re-throw to trigger retry logic
        }
    }

    private void handleProcessingError(WorkflowMessage message, Exception error) {
        message.setRetryCount(message.getRetryCount() + 1);
        
        if (message.getRetryCount() < message.getMaxRetries()) {
            LOGGER.warn("Retrying message {} (attempt {}/{})", 
                    message.getMessageId(), message.getRetryCount(), message.getMaxRetries());
            
            // Exponential backoff: wait longer with each retry
            long backoffSeconds = (long) Math.pow(2, message.getRetryCount());
            messageProducer.sendDelayedMessage(message, backoffSeconds);
            
        } else {
            LOGGER.error("Max retries exceeded for message: {}, sending to DLQ", message.getMessageId());
            messageProducer.sendToDeadLetterQueue(message, error.getMessage());
        }
    }

    @Scheduled(fixedDelay = 5000) // Check every 5 seconds
    public void processDelayedMessages() {
        try {
            long currentTime = System.currentTimeMillis();
            String pattern = DELAYED_QUEUE_PREFIX + "*";
            
            redisTemplate.keys(pattern).stream()
                .filter(key -> {
                    try {
                        long timestamp = Long.parseLong(key.substring(DELAYED_QUEUE_PREFIX.length()));
                        return timestamp <= currentTime;
                    } catch (NumberFormatException e) {
                        return false;
                    }
                })
                .forEach(key -> {
                    try {
                        String messageJson = redisTemplate.opsForValue().get(key);
                        if (messageJson != null) {
                            WorkflowMessage message = parseMessage(messageJson);
                            if (message != null) {
                                LOGGER.info("Processing delayed message: {}", message.getMessageId());
                                processMessage(message, WORKFLOW_QUEUE);
                            }
                        }
                        redisTemplate.delete(key);
                    } catch (Exception e) {
                        LOGGER.error("Error processing delayed message from key: {}", key, e);
                    }
                });
                
        } catch (Exception e) {
            LOGGER.error("Error in delayed message processing", e);
        }
    }

    @Scheduled(fixedDelay = 30000) // Check every 30 seconds
    public void monitorQueueHealth() {
        try {
            long normalQueueSize = messageProducer.getQueueSize("NORMAL");
            long priorityQueueSize = messageProducer.getQueueSize("HIGH");
            long dlqSize = messageProducer.getDeadLetterQueueSize();
            
            LOGGER.info("Queue health - Normal: {}, Priority: {}, DLQ: {}", 
                    normalQueueSize, priorityQueueSize, dlqSize);
            
            // Alert if queues are getting too large
            if (normalQueueSize > 1000) {
                LOGGER.warn("Normal queue size is high: {}", normalQueueSize);
            }
            if (priorityQueueSize > 100) {
                LOGGER.warn("Priority queue size is high: {}", priorityQueueSize);
            }
            if (dlqSize > 50) {
                LOGGER.warn("Dead letter queue size is high: {}", dlqSize);
            }
            
        } catch (Exception e) {
            LOGGER.error("Error monitoring queue health", e);
        }
    }

    private WorkflowMessage parseMessage(String messageJson) {
        try {
            return objectMapper.readValue(messageJson, WorkflowMessage.class);
        } catch (JsonProcessingException e) {
            LOGGER.error("Failed to parse message: {}", messageJson, e);
            return null;
        }
    }
}
