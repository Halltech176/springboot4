package com.learningspringboot4.ch12;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

@Service
public class NotificationDeadLetterListener {

    @KafkaListener(
            topics = "employee-events-dlt",
            groupId = "notification-dlt-group",
            properties = "value.deserializer=org.apache.kafka.common.serialization.ByteArrayDeserializer")
    public void handleDeadLetter(ConsumerRecord<String, byte[]> record){
        byte[] payload = record.value();
        System.err.println("Message sent to dead-letter topic");
        System.err.println("Topic: " + record.topic());
        System.err.println("Partition: " + record.partition());
        System.out.println("Offset: " + record.offset());
        System.out.println("Payload: " + new String(payload, StandardCharsets.UTF_8));
    }
}
