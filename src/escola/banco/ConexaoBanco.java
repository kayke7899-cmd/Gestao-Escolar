package escola.banco;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class ConexaoBanco {

    private ConexaoBanco() {
    }

    public static Connection conectar() throws SQLException {
        String url = System.getenv().getOrDefault(
                "GESTAO_ESCOLAR_DB_URL",
                "jdbc:postgresql://localhost:5432/gestao_escolar");

        String usuario = System.getenv().getOrDefault(
                "GESTAO_ESCOLAR_DB_USER",
                "kayke");

        String senha = System.getenv("GESTAO_ESCOLAR_DB_PASSWORD");

        if (senha == null || senha.isBlank()) {
            throw new IllegalStateException(
                    "Defina a variável de ambiente GESTAO_ESCOLAR_DB_PASSWORD");
        }

        return DriverManager.getConnection(url, usuario, senha);
    }
}