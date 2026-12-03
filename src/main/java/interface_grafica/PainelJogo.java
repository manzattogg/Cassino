package src.main.java.interface_grafica;

import java.awt.Font;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import src.main.java.controle.CassinoController;
import src.main.java.excecoes.ApostaInvalidaException;
import src.main.java.excecoes.PersistenciaException;
import src.main.java.jogos.TipoJogo;

public abstract class PainelJogo extends JPanel {

    protected final CassinoController controller;
    protected final JTextField campoAposta = Estilo.campo(5);
    protected final JLabel mensagem = new JLabel(" ", SwingConstants.CENTER);
    private Runnable aoMudarSaldo = () -> { };

    protected PainelJogo(CassinoController controller) {
        this.controller = controller;
        setOpaque(false);
        campoAposta.setText("10");
        campoAposta.setHorizontalAlignment(SwingConstants.CENTER);
        mensagem.setFont(Estilo.fonte(Font.PLAIN, Estilo.NORMAL));
    }

    public void setAoMudarSaldo(Runnable acao) {
        this.aoMudarSaldo = acao;
    }

    // chamado toda vez que a mesa é aberta
    public abstract void aoAbrir();

    // permite que a mesa impeça o jogador de sair no meio de uma rodada
    public boolean podeSair() {
        return true;
    }

    protected void atualizarSaldo() {
        aoMudarSaldo.run();
    }

    protected int lerAposta() throws ApostaInvalidaException {
        try {
            return Integer.parseInt(campoAposta.getText().trim());
        } catch (NumberFormatException e) {
            throw new ApostaInvalidaException("Digite o valor da aposta como um número inteiro.");
        }
    }

    protected void mostrarErro(String texto) {
        Estilo.mensagem(mensagem, texto, true);
    }

    // grava a jogada no histórico assim que o modelo encerra a rodada (antes de qualquer animação),
    // para que fechar a janela no meio da animação não deixe a jogada fora do histórico;
    // devolve o ganho líquido
    protected int registrarRodada(TipoJogo jogo, int aposta, int fichasAntes) {
        int depois = controller.getJogador().getFichas();
        int premio = depois - (fichasAntes - aposta);
        try {
            controller.registrarJogada(jogo, aposta, premio);
        } catch (PersistenciaException e) {
            Estilo.avisarFalhaAoSalvar(this, e);
        }
        return depois - fichasAntes;
    }

    // registra e toca o som do resultado: usado quando não há animação entre o fim da rodada e a tela
    protected int rodadaConcluida(TipoJogo jogo, int aposta, int fichasAntes) {
        int ganho = registrarRodada(jogo, aposta, fichasAntes);
        tocarSomResultado(ganho);
        return ganho;
    }

    protected void tocarSomResultado(int ganho) {
        if (ganho > 0) {
            Som.vitoria();
        } else if (ganho < 0) {
            Som.derrota();
        } else {
            Som.empate();
        }
    }

    // usado ao fechar a janela: a mesa pode pedir confirmação se houver aposta em jogo
    public boolean podeFecharJanela() {
        return true;
    }

    protected void mostrarResultado(String detalhe, int ganhoLiquido) {
        String texto;
        if (ganhoLiquido > 0) {
            texto = detalhe + "Você ganhou " + ganhoLiquido + " fichas!";
        } else if (ganhoLiquido == 0) {
            texto = detalhe + "Empate: a aposta foi devolvida.";
        } else {
            texto = detalhe + "Você perdeu " + (-ganhoLiquido) + " fichas.";
        }
        Estilo.mensagem(mensagem, texto, ganhoLiquido < 0);
    }
}
