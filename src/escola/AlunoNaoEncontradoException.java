package escola;

public class AlunoNaoEncontradoException extends RuntimeException {
    public AlunoNaoEncontradoException(int matricula) {
        super("Aluno não encontrado: " + matricula);
    }
}

