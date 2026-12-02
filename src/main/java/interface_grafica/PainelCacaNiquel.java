package src.main.java.interface_grafica;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.Random;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.Timer;

import src.main.java.apostas.ApostaCacaNiquel;
import src.main.java.controle.CassinoController;
import src.main.java.excecoes.ApostaInvalidaException;
import src.main.java.excecoes.FichasInsuficientesException;
import src.main.java.jogos.JogoCacaNiquel;
import src.main.java.jogos.SimbolosCacaNiquel;
import src.main.java.jogos.TipoJogo;

public class PainelCacaNiquel extends PainelJogo {

    private final JogoCacaNiquel jogo = new JogoCacaNiquel();
    private final JLabel[] rolos = new JLabel[3];
    private final JButton girar = Estilo.botao("Girar");
    private final Random random = new Random();
    private final SimbolosCacaNiquel[] sorteaveis = {
        SimbolosCacaNiquel.CEREJA, SimbolosCacaNiquel.LIMAO, SimbolosCacaNiquel.SINO,
        SimbolosCacaNiquel.DIAMANTE, SimbolosCacaNiquel.SETE
    };

    public PainelCacaNiquel(CassinoController controller) {
        super(controller);
        setLayout(new GridBagLayout());

        JPanel painelRolos = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 0));
        painelRolos.setOpaque(false);
        for (int i = 0; i < rolos.length; i++) {
            rolos[i] = new JLabel("?", SwingConstants.CENTER);
            rolos[i].setOpaque(true);
            rolos[i].setPreferredSize(new Dimension(170, 130));
            rolos[i].setFont(Estilo.fonte(Font.BOLD, 26));
            rolos[i].setBorder(BorderFactory.createLineBorder(Estilo.DOURADO, 4));
            mostrar(rolos[i], null);
            painelRolos.add(rolos[i]);
        }

        StringBuilder tabela = new StringBuilder("<html><center>Três iguais pagam: ");
        for (SimbolosCacaNiquel s : sorteaveis) {
            tabela.append(nome(s)).append(" ").append(s.getMultiplicador()).append("x &nbsp; ");
        }
        tabela.append("</center></html>");

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.insets = new Insets(10, 0, 10, 0);
        c.gridy = 0;
        add(painelRolos, c);
        c.gridy = 1;
        add(Estilo.rotulo(tabela.toString()), c);

        JPanel aposta = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        aposta.setOpaque(false);
        aposta.add(Estilo.rotulo("Aposta:"));
        aposta.add(campoAposta);
        aposta.add(girar);
        c.gridy = 2;
        add(aposta, c);
        c.gridy = 3;
        add(mensagem, c);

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

    private void jogar() {
        int antes = controller.getJogador().getFichas();
        int valor;
        try {
            valor = lerAposta();
            jogo.iniciarJogo(controller.getJogador(), new ApostaCacaNiquel(valor));
        } catch (ApostaInvalidaException | FichasInsuficientesException ex) {
            mostrarErro(ex.getMessage());
            return;
        }

        int apostado = valor;
        SimbolosCacaNiquel[] finais = jogo.getUltimosSimbolos();
        girar.setEnabled(false);
        mensagem.setText(" ");
        int[] ticks = {0};
        Timer animacao = new Timer(80, null);
        animacao.addActionListener(e -> {
            ticks[0]++;
            // cada rolo para um pouco depois do anterior
            for (int i = 0; i < rolos.length; i++) {
                if (ticks[0] < 10 + i * 5) {
                    mostrar(rolos[i], sorteaveis[random.nextInt(sorteaveis.length)]);
                } else {
                    mostrar(rolos[i], finais[i]);
                }
            }
            if (ticks[0] < 10 + (rolos.length - 1) * 5) {
                return;
            }
            animacao.stop();
            int ganho = rodadaConcluida(TipoJogo.CACA_NIQUEL, apostado, antes);
            mostrarResultado("", ganho);
            atualizarSaldo();
            girar.setEnabled(true);
        });
        animacao.start();
    }

    private static String nome(SimbolosCacaNiquel s) {
        switch (s) {
            case CEREJA: return "Cereja";
            case LIMAO: return "Limão";
            case SINO: return "Sino";
            case DIAMANTE: return "Diamante";
            case SETE: return "Sete";
            default: return "-";
        }
    }

    private static void mostrar(JLabel rolo, SimbolosCacaNiquel s) {
        if (s == null) {
            rolo.setText("?");
            rolo.setBackground(new Color(0x3E4A45));
            rolo.setForeground(Color.WHITE);
            return;
        }
        rolo.setText(s == SimbolosCacaNiquel.SETE ? "7" : nome(s).toUpperCase());
        rolo.setForeground(Color.WHITE);
        switch (s) {
            case CEREJA: rolo.setBackground(new Color(0xB3261E)); break;
            case LIMAO: rolo.setBackground(new Color(0x9A8F00)); break;
            case SINO: rolo.setBackground(new Color(0xB8860B)); break;
            case DIAMANTE: rolo.setBackground(new Color(0x1976D2)); break;
            case SETE: rolo.setBackground(new Color(0x6A1B9A)); rolo.setFont(Estilo.fonte(Font.BOLD, 70)); return;
            default: rolo.setBackground(new Color(0x3E4A45));
        }
        rolo.setFont(Estilo.fonte(Font.BOLD, 26));
    }
}
