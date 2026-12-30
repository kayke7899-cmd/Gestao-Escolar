CREATE TABLE pessoas (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nome TEXT NOT NULL CHECK (BTRIM(nome) <> ''),
    idade INTEGER NOT NULL CHECK (idade >= 0),
    genero TEXT NOT NULL CHECK (genero IN ('MASCULINO', 'FEMININO')),
    endereco TEXT,
    telefone TEXT
);

CREATE TABLE alunos (
    pessoa_id BIGINT PRIMARY KEY REFERENCES pessoas (id) ON DELETE CASCADE,
    matricula INTEGER NOT NULL UNIQUE,
    curso TEXT NOT NULL CHECK (BTRIM(curso) <> '')
);

CREATE TABLE funcionarios (
    pessoa_id BIGINT PRIMARY KEY REFERENCES pessoas (id) ON DELETE CASCADE,
    registro_funcional TEXT NOT NULL UNIQUE CHECK (BTRIM(registro_funcional) <> ''),
    salario NUMERIC(12, 2) NOT NULL CHECK (salario >= 0)
);

CREATE TABLE professores (
    pessoa_id BIGINT PRIMARY KEY REFERENCES funcionarios (pessoa_id) ON DELETE CASCADE,
    disciplina TEXT NOT NULL CHECK (BTRIM(disciplina) <> ''),
    turno TEXT NOT NULL CHECK (turno IN ('MANHA', 'TARDE', 'NOITE'))
);

CREATE TABLE coordenadores (
    pessoa_id BIGINT PRIMARY KEY REFERENCES funcionarios (pessoa_id) ON DELETE CASCADE,
    data_inicio DATE NOT NULL,
    area_coordenada TEXT NOT NULL CHECK (BTRIM(area_coordenada) <> ''),
    turno TEXT NOT NULL CHECK (turno IN ('MANHA', 'TARDE', 'NOITE'))
);

CREATE TABLE coordenador_professores (
    coordenador_id BIGINT NOT NULL REFERENCES coordenadores (pessoa_id) ON DELETE CASCADE,
    professor_id BIGINT NOT NULL REFERENCES professores (pessoa_id) ON DELETE CASCADE,

    PRIMARY KEY (coordenador_id, professor_id),
    CHECK (coordenador_id <> professor_id)
);

CREATE TABLE bibliotecarios (
    pessoa_id BIGINT PRIMARY KEY REFERENCES funcionarios (pessoa_id) ON DELETE CASCADE,
    data_admissao DATE NOT NULL,
    turno TEXT NOT NULL CHECK (turno IN ('MANHA', 'TARDE', 'NOITE'))
);

CREATE TABLE diretores (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    pessoa_id BIGINT NOT NULL REFERENCES funcionarios (pessoa_id) ON DELETE CASCADE,
    data_posse DATE NOT NULL,
    formacao TEXT NOT NULL CHECK (BTRIM(formacao) <> ''),
    data_saida DATE,

    CHECK (data_saida IS NULL OR data_saida >= data_posse)
);

CREATE UNIQUE INDEX diretores_ativo_unique
ON diretores (data_saida)
WHERE data_saida IS NULL;