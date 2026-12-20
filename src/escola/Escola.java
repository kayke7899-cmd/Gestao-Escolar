package escola;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class Escola {
    private final Map<Integer, Aluno> alunos = new HashMap<>();
    private final List<Professor> professores = new ArrayList<>();
    private final List<Coordenador> coordenadores = new ArrayList<>();
    private final List<Bibliotecario> bibliotecarios = new ArrayList<>();
    private Diretor diretor;

    // ---------- Alunos ----------
    public void matricular(Aluno aluno) {
        if (alunos.containsKey(aluno.getMatricula())) {
            throw new IllegalArgumentException("Matrícula já cadastrada: " + aluno.getMatricula());
        }
        alunos.put(aluno.getMatricula(), aluno);
    }

    public Optional<Aluno> buscarAlunoPorMatricula(int matricula) {
        return Optional.ofNullable(alunos.get(matricula));
    }

    public Aluno buscarAlunoOuFalhar(int matricula) {
        return buscarAlunoPorMatricula(matricula)
                .orElseThrow(() -> new AlunoNaoEncontradoException(matricula));
    }

    public List<Aluno> alunosDoCurso(String curso) {
        return alunos.values().stream()
                .filter(a -> a.getCurso().equalsIgnoreCase(curso))
                .sorted(Comparator.comparing(Aluno::getNome))
                .toList();
    }

    // ---------- Professores ----------
    public void contratar(Professor professor) {
        if (buscarProfessor(professor.getRegistroFuncional()).isPresent()) {
            throw new IllegalArgumentException("Registro já cadastrado: " + professor.getRegistroFuncional());
        }
        professores.add(professor);
    }

    public Optional<Professor> buscarProfessor(String registroFuncional) {
        return professores.stream()
                .filter(p -> p.getRegistroFuncional().equals(registroFuncional))
                .findFirst();
    }

    public Professor buscarProfessorOuFalhar(String registroFuncional) {
        return buscarProfessor(registroFuncional)
                .orElseThrow(() -> new FuncionarioNaoEncontradoException("Professor", registroFuncional));
    }

    public void demitirProfessor(String registroFuncional) {
        Professor professor = buscarProfessorOuFalhar(registroFuncional);
        professores.remove(professor);
        for (Coordenador c : coordenadores) {
            c.removerProfessor(professor);
        }
    }

    // ---------- Coordenadores ----------
    public void adicionarCoordenador(Coordenador coordenador) {
        if (buscarCoordenador(coordenador.getRegistroFuncional()).isPresent()) {
            throw new IllegalArgumentException("Registro já cadastrado: " + coordenador.getRegistroFuncional());
        }
        coordenadores.add(coordenador);
    }

    public Optional<Coordenador> buscarCoordenador(String registroFuncional) {
        return coordenadores.stream()
                .filter(c -> c.getRegistroFuncional().equals(registroFuncional))
                .findFirst();
    }

    public Coordenador buscarCoordenadorOuFalhar(String registroFuncional) {
        return buscarCoordenador(registroFuncional)
                .orElseThrow(() -> new FuncionarioNaoEncontradoException("Coordenador", registroFuncional));
    }

    public void demitirCoordenador(String registroFuncional) {
        Coordenador coordenador = buscarCoordenadorOuFalhar(registroFuncional);
        coordenadores.remove(coordenador);
    }

    // ---------- Bibliotecários ----------
    public void contratarBibliotecario(Bibliotecario bibliotecario) {
        if (buscarBibliotecario(bibliotecario.getRegistroFuncional()).isPresent()) {
            throw new IllegalArgumentException("Registro já cadastrado: " + bibliotecario.getRegistroFuncional());
        }
        bibliotecarios.add(bibliotecario);
    }

    public Optional<Bibliotecario> buscarBibliotecario(String registroFuncional) {
        return bibliotecarios.stream()
                .filter(b -> b.getRegistroFuncional().equals(registroFuncional))
                .findFirst();
    }

    public Bibliotecario buscarBibliotecarioOuFalhar(String registroFuncional) {
        return buscarBibliotecario(registroFuncional)
                .orElseThrow(() -> new FuncionarioNaoEncontradoException("Bibliotecário", registroFuncional));
    }

    public void demitirBibliotecario(String registroFuncional) {
        Bibliotecario bibliotecario = buscarBibliotecarioOuFalhar(registroFuncional);
        bibliotecarios.remove(bibliotecario);
    }

    // ---------- Diretor ----------
    public void definirDiretor(Diretor diretor) {
        this.diretor = diretor;
    }

    public void demitirDiretor() {
        if (diretor == null) {
            throw new IllegalStateException("A escola não tem diretor definido.");
        }
        diretor = null;
    }

    public Optional<Diretor> getDiretor() {
        return Optional.ofNullable(diretor);
    }

    // ---------- Listas ----------
    public List<Professor> getProfessores() {
        return List.copyOf(professores);
    }

    public List<Coordenador> getCoordenadores() {
        return List.copyOf(coordenadores);
    }

    public List<Bibliotecario> getBibliotecarios() {
        return List.copyOf(bibliotecarios);
    }
}