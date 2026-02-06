package com.arthur.votacao.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Duration;
import java.time.OffsetDateTime;

@Entity
@Table(name = "SESSAO_VOTACAO")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VotingSessionEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_SESSAO_VOTACAO")
    @SequenceGenerator(
        name = "SEQ_SESSAO_VOTACAO",
        sequenceName = "SEQ_SESSAO_VOTACAO",
        allocationSize = 1
    )
    @Column(name = "ID")
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "PAUTA_ID", nullable = false, unique = true)
    private PautaEntity pauta;

    @Column(name = "INICIO", nullable = false)
    private OffsetDateTime startTime;

    @Column(name = "FIM", nullable = false)
    private OffsetDateTime endTime;

    public String getTimeRemainingSeconds() {
        OffsetDateTime now = OffsetDateTime.now();
        if (endTime.isAfter(now)) {
            return String.valueOf(Duration.between(now, endTime).getSeconds());
        } else {
            return "0";
        }
    }
}
