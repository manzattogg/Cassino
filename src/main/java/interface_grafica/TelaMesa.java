package src.main.java.interface_grafica;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.EnumMap;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import src.main.java.controle.CassinoController;
import src.main.java.jogos.TipoJogo;

public class TelaMesa extends JPanel {

    private final JanelaPrincipal janela;
    private final CassinoController controller;
    private final CardLayout cartas = new CardLayout();
    private final JPanel centro = new JPanel(cartas);
    private final Map<TipoJogo, PainelJogo> paineis = new EnumMap<>(TipoJogo.class);
    private final JLabel titulo = Estilo.titulo("", Estilo.NORMAL);
    private final JLabel limites = Estilo.legenda(" ");
    private final JLabel fichas = new JLabel("", SwingConstants.RIGHT);
    private PainelJogo atual;

    public TelaMesa(JanelaPrincipal janela, CassinoController controller) {
        this.janela = janela;
        this.controller = controller;
        setLayout(new BorderLayout());
        setBackground(Estilo.FUNDO);
        setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));

        paineis.put(TipoJogo.BLACKJACK, new PainelBlackjack(controller));
        paineis.put(TipoJogo.ROLETA, new PainelRoleta(controller));
        paineis.put(TipoJogo.DADOS, new PainelDados(controller));
        paineis.put(TipoJogo.CACA_NIQUEL, new PainelCacaNiquel(controller));
        for (Map.Entry<TipoJogo, PainelJogo> e : paineis.entrySet()) {
            e.getValue().setAoMudarSaldo(this::atualizarSaldoCabecalho);
            centro.add(e.getValue(), e.getKey().name());
        }
        centro.setOpaque(false);

        JButton voltar = Estilo.botaoSecundario("← Lobby");
        voltar.addActionListener(e -> voltarAoLobby());
        fichas.setFont(Estilo.fonte(Font.PLAIN, Estilo.NORMAL));
        fichas.setForeground(Estilo.DOURADO);

        JPanel topo = new JPanel(new BorderLayout());
        topo.setOpaque(false);
        topo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 2, 0, Estilo.FUNDO_ESCURO),
                BorderFactory.createEmptyBorder(0, 0, 16, 0)));
        topo.add(voltar, BorderLayout.WEST);
        JPanel cabecalho = new JPanel(new GridLayout(2, 1, 0, 8));
        cabecalho.setOpaque(false);
        cabecalho.add(titulo);
        cabecalho.add(limites);
        topo.add(cabecalho, BorderLayout.CENTER);
        topo.add(fichas, BorderLayout.EAST);
        voltar.setPreferredSize(new java.awt.Dimension(224, 40));
        fichas.setPreferredSize(new java.awt.Dimension(224, 40));

        add(topo, BorderLayout.NORTH);
        add(centro, BorderLayout.CENTER);
    }

    public void abrir(TipoJogo jogo) {
        atual = paineis.get(jogo);
        titulo.setText(jogo.getNome());
        limites.setText("Aposta " + jogo.getApostaMinima() + " – " + jogo.getApostaMaxima());
        atual.aoAbrir();
        cartas.show(centro, jogo.name());
        atualizarSaldoCabecalho();
    }

    public boolean podeFecharJanela() {
        return atual == null || atual.podeFecharJanela();
    }

    public void atualizarSaldoCabecalho() {
        fichas.setText(controller.getJogador().getFichas() + " fichas");
    }

    private void voltarAoLobby() {
        if (atual == null || atual.podeSair()) {
            janela.trocarPainel(JanelaPrincipal.LOBBY);
        }
    }
}
