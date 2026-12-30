package escola;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

public class Diretor extends Pessoa {
    private BigDecimal salario;
    private final LocalDate dataPosse;
    private String formacao;
    private final String registroFuncional;

    public Diretor(String nome, int idade, Genero genero, String endereco, String telefone,
            BigDecimal salario, LocalDate dataPosse, String formacao, String registroFuncional) {
        super(nome, idade, genero, endereco, telefone);
        this.salario = salario;
        this.dataPosse = dataPosse;
        this.formacao = formacao;
        this.registroFuncional = registroFuncional;
    }

    public void setSalario(BigDecimal salario) {
        this.salario = salario;
    }

    public void setFormacao(String formacao) {
        this.formacao = formacao;
    }

    public BigDecimal getSalario() {
        return salario;
    }

    public LocalDate getDataPosse() {
        return dataPosse;
    }

    public String getFormacao() {
        return formacao;
    }

    public String getRegistroFuncional() {
        return registroFuncional;
    }

    @Override
    public String papel() {
        return "Diretor";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Diretor outro))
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
                + ", Data de posse: " + dataPosse
                + ", Formação: " + formacao
                + ", Registro Funcional: " + registroFuncional;
    }
}