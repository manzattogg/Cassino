package src.main.java.interface_grafica;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.JPanel;

public class TelaCreditos extends JPanel {

    public TelaCreditos(JanelaPrincipal janela) {
        setLayout(new GridBagLayout());
        setBackground(Estilo.FUNDO);

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.insets = new Insets(8, 0, 8, 0);

        c.gridy = 0;
        add(Estilo.titulo("Créditos", 40), c);
        String[] nomes = {"Diego Reis", "Giovani Manzatto", "Lucca Leone"};
        for (int i = 0; i < nomes.length; i++) {
            c.gridy = i + 1;
            javax.swing.JLabel l = Estilo.rotulo(nomes[i]);
            l.setFont(Estilo.fonte(java.awt.Font.PLAIN, 22));
            add(l, c);
        }
        c.gridy = 4;
        c.insets = new Insets(30, 0, 4, 0);
        add(Estilo.rotulo("MC322 – Programação Orientada a Objetos · Unicamp"), c);
        c.gridy = 5;
        c.insets = new Insets(2, 0, 2, 0);
        add(Estilo.rotulo("Cartas e dados: Playing Cards Pack, de Kenney (kenney.nl), CC0"), c);
        c.gridy = 6;
        add(Estilo.rotulo("Caça-níquel: Pixel Fantasy Slot Machine, de Caz (cazwolf.itch.io)"), c);

        c.gridy = 7;
        c.insets = new Insets(24, 0, 8, 0);
        javax.swing.JButton voltar = Estilo.botao("Voltar");
        voltar.addActionListener(e -> janela.trocarPainel(JanelaPrincipal.INICIAL));
        add(voltar, c);
    }
}
