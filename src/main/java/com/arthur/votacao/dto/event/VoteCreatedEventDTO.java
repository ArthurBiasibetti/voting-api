package com.arthur.votacao.dto.event;

import com.arthur.votacao.enums.VoteValueEnum;

public record VoteCreatedEventDTO(
        Long sessionId,
        Long pautaId,
        String associateCpf,
        VoteValueEnum vote
) {

}
