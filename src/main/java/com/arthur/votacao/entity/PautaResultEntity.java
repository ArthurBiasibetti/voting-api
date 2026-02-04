package com.arthur.votacao.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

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
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "RESULTADO_PAUTA_SEQ")
    @SequenceGenerator(
        name = "RESULTADO_PAUTA_SEQ",
        sequenceName = "RESULTADO_PAUTA_SEQ",
        allocationSize = 1
    )
    @Column(name = "ID")
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "PAUTA_ID")
    private PautaEntity pauta;

    @Column(name = "TOTAL_SIM")
    private Long totalYes;

    @Column(name = "TOTAL_NAO")
    private Long totalNo;

    @Column(name = "RESULTADO")
    private String result;

    @Column(name = "APURADO_EM")
    private LocalDateTime determinedAt;
}
