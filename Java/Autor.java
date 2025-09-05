import java.io.Serializable;

public class Autor implements Serializable {
    private static final long serialVersionUID = 1L;
    private String nome;
    private String sobrenome;
    private int id; 

    public Autor(String nome, String sobrenome, int id) {
        this.nome = nome;
        this.sobrenome = sobrenome;
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getSobrenome() {
        return sobrenome;
    }

    public void setSobrenome(String sobrenome) {
        this.sobrenome = sobrenome;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    @Override
    public String toString() {
        return "ID: " + id + ", Nome: " + nome + " " + sobrenome;
    }
}