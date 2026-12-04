package livraria.repositorio;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import livraria.modelo.Cliente;
import livraria.modelo.Livro;
import livraria.modelo.Produto;
import livraria.modelo.Revista;
import livraria.modelo.Venda;

/**
 * Padrão Singleton: uma única instância guarda os repositórios e grava tudo em
 * dados/livraria.dat sempre que algum deles muda (ela mesma é ouvinte deles).
 */
public final class Banco {
    private static final Path ARQUIVO = Paths.get("dados", "livraria.dat");
    private static Banco instancia;

    private Repositorio<Produto> produtos;
    private Repositorio<Cliente> clientes;
    private Repositorio<Venda> vendas;

    private Banco() {
        carregar();
        OuvinteRepositorio gravar = this::salvar;
        produtos.adicionarOuvinte(gravar);
        clientes.adicionarOuvinte(gravar);
        vendas.adicionarOuvinte(gravar);
    }

    public static synchronized Banco getInstancia() {
        if (instancia == null) instancia = new Banco();
        return instancia;
    }

    public Repositorio<Produto> getProdutos() {
        return produtos;
    }

    public Repositorio<Cliente> getClientes() {
        return clientes;
    }

    public Repositorio<Venda> getVendas() {
        return vendas;
    }

    @SuppressWarnings("unchecked")
    private void carregar() {
        if (Files.exists(ARQUIVO)) {
            try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(ARQUIVO))) {
                produtos = (Repositorio<Produto>) in.readObject();
                clientes = (Repositorio<Cliente>) in.readObject();
                vendas = (Repositorio<Venda>) in.readObject();
                return;
            } catch (IOException | ClassNotFoundException | ClassCastException e) {
                System.err.println("Não foi possível ler " + ARQUIVO + " (" + e.getMessage() + "). Usando dados de exemplo.");
            }
        }
        produtos = new Repositorio<>();
        clientes = new Repositorio<>();
        vendas = new Repositorio<>();
        popularExemplo();
    }

    private void popularExemplo() {
        produtos.adicionar(new Livro("Dom Casmurro", "Machado de Assis", 1899, 34.90, 12));
        produtos.adicionar(new Livro("Vidas Secas", "Graciliano Ramos", 1938, 42.00, 8));
        produtos.adicionar(new Livro("Projeto de Algoritmos", "Nivio Ziviani", 2006, 189.90, 4));
        produtos.adicionar(new Livro("Estruturas de Dados e Seus Algoritmos", "Jayme L. Szwarcfiter", 2010, 159.00, 3));
        produtos.adicionar(new Revista("Superinteressante", "Abril", 470, 19.90, 20));
        clientes.adicionar(new Cliente("Ana Souza", "123.456.789-09", true));
        clientes.adicionar(new Cliente("Carlos Lima", "987.654.321-00", false));
    }

    public void salvar() {
        try {
            Files.createDirectories(ARQUIVO.getParent());
            try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(ARQUIVO))) {
                out.writeObject(produtos);
                out.writeObject(clientes);
                out.writeObject(vendas);
            }
        } catch (IOException e) {
            System.err.println("Não foi possível gravar " + ARQUIVO + ": " + e.getMessage());
        }
    }
}
