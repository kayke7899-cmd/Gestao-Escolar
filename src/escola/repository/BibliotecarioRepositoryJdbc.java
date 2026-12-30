package escola.repository;

import escola.Bibliotecario;
import escola.Genero;
import escola.Turno;
import escola.banco.ConexaoBanco;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BibliotecarioRepositoryJdbc implements BibliotecarioRepository {

    private static final String SELECT_BIBLIOTECARIO = """
            SELECT pessoas.nome, pessoas.idade, pessoas.genero,
                   pessoas.endereco, pessoas.telefone,
                   funcionarios.salario, funcionarios.registro_funcional,
                   bibliotecarios.data_admissao, bibliotecarios.turno
            FROM bibliotecarios
            JOIN funcionarios
                ON funcionarios.pessoa_id = bibliotecarios.pessoa_id
            JOIN pessoas
                ON pessoas.id = funcionarios.pessoa_id
            """;

    @Override
    public void salvar(Bibliotecario bibliotecario) {
        String sqlPessoa = """
                INSERT INTO pessoas (nome, idade, genero, endereco, telefone)
                VALUES (?, ?, ?, ?, ?)
                RETURNING id
                """;

        String sqlFuncionario = """
                INSERT INTO funcionarios (pessoa_id, registro_funcional, salario)
                VALUES (?, ?, ?)
                """;

        String sqlBibliotecario = """
                INSERT INTO bibliotecarios (pessoa_id, data_admissao, turno)
                VALUES (?, ?, ?)
                """;

        try (Connection conexao = ConexaoBanco.conectar()) {
            conexao.setAutoCommit(false);

            try {
                long pessoaId;

                try (PreparedStatement comando = conexao.prepareStatement(sqlPessoa)) {
                    comando.setString(1, bibliotecario.getNome());
                    comando.setInt(2, bibliotecario.getIdade());
                    comando.setString(3, bibliotecario.getGenero().name());
                    comando.setString(4, bibliotecario.getEndereco());
                    comando.setString(5, bibliotecario.getTelefone());

                    try (ResultSet resultado = comando.executeQuery()) {
                        resultado.next();
                        pessoaId = resultado.getLong("id");
                    }
                }

                try (PreparedStatement comando = conexao.prepareStatement(sqlFuncionario)) {
                    comando.setLong(1, pessoaId);
                    comando.setString(2, bibliotecario.getRegistroFuncional());
                    comando.setBigDecimal(3, bibliotecario.getSalario());
                    comando.executeUpdate();
                }

                try (PreparedStatement comando = conexao.prepareStatement(sqlBibliotecario)) {
                    comando.setLong(1, pessoaId);
                    comando.setObject(2, bibliotecario.getDataAdmissao());
                    comando.setString(3, bibliotecario.getTurno().name());
                    comando.executeUpdate();
                }

                conexao.commit();
            } catch (SQLException e) {
                conexao.rollback();
                throw traduzirErro(e, bibliotecario.getRegistroFuncional());
            } finally {
                conexao.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erro ao salvar bibliotecário no banco.", e);
        }
    }

    @Override
    public Optional<Bibliotecario> buscarPorRegistro(String registroFuncional) {
        String sql = SELECT_BIBLIOTECARIO + " WHERE funcionarios.registro_funcional = ?";

        try (Connection conexao = ConexaoBanco.conectar();
                PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setString(1, registroFuncional);

            try (ResultSet resultado = comando.executeQuery()) {
                if (resultado.next()) {
                    return Optional.of(montarBibliotecario(resultado));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erro ao buscar bibliotecário no banco.", e);
        }
    }

    @Override
    public List<Bibliotecario> listar() {
        String sql = SELECT_BIBLIOTECARIO + " ORDER BY pessoas.nome";
        List<Bibliotecario> bibliotecarios = new ArrayList<>();

        try (Connection conexao = ConexaoBanco.conectar();
                PreparedStatement comando = conexao.prepareStatement(sql);
                ResultSet resultado = comando.executeQuery()) {

            while (resultado.next()) {
                bibliotecarios.add(montarBibliotecario(resultado));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erro ao listar bibliotecários do banco.", e);
        }

        return bibliotecarios;
    }

    @Override
    public void excluirPorRegistro(String registroFuncional) {
        String sql = """
                DELETE FROM pessoas
                WHERE id = (
                    SELECT pessoa_id
                    FROM funcionarios
                    WHERE registro_funcional = ?
                )
                """;

        try (Connection conexao = ConexaoBanco.conectar();
                PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setString(1, registroFuncional);
            comando.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Erro ao excluir bibliotecário do banco.", e);
        }
    }

    private Bibliotecario montarBibliotecario(ResultSet resultado) throws SQLException {
        return new Bibliotecario(
                resultado.getString("nome"),
                resultado.getInt("idade"),
                Genero.valueOf(resultado.getString("genero")),
                resultado.getString("endereco"),
                resultado.getString("telefone"),
                resultado.getBigDecimal("salario"),
                resultado.getObject("data_admissao", LocalDate.class),
                Turno.valueOf(resultado.getString("turno")),
                resultado.getString("registro_funcional"));
    }

    private RuntimeException traduzirErro(SQLException e, String registroFuncional) {
        if ("23505".equals(e.getSQLState())) {
            return new IllegalArgumentException("Registro já cadastrado: " + registroFuncional);
        }
        return new IllegalStateException("Erro ao salvar bibliotecário no banco.", e);
    }
}