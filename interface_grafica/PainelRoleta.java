package src.main.java.interface_grafica;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.Random;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.Timer;

import src.main.java.apostas.ApostaPalpite;
import src.main.java.controle.CassinoController;
import src.main.java.excecoes.ApostaInvalidaException;
import src.main.java.excecoes.FichasInsuficientesException;
import src.main.java.jogos.AvaliadorPalpite;
import src.main.java.jogos.JogoRoleta;
import src.main.java.jogos.PalpiteFixoRoleta;
import src.main.java.jogos.PalpiteNumRoleta;
import src.main.java.jogos.TipoJogo;

public class PainelRoleta extends PainelJogo {

    private static final String[] OPCOES = {"Vermelho", "Preto", "Par", "Ímpar", "Número exato"};

    private final JogoRoleta jogo = new JogoRoleta();
    private final JLabel numero = new JLabel("?", SwingConstants.CENTER);
    private final JLabel historico = Estilo.rotulo(" ");
    private final JComboBox<String> tipo = new JComboBox<>(OPCOES);
    private final JSpinner escolhido = new JSpinner(new SpinnerNumberModel(7, 0, 36, 1));
    private final JButton girar = Estilo.botao("Girar roleta");
    private final Random random = new Random();
    private final StringBuilder ultimos = new StringBuilder();

    public PainelRoleta(CassinoController controller) {
        super(controller);
        setLayout(new GridBagLayout());

        numero.setOpaque(true);
        numero.setPreferredSize(new Dimension(150, 150));
        numero.setFont(Estilo.fonte(Font.BOLD, 64));
        numero.setForeground(Color.WHITE);
        numero.setBackground(new Color(0x3E4A45));
        numero.setBorder(javax.swing.BorderFactory.createLineBorder(Estilo.DOURADO, 4));

        tipo.setFont(Estilo.fonte(Font.PLAIN, 16));
        escolhido.setFont(Estilo.fonte(Font.PLAIN, 16));
        escolhido.setEnabled(false);
        tipo.addActionListener(e -> escolhido.setEnabled(tipo.getSelectedIndex() == 4));

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.insets = new Insets(10, 0, 10, 0);

        c.gridy = 0;
        add(numero, c);

        JPanel palpite = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        palpite.setOpaque(false);
        palpite.add(Estilo.rotulo("Apostar em:"));
        palpite.add(tipo);
        palpite.add(escolhido);
        palpite.add(Estilo.rotulo("(cores, par e ímpar pagam 2x; número paga 35x)"));
        c.gridy = 1;
        add(palpite, c);

        JPanel aposta = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        aposta.setOpaque(false);
        aposta.add(Estilo.rotulo("Aposta:"));
        aposta.add(campoAposta);
        aposta.add(girar);
        c.gridy = 2;
        add(aposta, c);

        c.gridy = 3;
        add(mensagem, c);
        c.gridy = 4;
        add(historico, c);

        girar.addActionListener(e -> jogar());
    }

    @Override
    public void aoAbrir() {
        mensagem.setText(" ");
    }

    @Override
    public boolean podeSair() {
        return girar.isEnabled();
    }

    private AvaliadorPalpite palpiteEscolhido() {
        switch (tipo.getSelectedIndex()) {
            case 0: return PalpiteFixoRoleta.VERMELHO;
            case 1: return PalpiteFixoRoleta.PRETO;
            case 2: return PalpiteFixoRoleta.PAR;
            case 3: return PalpiteFixoRoleta.IMPAR;
            default: return new PalpiteNumRoleta((Integer) escolhido.getValue());
        }
    }

    private void jogar() {
        int antes = controller.getJogador().getFichas();
        int valor;
        try {
            valor = lerAposta();
            jogo.iniciarJogo(controller.getJogador(), new ApostaPalpite(valor, palpiteEscolhido()));
        } catch (ApostaInvalidaException | FichasInsuficientesException ex) {
            mostrarErro(ex.getMessage());
            return;
        }

        int apostado = valor;
        girar.setEnabled(false);
        mensagem.setText(" ");
        int[] ticks = {0};
        Som.giro();
        Timer animacao = new Timer(70, null);
        animacao.addActionListener(e -> {
            if (++ticks[0] < 16) {
                mostrarNumero(random.nextInt(37));
                return;
            }
            animacao.stop();
            int sorteado = jogo.getUltimoResultado();
            mostrarNumero(sorteado);
            int ganho = rodadaConcluida(TipoJogo.ROLETA, apostado, antes);
            mostrarResultado("Saiu o " + sorteado + ". ", ganho);
            ultimos.insert(0, sorteado + "  ");
            if (ultimos.length() > 40) {
                ultimos.setLength(40);
            }
            historico.setText("Últimos números: " + ultimos);
            atualizarSaldo();
            girar.setEnabled(true);
        });
        animacao.start();
    }

    private void mostrarNumero(int n) {
        numero.setText(String.valueOf(n));
        if (n == 0) {
            numero.setBackground(new Color(0x1E8449));
        } else if (PalpiteFixoRoleta.VERMELHO.ganhou(n)) {
            numero.setBackground(new Color(0xB3261E));
        } else {
            numero.setBackground(new Color(0x1B1B1B));
        }
    }
}
