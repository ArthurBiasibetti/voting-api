CREATE TABLE pauta (
    id              NUMBER(19) NOT NULL,
    titulo          VARCHAR2(255 CHAR) NOT NULL,
    descricao       VARCHAR2(1000 CHAR),
    criado_em       TIMESTAMP WITH TIME ZONE NOT NULL,

    CONSTRAINT pk_pauta PRIMARY KEY (id)
);