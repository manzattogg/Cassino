package src.main.java.interface_grafica;

import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import src.main.java.controle.CassinoController;
import src.main.java.excecoes.PersistenciaException;
import src.main.java.jogos.TipoJogo;

public class JanelaPrincipal extends JFrame {

    public static final String INICIAL = "inicial";
    public static final String COMO_JOGAR = "comoJogar";
    public static final String CREDITOS = "creditos";
    public static final String LOGIN = "login";
    public static final String LOBBY = "lobby";
    public static final String MESA = "mesa";

    private final CassinoController controller;
    private final CardLayout cartas = new CardLayout();
    private final JPanel raiz = new JPanel(cartas);
    private final TelaLobby lobby;
    private final TelaMesa mesa;

    public JanelaPrincipal(CassinoController controller) {
        super("Vegas de Barão");
        this.controller = controller;
        this.lobby = new TelaLobby(this, controller);
        this.mesa = new TelaMesa(this, controller);

        raiz.add(new TelaInicial(this), INICIAL);
        raiz.add(new TelaComoJogar(this), COMO_JOGAR);
        raiz.add(new TelaCreditos(this), CREDITOS);
        raiz.add(new TelaLogin(this, controller), LOGIN);
        raiz.add(lobby, LOBBY);
        raiz.add(mesa, MESA);
        add(raiz);

        setMinimumSize(new Dimension(900, 640));
        setSize(1000, 700);
        setLocationRelativeTo(null);
        // o fechamento é decidido em fechar(): pode ser cancelado pela mesa ou por falha ao salvar
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                fechar();
            }
        });
    }

    private void fechar() {
        // com uma mão de Blackjack aberta, pede confirmação (e registra a aposta perdida) antes de sair
        if (mesa.isShowing() && !mesa.podeFecharJanela()) {
            return;
        }
        try {
            controller.salvar();
        } catch (PersistenciaException e) {
            int r = JOptionPane.showConfirmDialog(this,
                    e.getMessage() + "\nFechar mesmo assim? O progresso não salvo será perdido.",
                    "Erro ao salvar", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (r != JOptionPane.YES_OPTION) {
                return;
            }
        }
        dispose();
        System.exit(0);
    }

    public void trocarPainel(String nome) {
        if (LOBBY.equals(nome)) {
            lobby.atualizar();
        }
        cartas.show(raiz, nome);
    }

    public void abrirMesa(TipoJogo jogo) {
        mesa.abrir(jogo);
        trocarPainel(MESA);
    }
}
