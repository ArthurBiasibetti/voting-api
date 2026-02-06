package com.arthur.votacao.service.impl;

import com.arthur.votacao.dto.event.VoteCreatedEventDTO;
import com.arthur.votacao.dto.request.VoteRequestDTO;
import com.arthur.votacao.entity.VoteEntity;
import com.arthur.votacao.entity.VotingSessionEntity;
import com.arthur.votacao.infrastructure.exception.BusinessException;
import com.arthur.votacao.producer.VoteEventPublisher;
import com.arthur.votacao.repository.VoteRepository;
import com.arthur.votacao.service.VoteService;
import com.arthur.votacao.service.VotingSessionService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;

@Service
@AllArgsConstructor
public class VoteServiceImpl implements VoteService {
    private final VoteRepository voteRepository;
    private final VotingSessionService votingSessionService;
    private final VoteEventPublisher eventPublisher;

    @Override
    public VoteEntity vote(Long pautaId, VoteRequestDTO request) {
        VotingSessionEntity session =
                votingSessionService.findByPautaId(pautaId);

        if (!votingSessionService.isSessionOpen(session)) {
            throw new BusinessException("Voting session is closed");
        }

        boolean alreadyVoted =
                voteRepository.existsByPautaIdAndAssociateCpf(
                        session.getPauta().getId(),
                        request.associateCpf()
                );

        if (alreadyVoted) {
            throw new BusinessException("Associate has already voted in this session");
        }

        VoteEntity vote = VoteEntity.builder()
                .pauta(session.getPauta())
                .associateCpf(request.associateCpf())
                .vote(request.vote())
                .votedAt(OffsetDateTime.now())
                .build();

         VoteEntity savedVote = voteRepository.save(vote);

        eventPublisher.publish(
            new VoteCreatedEventDTO(
                session.getId(),
                session.getPauta().getId(),
                savedVote.getAssociateCpf(),
                savedVote.getVote()
            )
        );

        return savedVote;
    }
}
