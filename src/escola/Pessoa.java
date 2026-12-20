package escola;

public abstract class Pessoa {
    private String nome;
    private int idade;
    private Genero genero;
    private String endereco;
    private String telefone;

    public Pessoa(String nome, int idade, Genero genero, String endereco, String telefone) {
        setNome(nome);
        setIdade(idade);
        this.genero = genero;
        this.endereco = endereco;
        this.telefone = telefone;
    }

    public void setNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Nome não pode ser vazio.");
        }
        this.nome = nome;
    }

    public void setIdade(int idade) {
        if (idade < 0) {
            throw new IllegalArgumentException("Idade inválida: " + idade);
        }
        this.idade = idade;
    }

    public void setGenero(Genero genero) {
        this.genero = genero;
    }

    public void setEndereco(String endereco) {
        this.endereco = endereco;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getNome() {
        return nome;
    }

    public int getIdade() {
        return idade;
    }

    public Genero getGenero() {
        return genero;
    }

    public String getEndereco() {
        return endereco;
    }

    public String getTelefone() {
        return telefone;
    }

    public abstract String papel();

    @Override
    public String toString() {
        return "Nome: " + nome
                + ", Idade: " + idade
                + ", Gênero: " + genero
                + ", Endereço: " + endereco
                + ", Telefone: " + telefone;
    }
}