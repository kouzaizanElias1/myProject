package com.javaGuide.springBoot.serdes;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.javaGuide.springBoot.domain.Greeting;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.common.serialization.Deserializer;

import java.io.IOException;

@Slf4j
public class GreetingDeserializer implements Deserializer<Greeting> {

    private final ObjectMapper objectMapper;

    public GreetingDeserializer(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public Greeting deserialize(String topic, byte[] data) {
        try {
            if (data == null) {
                return null;
            }
            return objectMapper.readValue(data, Greeting.class);
        } catch (IOException e) {
            log.error("IOException while deserializing: {}", e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }
}