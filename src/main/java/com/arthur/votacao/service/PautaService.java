package com.arthur.votacao.service;

import com.arthur.votacao.dto.request.CreatePautaRequestDTO;
import com.arthur.votacao.entity.PautaEntity;

import java.util.List;

public interface PautaService {
    PautaEntity create(CreatePautaRequestDTO createPautaRequestDto);

    PautaEntity findById(Long id);

    List<PautaEntity> findAll();
}
