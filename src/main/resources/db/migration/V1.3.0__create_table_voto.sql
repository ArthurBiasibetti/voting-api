CREATE TABLE voto (
    id           NUMBER(19) NOT NULL,
    pauta_id     NUMBER(19) NOT NULL,
    associado_cpf VARCHAR2(11 CHAR) NOT NULL,
    voto         VARCHAR2(3 CHAR) NOT NULL,
    criado_em    TIMESTAMP WITH TIME ZONE NOT NULL,

    CONSTRAINT pk_voto PRIMARY KEY (id),
    CONSTRAINT fk_voto_pauta FOREIGN KEY (pauta_id)
        REFERENCES pauta (id),
    CONSTRAINT uk_voto_unico UNIQUE (pauta_id, associado_cpf)
);