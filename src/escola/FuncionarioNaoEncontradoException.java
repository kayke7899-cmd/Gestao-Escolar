
package escola;

public class FuncionarioNaoEncontradoException extends RuntimeException {
    public FuncionarioNaoEncontradoException(String cargo, String registroFuncional) {
        super(cargo + " não encontrado: " + registroFuncional);
    }
}