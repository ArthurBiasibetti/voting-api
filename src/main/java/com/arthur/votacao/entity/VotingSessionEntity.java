package com.arthur.votacao.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "SESSAO_VOTACAO")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VotingSessionEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SESSAO_VOTACAO_SEQ")
    @SequenceGenerator(
        name = "SESSAO_VOTACAO_SEQ",
        sequenceName = "SESSAO_VOTACAO_SEQ",
        allocationSize = 1
    )
    @Column(name = "ID")
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "PAUTA_ID")
    private PautaEntity pauta;

    @Column(name = "INICIO")
    private LocalDateTime startDate;

    @Column(name = "FIM")
    private LocalDateTime endDate;

    @Column(name = "ATIVA")
    private Boolean active;
}
