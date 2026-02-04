CREATE TABLE sessao_votacao (
    id              NUMBER(19) NOT NULL,
    pauta_id        NUMBER(19) NOT NULL,
    inicio          TIMESTAMP WITH TIME ZONE NOT NULL,
    fim             TIMESTAMP WITH TIME ZONE NOT NULL,
    aberta          NUMBER(1) NOT NULL,

    CONSTRAINT pk_sessao_votacao PRIMARY KEY (id),
    CONSTRAINT fk_sessao_pauta FOREIGN KEY (pauta_id)
        REFERENCES pauta (id),
    CONSTRAINT uk_sessao_pauta UNIQUE (pauta_id)
    );