# Gestão Escolar

![Java](https://img.shields.io/badge/Java-17%2B-orange)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-JDBC-blue)
![Status](https://img.shields.io/badge/status-projeto%20de%20estudos-blue)

Sistema de gestão escolar em **Java**, executado no terminal, com persistência em **PostgreSQL** via **JDBC**.

O projeto modela uma escola com alunos, professores, coordenadores, bibliotecários e diretor, usando herança, polimorfismo, encapsulamento e enums. Os dados são salvos em banco de dados relacional, então continuam existindo depois que o programa é fechado.

## Funcionalidades

- Cadastrar aluno com matrícula e curso
- Buscar aluno pela matrícula
- Listar alunos de um curso, ordenados pelo nome
- Contratar professor
- Cadastrar coordenador
- Vincular professor a coordenador
- Contratar bibliotecário
- Definir diretor, encerrando automaticamente o diretor anterior
- Buscar funcionário pelo registro funcional
- Listar toda a equipe, identificando o papel de cada pessoa
- Demitir professor, coordenador, bibliotecário ou diretor
- Impedir cadastro duplicado de matrícula e de registro funcional
- Tratar entradas inválidas no terminal, como número, data, gênero e turno fora do formato esperado

## Tecnologias

- Java 17
- Maven
- PostgreSQL
- JDBC

## Estrutura do projeto

```text
Gestao-Escolar/
├── database/
│   └── schema.sql
├── pom.xml
└── src/
    └── escola/
        ├── banco/
        │   └── ConexaoBanco.java
        ├── repository/
        │   ├── AlunoRepository.java
        │   ├── AlunoRepositoryJdbc.java
        │   ├── ProfessorRepository.java
        │   ├── ProfessorRepositoryJdbc.java
        │   ├── CoordenadorRepository.java
        │   ├── CoordenadorRepositoryJdbc.java
        │   ├── BibliotecarioRepository.java
        │   ├── BibliotecarioRepositoryJdbc.java
        │   ├── DiretorRepository.java
        │   └── DiretorRepositoryJdbc.java
        ├── Main.java
        ├── Escola.java
        ├── Pessoa.java
        ├── Aluno.java
        ├── Professor.java
        ├── Coordenador.java
        ├── Bibliotecario.java
        ├── Diretor.java
        ├── Genero.java
        ├── Turno.java
        ├── AlunoNaoEncontradoException.java
        └── FuncionarioNaoEncontradoException.java
```

## Banco de dados

O banco se chama `gestao_escolar`. A modelagem traduz a herança do Java para tabelas:

- `pessoas`: dados comuns de qualquer pessoa
- `alunos`: dados específicos do aluno
- `funcionarios`: registro funcional e salário
- `professores`, `coordenadores`, `bibliotecarios` e `diretores`: dados de cada cargo
- `coordenador_professores`: tabela de ligação entre coordenadores e professores

O diretor atual é o registro com `data_saida` vazia. Ao definir um novo diretor, o anterior é encerrado com a data de saída, mantendo o histórico. Um índice único parcial garante que exista apenas um diretor ativo por vez.

Para criar as tabelas em um banco vazio, execute o arquivo `database/schema.sql`.

## Como executar

### Pré-requisitos

- JDK 17 ou superior
- Maven
- PostgreSQL com o banco `gestao_escolar` criado e as tabelas do `database/schema.sql` aplicadas

Defina a senha do PostgreSQL em variável de ambiente, sem colocar a senha no código:

```bash
read -rsp "Senha do PostgreSQL: " GESTAO_ESCOLAR_DB_PASSWORD
echo
export GESTAO_ESCOLAR_DB_PASSWORD
```

Compile e execute:

```bash
mvn compile
java -cp "target/classes:$HOME/.m2/repository/org/postgresql/postgresql/42.7.15/postgresql-42.7.15.jar" escola.Main
```

Por padrão, o programa conecta em `jdbc:postgresql://localhost:5432/gestao_escolar` com o usuário `kayke`. Isso pode ser alterado pelas variáveis `GESTAO_ESCOLAR_DB_URL` e `GESTAO_ESCOLAR_DB_USER`.

## Conceitos aplicados

- **Programação orientada a objetos:** abstração, herança, encapsulamento e polimorfismo
- Classe abstrata `Pessoa` com o método abstrato `papel()`
- Validação de dados, como nome vazio e idade negativa
- `equals()` e `hashCode()` baseados na matrícula do aluno e no registro funcional dos funcionários
- `Optional` para buscas que podem não encontrar resultado
- `enum` para gênero e turno
- `BigDecimal` para salários
- `LocalDate` e `DateTimeFormatter` para datas no formato `dd/MM/yyyy`
- Exceções personalizadas para aluno e funcionário não encontrados
- `record` para agrupar os dados pessoais lidos no terminal
- Repository com interface e implementação JDBC
- `PreparedStatement` para evitar SQL injection
- Transações com `commit` e `rollback` ao cadastrar pessoa e cargo juntos
- Chaves estrangeiras, `UNIQUE`, `CHECK` e `ON DELETE CASCADE` no PostgreSQL

## Limitações atuais

- Interface apenas no terminal, sem API REST
- Sem testes automatizados ainda
- Sem edição de dados já cadastrados
