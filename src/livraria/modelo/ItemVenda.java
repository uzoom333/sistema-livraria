package livraria.modelo;

import java.io.Serializable;

/** Guarda título e preço do momento da venda, para o histórico não mudar se o produto mudar. */
public class ItemVenda implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Produto produto;
    private final String titulo;
    private final double precoUnitario;
    private final int quantidade;

    public ItemVenda(Produto produto, int quantidade) {
        if (produto == null) throw new IllegalArgumentException("Selecione um produto");
        if (quantidade <= 0) throw new IllegalArgumentException("Quantidade deve ser maior que zero");
        this.produto = produto;
        this.titulo = produto.getTitulo();
        this.precoUnitario = produto.getPreco();
        this.quantidade = quantidade;
    }

    public Produto getProduto() {
        return produto;
    }

    public String getTitulo() {
        return titulo;
    }

    public double getPrecoUnitario() {
        return precoUnitario;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public double getSubtotal() {
        return precoUnitario * quantidade;
    }
}
