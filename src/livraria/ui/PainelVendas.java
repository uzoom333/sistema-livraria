package livraria.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.AbstractTableModel;

import livraria.desconto.PoliticaDescontoFactory;
import livraria.modelo.Cliente;
import livraria.modelo.ItemVenda;
import livraria.modelo.Produto;
import livraria.modelo.Venda;
import livraria.repositorio.Repositorio;
import livraria.servico.VendaService;

class PainelVendas extends JPanel {
    private final Repositorio<Produto> produtos;
    private final Repositorio<Cliente> clientes;
    private final Repositorio<Venda> vendas;
    private final VendaService servico;

    private final List<ItemVenda> carrinho = new ArrayList<>();
    private final JComboBox<Cliente> comboCliente = new JComboBox<>();
    private final JComboBox<Produto> comboProduto = new JComboBox<>();
    private final JSpinner quantidade = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));
    private final CarrinhoModelo carrinhoModelo = new CarrinhoModelo();
    private final JTable tabelaCarrinho = new JTable(carrinhoModelo);
    private final HistoricoModelo historicoModelo = new HistoricoModelo();
    private final JLabel lblSubtotal = new JLabel();
    private final JLabel lblDesconto = new JLabel();
    private final JLabel lblTotal = new JLabel();

    PainelVendas(Repositorio<Produto> produtos, Repositorio<Cliente> clientes, Repositorio<Venda> vendas,
                 VendaService servico) {
        super(new BorderLayout());
        this.produtos = produtos;
        this.clientes = clientes;
        this.vendas = vendas;
        this.servico = servico;

        produtos.adicionarOuvinte(this::recarregarProdutos);
        clientes.adicionarOuvinte(this::recarregarClientes);
        vendas.adicionarOuvinte(historicoModelo::fireTableDataChanged);
        recarregarProdutos();
        recarregarClientes();
        comboCliente.addActionListener(e -> atualizarTotais());

        JSplitPane divisao = new JSplitPane(JSplitPane.VERTICAL_SPLIT, montarCarrinho(), montarHistorico());
        divisao.setResizeWeight(0.6);
        add(divisao, BorderLayout.CENTER);
        atualizarTotais();
    }

    private JPanel montarCarrinho() {
        JPanel topo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topo.add(new JLabel("Cliente:"));
        topo.add(comboCliente);
        topo.add(new JLabel("Produto:"));
        topo.add(comboProduto);
        topo.add(new JLabel("Qtd:"));
        topo.add(quantidade);
        JButton adicionar = new JButton("Adicionar");
        adicionar.addActionListener(e -> adicionarItem());
        topo.add(adicionar);
        JButton remover = new JButton("Remover item");
        remover.addActionListener(e -> removerItem());
        topo.add(remover);

        JPanel totais = new JPanel(new GridLayout(0, 1));
        totais.add(lblSubtotal);
        totais.add(lblDesconto);
        totais.add(lblTotal);
        JButton finalizar = new JButton("Finalizar venda");
        finalizar.addActionListener(e -> finalizar());
        JPanel rodape = new JPanel(new BorderLayout());
        rodape.add(totais, BorderLayout.CENTER);
        rodape.add(finalizar, BorderLayout.EAST);

        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createTitledBorder("Nova venda"));
        p.add(topo, BorderLayout.NORTH);
        p.add(new JScrollPane(tabelaCarrinho), BorderLayout.CENTER);
        p.add(rodape, BorderLayout.SOUTH);
        return p;
    }

    private JPanel montarHistorico() {
        JTable tabela = new JTable(historicoModelo);
        tabela.setAutoCreateRowSorter(true);
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createTitledBorder("Histórico de vendas"));
        p.add(new JScrollPane(tabela), BorderLayout.CENTER);
        return p;
    }

    private void recarregarProdutos() {
        Object sel = comboProduto.getSelectedItem();
        comboProduto.setModel(new DefaultComboBoxModel<>(produtos.listar().toArray(new Produto[0])));
        if (sel != null && produtos.listar().contains(sel)) comboProduto.setSelectedItem(sel);
    }

    private void recarregarClientes() {
        Object sel = comboCliente.getSelectedItem();
        comboCliente.setModel(new DefaultComboBoxModel<>(clientes.listar().toArray(new Cliente[0])));
        if (sel != null && clientes.listar().contains(sel)) comboCliente.setSelectedItem(sel);
        atualizarTotais();
    }

    private void adicionarItem() {
        try {
            carrinho.add(new ItemVenda((Produto) comboProduto.getSelectedItem(), (Integer) quantidade.getValue()));
            carrinhoModelo.fireTableDataChanged();
            atualizarTotais();
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void removerItem() {
        int linha = tabelaCarrinho.getSelectedRow();
        if (linha < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um item do carrinho.");
            return;
        }
        carrinho.remove(linha);
        carrinhoModelo.fireTableDataChanged();
        atualizarTotais();
    }

    private void atualizarTotais() {
        Cliente cliente = (Cliente) comboCliente.getSelectedItem();
        double subtotal = VendaService.subtotal(carrinho);
        double desconto = servico.simularDesconto(cliente, carrinho);
        lblSubtotal.setText("Subtotal: " + Formato.moeda(subtotal));
        lblDesconto.setText("Desconto: " + Formato.moeda(desconto) + "  ["
                + PoliticaDescontoFactory.paraCliente(cliente).getNome() + "]");
        lblTotal.setText("Total: " + Formato.moeda(subtotal - desconto));
    }

    private void finalizar() {
        try {
            Venda v = servico.finalizar((Cliente) comboCliente.getSelectedItem(), carrinho);
            carrinho.clear();
            carrinhoModelo.fireTableDataChanged();
            atualizarTotais();
            JOptionPane.showMessageDialog(this, "Venda " + v.getCodigo() + " registrada. Total: " + Formato.moeda(v.getTotal()));
        } catch (IllegalArgumentException | IllegalStateException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Não foi possível finalizar", JOptionPane.WARNING_MESSAGE);
        }
    }

    private class CarrinhoModelo extends AbstractTableModel {
        private final String[] colunas = {"Produto", "Preço unit.", "Qtd", "Subtotal"};

        @Override
        public int getRowCount() {
            return carrinho.size();
        }

        @Override
        public int getColumnCount() {
            return colunas.length;
        }

        @Override
        public String getColumnName(int c) {
            return colunas[c];
        }

        @Override
        public Object getValueAt(int l, int c) {
            ItemVenda i = carrinho.get(l);
            switch (c) {
                case 0: return i.getTitulo();
                case 1: return Formato.moeda(i.getPrecoUnitario());
                case 2: return i.getQuantidade();
                default: return Formato.moeda(i.getSubtotal());
            }
        }
    }

    private class HistoricoModelo extends AbstractTableModel {
        private final String[] colunas = {"Código", "Data", "Cliente", "Itens", "Subtotal", "Desconto", "Total"};

        @Override
        public int getRowCount() {
            return vendas.tamanho();
        }

        @Override
        public int getColumnCount() {
            return colunas.length;
        }

        @Override
        public String getColumnName(int c) {
            return colunas[c];
        }

        @Override
        public Object getValueAt(int l, int c) {
            Venda v = vendas.listar().get(l);
            switch (c) {
                case 0: return v.getCodigo();
                case 1: return v.getData().format(Formato.DATA_HORA);
                case 2: return v.getCliente().getNome();
                case 3: return v.getQuantidadeItens();
                case 4: return Formato.moeda(v.getSubtotal());
                case 5: return Formato.moeda(v.getDesconto());
                default: return Formato.moeda(v.getTotal());
            }
        }
    }
}
