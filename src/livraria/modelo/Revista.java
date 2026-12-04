package livraria.modelo;

import java.util.LinkedHashMap;
import java.util.Map;

public class Revista extends Produto {
    private static final long serialVersionUID = 1L;

    private final String editora;
    private final int edicao;

    public Revista(String titulo, String editora, int edicao, double preco, int estoque) {
        super(titulo, preco, estoque);
        this.editora = Validacao.obrigatorio(editora, "Editora");
        if (edicao <= 0) throw new IllegalArgumentException("Edição deve ser maior que zero");
        this.edicao = edicao;
    }

    public String getEditora() {
        return editora;
    }

    public int getEdicao() {
        return edicao;
    }

    @Override
    public TipoProduto getTipo() {
        return TipoProduto.REVISTA;
    }

    @Override
    public String getDetalhes() {
        return editora + ", edição " + edicao;
    }

    @Override
    public Map<String, String> getValoresEspecificos() {
        Map<String, String> v = new LinkedHashMap<>();
        v.put("editora", editora);
        v.put("edicao", String.valueOf(edicao));
        return v;
    }
}
