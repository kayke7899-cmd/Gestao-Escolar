package escola;

public class Aluno extends Pessoa {
    private final int matricula;
    private String curso;

    public Aluno(String nome, int idade, Genero genero, String endereco, String telefone, int matricula, String curso){
        super(nome, idade, genero, endereco, telefone);
        this.matricula = matricula;
        this.curso = curso;
    }

    public void setCurso(String curso){
        this.curso = curso;
    }

    public int getMatricula(){
        return matricula;
    }

    public String getCurso(){
        return curso;
    }

    public void estudar(){
        System.out.println("O aluno " + getNome() + " estuda " + curso);
    }

    @Override
    public String papel(){
        return "Aluno";
    }
     @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Aluno)) return false;
        Aluno outro = (Aluno) o;
        return matricula == outro.matricula;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(matricula);
    }

    @Override
    public String toString(){
        return super.toString() + ", Matricula: " + matricula + ", Curso: " + curso;
    }
}
