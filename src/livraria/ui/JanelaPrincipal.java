package livraria.ui;

import javax.swing.JFrame;
import javax.swing.JTabbedPane;

import livraria.repositorio.Banco;
import livraria.servico.VendaService;

public class JanelaPrincipal extends JFrame {
    public JanelaPrincipal(Banco banco) {
        super("Sistema de Livraria");
        VendaService servico = new VendaService(banco.getProdutos(), banco.getVendas());

        JTabbedPane abas = new JTabbedPane();
        abas.addTab("Produtos", new PainelProdutos(banco.getProdutos()));
        abas.addTab("Clientes", new PainelClientes(banco.getClientes()));
        abas.addTab("Vendas", new PainelVendas(banco.getProdutos(), banco.getClientes(), banco.getVendas(), servico));
        add(abas);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1000, 650);
        setLocationRelativeTo(null);
    }
}
