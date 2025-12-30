package com.divyanshu;

import com.launchdarkly.eventsource.EventSource;
import com.launchdarkly.eventsource.background.BackgroundEventHandler;
import com.launchdarkly.eventsource.background.BackgroundEventSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import java.net.URI;
import java.util.concurrent.TimeUnit;
import okhttp3.Headers;


@Service
public class WikimediaChangesProducer {
    private final KafkaTemplate<String, String> kafkaTemplate;

    @Value("${spring.kafka.topic.name}")
    private String topicName;

    public WikimediaChangesProducer(KafkaTemplate<String, String> kafkaTemplate)
    {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendMessage() throws InterruptedException {
        URI streamUri = URI.create("https://stream.wikimedia.org/v2/stream/recentchange");
        BackgroundEventHandler eventHandler = new WikimediaChangesHandler(kafkaTemplate, topicName);

        // 1. Create Headers to avoid 403 Forbidden the wikimedia doest not allow default requests --> thinks a bot is requesting so it blocked so create custom headers
        okhttp3.Headers headers = new okhttp3.Headers.Builder()
                .add("User-Agent", "Spring-Boot-Kafka-Producer-Divyanshu")
                .build();

        // 2. Configure the Connection Strategy with headers
        com.launchdarkly.eventsource.HttpConnectStrategy connectStrategy =
                com.launchdarkly.eventsource.HttpConnectStrategy.http(streamUri)
                        .headers(headers);

        // 3. Create the Builder using the connectStrategy
        EventSource.Builder eventSourceBuilder = new EventSource.Builder(connectStrategy);

        // 4. Wrap in BackgroundEventSource
        BackgroundEventSource eventSource = new BackgroundEventSource.Builder(eventHandler, eventSourceBuilder)
                .build();

        eventSource.start();

        // Keep the main thread alive for 10 minutes
        TimeUnit.MINUTES.sleep(10);
    }
}