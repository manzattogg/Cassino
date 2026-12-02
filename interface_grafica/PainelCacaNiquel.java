package src.main.java.interface_grafica;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.image.BufferedImage;
import java.util.Random;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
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
    private final MaquinaCacaNiquel maquina = MaquinaCacaNiquel.disponivel() ? new MaquinaCacaNiquel() : null;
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

        GridBagConstraints c = new GridBagConstraints();
        c.gridy = 0;
        c.insets = new Insets(0, 14, 0, 14);
        c.gridx = 0;
        add(montarTabela(), c);
        c.gridx = 1;
        add(montarRolos(), c);
        c.gridx = 2;
        add(montarControles(), c);

        for (int i = 0; i < 3; i++) {
            mostrar(i, null);
        }
        girar.addActionListener(e -> jogar());
    }

    private JPanel montarTabela() {
        JPanel tabela = new JPanel(new GridBagLayout());
        tabela.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.insets = new Insets(4, 0, 4, 0);
        c.anchor = GridBagConstraints.WEST;
        c.gridy = 0;
        tabela.add(Estilo.rotulo("Três iguais pagam:"), c);
        for (int i = sorteaveis.length - 1; i >= 0; i--) {
            SimbolosCacaNiquel s = sorteaveis[i];
            JLabel linha = Estilo.rotulo(" " + s.getMultiplicador() + "x   " + nome(s));
            linha.setFont(Estilo.fonte(Font.BOLD, 16));
            BufferedImage icone = Imagens.get("cacaniquel/" + MaquinaCacaNiquel.nomeImagem(s) + "_icone.png");
            if (icone != null) {
                linha.setIcon(new ImageIcon(icone));
            }
            c.gridy++;
            tabela.add(linha, c);
        }
        return tabela;
    }

    private JPanel montarRolos() {
        JPanel painel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        painel.setOpaque(false);
        if (maquina != null) {
            painel.add(maquina);
            return painel;
        }
        for (int i = 0; i < rolos.length; i++) {
            rolos[i] = new JLabel("?", SwingConstants.CENTER);
            rolos[i].setOpaque(true);
            rolos[i].setPreferredSize(new Dimension(110, 130));
            rolos[i].setFont(Estilo.fonte(Font.BOLD, 22));
            rolos[i].setBorder(BorderFactory.createLineBorder(Estilo.DOURADO, 4));
            painel.add(rolos[i]);
        }
        return painel;
    }

    private JPanel montarControles() {
        JPanel controles = new JPanel(new GridBagLayout());
        controles.setOpaque(false);
        controles.setPreferredSize(new Dimension(280, 200));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.insets = new Insets(6, 0, 6, 0);
        c.gridy = 0;
        controles.add(Estilo.rotulo("Aposta:"), c);
        c.gridy = 1;
        controles.add(campoAposta, c);
        c.gridy = 2;
        controles.add(girar, c);
        c.gridy = 3;
        mensagem.setPreferredSize(new Dimension(280, 50));
        mensagem.setText("<html><div style='text-align:center;width:260px'> </div></html>");
        controles.add(mensagem, c);
        return controles;
    }

    @Override
    public void aoAbrir() {
        mensagem.setText(" ");
    }

    @Override
    public boolean podeSair() {
        return girar.isEnabled();
    }

    @Override
    protected void mostrarResultado(String detalhe, int ganhoLiquido) {
        super.mostrarResultado(detalhe, ganhoLiquido);
        mensagem.setText("<html><div style='text-align:center;width:260px'>" + mensagem.getText() + "</div></html>");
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
        if (maquina != null) {
            maquina.setAlavancaPuxada(true);
        }
        int[] ticks = {0};
        Som.giro();
        Timer animacao = new Timer(80, null);
        animacao.addActionListener(e -> {
            ticks[0]++;
            // cada rolo para um pouco depois do anterior
            for (int i = 0; i < 3; i++) {
                if (ticks[0] < 10 + i * 5) {
                    mostrar(i, sorteaveis[random.nextInt(sorteaveis.length)]);
                } else {
                    mostrar(i, finais[i]);
                }
            }
            if (ticks[0] < 10 + 2 * 5) {
                return;
            }
            animacao.stop();
            if (maquina != null) {
                maquina.setAlavancaPuxada(false);
            }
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
            case DIAMANTE: return "BAR";
            case SETE: return "Sete";
            default: return "-";
        }
    }

    private void mostrar(int rolo, SimbolosCacaNiquel s) {
        if (maquina != null) {
            maquina.setSimbolo(rolo, s);
            return;
        }
        JLabel l = rolos[rolo];
        l.setForeground(Color.WHITE);
        if (s == null) {
            l.setText("?");
            l.setBackground(new Color(0x3E4A45));
            return;
        }
        l.setText(nome(s).toUpperCase());
        switch (s) {
            case CEREJA: l.setBackground(new Color(0xB3261E)); break;
            case LIMAO: l.setBackground(new Color(0x9A8F00)); break;
            case SINO: l.setBackground(new Color(0xB8860B)); break;
            case DIAMANTE: l.setBackground(new Color(0x1976D2)); break;
            default: l.setBackground(new Color(0x6A1B9A));
        }
    }
}
