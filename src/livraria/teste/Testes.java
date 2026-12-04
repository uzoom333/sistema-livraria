package livraria.teste;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import livraria.desconto.DescontoEstudante;
import livraria.desconto.DescontoProgressivo;
import livraria.desconto.PoliticaDescontoFactory;
import livraria.modelo.Cliente;
import livraria.modelo.ItemVenda;
import livraria.modelo.Livro;
import livraria.modelo.Produto;
import livraria.modelo.ProdutoFactory;
import livraria.modelo.Revista;
import livraria.modelo.TipoProduto;
import livraria.modelo.Venda;
import livraria.repositorio.Repositorio;
import livraria.servico.VendaService;

/** Testes automatizados sem biblioteca externa. Usa repositórios em memória, não toca no arquivo de dados. */
public class Testes {
    private static int ok;
    private static int falhas;

    public static void main(String[] args) {
        teste("factory cria Livro com os campos certos", () -> {
            Map<String, String> c = new HashMap<>();
            c.put("titulo", "Dom Casmurro");
            c.put("autor", "Machado de Assis");
            c.put("ano", "1899");
            c.put("preco", "34,90");
            c.put("estoque", "5");
            Produto p = ProdutoFactory.criar(TipoProduto.LIVRO, c);
            verificar(p instanceof Livro, "deveria ser Livro");
            verificar(p.getPreco() == 34.90, "preço com vírgula");
        });

        teste("factory cria Revista", () -> {
            Map<String, String> c = new HashMap<>();
            c.put("titulo", "Super");
            c.put("editora", "Abril");
            c.put("edicao", "470");
            c.put("preco", "19.90");
            c.put("estoque", "1");
            verificar(ProdutoFactory.criar(TipoProduto.REVISTA, c) instanceof Revista, "deveria ser Revista");
        });

        teste("validação rejeita título vazio", () ->
                esperarErro(() -> new Livro(" ", "Autor", 2000, 10, 1)));

        teste("validação rejeita CPF curto", () ->
                esperarErro(() -> new Cliente("Ana", "123", false)));

        teste("baixar estoque além do disponível falha", () -> {
            Livro l = new Livro("A", "B", 2000, 10, 2);
            esperarErro(() -> l.baixarEstoque(3));
            verificar(l.getEstoque() == 2, "estoque não pode mudar após erro");
        });

        teste("repositório gera códigos e avisa ouvintes", () -> {
            Repositorio<Cliente> r = new Repositorio<>();
            int[] avisos = {0};
            r.adicionarOuvinte(() -> avisos[0]++);
            Cliente a = r.adicionar(new Cliente("Ana", "12345678909", false));
            Cliente b = r.adicionar(new Cliente("Bia", "98765432100", false));
            verificar(a.getCodigo() == 1 && b.getCodigo() == 2, "códigos 1 e 2");
            r.substituir(a, new Cliente("Ana Maria", "12345678909", true));
            verificar(r.buscar(1).get().getNome().equals("Ana Maria"), "substituir mantém o código");
            verificar(avisos[0] == 3, "3 avisos, veio " + avisos[0]);
        });

        teste("estratégia: estudante 15%", () ->
                verificar(perto(new DescontoEstudante().calcularDesconto(200), 30), "15% de 200"));

        teste("estratégia: progressivo por faixa", () -> {
            DescontoProgressivo d = new DescontoProgressivo();
            verificar(d.calcularDesconto(99) == 0, "abaixo de 100");
            verificar(perto(d.calcularDesconto(100), 5), "5% de 100");
            verificar(perto(d.calcularDesconto(300), 30), "10% de 300");
        });

        teste("factory de desconto escolhe pela categoria do cliente", () -> {
            verificar(PoliticaDescontoFactory.paraCliente(new Cliente("A", "12345678909", true)) instanceof DescontoEstudante, "estudante");
            verificar(PoliticaDescontoFactory.paraCliente(new Cliente("B", "12345678909", false)) instanceof DescontoProgressivo, "comum");
        });

        teste("venda baixa estoque e aplica desconto", () -> {
            Repositorio<Produto> produtos = new Repositorio<>();
            Repositorio<Venda> vendas = new Repositorio<>();
            Livro l = (Livro) produtos.adicionar(new Livro("A", "B", 2000, 50, 10));
            VendaService s = new VendaService(produtos, vendas);
            Venda v = s.finalizar(new Cliente("Ana", "12345678909", false), List.of(new ItemVenda(l, 4)));
            verificar(l.getEstoque() == 6, "estoque 6");
            verificar(perto(v.getSubtotal(), 200) && perto(v.getDesconto(), 10) && perto(v.getTotal(), 190), "200 - 5% = 190");
            verificar(vendas.tamanho() == 1, "venda registrada");
        });

        teste("venda soma itens repetidos e não baixa nada se faltar estoque", () -> {
            Repositorio<Produto> produtos = new Repositorio<>();
            Livro a = (Livro) produtos.adicionar(new Livro("A", "B", 2000, 10, 5));
            Livro b = (Livro) produtos.adicionar(new Livro("C", "D", 2000, 10, 5));
            VendaService s = new VendaService(produtos, new Repositorio<>());
            esperarErro(() -> s.finalizar(new Cliente("Ana", "12345678909", false),
                    List.of(new ItemVenda(a, 2), new ItemVenda(b, 3), new ItemVenda(b, 3))));
            verificar(a.getEstoque() == 5 && b.getEstoque() == 5, "estoques intactos");
        });

        teste("venda sem cliente ou com carrinho vazio falha", () -> {
            VendaService s = new VendaService(new Repositorio<>(), new Repositorio<>());
            esperarErro(() -> s.finalizar(null, List.of()));
            esperarErro(() -> s.finalizar(new Cliente("Ana", "12345678909", false), List.of()));
        });

        System.out.println();
        System.out.println(ok + " passaram, " + falhas + " falharam");
        if (falhas > 0) System.exit(1);
    }

    private static void teste(String nome, Runnable corpo) {
        try {
            corpo.run();
            ok++;
            System.out.println("[OK]    " + nome);
        } catch (Throwable t) {
            falhas++;
            System.out.println("[FALHA] " + nome + ": " + t.getMessage());
        }
    }

    private static void verificar(boolean condicao, String mensagem) {
        if (!condicao) throw new AssertionError(mensagem);
    }

    private static boolean perto(double a, double b) {
        return Math.abs(a - b) < 0.001;
    }

    private static void esperarErro(Runnable acao) {
        try {
            acao.run();
        } catch (IllegalArgumentException | IllegalStateException esperado) {
            return;
        }
        throw new AssertionError("deveria ter lançado exceção");
    }
}
