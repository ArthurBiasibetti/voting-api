package com.arthur.votacao.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(
    name = "VOTO",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "UK_VOTO_SESSAO_CPF",
            columnNames = {"SESSAO_ID", "CPF"}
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
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "VOTO_SEQ")
    @SequenceGenerator(
        name = "VOTO_SEQ",
        sequenceName = "VOTO_SEQ",
        allocationSize = 1
    )
    @Column(name = "ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "SESSAO_ID")
    private VotingSessionEntity session;

    @Column(name = "CPF")
    private String cpf;

    @Column(name = "VOTO")
    private String vote;

    @Column(name = "VOTADO_EM")
    private LocalDateTime votedAt;
}
