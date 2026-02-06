package com.arthur.votacao.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;

@Entity
@Table(name = "PAUTA")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PautaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_PAUTA")
    @SequenceGenerator(
        name = "SEQ_PAUTA",
        sequenceName = "SEQ_PAUTA",
        allocationSize = 1
    )
    @Column(name = "ID")
    private Long id;

    @Column(name = "TITULO")
    private String title;

    @Column(name = "DESCRICAO")
    private String description;

    @Column(name = "CRIADO_EM", updatable = false)
    private OffsetDateTime createdAt;

    @OneToOne(mappedBy = "pauta", fetch = FetchType.LAZY)
    private VotingSessionEntity session;

    @OneToOne(mappedBy = "pauta", fetch = FetchType.LAZY)
    private PautaResultEntity result;
}