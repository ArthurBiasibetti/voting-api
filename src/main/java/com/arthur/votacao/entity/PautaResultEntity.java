package com.arthur.votacao.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;

@Entity
@Table(
    name = "RESULTADO_PAUTA",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "UK_RESULTADO_PAUTA",
            columnNames = {"PAUTA_ID"}
        )
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PautaResultEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_RESULTADO_PAUTA")
    @SequenceGenerator(
        name = "SEQ_RESULTADO_PAUTA",
        sequenceName = "SEQ_RESULTADO_PAUTA",
        allocationSize = 1
    )
    @Column(name = "PAUTA_ID")
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "PAUTA_ID")
    private PautaEntity pauta;

    @Column(name = "TOTAL_SIM")
    private Long totalYes;

    @Column(name = "TOTAL_NAO")
    private Long totalNo;

    @Column(name = "ATUALIZADO_EM")
    private OffsetDateTime updatedAt;
}
