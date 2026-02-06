package com.arthur.votacao.consumer;

import com.arthur.votacao.dto.event.VoteCreatedEventDTO;

public interface VoteEventConsumer {
    void consume(String event);
}
