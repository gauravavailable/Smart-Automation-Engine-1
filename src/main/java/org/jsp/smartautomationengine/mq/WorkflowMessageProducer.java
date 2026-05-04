package org.jsp.smartautomationengine.mq;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.jsp.smartautomationengine.dto.WorkflowMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class WorkflowMessageProducer {

    private static final Logger LOGGER = LoggerFactory.getLogger(WorkflowMessageProducer.class);
    
    private static final String WORKFLOW_QUEUE = "workflow:queue";
    private static final String WORKFLOW_PRIORITY_QUEUE = "workflow:priority:queue";
    private static final String WORKFLOW_DLQ = "workflow:dlq"; // Dead Letter Queue

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    public void sendMessage(WorkflowMessage message) {
        try {
            String messageJson = objectMapper.writeValueAsString(message);
            String queue = getQueueByPriority(message.getPriority());
            
            LOGGER.info("Sending message {} to queue {} for workflow: {}", 
                    message.getMessageId(), queue, message.getWorkflowCode());
            
            // Send message to Redis list (queue)
            redisTemplate.opsForList().rightPush(queue, messageJson);
            
            // Set TTL for the message if timeout is specified
            if (message.getTimeoutSeconds() != null && message.getTimeoutSeconds() > 0) {
                redisTemplate.expire(queue, message.getTimeoutSeconds(), TimeUnit.SECONDS);
            }
            
            LOGGER.debug("Message {} sent successfully to queue {}", message.getMessageId(), queue);
            
        } catch (JsonProcessingException e) {
            LOGGER.error("Failed to serialize message {} for workflow: {}", 
                    message.getMessageId(), message.getWorkflowCode(), e);
            throw new RuntimeException("Failed to serialize workflow message", e);
        } catch (Exception e) {
            LOGGER.error("Failed to send message {} to queue for workflow: {}", 
                    message.getMessageId(), message.getWorkflowCode(), e);
            throw new RuntimeException("Failed to send workflow message", e);
        }
    }

    public void sendPriorityMessage(WorkflowMessage message) {
        message.setPriority("HIGH");
        sendMessage(message);
    }

    public void sendDelayedMessage(WorkflowMessage message, long delaySeconds) {
        try {
            String messageJson = objectMapper.writeValueAsString(message);
            String delayedQueue = WORKFLOW_QUEUE + ":delayed";
            
            LOGGER.info("Sending delayed message {} with delay {} seconds for workflow: {}", 
                    message.getMessageId(), delaySeconds, message.getWorkflowCode());
            
            // Store in delayed queue with timestamp
            String delayedKey = delayedQueue + ":" + (System.currentTimeMillis() + (delaySeconds * 1000));
            redisTemplate.opsForValue().set(delayedKey, messageJson, delaySeconds, TimeUnit.SECONDS);
            
        } catch (JsonProcessingException e) {
            LOGGER.error("Failed to serialize delayed message {} for workflow: {}", 
                    message.getMessageId(), message.getWorkflowCode(), e);
            throw new RuntimeException("Failed to serialize delayed workflow message", e);
        }
    }

    public void sendToDeadLetterQueue(WorkflowMessage message, String reason) {
        try {
            message.setPriority("DEAD");
            message.getMetadata().put("dlq_reason", reason);
            message.getMetadata().put("dlq_timestamp", System.currentTimeMillis());
            
            String messageJson = objectMapper.writeValueAsString(message);
            
            LOGGER.warn("Sending message {} to dead letter queue. Reason: {}, Workflow: {}", 
                    message.getMessageId(), reason, message.getWorkflowCode());
            
            redisTemplate.opsForList().rightPush(WORKFLOW_DLQ, messageJson);
            
        } catch (JsonProcessingException e) {
            LOGGER.error("Failed to serialize DLQ message {} for workflow: {}", 
                    message.getMessageId(), message.getWorkflowCode(), e);
        }
    }

    public long getQueueSize(String priority) {
        String queue = getQueueByPriority(priority);
        return redisTemplate.opsForList().size(queue);
    }

    public long getDeadLetterQueueSize() {
        return redisTemplate.opsForList().size(WORKFLOW_DLQ);
    }

    private String getQueueByPriority(String priority) {
        switch (priority) {
            case "HIGH":
            case "URGENT":
                return WORKFLOW_PRIORITY_QUEUE;
            default:
                return WORKFLOW_QUEUE;
        }
    }
}
