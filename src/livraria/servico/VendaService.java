package livraria.servico;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import livraria.desconto.PoliticaDesconto;
import livraria.desconto.PoliticaDescontoFactory;
import livraria.modelo.Cliente;
import livraria.modelo.ItemVenda;
import livraria.modelo.Produto;
import livraria.modelo.Venda;
import livraria.repositorio.Repositorio;

/**
 * Padrão Facade: a tela chama um método só para fechar a venda, e o serviço cuida
 * de validar, baixar estoque, aplicar a estratégia de desconto e registrar.
 * Os repositórios chegam pelo construtor, então os testes usam repositórios em memória.
 */
public class VendaService {
    private final Repositorio<Produto> produtos;
    private final Repositorio<Venda> vendas;

    public VendaService(Repositorio<Produto> produtos, Repositorio<Venda> vendas) {
        this.produtos = produtos;
        this.vendas = vendas;
    }

    public static double subtotal(List<ItemVenda> itens) {
        return itens.stream().mapToDouble(ItemVenda::getSubtotal).sum();
    }

    /** Desconto que seria aplicado, para a tela mostrar antes de finalizar. */
    public double simularDesconto(Cliente cliente, List<ItemVenda> itens) {
        return PoliticaDescontoFactory.paraCliente(cliente).calcularDesconto(subtotal(itens));
    }

    public Venda finalizar(Cliente cliente, List<ItemVenda> itens) {
        if (cliente == null) throw new IllegalArgumentException("Selecione um cliente");
        if (itens == null || itens.isEmpty()) throw new IllegalArgumentException("O carrinho está vazio");

        // Soma por produto: o mesmo livro pode ter sido adicionado duas vezes.
        Map<Produto, Integer> porProduto = new LinkedHashMap<>();
        for (ItemVenda item : itens) {
            porProduto.merge(item.getProduto(), item.getQuantidade(), Integer::sum);
        }
        // Valida tudo antes de baixar qualquer coisa, para não deixar estoque pela metade.
        for (Map.Entry<Produto, Integer> e : porProduto.entrySet()) {
            Produto p = e.getKey();
            if (!produtos.listar().contains(p)) {
                throw new IllegalStateException("\"" + p.getTitulo() + "\" não está mais cadastrado");
            }
            if (e.getValue() > p.getEstoque()) {
                throw new IllegalStateException("Estoque insuficiente de \"" + p.getTitulo()
                        + "\" (pedido: " + e.getValue() + ", disponível: " + p.getEstoque() + ")");
            }
        }
        porProduto.forEach(Produto::baixarEstoque);

        PoliticaDesconto politica = PoliticaDescontoFactory.paraCliente(cliente);
        double desconto = politica.calcularDesconto(subtotal(itens));
        Venda venda = vendas.adicionar(new Venda(cliente, itens, politica.getNome(), desconto));
        produtos.notificar(); // estoque mudou
        return venda;
    }
}
