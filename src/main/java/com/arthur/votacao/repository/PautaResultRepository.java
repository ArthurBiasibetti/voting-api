package com.arthur.votacao.repository;

import com.arthur.votacao.entity.PautaResultEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PautaResultRepository extends JpaRepository<PautaResultEntity, Long> {
    Optional<PautaResultEntity> findByPautaId(Long pautaId);
}
