package src.main.java.interface_grafica;

import java.awt.BorderLayout;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

public class TelaComoJogar extends JPanel {

    private static final String TEXTO = String.join("\n",
            "FICHAS",
            "Todo jogador novo começa com 1000 fichas. Se ficar com 0, pode resgatar um bônus de 500 no lobby.",
            "",
            "BLACKJACK",
            "Chegue o mais perto de 21 sem passar. Ás vale 11 (ou 1 se estourar), J, Q e K valem 10.",
            "O dealer compra até chegar em 17. Vitória paga 2x, blackjack natural paga 2,5x, empate devolve a aposta.",
            "",
            "ROLETA",
            "Aposte em vermelho, preto, par ou ímpar (paga 2x) ou em um número de 0 a 36 (paga 35x).",
            "O zero não é vermelho, preto, par nem ímpar.",
            "",
            "DADOS",
            "Dois dados são lançados. Aposte se a soma será menor que 7 (2x), igual a 7 (4x) ou maior que 7 (2x).",
            "",
            "CAÇA-NÍQUEL",
            "Três rolos giram. Só ganha com três símbolos iguais: cereja 2x, limão 3x, sino 5x, diamante 10x, sete 25x.",
            "",
            "Os prêmios acima já incluem a aposta de volta.");

    public TelaComoJogar(JanelaPrincipal janela) {
        setLayout(new BorderLayout(0, 12));
        setBackground(Estilo.FUNDO);
        setBorder(BorderFactory.createEmptyBorder(24, 60, 24, 60));

        add(Estilo.titulo("Como jogar", 40), BorderLayout.NORTH);

        JTextArea area = new JTextArea(TEXTO);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(Estilo.fonte(Font.PLAIN, 16));
        area.setBackground(Estilo.FUNDO_ESCURO);
        area.setForeground(Estilo.TEXTO);
        area.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        JScrollPane rolagem = new JScrollPane(area);
        rolagem.setBorder(BorderFactory.createLineBorder(Estilo.DOURADO));
        add(rolagem, BorderLayout.CENTER);

        JButton voltar = Estilo.botao("Voltar");
        voltar.addActionListener(e -> janela.trocarPainel(JanelaPrincipal.INICIAL));
        JPanel rodape = new JPanel();
        rodape.setOpaque(false);
        rodape.add(voltar);
        add(rodape, BorderLayout.SOUTH);
    }
}
