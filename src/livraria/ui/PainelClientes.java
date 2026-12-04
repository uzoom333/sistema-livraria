package livraria.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.AbstractTableModel;

import livraria.modelo.Cliente;
import livraria.repositorio.OuvinteRepositorio;
import livraria.repositorio.Repositorio;

class PainelClientes extends JPanel implements OuvinteRepositorio {
    private static final Map<String, String> CAMPOS = new LinkedHashMap<>();
    static {
        CAMPOS.put("nome", "Nome");
        CAMPOS.put("cpf", "CPF");
        CAMPOS.put("estudante", "Estudante");
    }

    private final Repositorio<Cliente> repo;
    private final Modelo modelo = new Modelo();
    private final JTable tabela = new JTable(modelo);

    PainelClientes(Repositorio<Cliente> repo) {
        super(new BorderLayout());
        this.repo = repo;
        repo.adicionarOuvinte(this);

        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setAutoCreateRowSorter(true);
        add(new JScrollPane(tabela), BorderLayout.CENTER);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton novo = new JButton("Novo cliente");
        JButton editar = new JButton("Editar");
        JButton excluir = new JButton("Excluir");
        novo.addActionListener(e -> novo());
        editar.addActionListener(e -> editar());
        excluir.addActionListener(e -> excluir());
        botoes.add(novo);
        botoes.add(editar);
        botoes.add(excluir);
        add(botoes, BorderLayout.SOUTH);
    }

    private static Cliente criar(Map<String, String> v) {
        return new Cliente(v.get("nome"), v.get("cpf"), Boolean.parseBoolean(v.get("estudante")));
    }

    private void novo() {
        Cliente c = Formulario.mostrar(this, "Novo cliente", CAMPOS, Set.of("estudante"),
                Collections.emptyMap(), PainelClientes::criar);
        if (c != null) repo.adicionar(c);
    }

    private Cliente selecionado() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um cliente na tabela.");
            return null;
        }
        return repo.listar().get(tabela.convertRowIndexToModel(linha));
    }

    private void editar() {
        Cliente antigo = selecionado();
        if (antigo == null) return;
        Map<String, String> iniciais = new LinkedHashMap<>();
        iniciais.put("nome", antigo.getNome());
        iniciais.put("cpf", antigo.getCpfFormatado());
        iniciais.put("estudante", String.valueOf(antigo.isEstudante()));
        Cliente novo = Formulario.mostrar(this, "Editar cliente", CAMPOS, Set.of("estudante"), iniciais, PainelClientes::criar);
        if (novo != null) repo.substituir(antigo, novo);
    }

    private void excluir() {
        Cliente c = selecionado();
        if (c == null) return;
        int r = JOptionPane.showConfirmDialog(this, "Excluir \"" + c.getNome() + "\"?", "Confirmar exclusão",
                JOptionPane.YES_NO_OPTION);
        if (r == JOptionPane.YES_OPTION) repo.remover(c);
    }

    @Override
    public void dadosAlterados() {
        modelo.fireTableDataChanged();
    }

    private class Modelo extends AbstractTableModel {
        private final String[] colunas = {"Código", "Nome", "CPF", "Estudante"};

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
        public Object getValueAt(int l, int c) {
            Cliente cl = repo.listar().get(l);
            switch (c) {
                case 0: return cl.getCodigo();
                case 1: return cl.getNome();
                case 2: return cl.getCpfFormatado();
                default: return cl.isEstudante() ? "Sim" : "Não";
            }
        }
    }
}
