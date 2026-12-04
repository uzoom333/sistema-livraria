package livraria.modelo;

import java.util.LinkedHashMap;
import java.util.Map;

public class Livro extends Produto {
    private static final long serialVersionUID = 1L;

    private final String autor;
    private final int ano;

    public Livro(String titulo, String autor, int ano, double preco, int estoque) {
        super(titulo, preco, estoque);
        this.autor = Validacao.obrigatorio(autor, "Autor");
        if (ano < 1450 || ano > 2100) throw new IllegalArgumentException("Ano inválido");
        this.ano = ano;
    }

    public String getAutor() {
        return autor;
    }

    public int getAno() {
        return ano;
    }

    @Override
    public TipoProduto getTipo() {
        return TipoProduto.LIVRO;
    }

    @Override
    public String getDetalhes() {
        return autor + ", " + ano;
    }

    @Override
    public Map<String, String> getValoresEspecificos() {
        Map<String, String> v = new LinkedHashMap<>();
        v.put("autor", autor);
        v.put("ano", String.valueOf(ano));
        return v;
    }
}
