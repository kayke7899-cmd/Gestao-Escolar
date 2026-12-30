package escola.banco;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class TesteConexaoBanco {

    public static void main(String[] args) throws Exception {
        String sql = "SELECT current_database() AS banco, current_user AS usuario";

        try (Connection conexao = ConexaoBanco.conectar();
                Statement comando = conexao.createStatement();
                ResultSet resultado = comando.executeQuery(sql)) {

            if (resultado.next()) {
                System.out.println(
                        "Conectado no banco " + resultado.getString("banco")
                                + " como " + resultado.getString("usuario"));
            }
        }
    }
}