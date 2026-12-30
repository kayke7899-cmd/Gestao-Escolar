package escola.repository;

import escola.Diretor;
import escola.Genero;
import escola.banco.ConexaoBanco;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Optional;

public class DiretorRepositoryJdbc implements DiretorRepository {

    private static final String SELECT_DIRETOR_ATUAL = """
            SELECT pessoas.nome, pessoas.idade, pessoas.genero,
                   pessoas.endereco, pessoas.telefone,
                   funcionarios.salario, funcionarios.registro_funcional,
                   diretores.data_posse, diretores.formacao
            FROM diretores
            JOIN funcionarios
                ON funcionarios.pessoa_id = diretores.pessoa_id
            JOIN pessoas
                ON pessoas.id = funcionarios.pessoa_id
            WHERE diretores.data_saida IS NULL
            """;

    @Override
    public void definir(Diretor diretor) {
        String sqlEncerrarAtual = """
                UPDATE diretores
                SET data_saida = CURRENT_DATE
                WHERE data_saida IS NULL
                """;

        String sqlPessoa = """
                INSERT INTO pessoas (nome, idade, genero, endereco, telefone)
                VALUES (?, ?, ?, ?, ?)
                RETURNING id
                """;

        String sqlFuncionario = """
                INSERT INTO funcionarios (pessoa_id, registro_funcional, salario)
                VALUES (?, ?, ?)
                """;

        String sqlDiretor = """
                INSERT INTO diretores (pessoa_id, data_posse, formacao)
                VALUES (?, ?, ?)
                """;

        try (Connection conexao = ConexaoBanco.conectar()) {
            conexao.setAutoCommit(false);

            try {
                try (PreparedStatement comando = conexao.prepareStatement(sqlEncerrarAtual)) {
                    comando.executeUpdate();
                }

                long pessoaId;

                try (PreparedStatement comando = conexao.prepareStatement(sqlPessoa)) {
                    comando.setString(1, diretor.getNome());
                    comando.setInt(2, diretor.getIdade());
                    comando.setString(3, diretor.getGenero().name());
                    comando.setString(4, diretor.getEndereco());
                    comando.setString(5, diretor.getTelefone());

                    try (ResultSet resultado = comando.executeQuery()) {
                        resultado.next();
                        pessoaId = resultado.getLong("id");
                    }
                }

                try (PreparedStatement comando = conexao.prepareStatement(sqlFuncionario)) {
                    comando.setLong(1, pessoaId);
                    comando.setString(2, diretor.getRegistroFuncional());
                    comando.setBigDecimal(3, diretor.getSalario());
                    comando.executeUpdate();
                }

                try (PreparedStatement comando = conexao.prepareStatement(sqlDiretor)) {
                    comando.setLong(1, pessoaId);
                    comando.setObject(2, diretor.getDataPosse());
                    comando.setString(3, diretor.getFormacao());
                    comando.executeUpdate();
                }

                conexao.commit();
            } catch (SQLException e) {
                conexao.rollback();
                throw traduzirErro(e, diretor.getRegistroFuncional());
            } finally {
                conexao.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erro ao definir diretor no banco.", e);
        }
    }

    @Override
    public Optional<Diretor> buscarAtual() {
        try (Connection conexao = ConexaoBanco.conectar();
                PreparedStatement comando = conexao.prepareStatement(SELECT_DIRETOR_ATUAL);
                ResultSet resultado = comando.executeQuery()) {

            if (resultado.next()) {
                return Optional.of(montarDiretor(resultado));
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new IllegalStateException("Erro ao buscar diretor atual no banco.", e);
        }
    }

    @Override
    public Optional<Diretor> buscarAtualPorRegistro(String registroFuncional) {
        String sql = SELECT_DIRETOR_ATUAL + " AND funcionarios.registro_funcional = ?";

        try (Connection conexao = ConexaoBanco.conectar();
                PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setString(1, registroFuncional);

            try (ResultSet resultado = comando.executeQuery()) {
                if (resultado.next()) {
                    return Optional.of(montarDiretor(resultado));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erro ao buscar diretor no banco.", e);
        }
    }

    @Override
    public void demitirAtual() {
        String sql = """
                UPDATE diretores
                SET data_saida = CURRENT_DATE
                WHERE data_saida IS NULL
                """;

        try (Connection conexao = ConexaoBanco.conectar();
                PreparedStatement comando = conexao.prepareStatement(sql)) {

            int linhas = comando.executeUpdate();
            if (linhas == 0) {
                throw new IllegalStateException("A escola não tem diretor definido.");
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erro ao demitir diretor no banco.", e);
        }
    }

    private Diretor montarDiretor(ResultSet resultado) throws SQLException {
        return new Diretor(
                resultado.getString("nome"),
                resultado.getInt("idade"),
                Genero.valueOf(resultado.getString("genero")),
                resultado.getString("endereco"),
                resultado.getString("telefone"),
                resultado.getBigDecimal("salario"),
                resultado.getObject("data_posse", LocalDate.class),
                resultado.getString("formacao"),
                resultado.getString("registro_funcional"));
    }

    private RuntimeException traduzirErro(SQLException e, String registroFuncional) {
        if ("23505".equals(e.getSQLState())) {
            return new IllegalArgumentException("Registro já cadastrado: " + registroFuncional);
        }
        return new IllegalStateException("Erro ao definir diretor no banco.", e);
    }
}