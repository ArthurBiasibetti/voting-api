package com.arthur.votacao.service;

import com.arthur.votacao.entity.VotingSessionEntity;

import java.time.Duration;

public interface VotingSessionService {
    VotingSessionEntity openSession(Long pautaId, Duration duration);

    VotingSessionEntity findByPautaId(Long pautaId);

    boolean isSessionOpen(VotingSessionEntity session);
}
