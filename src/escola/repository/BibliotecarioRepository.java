package escola.repository;

import escola.Bibliotecario;

import java.util.List;
import java.util.Optional;

public interface BibliotecarioRepository {

    void salvar(Bibliotecario bibliotecario);

    Optional<Bibliotecario> buscarPorRegistro(String registroFuncional);

    List<Bibliotecario> listar();

    void excluirPorRegistro(String registroFuncional);
}