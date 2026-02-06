package com.arthur.votacao.dto.response;

import com.arthur.votacao.entity.VoteEntity;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.OffsetDateTime;

@Schema(description = "Vote response")
public record VoteResponseDTO(
    @Schema(example = "100")
    Long id,

    @Schema(example = "10")
    Long sessionId,

    @Schema(example = "assoc-123")
    String associateId,

    @Schema(example = "SIM")
    String vote,

    @Schema(example = "2026-02-05T17:46:18.822Z")
    OffsetDateTime votedAt
) {
    public VoteResponseDTO(VoteEntity vote) {
        this(
            vote.getId(),
            vote.getPauta().getSession().getId(),
            vote.getAssociateCpf(),
            vote.getVote().name(),
            vote.getVotedAt()
        );
    }
}
