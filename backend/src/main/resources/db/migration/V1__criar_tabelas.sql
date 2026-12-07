CREATE TABLE pacientes (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    nome            VARCHAR(255) NOT NULL,
    data_nascimento DATE         NOT NULL,
    cpf             VARCHAR(11)  NOT NULL,
    cep             VARCHAR(8)   NOT NULL,
    logradouro      VARCHAR(255),
    bairro          VARCHAR(255),
    cidade          VARCHAR(255),
    uf              VARCHAR(2),
    leito           VARCHAR(255) NOT NULL,
    data_internacao DATE         NOT NULL,
    data_alta       DATETIME(6),
    PRIMARY KEY (id),
    CONSTRAINT uk_pacientes_cpf UNIQUE (cpf)
);

CREATE TABLE sinais_vitais (
    id                  BIGINT       NOT NULL AUTO_INCREMENT,
    paciente_id         BIGINT       NOT NULL,
    temperatura         DECIMAL(4,1) NOT NULL,
    frequencia_cardiaca INT          NOT NULL,
    pressao_sistolica   INT          NOT NULL,
    pressao_diastolica  INT          NOT NULL,
    data_hora           DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_sinais_vitais_paciente FOREIGN KEY (paciente_id) REFERENCES pacientes (id)
);
