package com.arthur.votacao.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Request to create a new pauta")
public record CreatePautaRequestDTO(
        @Schema(example = "Budget approval")
        String title,

        @Schema(example = "Approve the annual budget")
        String description
) {
}
