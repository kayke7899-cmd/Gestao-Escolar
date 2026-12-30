package escola;

import escola.repository.AlunoRepositoryJdbc;
import escola.repository.BibliotecarioRepositoryJdbc;
import escola.repository.CoordenadorRepositoryJdbc;
import escola.repository.DiretorRepositoryJdbc;
import escola.repository.ProfessorRepositoryJdbc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);

    private record DadosPessoa(String nome, int idade, Genero genero, String endereco, String telefone) {
    }

    public static void main(String[] args) {
        Escola escola = new Escola(
                new AlunoRepositoryJdbc(),
                new ProfessorRepositoryJdbc(),
                new CoordenadorRepositoryJdbc(),
                new BibliotecarioRepositoryJdbc(),
                new DiretorRepositoryJdbc());
        int opcao;

        do {
            mostrarMenu();
            opcao = lerInteiro("Opção: ");

            try {
                switch (opcao) {
                    case 1 -> cadastrarAluno(escola);
                    case 2 -> buscarAluno(escola);
                    case 3 -> listarAlunosPorCurso(escola);
                    case 4 -> contratarProfessor(escola);
                    case 5 -> cadastrarCoordenador(escola);
                    case 6 -> vincularProfessor(escola);
                    case 7 -> contratarBibliotecario(escola);
                    case 8 -> definirDiretor(escola);
                    case 9 -> buscarFuncionario(escola);
                    case 10 -> listarEquipe(escola);
                    case 11 -> demitir(escola);
                    case 0 -> System.out.println("Até logo!");
                    default -> System.out.println("Opção inválida.");
                }
            } catch (IllegalArgumentException | IllegalStateException
                    | FuncionarioNaoEncontradoException | AlunoNaoEncontradoException e) {
                System.out.println("Erro: " + e.getMessage());
            }
        } while (opcao != 0);
    }

    public static void mostrarMenu() {
        System.out.println("\n========ESCOLA========");
        System.out.println("1 - Cadastrar aluno");
        System.out.println("2 - Buscar aluno por matrícula");
        System.out.println("3 - Listar Alunos de um curso");
        System.out.println("4 - Contratar professor");
        System.out.println("5 - Cadastrar coordenador");
        System.out.println("6 - Vincular professor a coordenador");
        System.out.println("7 - Contratar bibliotecário");
        System.out.println("8 - Definir diretor");
        System.out.println("9 - Buscar funcionário por registro");
        System.out.println("10 - Listar equipe");
        System.out.println("11 - Demitir funcionário");
        System.out.println("0 - Sair");
    }

    private static void cadastrarAluno(Escola escola) {
        DadosPessoa d = lerDadosPessoa();
        int matricula = lerInteiro("Matrícula: ");
        String curso = lerTexto("Curso: ");

        escola.matricular(new Aluno(d.nome(), d.idade(), d.genero(), d.endereco(), d.telefone(), matricula, curso));
        System.out.println("aluno matriculado!");
    }

    private static void buscarAluno(Escola escola) {
        int matricula = lerInteiro("Matricula: ");
        escola.buscarAlunoPorMatricula(matricula)
                .ifPresentOrElse(System.out::println, () -> System.out.println("Aluno não encontrado."));
    }

    private static void listarAlunosPorCurso(Escola escola) {
        String curso = lerTexto("Curso: ");
        List<Aluno> alunos = escola.alunosDoCurso(curso);
        if (alunos.isEmpty()) {
            System.out.println("Nenhum aluno encontrado nesse curso.");
        } else {
            alunos.forEach(System.out::println);
        }
    }

    public static void contratarProfessor(Escola escola) {
        DadosPessoa d = lerDadosPessoa();
        String disciplina = lerTexto("Disciplina: ");
        BigDecimal salario = lerValor("salário: ");
        String registro = lerTexto("Registro funcional: ");
        Turno turno = lerTurno();

        escola.contratar(new Professor(d.nome(), d.idade(), d.genero(), d.endereco(), d.telefone(),
                disciplina, salario, registro, turno));
        System.out.println("Professor contratado!");
    }

    private static void cadastrarCoordenador(Escola escola) {
        DadosPessoa d = lerDadosPessoa();
        BigDecimal salario = lerValor("Salário: ");
        LocalDate dataInicio = lerData("Data de início (dd/MM/yyyy): ");
        String area = lerTexto("Área coordenada: ");
        String registro = lerTexto("Registro funcional: ");
        Turno turno = lerTurno();

        escola.adicionarCoordenador(new Coordenador(d.nome(), d.idade(), d.genero(), d.endereco(),
                d.telefone(), salario, dataInicio, area, registro, turno));
        System.out.println("Coordenador cadastrado!");
    }

    private static void vincularProfessor(Escola escola) {
        String registroCoordenador = lerTexto("Registro do coordenador: ");
        String registroProfessor = lerTexto("Registro do professor: ");

        escola.vincularProfessor(registroCoordenador, registroProfessor);
        System.out.println("Professor vinculado ao coordenador.");
    }

    private static void contratarBibliotecario(Escola escola) {
        DadosPessoa d = lerDadosPessoa();
        BigDecimal salario = lerValor("Salário: ");
        LocalDate dataAdmissao = lerData("Data de admissão (dd/MM/yyyy): ");
        Turno turno = lerTurno();
        String registro = lerTexto("Registro funcional: ");

        escola.contratarBibliotecario(new Bibliotecario(d.nome(), d.idade(), d.genero(), d.endereco(),
                d.telefone(), salario, dataAdmissao, turno, registro));
        System.out.println("Bibliotecário contratado!");
    }

    private static void definirDiretor(Escola escola) {
        DadosPessoa d = lerDadosPessoa();
        BigDecimal salario = lerValor("Salário: ");
        LocalDate dataPosse = lerData("Data de posse (dd/MM/yyyy): ");
        String formacao = lerTexto("Formação: ");
        String registro = lerTexto("Registro funcional: ");

        escola.definirDiretor(new Diretor(d.nome(), d.idade(), d.genero(), d.endereco(), d.telefone(),
                salario, dataPosse, formacao, registro));
        System.out.println("Diretor definido!");
    }

    private static void buscarFuncionario(Escola escola) {
        String registro = lerTexto("Registro funcional: ");

        Optional<Professor> professor = escola.buscarProfessor(registro);
        if (professor.isPresent()) {
            System.out.println(professor.get());
            return;
        }
        Optional<Coordenador> coordenador = escola.buscarCoordenador(registro);
        if (coordenador.isPresent()) {
            System.out.println(coordenador.get());
            return;
        }
        Optional<Bibliotecario> bibliotecario = escola.buscarBibliotecario(registro);
        if (bibliotecario.isPresent()) {
            System.out.println(bibliotecario.get());
            return;
        }
        Optional<Diretor> diretor = escola.buscarDiretor(registro);
        if (diretor.isPresent()) {
            System.out.println(diretor.get());
            return;
        }
        System.out.println("Nenhum funcionário com o registro " + registro + ".");
    }

    private static void listarEquipe(Escola escola) {
        List<Pessoa> equipe = new ArrayList<>();
        escola.getDiretor().ifPresent(equipe::add);
        equipe.addAll(escola.getCoordenadores());
        equipe.addAll(escola.getProfessores());
        equipe.addAll(escola.getBibliotecarios());

        if (equipe.isEmpty()) {
            System.out.println("Nenhum funcionário cadastrado.");
            return;
        }
        for (Pessoa p : equipe) {
            System.out.println("[" + p.papel() + "] " + p);
        }
    }

    private static void demitir(Escola escola) {
        System.out.println("1 - Professor | 2 - Coordenador | 3 - Bibliotecário | 4 - Diretor");
        int cargo = lerInteiro("Cargo: ");

        switch (cargo) {
            case 1 -> {
                escola.demitirProfessor(lerTexto("Registro: "));
                System.out.println("Professor demitido.");
            }
            case 2 -> {
                escola.demitirCoordenador(lerTexto("Registro: "));
                System.out.println("Coordenador demitido.");
            }
            case 3 -> {
                escola.demitirBibliotecario(lerTexto("Registro: "));
                System.out.println("Bibliotecário demitido.");
            }
            case 4 -> {
                escola.demitirDiretor();
                System.out.println("Diretor demitido.");
            }
            default -> System.out.println("Cargo inválido.");
        }
    }

    private static DadosPessoa lerDadosPessoa() {
        String nome = lerTexto("Nome: ");
        int idade = lerInteiro("Idade: ");
        Genero genero = lerGenero();
        String endereco = lerTexto("Endereço: ");
        String telefone = lerTexto("Telefone: ");
        return new DadosPessoa(nome, idade, genero, endereco, telefone);
    }

    private static String lerTexto(String mensagem) {
        System.out.print(mensagem);
        return scanner.nextLine().trim();
    }

    private static int lerInteiro(String mensagem) {
        while (true) {
            try {
                return Integer.parseInt(lerTexto(mensagem));
            } catch (NumberFormatException e) {
                System.out.println("Digite um número válido");
            }
        }
    }

    private static BigDecimal lerValor(String mensagem) {
        while (true) {
            try {
                return new BigDecimal(lerTexto(mensagem).replace(",", "."));
            } catch (NumberFormatException e) {
                System.out.println("Valor inválido. ");
            }
        }
    }

    private static LocalDate lerData(String mensagem) {
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        while (true) {
            try {
                return LocalDate.parse(lerTexto(mensagem), formato);
            } catch (DateTimeParseException e) {
                System.out.println("Data inválida. ");
            }
        }
    }

    private static Genero lerGenero() {
        while (true) {
            try {
                return Genero.valueOf(lerTexto("Gênero (MASCULINO, FEMININO): ").toUpperCase());
            } catch (IllegalArgumentException e) {
                System.out.println("Gênero inválido. ");
            }
        }
    }

    private static Turno lerTurno() {
        while (true) {
            try {
                return Turno.valueOf(lerTexto("Turno (MANHA, TARDE, NOITE): ").toUpperCase());
            } catch (IllegalArgumentException e) {
                System.out.println("Turno inválido.");
            }
        }
    }
}