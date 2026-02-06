package com.arthur.votacao.service;

import com.arthur.votacao.dto.event.VoteCreatedEventDTO;
import com.arthur.votacao.entity.PautaResultEntity;

public interface PautaResultService {
    void processVote(VoteCreatedEventDTO event);
}
