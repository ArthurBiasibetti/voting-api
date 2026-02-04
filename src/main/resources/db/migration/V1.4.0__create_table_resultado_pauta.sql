CREATE TABLE resultado_pauta (
    pauta_id      NUMBER(19) NOT NULL,
    total_sim    NUMBER(19) NOT NULL,
    total_nao    NUMBER(19) NOT NULL,
    atualizado_em TIMESTAMP WITH TIME ZONE NOT NULL,

    CONSTRAINT pk_resultado_pauta PRIMARY KEY (pauta_id),
    CONSTRAINT fk_resultado_pauta FOREIGN KEY (pauta_id)
        REFERENCES pauta (id)
);