package escola.repository;

import escola.Professor;

import java.util.List;
import java.util.Optional;

public interface ProfessorRepository {

    void salvar(Professor professor);

    Optional<Professor> buscarPorRegistro(String registroFuncional);

    List<Professor> listar();

    void excluirPorRegistro(String registroFuncional);
}