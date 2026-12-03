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
        c.insets = new Insets(0, 0, 32, 0);
        add(Estilo.titulo("Créditos", Estilo.SUBTITULO), c);
        c.insets = new Insets(8, 0, 8, 0);
        String[] nomes = {"Diego Reis", "Giovani Manzatto", "Lucca Leone"};
        for (int i = 0; i < nomes.length; i++) {
            c.gridy = i + 1;
            add(Estilo.rotulo(nomes[i]), c);
        }
        String[] fontes = {
            "MC322 · Programação Orientada a Objetos · Unicamp",
            "Cartas e dados: Kenney (kenney.nl), CC0",
            "Caça-níquel: Caz (cazwolf.itch.io)",
            "Símbolos: Pixel Jackpot Items, CC0",
            "Fonte: Press Start 2P, CodeMan38, OFL"
        };
        for (int i = 0; i < fontes.length; i++) {
            c.gridy = 4 + i;
            c.insets = new Insets(i == 0 ? 32 : 4, 0, 4, 0);
            add(Estilo.legenda(fontes[i]), c);
        }

        c.gridy = 4 + fontes.length;
        c.insets = new Insets(32, 0, 0, 0);
        javax.swing.JButton voltar = Estilo.botao("Voltar");
        voltar.addActionListener(e -> janela.trocarPainel(JanelaPrincipal.INICIAL));
        add(voltar, c);
    }
}
