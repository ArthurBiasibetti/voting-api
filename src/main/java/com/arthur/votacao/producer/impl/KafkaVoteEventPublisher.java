package com.arthur.votacao.producer.impl;

import com.arthur.votacao.dto.event.VoteCreatedEventDTO;
import com.arthur.votacao.producer.VoteEventPublisher;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
@RequiredArgsConstructor
public class KafkaVoteEventPublisher implements VoteEventPublisher {
    @Value("${topics.voting.request.topic}")
    private String requestTopicVoting;

    private final ObjectMapper objectMapper;
    private final KafkaTemplate<String, String> kafkaTemplate;

    @Override
    public void publish(VoteCreatedEventDTO event) {
        String content = objectMapper.writeValueAsString(event);
        kafkaTemplate.send(requestTopicVoting, content);
    }
}
