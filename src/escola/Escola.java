package escola;

import escola.repository.AlunoRepository;
import escola.repository.BibliotecarioRepository;
import escola.repository.CoordenadorRepository;
import escola.repository.DiretorRepository;
import escola.repository.ProfessorRepository;

import java.util.List;
import java.util.Optional;

public class Escola {
    private final AlunoRepository alunoRepository;
    private final ProfessorRepository professorRepository;
    private final CoordenadorRepository coordenadorRepository;
    private final BibliotecarioRepository bibliotecarioRepository;
    private final DiretorRepository diretorRepository;

    public Escola(AlunoRepository alunoRepository,
            ProfessorRepository professorRepository,
            CoordenadorRepository coordenadorRepository,
            BibliotecarioRepository bibliotecarioRepository,
            DiretorRepository diretorRepository) {
        this.alunoRepository = alunoRepository;
        this.professorRepository = professorRepository;
        this.coordenadorRepository = coordenadorRepository;
        this.bibliotecarioRepository = bibliotecarioRepository;
        this.diretorRepository = diretorRepository;
    }

    // ---------- Alunos ----------
    public void matricular(Aluno aluno) {
        alunoRepository.salvar(aluno);
    }

    public Optional<Aluno> buscarAlunoPorMatricula(int matricula) {
        return alunoRepository.buscarPorMatricula(matricula);
    }

    public Aluno buscarAlunoOuFalhar(int matricula) {
        return buscarAlunoPorMatricula(matricula)
                .orElseThrow(() -> new AlunoNaoEncontradoException(matricula));
    }

    public List<Aluno> alunosDoCurso(String curso) {
        return alunoRepository.listarPorCurso(curso);
    }

    // ---------- Professores ----------
    public void contratar(Professor professor) {
        professorRepository.salvar(professor);
    }

    public Optional<Professor> buscarProfessor(String registroFuncional) {
        return professorRepository.buscarPorRegistro(registroFuncional);
    }

    public Professor buscarProfessorOuFalhar(String registroFuncional) {
        return buscarProfessor(registroFuncional)
                .orElseThrow(() -> new FuncionarioNaoEncontradoException("Professor", registroFuncional));
    }

    public void demitirProfessor(String registroFuncional) {
        buscarProfessorOuFalhar(registroFuncional);
        professorRepository.excluirPorRegistro(registroFuncional);
    }

    // ---------- Coordenadores ----------
    public void adicionarCoordenador(Coordenador coordenador) {
        coordenadorRepository.salvar(coordenador);
    }

    public Optional<Coordenador> buscarCoordenador(String registroFuncional) {
        return coordenadorRepository.buscarPorRegistro(registroFuncional);
    }

    public Coordenador buscarCoordenadorOuFalhar(String registroFuncional) {
        return buscarCoordenador(registroFuncional)
                .orElseThrow(() -> new FuncionarioNaoEncontradoException("Coordenador", registroFuncional));
    }

    public void demitirCoordenador(String registroFuncional) {
        buscarCoordenadorOuFalhar(registroFuncional);
        coordenadorRepository.excluirPorRegistro(registroFuncional);
    }

    public void vincularProfessor(String registroCoordenador, String registroProfessor) {
        coordenadorRepository.vincularProfessor(registroCoordenador, registroProfessor);
    }

    // ---------- Bibliotecários ----------
    public void contratarBibliotecario(Bibliotecario bibliotecario) {
        bibliotecarioRepository.salvar(bibliotecario);
    }

    public Optional<Bibliotecario> buscarBibliotecario(String registroFuncional) {
        return bibliotecarioRepository.buscarPorRegistro(registroFuncional);
    }

    public Bibliotecario buscarBibliotecarioOuFalhar(String registroFuncional) {
        return buscarBibliotecario(registroFuncional)
                .orElseThrow(() -> new FuncionarioNaoEncontradoException("Bibliotecário", registroFuncional));
    }

    public void demitirBibliotecario(String registroFuncional) {
        buscarBibliotecarioOuFalhar(registroFuncional);
        bibliotecarioRepository.excluirPorRegistro(registroFuncional);
    }

    // ---------- Diretor ----------
    public void definirDiretor(Diretor diretor) {
        diretorRepository.definir(diretor);
    }

    public void demitirDiretor() {
        diretorRepository.demitirAtual();
    }

    public Optional<Diretor> getDiretor() {
        return diretorRepository.buscarAtual();
    }

    public Optional<Diretor> buscarDiretor(String registroFuncional) {
        return diretorRepository.buscarAtualPorRegistro(registroFuncional);
    }

    // ---------- Listas ----------
    public List<Professor> getProfessores() {
        return professorRepository.listar();
    }

    public List<Coordenador> getCoordenadores() {
        return coordenadorRepository.listar();
    }

    public List<Bibliotecario> getBibliotecarios() {
        return bibliotecarioRepository.listar();
    }
}