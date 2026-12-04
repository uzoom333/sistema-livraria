package livraria.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.AbstractTableModel;

import livraria.modelo.Produto;
import livraria.modelo.ProdutoFactory;
import livraria.modelo.TipoProduto;
import livraria.repositorio.OuvinteRepositorio;
import livraria.repositorio.Repositorio;

class PainelProdutos extends JPanel implements OuvinteRepositorio {
    private final Repositorio<Produto> repo;
    private final Modelo modelo = new Modelo();
    private final JTable tabela = new JTable(modelo);

    PainelProdutos(Repositorio<Produto> repo) {
        super(new BorderLayout());
        this.repo = repo;
        repo.adicionarOuvinte(this);

        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setAutoCreateRowSorter(true);
        add(new JScrollPane(tabela), BorderLayout.CENTER);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botoes.add(botao("Novo livro", () -> novo(TipoProduto.LIVRO)));
        botoes.add(botao("Nova revista", () -> novo(TipoProduto.REVISTA)));
        botoes.add(botao("Editar", this::editar));
        botoes.add(botao("Repor estoque", this::repor));
        botoes.add(botao("Excluir", this::excluir));
        add(botoes, BorderLayout.SOUTH);
    }

    private static JButton botao(String texto, Runnable acao) {
        JButton b = new JButton(texto);
        b.addActionListener(e -> acao.run());
        return b;
    }

    private Map<String, String> campos(TipoProduto tipo) {
        Map<String, String> c = new LinkedHashMap<>();
        c.put("titulo", "Título");
        c.putAll(tipo.getCamposEspecificos());
        c.put("preco", "Preço (R$)");
        c.put("estoque", "Estoque");
        return c;
    }

    private void novo(TipoProduto tipo) {
        Produto p = Formulario.mostrar(this, "Novo(a) " + tipo.getNome().toLowerCase(), campos(tipo),
                Collections.emptySet(), Collections.emptyMap(), v -> ProdutoFactory.criar(tipo, v));
        if (p != null) repo.adicionar(p);
    }

    private Produto selecionado() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um produto na tabela.");
            return null;
        }
        return repo.listar().get(tabela.convertRowIndexToModel(linha));
    }

    private void editar() {
        Produto antigo = selecionado();
        if (antigo == null) return;
        Map<String, String> iniciais = new LinkedHashMap<>();
        iniciais.put("titulo", antigo.getTitulo());
        iniciais.putAll(antigo.getValoresEspecificos());
        iniciais.put("preco", Formato.decimal(antigo.getPreco()));
        iniciais.put("estoque", String.valueOf(antigo.getEstoque()));
        TipoProduto tipo = antigo.getTipo();
        Produto novo = Formulario.mostrar(this, "Editar " + tipo.getNome().toLowerCase(), campos(tipo),
                Collections.emptySet(), iniciais, v -> ProdutoFactory.criar(tipo, v));
        if (novo != null) repo.substituir(antigo, novo);
    }

    private void repor() {
        Produto p = selecionado();
        if (p == null) return;
        String texto = JOptionPane.showInputDialog(this, "Quantidade a repor de \"" + p.getTitulo() + "\":", "1");
        if (texto == null) return;
        try {
            p.reporEstoque(Integer.parseInt(texto.trim()));
            repo.notificar();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Informe um número inteiro.");
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void excluir() {
        Produto p = selecionado();
        if (p == null) return;
        int r = JOptionPane.showConfirmDialog(this, "Excluir \"" + p.getTitulo() + "\"?", "Confirmar exclusão",
                JOptionPane.YES_NO_OPTION);
        if (r == JOptionPane.YES_OPTION) repo.remover(p);
    }

    @Override
    public void dadosAlterados() {
        modelo.fireTableDataChanged();
    }

    private class Modelo extends AbstractTableModel {
        private final String[] colunas = {"Código", "Tipo", "Título", "Detalhes", "Preço", "Estoque"};

        @Override
        public int getRowCount() {
            return repo.tamanho();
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
        public Class<?> getColumnClass(int c) {
            return c == 0 || c == 5 ? Integer.class : String.class;
        }

        @Override
        public Object getValueAt(int l, int c) {
            Produto p = repo.listar().get(l);
            switch (c) {
                case 0: return p.getCodigo();
                case 1: return p.getTipo().getNome();
                case 2: return p.getTitulo();
                case 3: return p.getDetalhes();
                case 4: return Formato.moeda(p.getPreco());
                default: return p.getEstoque();
            }
        }
    }
}
