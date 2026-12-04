package livraria.modelo;

import java.util.Map;

/**
 * Padrão Factory Method: a interface só conhece TipoProduto e os valores digitados;
 * quem decide qual subclasse instanciar, e converte os campos, é a fábrica.
 */
public final class ProdutoFactory {
    private ProdutoFactory() {
    }

    public static Produto criar(TipoProduto tipo, Map<String, String> campos) {
        String titulo = campos.get("titulo");
        double preco = Validacao.decimal(campos.get("preco"), "Preço");
        int estoque = Validacao.inteiro(campos.get("estoque"), "Estoque");

        switch (tipo) {
            case LIVRO:
                return new Livro(titulo, campos.get("autor"), Validacao.inteiro(campos.get("ano"), "Ano"), preco, estoque);
            case REVISTA:
                return new Revista(titulo, campos.get("editora"), Validacao.inteiro(campos.get("edicao"), "Edição"), preco, estoque);
            default:
                throw new IllegalArgumentException("Tipo de produto desconhecido: " + tipo);
        }
    }
}
