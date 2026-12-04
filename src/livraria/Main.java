package livraria;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import livraria.repositorio.Banco;
import livraria.ui.JanelaPrincipal;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignorado) {
                // fica com o visual padrão do Java
            }
            new JanelaPrincipal(Banco.getInstancia()).setVisible(true);
        });
    }
}
