package com.arthur.votacao.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "PAUTA")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PautaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "PAUTA_SEQ")
    @SequenceGenerator(
        name = "PAUTA_SEQ",
        sequenceName = "PAUTA_SEQ",
        allocationSize = 1
    )
    @Column(name = "ID")
    private Long id;

    @Column(name = "TITULO")
    private String title;

    @Column(name = "DESCRICAO")
    private String description;

    @Column(name = "CRIADA_EM")
    private LocalDateTime createdAt;

    @OneToOne(mappedBy = "pauta", fetch = FetchType.LAZY)
    private VotingSessionEntity session;

    @OneToOne(mappedBy = "pauta", fetch = FetchType.LAZY)
    private VotingSessionEntity result;
}