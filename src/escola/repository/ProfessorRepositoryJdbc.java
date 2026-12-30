package escola.repository;

import escola.Genero;
import escola.Professor;
import escola.Turno;
import escola.banco.ConexaoBanco;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProfessorRepositoryJdbc implements ProfessorRepository {

    private static final String SELECT_PROFESSOR = """
            SELECT pessoas.nome, pessoas.idade, pessoas.genero,
                   pessoas.endereco, pessoas.telefone,
                   funcionarios.salario, funcionarios.registro_funcional,
                   professores.disciplina, professores.turno
            FROM professores
            JOIN funcionarios
                ON funcionarios.pessoa_id = professores.pessoa_id
            JOIN pessoas
                ON pessoas.id = funcionarios.pessoa_id
            """;

    @Override
    public void salvar(Professor professor) {
        String sqlPessoa = """
                INSERT INTO pessoas (nome, idade, genero, endereco, telefone)
                VALUES (?, ?, ?, ?, ?)
                RETURNING id
                """;

        String sqlFuncionario = """
                INSERT INTO funcionarios (pessoa_id, registro_funcional, salario)
                VALUES (?, ?, ?)
                """;

        String sqlProfessor = """
                INSERT INTO professores (pessoa_id, disciplina, turno)
                VALUES (?, ?, ?)
                """;

        try (Connection conexao = ConexaoBanco.conectar()) {
            conexao.setAutoCommit(false);

            try {
                long pessoaId;

                try (PreparedStatement comando = conexao.prepareStatement(sqlPessoa)) {
                    comando.setString(1, professor.getNome());
                    comando.setInt(2, professor.getIdade());
                    comando.setString(3, professor.getGenero().name());
                    comando.setString(4, professor.getEndereco());
                    comando.setString(5, professor.getTelefone());

                    try (ResultSet resultado = comando.executeQuery()) {
                        resultado.next();
                        pessoaId = resultado.getLong("id");
                    }
                }

                try (PreparedStatement comando = conexao.prepareStatement(sqlFuncionario)) {
                    comando.setLong(1, pessoaId);
                    comando.setString(2, professor.getRegistroFuncional());
                    comando.setBigDecimal(3, professor.getSalario());
                    comando.executeUpdate();
                }

                try (PreparedStatement comando = conexao.prepareStatement(sqlProfessor)) {
                    comando.setLong(1, pessoaId);
                    comando.setString(2, professor.getDisciplina());
                    comando.setString(3, professor.getTurno().name());
                    comando.executeUpdate();
                }

                conexao.commit();
            } catch (SQLException e) {
                conexao.rollback();
                throw traduzirErro(e, professor.getRegistroFuncional());
            } finally {
                conexao.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erro ao salvar professor no banco.", e);
        }
    }

    @Override
    public Optional<Professor> buscarPorRegistro(String registroFuncional) {
        String sql = SELECT_PROFESSOR + " WHERE funcionarios.registro_funcional = ?";

        try (Connection conexao = ConexaoBanco.conectar();
                PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setString(1, registroFuncional);

            try (ResultSet resultado = comando.executeQuery()) {
                if (resultado.next()) {
                    return Optional.of(montarProfessor(resultado));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erro ao buscar professor no banco.", e);
        }
    }

    @Override
    public List<Professor> listar() {
        String sql = SELECT_PROFESSOR + " ORDER BY pessoas.nome";
        List<Professor> professores = new ArrayList<>();

        try (Connection conexao = ConexaoBanco.conectar();
                PreparedStatement comando = conexao.prepareStatement(sql);
                ResultSet resultado = comando.executeQuery()) {

            while (resultado.next()) {
                professores.add(montarProfessor(resultado));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erro ao listar professores do banco.", e);
        }

        return professores;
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
            throw new IllegalStateException("Erro ao excluir professor do banco.", e);
        }
    }

    private Professor montarProfessor(ResultSet resultado) throws SQLException {
        return new Professor(
                resultado.getString("nome"),
                resultado.getInt("idade"),
                Genero.valueOf(resultado.getString("genero")),
                resultado.getString("endereco"),
                resultado.getString("telefone"),
                resultado.getString("disciplina"),
                resultado.getBigDecimal("salario"),
                resultado.getString("registro_funcional"),
                Turno.valueOf(resultado.getString("turno")));
    }

    private RuntimeException traduzirErro(SQLException e, String registroFuncional) {
        if ("23505".equals(e.getSQLState())) {
            return new IllegalArgumentException("Registro já cadastrado: " + registroFuncional);
        }
        return new IllegalStateException("Erro ao salvar professor no banco.", e);
    }
}