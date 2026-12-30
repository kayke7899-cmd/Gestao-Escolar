package escola.repository;

import escola.Aluno;
import escola.Genero;
import escola.banco.ConexaoBanco;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AlunoRepositoryJdbc implements AlunoRepository {

    @Override
    public void salvar(Aluno aluno) {
        String sqlPessoa = """
                INSERT INTO pessoas (nome, idade, genero, endereco, telefone)
                VALUES (?, ?, ?, ?, ?)
                RETURNING id
                """;

        String sqlAluno = """
                INSERT INTO alunos (pessoa_id, matricula, curso)
                VALUES (?, ?, ?)
                """;

        try (Connection conexao = ConexaoBanco.conectar()) {
            conexao.setAutoCommit(false);

            try {
                long pessoaId;

                try (PreparedStatement comando = conexao.prepareStatement(sqlPessoa)) {
                    comando.setString(1, aluno.getNome());
                    comando.setInt(2, aluno.getIdade());
                    comando.setString(3, aluno.getGenero().name());
                    comando.setString(4, aluno.getEndereco());
                    comando.setString(5, aluno.getTelefone());

                    try (ResultSet resultado = comando.executeQuery()) {
                        resultado.next();
                        pessoaId = resultado.getLong("id");
                    }
                }

                try (PreparedStatement comando = conexao.prepareStatement(sqlAluno)) {
                    comando.setLong(1, pessoaId);
                    comando.setInt(2, aluno.getMatricula());
                    comando.setString(3, aluno.getCurso());
                    comando.executeUpdate();
                }

                conexao.commit();
            } catch (SQLException e) {
                conexao.rollback();
                throw traduzirErro(e, aluno.getMatricula());
            } finally {
                conexao.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erro ao salvar aluno no banco.", e);
        }
    }

    @Override
    public Optional<Aluno> buscarPorMatricula(int matricula) {
        String sql = """
                SELECT pessoas.nome, pessoas.idade, pessoas.genero,
                       pessoas.endereco, pessoas.telefone,
                       alunos.matricula, alunos.curso
                FROM alunos
                JOIN pessoas
                    ON pessoas.id = alunos.pessoa_id
                WHERE alunos.matricula = ?
                """;

        try (Connection conexao = ConexaoBanco.conectar();
                PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setInt(1, matricula);

            try (ResultSet resultado = comando.executeQuery()) {
                if (resultado.next()) {
                    return Optional.of(montarAluno(resultado));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erro ao buscar aluno no banco.", e);
        }
    }

    @Override
    public List<Aluno> listarPorCurso(String curso) {
        String sql = """
                SELECT pessoas.nome, pessoas.idade, pessoas.genero,
                       pessoas.endereco, pessoas.telefone,
                       alunos.matricula, alunos.curso
                FROM alunos
                JOIN pessoas
                    ON pessoas.id = alunos.pessoa_id
                WHERE LOWER(alunos.curso) = LOWER(?)
                ORDER BY pessoas.nome
                """;

        List<Aluno> alunos = new ArrayList<>();

        try (Connection conexao = ConexaoBanco.conectar();
                PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setString(1, curso);

            try (ResultSet resultado = comando.executeQuery()) {
                while (resultado.next()) {
                    alunos.add(montarAluno(resultado));
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erro ao listar alunos do curso.", e);
        }

        return alunos;
    }

    private Aluno montarAluno(ResultSet resultado) throws SQLException {
        return new Aluno(
                resultado.getString("nome"),
                resultado.getInt("idade"),
                Genero.valueOf(resultado.getString("genero")),
                resultado.getString("endereco"),
                resultado.getString("telefone"),
                resultado.getInt("matricula"),
                resultado.getString("curso"));
    }

    private RuntimeException traduzirErro(SQLException e, int matricula) {
        if ("23505".equals(e.getSQLState())) {
            return new IllegalArgumentException("Matrícula já cadastrada: " + matricula);
        }
        return new IllegalStateException("Erro ao salvar aluno no banco.", e);
    }
}