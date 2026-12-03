package src.main.java.interface_grafica;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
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

    private static final String[] OPCOES = {"Vermelho", "Preto", "Par", "Ímpar",
            "Dúzia 1-12", "Dúzia 13-24", "Dúzia 25-36", "1 a 18", "19 a 36", "Número"};
    // mesma ordem de OPCOES; a última opção (número exato) é tratada à parte
    private static final PalpiteFixoRoleta[] PALPITES_FIXOS = {
            PalpiteFixoRoleta.VERMELHO, PalpiteFixoRoleta.PRETO, PalpiteFixoRoleta.PAR, PalpiteFixoRoleta.IMPAR,
            PalpiteFixoRoleta.PRIMEIRA_DUZIA, PalpiteFixoRoleta.SEGUNDA_DUZIA, PalpiteFixoRoleta.TERCEIRA_DUZIA,
            PalpiteFixoRoleta.PRIMEIRA_METADE, PalpiteFixoRoleta.SEGUNDA_METADE};

    private final JogoRoleta jogo = new JogoRoleta();
    private final JLabel numero = new JLabel("?", SwingConstants.CENTER) {
        @Override
        protected void paintComponent(Graphics g) {
            Estilo.pintarCaixa(g, 0, 0, getWidth(), getHeight(), getBackground(), Estilo.DOURADO, 4);
            super.paintComponent(g);
        }
    };
    private final JLabel historico = Estilo.legenda(" ");
    private final JComboBox<String> tipo = new JComboBox<>(OPCOES);
    private final JSpinner escolhido = new JSpinner(new SpinnerNumberModel(7, 0, 36, 1));
    private final JButton girar = Estilo.botao("Girar");
    private final Random random = new Random();
    private final StringBuilder ultimos = new StringBuilder();

    public PainelRoleta(CassinoController controller) {
        super(controller);
        setLayout(new GridBagLayout());

        numero.setOpaque(false);
        numero.setPreferredSize(new Dimension(160, 160));
        numero.setFont(Estilo.fonte(Font.PLAIN, 48));
        numero.setForeground(Estilo.TEXTO);
        numero.setBackground(Estilo.FUNDO_ESCURO);

        tipo.setFont(Estilo.fonte(Font.PLAIN, Estilo.NORMAL));
        tipo.setFocusable(false);
        tipo.setBorder(Estilo.borda());
        tipo.setPreferredSize(new Dimension(224, 40));
        escolhido.setBorder(Estilo.borda());
        escolhido.setPreferredSize(new Dimension(88, 40));
        escolhido.setFont(Estilo.fonte(Font.PLAIN, Estilo.NORMAL));
        escolhido.setEnabled(false);
        tipo.addActionListener(e -> escolhido.setEnabled(tipo.getSelectedIndex() == PALPITES_FIXOS.length));

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.insets = new Insets(8, 0, 8, 0);

        c.gridy = 0;
        c.insets = new Insets(0, 0, 24, 0);
        add(numero, c);
        c.insets = new Insets(8, 0, 8, 0);

        JPanel palpite = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 0));
        palpite.setOpaque(false);
        palpite.add(tipo);
        palpite.add(escolhido);
        c.gridy = 1;
        add(palpite, c);

        c.gridy = 2;
        add(Estilo.legenda("Cor, par/ímpar, metade 2x · Dúzia 3x · Número 35x"), c);

        JPanel aposta = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 0));
        aposta.setOpaque(false);
        aposta.add(Estilo.rotulo("Aposta"));
        aposta.add(campoAposta);
        aposta.add(girar);
        c.gridy = 3;
        add(aposta, c);

        c.gridy = 4;
        add(mensagem, c);
        c.gridy = 5;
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
        int i = tipo.getSelectedIndex();
        if (i >= 0 && i < PALPITES_FIXOS.length) {
            return PALPITES_FIXOS[i];
        }
        return new PalpiteNumRoleta((Integer) escolhido.getValue());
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
        // o resultado já foi decidido pelo modelo: registra agora, a animação é só visual
        int ganho = registrarRodada(TipoJogo.ROLETA, apostado, antes);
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
            tocarSomResultado(ganho);
            mostrarResultado("Saiu o " + sorteado + ". ", ganho);
            ultimos.insert(0, sorteado + "  ");
            if (ultimos.length() > 40) {
                ultimos.setLength(40);
            }
            historico.setText("Últimos: " + ultimos);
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
            numero.setBackground(Estilo.ESCURO);
        }
    }
}
