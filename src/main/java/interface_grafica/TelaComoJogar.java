package src.main.java.interface_grafica;

import java.awt.BorderLayout;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JEditorPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

public class TelaComoJogar extends JPanel {

    private static final String[][] SECOES = {
        {"FICHAS",
            "Você começa com 1000 fichas.",
            "Zerou? Resgate 500 no lobby, uma vez por dia."},
        {"BLACKJACK",
            "Chegue perto de 21 sem passar.",
            "Vitória 2x · Blackjack 2,5x · Empate devolve.",
            "Dobrar: aposta em dobro e só mais uma carta."},
        {"ROLETA",
            "Cor, par/ímpar e metade 2x · Dúzia 3x.",
            "Número exato 35x. O zero só paga no número."},
        {"DADOS",
            "Aposte na soma: < 7 e > 7 pagam 2x, = 7 paga 4x."},
        {"CAÇA-NÍQUEL",
            "Três iguais: cereja 2x, limão 3x, sino 5x,",
            "BAR 10x e sete 25x."},
    };

    public TelaComoJogar(JanelaPrincipal janela) {
        setLayout(new BorderLayout(0, 24));
        setBackground(Estilo.FUNDO);
        setBorder(BorderFactory.createEmptyBorder(24, 80, 24, 80));

        add(Estilo.titulo("Como jogar", Estilo.SUBTITULO), BorderLayout.NORTH);

        JEditorPane area = new JEditorPane("text/html", montarHtml());
        area.putClientProperty(JEditorPane.HONOR_DISPLAY_PROPERTIES, Boolean.TRUE);
        area.putClientProperty(JEditorPane.W3C_LENGTH_UNITS, Boolean.TRUE);
        area.setFont(Estilo.fonte(Font.PLAIN, Estilo.PEQUENO));
        area.setEditable(false);
        area.setFocusable(false);
        area.setBackground(Estilo.FUNDO_ESCURO);
        area.setBorder(BorderFactory.createEmptyBorder(8, 24, 16, 24));

        JScrollPane rolagem = new JScrollPane(area);
        rolagem.setBorder(Estilo.borda());
        add(rolagem, BorderLayout.CENTER);

        JButton voltar = Estilo.botao("Voltar");
        voltar.addActionListener(e -> janela.trocarPainel(JanelaPrincipal.INICIAL));
        JPanel rodape = new JPanel();
        rodape.setOpaque(false);
        rodape.add(voltar);
        add(rodape, BorderLayout.SOUTH);
    }

    private static String montarHtml() {
        StringBuilder html = new StringBuilder("<html><body style='color:#F4F1E8'>");
        for (String[] secao : SECOES) {
            html.append("<div style='color:#D4AF37;font-size:16px;margin-top:16px'>").append(escapar(secao[0])).append("</div>");
            for (int i = 1; i < secao.length; i++) {
                html.append("<div style='font-size:8px;margin-top:8px'>").append(escapar(secao[i])).append("</div>");
            }
        }
        html.append("<div style='font-size:8px;margin-top:24px;color:#8FB3A4'>Os prêmios já incluem a aposta.</div>");
        return html.append("</body></html>").toString();
    }

    private static String escapar(String texto) {
        return texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
