package src.main.java.interface_grafica;

import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.Random;

import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.Timer;

import src.main.java.apostas.ApostaPalpite;
import src.main.java.controle.CassinoController;
import src.main.java.excecoes.ApostaInvalidaException;
import src.main.java.excecoes.FichasInsuficientesException;
import src.main.java.jogos.JogoDados;
import src.main.java.jogos.PalpiteDados;
import src.main.java.jogos.TipoJogo;

public class PainelDados extends PainelJogo {

    private final JogoDados jogo = new JogoDados();
    private final DadoVisual dado1 = new DadoVisual();
    private final DadoVisual dado2 = new DadoVisual();
    private final JRadioButton menor = opcao("Menor que 7 (" + PalpiteDados.MENOR_QUE_7.getMultiplicador() + "x)");
    private final JRadioButton igual = opcao("Igual a 7 (" + PalpiteDados.IGUAL_A_7.getMultiplicador() + "x)");
    private final JRadioButton maior = opcao("Maior que 7 (" + PalpiteDados.MAIOR_QUE_7.getMultiplicador() + "x)");
    private final JButton rolar = Estilo.botao("Lançar dados");
    private final Random random = new Random();

    public PainelDados(CassinoController controller) {
        super(controller);
        setLayout(new GridBagLayout());

        ButtonGroup grupo = new ButtonGroup();
        grupo.add(menor);
        grupo.add(igual);
        grupo.add(maior);
        igual.setSelected(true);

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.insets = new Insets(10, 0, 10, 0);

        JPanel dados = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 0));
        dados.setOpaque(false);
        dados.add(dado1);
        dados.add(dado2);
        c.gridy = 0;
        add(dados, c);

        JPanel opcoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 24, 0));
        opcoes.setOpaque(false);
        opcoes.add(menor);
        opcoes.add(igual);
        opcoes.add(maior);
        c.gridy = 1;
        add(opcoes, c);

        JPanel aposta = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        aposta.setOpaque(false);
        aposta.add(Estilo.rotulo("Aposta:"));
        aposta.add(campoAposta);
        aposta.add(rolar);
        c.gridy = 2;
        add(aposta, c);

        c.gridy = 3;
        add(mensagem, c);

        rolar.addActionListener(e -> jogar());
    }

    private static JRadioButton opcao(String texto) {
        JRadioButton r = new JRadioButton(texto);
        r.setOpaque(false);
        r.setForeground(Estilo.TEXTO);
        r.setFont(Estilo.fonte(java.awt.Font.PLAIN, 16));
        r.setFocusPainted(false);
        return r;
    }

    @Override
    public void aoAbrir() {
        mensagem.setText(" ");
        dado1.setValor(1);
        dado2.setValor(1);
    }

    @Override
    public boolean podeSair() {
        return rolar.isEnabled();
    }

    private void jogar() {
        PalpiteDados palpite = menor.isSelected() ? PalpiteDados.MENOR_QUE_7
                : maior.isSelected() ? PalpiteDados.MAIOR_QUE_7 : PalpiteDados.IGUAL_A_7;
        int antes = controller.getJogador().getFichas();
        int valor;
        try {
            valor = lerAposta();
            jogo.iniciarJogo(controller.getJogador(), new ApostaPalpite(valor, palpite));
        } catch (ApostaInvalidaException | FichasInsuficientesException ex) {
            mostrarErro(ex.getMessage());
            return;
        }

        int apostado = valor;
        rolar.setEnabled(false);
        mensagem.setText(" ");
        int[] ticks = {0};
        Som.giro();
        Timer animacao = new Timer(80, null);
        animacao.addActionListener(e -> {
            if (++ticks[0] < 12) {
                dado1.setValor(random.nextInt(6) + 1);
                dado2.setValor(random.nextInt(6) + 1);
                return;
            }
            animacao.stop();
            dado1.setValor(jogo.getValorDado1());
            dado2.setValor(jogo.getValorDado2());
            int soma = jogo.getValorDado1() + jogo.getValorDado2();
            int ganho = rodadaConcluida(TipoJogo.DADOS, apostado, antes);
            mostrarResultado("Soma " + soma + ". ", ganho);
            atualizarSaldo();
            rolar.setEnabled(true);
        });
        animacao.start();
    }
}
