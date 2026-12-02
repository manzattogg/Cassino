package src.main.java.interface_grafica;

import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.JFrame;
import javax.swing.JPanel;

import src.main.java.controle.CassinoController;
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
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                controller.salvar();
            }
        });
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
