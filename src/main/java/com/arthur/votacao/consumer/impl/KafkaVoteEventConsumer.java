package com.arthur.votacao.consumer.impl;

import com.arthur.votacao.consumer.VoteEventConsumer;
import com.arthur.votacao.dto.event.VoteCreatedEventDTO;
import com.arthur.votacao.service.PautaResultService;
import lombok.AllArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
@AllArgsConstructor
public class KafkaVoteEventConsumer implements VoteEventConsumer {

    private final ObjectMapper objectMapper;
    private final PautaResultService pautaResultService;

    @Override
    @KafkaListener(topics = "${topics.voting.request.topic}", groupId = "pauta-result-consumer")
    public void consume(String event) {
        VoteCreatedEventDTO voteEvente = objectMapper.readValue(event, VoteCreatedEventDTO.class);
        pautaResultService.processVote(voteEvente);
    }
}
