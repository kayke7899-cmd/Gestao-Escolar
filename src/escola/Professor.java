package escola;

import java.math.BigDecimal;
import java.util.Objects;

public class Professor extends Pessoa {
    private String disciplina;
    private BigDecimal salario;
    private Turno turno;
    private final String registroFuncional;

    public Professor(String nome, int idade, Genero genero, String endereco, String telefone,
                     String disciplina, BigDecimal salario, String registroFuncional, Turno turno) {
        super(nome, idade, genero, endereco, telefone);
        this.disciplina = disciplina;
        this.salario = salario;
        this.registroFuncional = registroFuncional;
        this.turno = turno;
    }

    public void ensinar() {
        System.out.println("O professor " + getNome() + " ensina " + disciplina);
    }

    public void cumprimentar(boolean formal) {
        if (formal) {
            System.out.println("Prezado(a) " + getNome());
        } else {
            System.out.println("Oi beleza, " + getNome());
        }
    }

    public void setDisciplina(String disciplina) {
        this.disciplina = disciplina;
    }

    public void setSalario(BigDecimal salario) {
        this.salario = salario;
    }

    public void setTurno(Turno turno) {
        this.turno = turno;
    }

    public Turno getTurno() {
        return turno;
    }

    public String getDisciplina() {
        return disciplina;
    }

    public BigDecimal getSalario() {
        return salario;
    }

    public String getRegistroFuncional() {
        return registroFuncional;
    }

    @Override
    public String papel() {
        return "Professor";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Professor outro)) return false;
        return Objects.equals(registroFuncional, outro.registroFuncional);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(registroFuncional);
    }

    @Override
    public String toString() {
        return super.toString()
                + ", Disciplina: " + disciplina
                + ", Salário: " + salario
                + ", Turno: " + turno
                + ", Registro Funcional: " + registroFuncional;
    }
}