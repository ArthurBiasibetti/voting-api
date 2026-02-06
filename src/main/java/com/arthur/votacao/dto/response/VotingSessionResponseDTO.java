package com.arthur.votacao.dto.response;

import com.arthur.votacao.entity.VotingSessionEntity;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.OffsetDateTime;

@Schema(description = "Voting session response")
public record VotingSessionResponseDTO(
        @Schema(example = "10")
        Long id,

        @Schema(example = "1")
        Long pautaId,

        @Schema(example = "2026-02-05T12:00:00-03:00")
        OffsetDateTime startTime,

        @Schema(example = "2026-02-05T12:01:00-03:00")
        OffsetDateTime endTime
) {
    public VotingSessionResponseDTO(VotingSessionEntity votingSessionEntity) {
        this(
                votingSessionEntity.getId(),
                votingSessionEntity.getPauta().getId(),
                votingSessionEntity.getStartTime(),
                votingSessionEntity.getEndTime()
        );
    }
}
