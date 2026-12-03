package src.main.java.interface_grafica;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import src.main.java.apostas.ApostaBlackjack;
import src.main.java.controle.CassinoController;
import src.main.java.excecoes.ApostaInvalidaException;
import src.main.java.excecoes.FichasInsuficientesException;
import src.main.java.jogos.JogoBlackjack;
import src.main.java.jogos.TipoJogo;
import src.main.java.modelos.Carta;

public class PainelBlackjack extends PainelJogo {

    private final JogoBlackjack jogo = new JogoBlackjack();
    private final JPanel maoDealer = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
    private final JPanel maoJogador = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
    private final JLabel pontosDealer = Estilo.rotulo("Dealer");
    private final JLabel pontosJogador = Estilo.rotulo("Você");
    private final JButton comecar = Estilo.botao("Apostar");
    private final JButton pedir = Estilo.botaoSecundario("Pedir");
    private final JButton parar = Estilo.botaoSecundario("Parar");
    private final JButton dobrar = Estilo.botaoSecundario("Dobrar");
    private int apostaAtual;
    private int fichasAntes;

    public PainelBlackjack(CassinoController controller) {
        super(controller);
        setLayout(new GridBagLayout());
        for (JPanel p : new JPanel[] {maoDealer, maoJogador}) {
            p.setOpaque(false);
            p.setPreferredSize(new java.awt.Dimension(560, 128));
        }
        pontosDealer.setFont(Estilo.fonte(Font.PLAIN, Estilo.NORMAL));
        pontosJogador.setFont(Estilo.fonte(Font.PLAIN, Estilo.NORMAL));

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.insets = new Insets(4, 0, 4, 0);
        c.gridy = 0;
        add(pontosDealer, c);
        c.gridy = 1;
        add(maoDealer, c);
        c.gridy = 2;
        add(pontosJogador, c);
        c.gridy = 3;
        add(maoJogador, c);

        c.gridy = 4;
        c.insets = new Insets(16, 0, 8, 0);
        add(mensagem, c);

        JPanel aposta = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 0));
        aposta.setOpaque(false);
        aposta.add(Estilo.rotulo("Aposta"));
        aposta.add(campoAposta);
        aposta.add(comecar);
        c.gridy = 5;
        add(aposta, c);

        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 0));
        acoes.setOpaque(false);
        acoes.add(pedir);
        acoes.add(parar);
        acoes.add(dobrar);
        c.gridy = 6;
        add(acoes, c);

        comecar.addActionListener(e -> comecarRodada());
        pedir.addActionListener(e -> pedirCarta());
        parar.addActionListener(e -> pararRodada());
        dobrar.addActionListener(e -> dobrarAposta());
        definirBotoes(false);
    }

    @Override
    public void aoAbrir() {
        mensagem.setText(" ");
        if (!jogo.isRodadaEmAndamento()) {
            maoDealer.removeAll();
            maoJogador.removeAll();
            pontosDealer.setText("Dealer");
            pontosJogador.setText("Você");
            revalidate();
            repaint();
            definirBotoes(false);
        }
    }

    // fechar a janela com a mão aberta pede a mesma confirmação que voltar ao lobby
    @Override
    public boolean podeFecharJanela() {
        return podeSair();
    }

    // sair no meio da mão faz o jogador perder a aposta
    @Override
    public boolean podeSair() {
        if (!jogo.isRodadaEmAndamento()) {
            return true;
        }
        int r = JOptionPane.showConfirmDialog(this, "Sair agora faz você perder a aposta. Sair mesmo assim?",
                "Rodada em andamento", JOptionPane.YES_NO_OPTION);
        if (r != JOptionPane.YES_OPTION) {
            return false;
        }
        try {
            jogo.desistir();
        } catch (ApostaInvalidaException ex) {
            return true;
        }
        rodadaConcluida(TipoJogo.BLACKJACK, apostaAtual, fichasAntes);
        atualizarSaldo();
        return true;
    }

    private void definirBotoes(boolean emRodada) {
        comecar.setEnabled(!emRodada);
        campoAposta.setEnabled(!emRodada);
        pedir.setEnabled(emRodada);
        parar.setEnabled(emRodada);
        dobrar.setEnabled(emRodada && jogo.podeDobrar());
    }

    private void comecarRodada() {
        fichasAntes = controller.getJogador().getFichas();
        try {
            apostaAtual = lerAposta();
            jogo.iniciarJogo(controller.getJogador(), new ApostaBlackjack(apostaAtual));
        } catch (ApostaInvalidaException | FichasInsuficientesException ex) {
            mostrarErro(ex.getMessage());
            return;
        }
        mensagem.setText(" ");
        definirBotoes(true);
        Som.carta();
        desenharMesa();
        atualizarSaldo();
        if (!jogo.isRodadaEmAndamento()) {
            terminar();
        }
    }

    private void pedirCarta() {
        try {
            jogo.pedirCartaJogador();
        } catch (ApostaInvalidaException ex) {
            mostrarErro(ex.getMessage());
            return;
        }
        Som.carta();
        dobrar.setEnabled(false);
        desenharMesa();
        if (!jogo.isRodadaEmAndamento()) {
            terminar();
        }
    }

    private void dobrarAposta() {
        try {
            jogo.dobrar();
        } catch (ApostaInvalidaException | FichasInsuficientesException ex) {
            mostrarErro(ex.getMessage());
            return;
        }
        apostaAtual = jogo.getAposta().getValor();
        Som.carta();
        desenharMesa();
        terminar();
    }

    private void pararRodada() {
        try {
            jogo.parar();
        } catch (ApostaInvalidaException ex) {
            mostrarErro(ex.getMessage());
            return;
        }
        desenharMesa();
        terminar();
    }

    private void terminar() {
        definirBotoes(false);
        int ganho = rodadaConcluida(TipoJogo.BLACKJACK, apostaAtual, fichasAntes);
        mostrarResultado("", ganho);
        atualizarSaldo();
    }

    // com a rodada aberta a segunda carta do dealer fica virada
    private void desenharMesa() {
        boolean aberta = jogo.isRodadaEmAndamento();
        preencher(maoDealer, jogo.getMaoDealer(), aberta);
        preencher(maoJogador, jogo.getMaoJogador(), false);
        pontosJogador.setText("Você: " + jogo.calcularValorMao(jogo.getMaoJogador()));
        pontosDealer.setText(aberta ? "Dealer: ?" : "Dealer: " + jogo.calcularValorMao(jogo.getMaoDealer()));
    }

    private void preencher(JPanel painel, List<Carta> cartas, boolean esconderSegunda) {
        painel.removeAll();
        for (int i = 0; i < cartas.size(); i++) {
            painel.add(new CartaVisual(cartas.get(i), esconderSegunda && i == 1));
        }
        painel.revalidate();
        painel.repaint();
    }
}
