package livraria.modelo;

import java.util.Map;

/** Item vendido na livraria. Livro e Revista especializam esta classe. */
public abstract class Produto implements Identificavel {
    private static final long serialVersionUID = 1L;

    private int codigo;
    private final String titulo;
    private final double preco;
    private int estoque;

    protected Produto(String titulo, double preco, int estoque) {
        this.titulo = Validacao.obrigatorio(titulo, "Título");
        if (preco <= 0) throw new IllegalArgumentException("Preço deve ser maior que zero");
        if (estoque < 0) throw new IllegalArgumentException("Estoque não pode ser negativo");
        this.preco = preco;
        this.estoque = estoque;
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

    public String getTitulo() {
        return titulo;
    }

    public double getPreco() {
        return preco;
    }

    public int getEstoque() {
        return estoque;
    }

    public void baixarEstoque(int quantidade) {
        if (quantidade <= 0) throw new IllegalArgumentException("Quantidade deve ser maior que zero");
        if (quantidade > estoque) {
            throw new IllegalStateException("Estoque insuficiente de \"" + titulo + "\" (disponível: " + estoque + ")");
        }
        estoque -= quantidade;
    }

    public void reporEstoque(int quantidade) {
        if (quantidade <= 0) throw new IllegalArgumentException("Quantidade deve ser maior que zero");
        estoque += quantidade;
    }

    public abstract TipoProduto getTipo();

    /** Texto curto com os dados próprios do tipo (polimorfismo). */
    public abstract String getDetalhes();

    /** Valores dos campos específicos, para preencher o formulário de edição. */
    public abstract Map<String, String> getValoresEspecificos();

    @Override
    public String toString() {
        return titulo + " (estoque: " + estoque + ")";
    }
}
