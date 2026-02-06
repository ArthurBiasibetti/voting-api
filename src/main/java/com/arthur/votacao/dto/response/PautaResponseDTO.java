package com.arthur.votacao.dto.response;

import com.arthur.votacao.entity.PautaEntity;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.OffsetDateTime;

@Schema(description = "Pauta response")
public record PautaResponseDTO(
    @Schema(example = "1")
    Long id,

    @Schema(example = "Budget approval")
    String title,

    @Schema(example = "Approve the annual budget")
    String description,

    @Schema(example = "2026-02-05T12:00:00-03:00")
    OffsetDateTime createdAt
) {
    public PautaResponseDTO(PautaEntity pautaEntity) {
        this(
            pautaEntity.getId(),
            pautaEntity.getTitle(),
            pautaEntity.getDescription(),
            pautaEntity.getCreatedAt()
        );
    }

}
