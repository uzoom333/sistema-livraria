package livraria.modelo;

public class Cliente implements Identificavel {
    private static final long serialVersionUID = 1L;

    private int codigo;
    private final String nome;
    private final String cpf;
    private final boolean estudante;

    public Cliente(String nome, String cpf, boolean estudante) {
        this.nome = Validacao.obrigatorio(nome, "Nome");
        String digitos = Validacao.obrigatorio(cpf, "CPF").replaceAll("\\D", "");
        if (digitos.length() != 11) throw new IllegalArgumentException("CPF deve ter 11 dígitos");
        this.cpf = digitos;
        this.estudante = estudante;
    }

    @Override
    public int getCodigo() {
        return codigo;
    }

    @Override
    public void definirCodigo(int codigo) {
        if (this.codigo != 0) throw new IllegalStateException("Código já definido");
        this.codigo = codigo;
    }

    public String getNome() {
        return nome;
    }

    public String getCpf() {
        return cpf;
    }

    public String getCpfFormatado() {
        return cpf.substring(0, 3) + "." + cpf.substring(3, 6) + "." + cpf.substring(6, 9) + "-" + cpf.substring(9);
    }

    public boolean isEstudante() {
        return estudante;
    }

    @Override
    public String toString() {
        return nome;
    }
}
