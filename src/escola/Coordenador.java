package escola;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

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
        if (!professores.contains(professor)) {
            professores.add(professor);
        }
    }

    public void removerProfessor(Professor professor) {
        professores.remove(professor);
    }

    public List<Professor> getProfessores() {
        return List.copyOf(professores);
    }

    public void setSalario(BigDecimal salario) {
        this.salario = salario;
    }

    public void setAreaCoordenada(String areaCoordenada) {
        this.areaCoordenada = areaCoordenada;
    }

    public void setTurno(Turno turno) {
        this.turno = turno;
    }

    public BigDecimal getSalario() {
        return salario;
    }

    public LocalDate getDataInicio() {
        return dataInicio;
    }

    public String getAreaCoordenada() {
        return areaCoordenada;
    }

    public String getRegistroFuncional() {
        return registroFuncional;
    }

    public Turno getTurno() {
        return turno;
    }

    @Override
    public String papel() {
        return "Coordenador";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Coordenador outro))
            return false;
        return Objects.equals(registroFuncional, outro.registroFuncional);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(registroFuncional);
    }

    @Override
    public String toString() {
        return super.toString()
                + ", Salário: " + salario
                + ", Data de início: " + dataInicio
                + ", Área coordenada: " + areaCoordenada
                + ", Turno: " + turno
                + ", Registro Funcional: " + registroFuncional
                + ", Professores coordenados: " + professores.size();
    }
}