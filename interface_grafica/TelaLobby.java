package src.main.java.interface_grafica;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import src.main.java.controle.CassinoController;
import src.main.java.jogos.TipoJogo;
import src.main.java.modelos.Jogador;
import src.main.java.modelos.RegistroJogada;

public class TelaLobby extends JPanel {

    private final JanelaPrincipal janela;
    private final CassinoController controller;
    private final JLabel saudacao = new JLabel();
    private final JLabel fichas = new JLabel("", SwingConstants.RIGHT);
    private final DefaultTableModel modeloRanking = modelo("#", "Jogador", "Fichas");
    private final DefaultTableModel modeloHistorico = modelo("Jogo", "Aposta", "Prêmio", "Resultado");

    public TelaLobby(JanelaPrincipal janela, CassinoController controller) {
        this.janela = janela;
        this.controller = controller;
        setLayout(new BorderLayout(0, 16));
        setBackground(Estilo.FUNDO);
        setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        add(montarTopo(), BorderLayout.NORTH);
        add(montarCentro(), BorderLayout.CENTER);
        add(montarRodape(), BorderLayout.SOUTH);
    }

    private JPanel montarTopo() {
        saudacao.setFont(Estilo.fonte(Font.BOLD, 24));
        saudacao.setForeground(Estilo.TEXTO);
        fichas.setFont(Estilo.fonte(Font.BOLD, 24));
        fichas.setForeground(Estilo.DOURADO);
        JPanel topo = new JPanel(new BorderLayout());
        topo.setOpaque(false);
        topo.add(saudacao, BorderLayout.WEST);
        topo.add(fichas, BorderLayout.EAST);
        return topo;
    }

    private JPanel montarCentro() {
        JPanel centro = new JPanel(new GridLayout(1, 2, 24, 0));
        centro.setOpaque(false);

        JPanel mesas = new JPanel(new GridLayout(4, 1, 0, 12));
        mesas.setOpaque(false);
        mesas.add(botaoMesa("Blackjack", "Chegue a 21 sem estourar", TipoJogo.BLACKJACK));
        mesas.add(botaoMesa("Roleta", "Cor, par/ímpar ou número", TipoJogo.ROLETA));
        mesas.add(botaoMesa("Dados", "Menor, igual ou maior que 7", TipoJogo.DADOS));
        mesas.add(botaoMesa("Caça-níquel", "Três símbolos iguais", TipoJogo.CACA_NIQUEL));
        centro.add(mesas);

        JTabbedPane abas = new JTabbedPane();
        abas.setFont(Estilo.fonte(Font.BOLD, 14));
        abas.addTab("Ranking (top 10)", tabela(modeloRanking));
        abas.addTab("Meu histórico", tabela(modeloHistorico));
        centro.add(abas);
        return centro;
    }

    private JPanel montarRodape() {
        JButton bonus = Estilo.botao("Resgatar bônus");
        JButton sair = Estilo.botaoSecundario("Sair da conta");
        bonus.addActionListener(e -> resgatarBonus());
        sair.addActionListener(e -> {
            controller.sair();
            janela.trocarPainel(JanelaPrincipal.INICIAL);
        });
        JButton som = Estilo.botaoSecundario("Som: ligado");
        som.addActionListener(e -> {
            Som.setLigado(!Som.isLigado());
            som.setText(Som.isLigado() ? "Som: ligado" : "Som: desligado");
        });
        JPanel rodape = new JPanel(new GridLayout(1, 3, 16, 0));
        rodape.setOpaque(false);
        rodape.add(bonus);
        rodape.add(som);
        rodape.add(sair);
        JPanel envolta = new JPanel();
        envolta.setOpaque(false);
        envolta.add(rodape);
        return envolta;
    }

    private JButton botaoMesa(String nome, String descricao, TipoJogo jogo) {
        JButton b = new JButton("<html><div style='text-align:center'><span style='font-size:22px'><b>" + nome
                + "</b></span><br><span style='font-size:12px'>" + descricao + "</span></div></html>");
        b.setForeground(Estilo.TEXTO);
        b.setBackground(Estilo.FUNDO_ESCURO);
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createLineBorder(Estilo.DOURADO, 2));
        b.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        b.addActionListener(e -> janela.abrirMesa(jogo));
        return b;
    }

    private void resgatarBonus() {
        if (controller.resgatarBonusDiario()) {
            atualizar();
            JOptionPane.showMessageDialog(this, "Você recebeu " + controller.getValorBonus() + " fichas!");
        } else {
            JOptionPane.showMessageDialog(this, "O bônus só pode ser resgatado quando você está sem fichas.");
        }
    }

    // recarrega nome, saldo, ranking e histórico do jogador logado
    public void atualizar() {
        Jogador jogador = controller.getJogador();
        if (jogador == null) {
            return;
        }
        saudacao.setText("Olá, " + jogador.getUsuario());
        fichas.setText(jogador.getFichas() + " fichas");

        modeloRanking.setRowCount(0);
        List<Jogador> top = controller.getRanking(10);
        for (int i = 0; i < top.size(); i++) {
            modeloRanking.addRow(new Object[] {i + 1, top.get(i).getUsuario(), top.get(i).getFichas()});
        }

        modeloHistorico.setRowCount(0);
        List<RegistroJogada> historico = jogador.getHistorico();
        for (int i = historico.size() - 1; i >= 0 && i >= historico.size() - 30; i--) {
            RegistroJogada r = historico.get(i);
            String resultado = r.getPremio() > r.getAposta() ? "Ganhou" : r.getPremio() == r.getAposta() ? "Empate" : "Perdeu";
            modeloHistorico.addRow(new Object[] {nomeJogo(r.getJogo()), r.getAposta(), r.getPremio(), resultado});
        }
    }

    static String nomeJogo(TipoJogo jogo) {
        switch (jogo) {
            case BLACKJACK: return "Blackjack";
            case ROLETA: return "Roleta";
            case DADOS: return "Dados";
            default: return "Caça-níquel";
        }
    }

    private static DefaultTableModel modelo(String... colunas) {
        return new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };
    }

    private static JScrollPane tabela(DefaultTableModel modelo) {
        JTable t = new JTable(modelo);
        t.setRowHeight(28);
        t.setFont(Estilo.fonte(Font.PLAIN, 15));
        t.setBackground(Estilo.FUNDO_ESCURO);
        t.setForeground(Estilo.TEXTO);
        t.setGridColor(new Color(0x1E5A47));
        t.setSelectionBackground(new Color(0x1E5A47));
        t.getTableHeader().setFont(Estilo.fonte(Font.BOLD, 14));
        t.getTableHeader().setBackground(Estilo.DOURADO);
        t.getTableHeader().setForeground(new Color(0x1B1B1B));
        DefaultTableCellRenderer centro = new DefaultTableCellRenderer();
        centro.setHorizontalAlignment(SwingConstants.CENTER);
        centro.setBackground(Estilo.FUNDO_ESCURO);
        centro.setForeground(Estilo.TEXTO);
        for (int i = 0; i < t.getColumnCount(); i++) {
            t.getColumnModel().getColumn(i).setCellRenderer(centro);
        }
        JScrollPane rolagem = new JScrollPane(t);
        rolagem.getViewport().setBackground(Estilo.FUNDO_ESCURO);
        rolagem.setBorder(BorderFactory.createLineBorder(Estilo.DOURADO));
        return rolagem;
    }
}
