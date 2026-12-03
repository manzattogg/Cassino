package src.main.java.interface_grafica;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class TelaInicial extends JPanel {

    public TelaInicial(JanelaPrincipal janela) {
        setLayout(new GridBagLayout());
        setBackground(Estilo.FUNDO);

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.insets = new Insets(6, 0, 6, 0);

        c.gridy = 0;
        add(Estilo.titulo("VEGAS DE BARÃO", Estilo.TITULO), c);
        c.gridy = 1;
        c.insets = new Insets(8, 0, 48, 0);
        JLabel sub = Estilo.legenda("O cassino mais perto do Barão Geraldo");
        add(sub, c);

        c.insets = new Insets(8, 0, 8, 0);
        JButton jogar = Estilo.botao("Jogar");
        JButton como = Estilo.botaoSecundario("Como jogar");
        JButton creditos = Estilo.botaoSecundario("Créditos");
        JButton sair = Estilo.botaoSecundario("Sair");
        jogar.addActionListener(e -> janela.trocarPainel(JanelaPrincipal.LOGIN));
        como.addActionListener(e -> janela.trocarPainel(JanelaPrincipal.COMO_JOGAR));
        creditos.addActionListener(e -> janela.trocarPainel(JanelaPrincipal.CREDITOS));
        sair.addActionListener(e -> janela.dispatchEvent(
                new java.awt.event.WindowEvent(janela, java.awt.event.WindowEvent.WINDOW_CLOSING)));

        c.gridy = 2;
        add(jogar, c);
        c.gridy = 3;
        add(como, c);
        c.gridy = 4;
        add(creditos, c);
        c.gridy = 5;
        add(sair, c);
    }
}
