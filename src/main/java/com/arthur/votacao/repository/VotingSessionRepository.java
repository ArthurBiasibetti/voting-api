package com.arthur.votacao.repository;

import com.arthur.votacao.entity.VotingSessionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VotingSessionRepository extends JpaRepository<VotingSessionEntity, Long> {

    boolean existsByPautaId(Long pautaId);

    Optional<VotingSessionEntity> findByPautaId(Long pautaId);
}
