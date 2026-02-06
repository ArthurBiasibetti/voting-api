package com.arthur.votacao.entity;

import com.arthur.votacao.enums.VoteValueEnum;
import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;

@Entity
@Table(
    name = "VOTO",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "UK_VOTO_SESSAO_CPF",
            columnNames = {"ASSOCIADO_CPF", "CPF"}
        )
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VoteEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_VOTO")
    @SequenceGenerator(
        name = "SEQ_VOTO",
        sequenceName = "SEQ_VOTO",
        allocationSize = 1
    )
    @Column(name = "ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "PAUTA_ID")
    private PautaEntity pauta;

    @Column(name = "ASSOCIADO_CPF")
    private String associateCpf;

    @Enumerated(EnumType.STRING)
    @Column(name = "VOTO", nullable = false)
    private VoteValueEnum vote;

    @Column(name = "CRIADO_EM")
    private OffsetDateTime votedAt;
}
