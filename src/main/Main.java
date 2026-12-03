package src.main;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import src.main.java.controle.CassinoController;
import src.main.java.interface_grafica.Estilo;
import src.main.java.interface_grafica.JanelaPrincipal;

public class Main {

    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "off");
        System.setProperty("swing.aatext", "false");
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception e) {
                // segue com o visual padrão
            }
            Estilo.aplicarTema();
            new JanelaPrincipal(new CassinoController()).setVisible(true);
        });
    }
}
