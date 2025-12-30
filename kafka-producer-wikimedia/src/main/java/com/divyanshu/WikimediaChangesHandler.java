package com.divyanshu;

import com.launchdarkly.eventsource.MessageEvent;
import com.launchdarkly.eventsource.background.BackgroundEventHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;

public class WikimediaChangesHandler implements BackgroundEventHandler {

    private static final Logger logger = LoggerFactory.getLogger(WikimediaChangesHandler.class);
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final String topic;

    public WikimediaChangesHandler(KafkaTemplate<String, String> kafkaTemplate, String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    @Override
    public void onOpen() {
        logger.info("SSE connection opened successfully!");
    }

    @Override
    public void onMessage(String event, MessageEvent messageEvent) {
        // Log at INFO level so you can see it in your console
        logger.info("Event received: Sending to Kafka topic {}", topic);
        kafkaTemplate.send(topic, messageEvent.getData());
    }

    @Override
    public void onClosed() { logger.info("SSE connection closed"); }

    @Override
    public void onComment(String comment) { }

    @Override
    public void onError(Throwable t) {
        logger.error("Error in stream connection: {}", t.getMessage());
    }
}