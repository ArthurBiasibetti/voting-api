package com.arthur.votacao.service.impl;

import com.arthur.votacao.entity.PautaEntity;
import com.arthur.votacao.entity.VotingSessionEntity;
import com.arthur.votacao.infrastructure.exception.BusinessException;
import com.arthur.votacao.infrastructure.exception.NotFoundException;
import com.arthur.votacao.repository.VotingSessionRepository;
import com.arthur.votacao.service.PautaService;
import com.arthur.votacao.service.VotingSessionService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Duration;
import java.time.OffsetDateTime;

@Service
@AllArgsConstructor
public class VotingSessionServiceImpl implements VotingSessionService {

    private static final Duration DEFAULT_DURATION = Duration.ofMinutes(1);

    private final VotingSessionRepository votingSessionRepository;
    private final PautaService pautaService;
    private final Clock clock;

    @Override
    public VotingSessionEntity openSession(Long pautaId, Duration duration) {
        if (votingSessionRepository.existsByPautaId(pautaId)) {
            throw new BusinessException("Voting session already exists for this pauta");
        }

        PautaEntity pauta = pautaService.findById(pautaId);

        Duration sessionDuration =
                (duration == null || duration.isNegative() || duration.isZero())
                        ? DEFAULT_DURATION
                        : duration;

        OffsetDateTime start = OffsetDateTime.now(clock);
        OffsetDateTime end = start.plus(sessionDuration);

        VotingSessionEntity session = VotingSessionEntity.builder()
                .pauta(pauta)
                .startTime(start)
                .endTime(end)
                .build();

        return votingSessionRepository.save(session);
    }

    @Override
    public VotingSessionEntity findByPautaId(Long pautaId) {
        return votingSessionRepository.findByPautaId(pautaId)
            .orElseThrow(() ->
                new NotFoundException("Voting session not found for pauta id: " + pautaId)
            );
    }

    @Override
    public boolean isSessionOpen(VotingSessionEntity session) {
        OffsetDateTime now = OffsetDateTime.now(clock);

        return  !now.isBefore(session.getStartTime())
                && !now.isAfter(session.getEndTime());
    }
}
