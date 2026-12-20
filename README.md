# Gestão Escolar

![Java](https://img.shields.io/badge/Java-17%2B-orange)
![Status](https://img.shields.io/badge/status-projeto%20de%20estudos-blue)

Sistema de gestão escolar em **Java**, executado no terminal, desenvolvido como projeto de estudos para praticar programação orientada a objetos e lógica de programação.

A aplicação permite cadastrar alunos e funcionários de uma escola, buscar registros, listar a equipe e aplicar regras básicas de negócio, como impedir matrícula e registro funcional duplicados.

## Funcionalidades

- Cadastrar aluno com matrícula e curso
- Buscar aluno pela matrícula
- Listar alunos de um curso, ordenados pelo nome
- Contratar professor
- Cadastrar coordenador
- Vincular professores a um coordenador
- Contratar bibliotecário
- Definir o diretor da escola
- Buscar funcionário pelo registro funcional
- Listar toda a equipe, identificando o papel de cada pessoa
- Demitir professor, coordenador, bibliotecário ou diretor
- Impedir cadastro duplicado de matrícula e de registro funcional
- Tratar entradas inválidas no terminal, como número, data, gênero e turno fora do formato esperado

## Conceitos aplicados

- **Programação orientada a objetos:** abstração, herança, encapsulamento e polimorfismo
- Classe abstrata `Pessoa` com o método abstrato `papel()`
- Validação de dados nos métodos de acesso, como nome vazio e idade negativa
- `equals()` e `hashCode()` baseados na matrícula do aluno
- Coleções: `Map` para alunos por matrícula e `List` para a equipe
- `Optional` para buscas que podem não encontrar resultado
- Streams com `filter`, `sorted` e `toList`
- `enum` para gênero e turno
- `BigDecimal` para salários
- `LocalDate` e `DateTimeFormatter` para datas no formato `dd/MM/yyyy`
- Exceções personalizadas para aluno e funcionário não encontrados
- `record` para agrupar os dados pessoais lidos no terminal

## Estrutura do projeto

```text
Gestao-Escolar/
├── README.md
├── .gitignore
└── src/
    └── escola/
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

## Como executar

### Pré-requisito

- JDK 17 ou superior

### Passo a passo

Clone o repositório:

```bash
git clone https://github.com/kayke7899-cmd/Gestao-Escolar.git
cd Gestao-Escolar
```

Compile o projeto:

```bash
javac -encoding UTF-8 -d out src/escola/*.java
```

Execute:

```bash
java -cp out escola.Main
```

O menu principal será exibido no terminal:

```text
========ESCOLA========
1 - Cadastrar aluno
2 - Buscar aluno por matrícula
3 - Listar Alunos de um curso
4 - Contratar professor
5 - Cadastrar coordenador
6 - Vincular professor a coordenador
7 - Contratar bibliotecário
8 - Definir diretor
9 - Buscar funcionário por registro
10 - Listar equipe
11 - Demitir funcionário
0 - Sair
```

## Regras de negócio

- Não é permitido matricular dois alunos com a mesma matrícula.
- Não é permitido cadastrar professor, coordenador ou bibliotecário com registro funcional já existente na respectiva função.
- Um professor não é vinculado duas vezes ao mesmo coordenador.
- Ao demitir um professor, ele também é removido da lista de professores dos coordenadores.
- Só é possível demitir o diretor se houver um diretor definido.

## Limitações atuais

Este é um projeto de estudos em evolução:

- Os dados ficam apenas em memória e são perdidos ao fechar o programa.
- Não há banco de dados, interface gráfica ou API.
- Ainda não há testes automatizados.
- As validações cobrem os campos principais, mas podem ser ampliadas.

## Próximos passos

- Adicionar testes automatizados das regras de negócio
- Persistir os dados em arquivo ou banco de dados
- Separar melhor as responsabilidades entre terminal, regras de negócio e persistência
- Ampliar as validações de cadastro

## Autor

**Kayke Augusto**

- GitHub: [kayke7899-cmd](https://github.com/kayke7899-cmd)
- LinkedIn: [Kayke Augusto](https://www.linkedin.com/in/kayke-augusto-473264413/)
