package escola;

import java.math.BigDecimal;
import java.time.LocalDate;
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
    
     public BigDecimal getSalario() {
        return salario;
    }

    public void setSalario(BigDecimal salario) {
        this.salario = salario;
    }

    public LocalDate getDataPosse() {
        return dataPosse;
    }

    public String getFormacao() {
        return formacao;
    }

    public void setFormacao(String formacao) {
        this.formacao = formacao;
    }

    public String getRegistroFuncional() {
        return registroFuncional;
    }
    @Override
    public String papel() {
        return "Diretor";
    }
    @Override
    public String toString(){
        return super.toString()
                + ", Salário: " + salario
                + ", Data de Posse: " + dataPosse
                + ", Formação: " + formacao
                + ", Registro Funcional: " + registroFuncional;
    }
}
