package escola.repository;

import escola.Coordenador;

import java.util.List;
import java.util.Optional;

public interface CoordenadorRepository {

    void salvar(Coordenador coordenador);

    Optional<Coordenador> buscarPorRegistro(String registroFuncional);

    List<Coordenador> listar();

    void excluirPorRegistro(String registroFuncional);

    void vincularProfessor(String registroCoordenador, String registroProfessor);
}