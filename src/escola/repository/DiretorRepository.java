package escola.repository;

import escola.Diretor;

import java.util.Optional;

public interface DiretorRepository {

    void definir(Diretor diretor);

    Optional<Diretor> buscarAtual();

    Optional<Diretor> buscarAtualPorRegistro(String registroFuncional);

    void demitirAtual();
}