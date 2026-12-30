package escola.repository;

import escola.Coordenador;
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

public class CoordenadorRepositoryJdbc implements CoordenadorRepository {

    private static final String SELECT_COORDENADOR = """
            SELECT pessoas.nome, pessoas.idade, pessoas.genero,
                   pessoas.endereco, pessoas.telefone,
                   funcionarios.salario, funcionarios.registro_funcional,
                   coordenadores.data_inicio, coordenadores.area_coordenada,
                   coordenadores.turno
            FROM coordenadores
            JOIN funcionarios
                ON funcionarios.pessoa_id = coordenadores.pessoa_id
            JOIN pessoas
                ON pessoas.id = funcionarios.pessoa_id
            """;

    @Override
    public void salvar(Coordenador coordenador) {
        String sqlPessoa = """
                INSERT INTO pessoas (nome, idade, genero, endereco, telefone)
                VALUES (?, ?, ?, ?, ?)
                RETURNING id
                """;

        String sqlFuncionario = """
                INSERT INTO funcionarios (pessoa_id, registro_funcional, salario)
                VALUES (?, ?, ?)
                """;

        String sqlCoordenador = """
                INSERT INTO coordenadores (pessoa_id, data_inicio, area_coordenada, turno)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection conexao = ConexaoBanco.conectar()) {
            conexao.setAutoCommit(false);

            try {
                long pessoaId;

                try (PreparedStatement comando = conexao.prepareStatement(sqlPessoa)) {
                    comando.setString(1, coordenador.getNome());
                    comando.setInt(2, coordenador.getIdade());
                    comando.setString(3, coordenador.getGenero().name());
                    comando.setString(4, coordenador.getEndereco());
                    comando.setString(5, coordenador.getTelefone());

                    try (ResultSet resultado = comando.executeQuery()) {
                        resultado.next();
                        pessoaId = resultado.getLong("id");
                    }
                }

                try (PreparedStatement comando = conexao.prepareStatement(sqlFuncionario)) {
                    comando.setLong(1, pessoaId);
                    comando.setString(2, coordenador.getRegistroFuncional());
                    comando.setBigDecimal(3, coordenador.getSalario());
                    comando.executeUpdate();
                }

                try (PreparedStatement comando = conexao.prepareStatement(sqlCoordenador)) {
                    comando.setLong(1, pessoaId);
                    comando.setObject(2, coordenador.getDataInicio());
                    comando.setString(3, coordenador.getAreaCoordenada());
                    comando.setString(4, coordenador.getTurno().name());
                    comando.executeUpdate();
                }

                conexao.commit();
            } catch (SQLException e) {
                conexao.rollback();
                throw traduzirErro(e, coordenador.getRegistroFuncional());
            } finally {
                conexao.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erro ao salvar coordenador no banco.", e);
        }
    }

    @Override
    public Optional<Coordenador> buscarPorRegistro(String registroFuncional) {
        String sql = SELECT_COORDENADOR + " WHERE funcionarios.registro_funcional = ?";

        try (Connection conexao = ConexaoBanco.conectar();
                PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setString(1, registroFuncional);

            try (ResultSet resultado = comando.executeQuery()) {
                if (!resultado.next()) {
                    return Optional.empty();
                }
                Coordenador coordenador = montarCoordenador(resultado);
                carregarProfessores(conexao, coordenador);
                return Optional.of(coordenador);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erro ao buscar coordenador no banco.", e);
        }
    }

    @Override
    public List<Coordenador> listar() {
        String sql = SELECT_COORDENADOR + " ORDER BY pessoas.nome";
        List<Coordenador> coordenadores = new ArrayList<>();

        try (Connection conexao = ConexaoBanco.conectar();
                PreparedStatement comando = conexao.prepareStatement(sql);
                ResultSet resultado = comando.executeQuery()) {

            while (resultado.next()) {
                coordenadores.add(montarCoordenador(resultado));
            }

            for (Coordenador coordenador : coordenadores) {
                carregarProfessores(conexao, coordenador);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erro ao listar coordenadores do banco.", e);
        }

        return coordenadores;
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
            throw new IllegalStateException("Erro ao excluir coordenador do banco.", e);
        }
    }

    @Override
    public void vincularProfessor(String registroCoordenador, String registroProfessor) {
        String sql = """
                INSERT INTO coordenador_professores (coordenador_id, professor_id)
                SELECT coordenador.pessoa_id, professor.pessoa_id
                FROM funcionarios AS coordenador
                JOIN coordenadores
                    ON coordenadores.pessoa_id = coordenador.pessoa_id
                JOIN funcionarios AS professor
                    ON professor.registro_funcional = ?
                JOIN professores
                    ON professores.pessoa_id = professor.pessoa_id
                WHERE coordenador.registro_funcional = ?
                """;

        try (Connection conexao = ConexaoBanco.conectar();
                PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setString(1, registroProfessor);
            comando.setString(2, registroCoordenador);

            int linhas = comando.executeUpdate();
            if (linhas == 0) {
                throw new IllegalArgumentException("Coordenador ou professor não encontrado.");
            }
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                throw new IllegalArgumentException("Esse professor já está vinculado a esse coordenador.");
            }
            throw new IllegalStateException("Erro ao vincular professor ao coordenador.", e);
        }
    }

    private void carregarProfessores(Connection conexao, Coordenador coordenador) throws SQLException {
        String sql = """
                SELECT pessoas.nome, pessoas.idade, pessoas.genero,
                       pessoas.endereco, pessoas.telefone,
                       funcionarios.salario, funcionarios.registro_funcional,
                       professores.disciplina, professores.turno
                FROM coordenador_professores
                JOIN funcionarios AS coordenador
                    ON coordenador.pessoa_id = coordenador_professores.coordenador_id
                JOIN professores
                    ON professores.pessoa_id = coordenador_professores.professor_id
                JOIN funcionarios
                    ON funcionarios.pessoa_id = professores.pessoa_id
                JOIN pessoas
                    ON pessoas.id = funcionarios.pessoa_id
                WHERE coordenador.registro_funcional = ?
                ORDER BY pessoas.nome
                """;

        try (PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setString(1, coordenador.getRegistroFuncional());

            try (ResultSet resultado = comando.executeQuery()) {
                while (resultado.next()) {
                    coordenador.adicionarProfessor(montarProfessor(resultado));
                }
            }
        }
    }

    private Coordenador montarCoordenador(ResultSet resultado) throws SQLException {
        return new Coordenador(
                resultado.getString("nome"),
                resultado.getInt("idade"),
                Genero.valueOf(resultado.getString("genero")),
                resultado.getString("endereco"),
                resultado.getString("telefone"),
                resultado.getBigDecimal("salario"),
                resultado.getObject("data_inicio", java.time.LocalDate.class),
                resultado.getString("area_coordenada"),
                resultado.getString("registro_funcional"),
                Turno.valueOf(resultado.getString("turno")));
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
        return new IllegalStateException("Erro ao salvar coordenador no banco.", e);
    }
}