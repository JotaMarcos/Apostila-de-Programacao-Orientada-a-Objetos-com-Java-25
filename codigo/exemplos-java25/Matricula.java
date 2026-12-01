class Pessoa {
    protected final String nome;

    Pessoa(String nome) {
        this.nome = nome;
    }
}

class Aluno extends Pessoa {
    private final String matricula;

    Aluno(String nome, String matricula) {
        if (matricula == null || matricula.isBlank()) {
            throw new IllegalArgumentException("Matricula obrigatoria");
        }
        this.matricula = matricula; // campo atribuido antes de super(...)
        super(nome.strip());
    }

    @Override
    public String toString() {
        return nome + " (" + matricula + ")";
    }
}

void main() {
    IO.println(new Aluno("  Ana Lima ", "2026001"));
    try {
        new Aluno("Bruno", " ");
    } catch (IllegalArgumentException e) {
        IO.println("Erro: " + e.getMessage());
    }
}
