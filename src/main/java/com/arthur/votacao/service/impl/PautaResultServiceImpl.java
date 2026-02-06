package com.arthur.votacao.service.impl;

import com.arthur.votacao.dto.event.VoteCreatedEventDTO;
import com.arthur.votacao.entity.PautaEntity;
import com.arthur.votacao.entity.PautaResultEntity;
import com.arthur.votacao.enums.VoteValueEnum;
import com.arthur.votacao.infrastructure.exception.NotFoundException;
import com.arthur.votacao.repository.PautaRepository;
import com.arthur.votacao.repository.PautaResultRepository;
import com.arthur.votacao.service.PautaResultService;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;

@Service
@AllArgsConstructor
public class PautaResultServiceImpl implements PautaResultService {
    private final PautaResultRepository pautaResultRepository;
    private final PautaRepository pautaRepository;

    @Override
    @Transactional
    public void processVote(VoteCreatedEventDTO event) {
        PautaResultEntity result =
                pautaResultRepository.findById(event.pautaId())
                        .orElseGet(() -> createNewResult(event.pautaId()));

        if (event.vote() == VoteValueEnum.SIM) {
            result.setTotalYes(result.getTotalYes() + 1);
        } else {
            result.setTotalNo(result.getTotalNo() + 1);
        }

        result.setUpdatedAt(OffsetDateTime.now());

        pautaResultRepository.save(result);
    }

    private PautaResultEntity createNewResult(Long pautaId) {

        PautaEntity pauta = pautaRepository.findById(pautaId)
                .orElseThrow(() ->
                        new NotFoundException("Pauta not found: " + pautaId)
                );

        return PautaResultEntity.builder()
                .pauta(pauta)
                .totalYes(0L)
                .totalNo(0L)
                .updatedAt(OffsetDateTime.now())
                .build();
    }
}
