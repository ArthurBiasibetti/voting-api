package com.arthur.votacao.repository;

import com.arthur.votacao.entity.VoteEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VoteRepository  extends JpaRepository<VoteEntity, Long> {
    boolean existsByPautaIdAndAssociateCpf(Long pautaId, String associateCpf);
}
