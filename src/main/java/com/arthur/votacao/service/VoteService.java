package com.arthur.votacao.service;

import com.arthur.votacao.dto.request.VoteRequestDTO;
import com.arthur.votacao.entity.VoteEntity;

public interface VoteService {
    VoteEntity vote( Long pautaId, VoteRequestDTO request);
}
