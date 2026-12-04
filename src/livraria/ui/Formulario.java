package livraria.ui;

import java.awt.Component;
import java.awt.GridLayout;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

/** Diálogo de formulário simples: um campo por chave, repetido até os dados serem válidos. */
final class Formulario {
    private Formulario() {
    }

    /**
     * @param campos   chave -> rótulo
     * @param booleanos chaves que viram caixa de seleção (valor "true"/"false")
     * @param criar    converte os valores em objeto; exceção = mostra erro e reabre
     * @return objeto criado, ou null se o usuário cancelar
     */
    static <T> T mostrar(Component pai, String titulo, Map<String, String> campos, Set<String> booleanos,
                         Map<String, String> iniciais, Function<Map<String, String>, T> criar) {
        Map<String, String> valores = new LinkedHashMap<>(iniciais);
        while (true) {
            JPanel painel = new JPanel(new GridLayout(0, 2, 8, 6));
            Map<String, JComponent> entradas = new LinkedHashMap<>();
            campos.forEach((chave, rotulo) -> {
                JComponent c = booleanos.contains(chave)
                        ? new JCheckBox("", Boolean.parseBoolean(valores.get(chave)))
                        : new JTextField(valores.getOrDefault(chave, ""), 20);
                entradas.put(chave, c);
                painel.add(new JLabel(rotulo + ":"));
                painel.add(c);
            });

            int r = JOptionPane.showConfirmDialog(pai, painel, titulo, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (r != JOptionPane.OK_OPTION) return null;

            entradas.forEach((chave, c) -> valores.put(chave, c instanceof JCheckBox
                    ? String.valueOf(((JCheckBox) c).isSelected())
                    : ((JTextField) c).getText()));
            try {
                return criar.apply(valores);
            } catch (IllegalArgumentException e) {
                JOptionPane.showMessageDialog(pai, e.getMessage(), "Dados inválidos", JOptionPane.WARNING_MESSAGE);
            }
        }
    }
}
