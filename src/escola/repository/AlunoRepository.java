package escola.repository;

import escola.Aluno;

import java.util.List;
import java.util.Optional;

public interface AlunoRepository {

    void salvar(Aluno aluno);

    Optional<Aluno> buscarPorMatricula(int matricula);

    List<Aluno> listarPorCurso(String curso);
}