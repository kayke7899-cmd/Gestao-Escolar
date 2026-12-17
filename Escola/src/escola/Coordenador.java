package escola;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Coordenador extends Pessoa {
    private BigDecimal salario;
    private final LocalDate dataInicio;
    private String areaCoordenada;
    private final String registroFuncional;
    private Turno turno;
    private final List<Professor> professores = new ArrayList<>();

    public Coordenador(String nome, int idade, Genero genero, String endereco, String telefone,
                       BigDecimal salario, LocalDate dataInicio, String areaCoordenada,
                       String registroFuncional, Turno turno) {
        super(nome, idade, genero, endereco, telefone);
        this.salario = salario;
        this.dataInicio = dataInicio;
        this.areaCoordenada = areaCoordenada;
        this.registroFuncional = registroFuncional;
        this.turno = turno;
    }

    public void adicionarProfessor(Professor professor) {
        if (professor == null) {
            throw new IllegalArgumentException("Professor não pode ser nulo.");
        }
        if (!professores.contains(professor)) {
            professores.add(professor);
        }
    }

    public void removerProfessor(Professor professor) {
        professores.remove(professor);
    }

    public List<Professor> listarProfessores() {
        return List.copyOf(professores);
    }
    
    public BigDecimal getSalario() {
        return salario;
    }
    public void setTurno(Turno turno) {
        this.turno = turno;
    }
    public void setSalario(BigDecimal salario) {
        this.salario = salario;
    }
    public Turno getTurno() {
        return turno;
    }
    public LocalDate getDataInicio() {
        return dataInicio;
    }
    public String getAreaCoordenada() {
        return areaCoordenada;
    }

    public void setAreaCoordenada(String areaCoordenada) {
        this.areaCoordenada = areaCoordenada;
    }

    public String getRegistroFuncional() {
        return registroFuncional;
    }

    @Override
    public String papel() {
        return "Coordenador";
    }

    @Override
    public String toString() {
        return super.toString()
                + ", Registro: " + registroFuncional
                + ", Área: " + areaCoordenada
                + ", Início: " + dataInicio
                + ", Salário: " + salario
                + ", Turno: " + turno
                + ", Professores: " + professores.size();
    }
}