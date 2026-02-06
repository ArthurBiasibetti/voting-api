package com.arthur.votacao.service.impl;

import com.arthur.votacao.dto.request.CreatePautaRequestDTO;
import com.arthur.votacao.entity.PautaEntity;
import com.arthur.votacao.infrastructure.exception.NotFoundException;
import com.arthur.votacao.repository.PautaRepository;
import com.arthur.votacao.service.PautaService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.List;

@Service
@AllArgsConstructor
public class PautaServiceImpl implements PautaService {
    private final PautaRepository pautaRepository;

    @Override
    public PautaEntity create(CreatePautaRequestDTO createPautaRequestDto) {
        PautaEntity pauta = new PautaEntity();

        pauta.setDescription(createPautaRequestDto.description());
        pauta.setTitle(createPautaRequestDto.title());
        pauta.setCreatedAt(OffsetDateTime.now());

        return pautaRepository.save(pauta);
    }

    @Override
    public PautaEntity findById(Long id) {
        return pautaRepository.findById(id)
            .orElseThrow(() ->
                new NotFoundException(
                    "Pauta not found with id: " + id
                )
            );
    }

    @Override
    public List<PautaEntity> findAll() {
        return pautaRepository.findAll();
    }
}
