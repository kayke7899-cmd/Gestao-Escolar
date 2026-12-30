package escola;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

public class Bibliotecario extends Pessoa {
    private BigDecimal salario;
    private final LocalDate dataAdmissao;
    private final Turno turno;
    private final String registroFuncional;

    public Bibliotecario(String nome, int idade, Genero genero, String endereco, String telefone,
                         BigDecimal salario, LocalDate dataAdmissao, Turno turno, String registroFuncional) {
        super(nome, idade, genero, endereco, telefone);
        this.salario = salario;
        this.dataAdmissao = dataAdmissao;
        this.turno = turno;
        this.registroFuncional = registroFuncional;
    }

    public void setSalario(BigDecimal salario) {
        this.salario = salario;
    }

    public BigDecimal getSalario() {
        return salario;
    }

    public LocalDate getDataAdmissao() {
        return dataAdmissao;
    }

    public Turno getTurno() {
        return turno;
    }

    public String getRegistroFuncional() {
        return registroFuncional;
    }

    @Override
    public String papel() {
        return "Bibliotecário";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Bibliotecario outro)) return false;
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
                + ", Data de admissão: " + dataAdmissao
                + ", Turno: " + turno
                + ", Registro Funcional: " + registroFuncional;
    }
}