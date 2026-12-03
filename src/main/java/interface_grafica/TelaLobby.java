package src.main.java.interface_grafica;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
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
import javax.swing.table.JTableHeader;
import javax.swing.table.DefaultTableModel;

import src.main.java.controle.CassinoController;
import src.main.java.excecoes.BonusIndisponivelException;
import src.main.java.excecoes.PersistenciaException;
import src.main.java.jogos.TipoJogo;
import src.main.java.modelos.Estatisticas;
import src.main.java.modelos.Jogador;
import src.main.java.modelos.RegistroJogada;

public class TelaLobby extends JPanel {

    private final JanelaPrincipal janela;
    private final CassinoController controller;
    private final JLabel saudacao = new JLabel();
    private final JLabel fichas = new JLabel("", SwingConstants.RIGHT);
    private final DefaultTableModel modeloRanking = modelo("#", "Jogador", "Fichas");
    private final DefaultTableModel modeloHistorico = modelo("Jogo", "Aposta", "Prêmio", "Resultado");
    private final DefaultTableModel modeloEstatisticas = modelo("Estatística", "Valor");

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
        saudacao.setFont(Estilo.fonte(Font.PLAIN, Estilo.NORMAL));
        saudacao.setForeground(Estilo.TEXTO);
        fichas.setFont(Estilo.fonte(Font.PLAIN, Estilo.NORMAL));
        fichas.setForeground(Estilo.DOURADO);
        JPanel topo = new JPanel(new BorderLayout());
        topo.setOpaque(false);
        topo.add(saudacao, BorderLayout.WEST);
        topo.add(fichas, BorderLayout.EAST);
        return topo;
    }

    private JPanel montarCentro() {
        JPanel centro = new JPanel(new BorderLayout(24, 0));
        centro.setOpaque(false);

        JPanel mesas = new JPanel(new GridLayout(4, 1, 0, 16));
        mesas.setOpaque(false);
        mesas.setPreferredSize(new Dimension(320, 0));
        mesas.add(botaoMesa(TipoJogo.BLACKJACK));
        mesas.add(botaoMesa(TipoJogo.ROLETA));
        mesas.add(botaoMesa(TipoJogo.DADOS));
        mesas.add(botaoMesa(TipoJogo.CACA_NIQUEL));
        centro.add(mesas, BorderLayout.WEST);

        JTabbedPane abas = new JTabbedPane();
        abas.setFont(Estilo.fonte(Font.PLAIN, Estilo.PEQUENO));
        abas.setFocusable(false);
        abas.addTab("RANKING", tabela(modeloRanking, 1, 4, 2));
        abas.addTab("HISTÓRICO", tabela(modeloHistorico, 3, 2, 2));
        abas.addTab("RESUMO", tabela(modeloEstatisticas, 3, 2));
        centro.add(abas, BorderLayout.CENTER);
        return centro;
    }

    private JPanel montarRodape() {
        JButton bonus = Estilo.botao("Bônus");
        JButton sair = Estilo.botaoSecundario("Sair");
        bonus.addActionListener(e -> resgatarBonus());
        sair.addActionListener(e -> {
            try {
                controller.sair();
                janela.trocarPainel(JanelaPrincipal.INICIAL);
            } catch (PersistenciaException ex) {
                // não desconecta: o jogador pode tentar sair de novo sem perder o progresso
                Estilo.avisarFalhaAoSalvar(this, ex);
            }
        });
        JButton som = Estilo.botaoSecundario("Som ligado");
        som.addActionListener(e -> {
            Som.setLigado(!Som.isLigado());
            som.setText(Som.isLigado() ? "Som ligado" : "Som mudo");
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

    private JButton botaoMesa(TipoJogo jogo) {
        JButton b = Estilo.botaoSecundario("");
        b.setLayout(new GridLayout(2, 1, 0, 12));
        b.setBorder(BorderFactory.createEmptyBorder(32, 16, 32, 16));
        JLabel nome = Estilo.rotulo(jogo.getNome());
        nome.setHorizontalAlignment(SwingConstants.CENTER);
        nome.setVerticalAlignment(SwingConstants.BOTTOM);
        JLabel limites = Estilo.legenda(jogo.getApostaMinima() + " – " + jogo.getApostaMaxima() + " fichas");
        limites.setVerticalAlignment(SwingConstants.TOP);
        b.add(nome);
        b.add(limites);
        b.addActionListener(e -> janela.abrirMesa(jogo));
        return b;
    }

    private void resgatarBonus() {
        try {
            controller.resgatarBonusDiario();
            atualizar();
            JOptionPane.showMessageDialog(this, "Você recebeu " + controller.getValorBonus() + " fichas!");
        } catch (BonusIndisponivelException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        } catch (PersistenciaException ex) {
            atualizar();
            Estilo.avisarFalhaAoSalvar(this, ex);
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
            modeloHistorico.addRow(new Object[] {nomeJogo(r.getJogo()), r.getAposta(), comSinal(r.getPremio() - r.getAposta())});
        }

        Estatisticas est = new Estatisticas(historico);
        modeloEstatisticas.setRowCount(0);
        modeloEstatisticas.addRow(new Object[] {"Jogadas", est.getTotalJogadas()});
        modeloEstatisticas.addRow(new Object[] {"Vitórias", est.getVitorias()});
        modeloEstatisticas.addRow(new Object[] {"Derrotas", est.getDerrotas()});
        modeloEstatisticas.addRow(new Object[] {"Empates", est.getEmpates()});
        modeloEstatisticas.addRow(new Object[] {"Acerto", String.format("%.0f%%", est.getTaxaVitoria())});
        modeloEstatisticas.addRow(new Object[] {"Maior prêmio", est.getMaiorPremio()});
        modeloEstatisticas.addRow(new Object[] {"Lucro", comSinal(est.getSaldoLiquido())});
    }

    private static String comSinal(int valor) {
        return valor > 0 ? "+" + valor : String.valueOf(valor);
    }

    static String nomeJogo(TipoJogo jogo) {
        return jogo.getNome();
    }

    private static DefaultTableModel modelo(String... colunas) {
        return new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };
    }

    private static JScrollPane tabela(DefaultTableModel modelo, int... pesos) {
        JTable t = new JTable(modelo);
        t.setRowHeight(32);
        t.setFont(Estilo.fonte(Font.PLAIN, Estilo.NORMAL));
        t.setBackground(Estilo.FUNDO_ESCURO);
        t.setForeground(Estilo.TEXTO);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setFocusable(false);
        t.setRowSelectionAllowed(false);
        t.setFillsViewportHeight(true);

        JTableHeader cabecalho = t.getTableHeader();
        cabecalho.setReorderingAllowed(false);
        cabecalho.setResizingAllowed(false);
        cabecalho.setPreferredSize(new Dimension(0, 32));
        DefaultTableCellRenderer titulo = new DefaultTableCellRenderer();
        titulo.setHorizontalAlignment(SwingConstants.CENTER);
        titulo.setFont(Estilo.fonte(Font.PLAIN, Estilo.PEQUENO));
        titulo.setBackground(Estilo.FUNDO_ESCURO);
        titulo.setForeground(Estilo.TEXTO_SUAVE);
        titulo.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, Estilo.DOURADO));
        cabecalho.setDefaultRenderer((tabela, valor, sel, foco, linha, coluna) -> {
            titulo.setText(String.valueOf(valor).toUpperCase());
            return titulo;
        });

        DefaultTableCellRenderer celula = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tabela, Object valor, boolean sel, boolean foco,
                    int linha, int coluna) {
                super.getTableCellRendererComponent(tabela, valor, false, false, linha, coluna);
                String texto = String.valueOf(valor);
                setForeground(texto.startsWith("+") ? Estilo.SUCESSO
                        : texto.startsWith("-") ? Estilo.ERRO : Estilo.TEXTO);
                return this;
            }
        };
        celula.setHorizontalAlignment(SwingConstants.CENTER);
        celula.setBackground(Estilo.FUNDO_ESCURO);
        for (int i = 0; i < t.getColumnCount(); i++) {
            t.getColumnModel().getColumn(i).setCellRenderer(celula);
            if (i < pesos.length) {
                t.getColumnModel().getColumn(i).setPreferredWidth(pesos[i] * 100);
            }
        }

        JScrollPane rolagem = new JScrollPane(t);
        rolagem.getViewport().setBackground(Estilo.FUNDO_ESCURO);
        rolagem.setBorder(BorderFactory.createEmptyBorder());
        return rolagem;
    }
}
