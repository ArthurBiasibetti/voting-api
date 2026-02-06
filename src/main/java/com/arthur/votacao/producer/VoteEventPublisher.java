package com.arthur.votacao.producer;

import com.arthur.votacao.dto.event.VoteCreatedEventDTO;

public interface VoteEventPublisher {
    void publish(VoteCreatedEventDTO event);
}
