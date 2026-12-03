package src.main.java.interface_grafica;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.Graphics;
import java.awt.GraphicsEnvironment;
import java.awt.Insets;
import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.AbstractBorder;
import javax.swing.border.Border;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.InsetsUIResource;

import src.main.java.excecoes.PersistenciaException;

public final class Estilo {

    public static final Color FUNDO = new Color(0x0B3D2E);
    public static final Color FUNDO_ESCURO = new Color(0x072A20);
    public static final Color DOURADO = new Color(0xD4AF37);
    public static final Color TEXTO = new Color(0xF4F1E8);
    public static final Color TEXTO_SUAVE = new Color(0x8FB3A4);
    public static final Color ESCURO = new Color(0x1B1B1B);
    public static final Color DESABILITADO = new Color(0x3A5048);
    public static final Color ERRO = new Color(0xFF8A80);
    public static final Color SUCESSO = new Color(0x9BE7A5);

    public static final int PEQUENO = 8;
    public static final int NORMAL = 16;
    public static final int SUBTITULO = 24;
    public static final int TITULO = 32;

    private static final int PIXEL = 2;
    private static final String ARQUIVO_FONTE = "/fontes/PressStart2P-Regular.ttf";
    private static final Font FONTE_PIXEL = carregarFontePixel();

    private Estilo() {
    }

    private static Font carregarFontePixel() {
        try (InputStream in = Estilo.class.getResourceAsStream(ARQUIVO_FONTE)) {
            if (in != null) {
                Font fonte = Font.createFont(Font.TRUETYPE_FONT, in);
                GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(fonte);
                return fonte;
            }
        } catch (IOException | FontFormatException e) {
            return null;
        }
        return null;
    }

    static int tamanhoPixel(int tamanho) {
        return Math.max(PEQUENO, Math.round(tamanho / 8f) * 8);
    }

    public static Font fonte(int estilo, int tamanho) {
        if (FONTE_PIXEL == null) {
            return new Font("SansSerif", estilo, tamanho);
        }
        return FONTE_PIXEL.deriveFont(Font.PLAIN, (float) tamanhoPixel(tamanho));
    }

    public static void aplicarTema() {
        FontUIResource padrao = new FontUIResource(fonte(Font.PLAIN, NORMAL));
        for (Object chave : Collections.list(UIManager.getDefaults().keys())) {
            if (UIManager.get(chave) instanceof FontUIResource) {
                UIManager.put(chave, padrao);
            }
        }

        cor("Panel.background", FUNDO);
        cor("OptionPane.background", FUNDO);
        cor("OptionPane.messageForeground", TEXTO);
        cor("Label.foreground", TEXTO);
        cor("Button.background", DOURADO);
        cor("Button.foreground", ESCURO);
        cor("Button.select", DOURADO.darker());
        cor("Button.focus", DOURADO);
        cor("Button.disabledText", TEXTO_SUAVE);
        UIManager.put("Button.gradient", null);

        cor("TabbedPane.background", FUNDO);
        cor("TabbedPane.foreground", TEXTO);
        cor("TabbedPane.selected", FUNDO_ESCURO);
        cor("TabbedPane.unselectedBackground", FUNDO);
        cor("TabbedPane.tabAreaBackground", FUNDO);
        cor("TabbedPane.contentAreaColor", FUNDO_ESCURO);
        cor("TabbedPane.selectHighlight", DOURADO);
        cor("TabbedPane.borderHightlightColor", DOURADO);
        cor("TabbedPane.highlight", DOURADO);
        cor("TabbedPane.light", DOURADO);
        cor("TabbedPane.shadow", DOURADO);
        cor("TabbedPane.darkShadow", DOURADO);
        cor("TabbedPane.focus", FUNDO_ESCURO);
        UIManager.put("TabbedPane.tabInsets", new InsetsUIResource(8, 12, 8, 12));
        UIManager.put("TabbedPane.contentBorderInsets", new InsetsUIResource(2, 2, 2, 2));
        UIManager.put("TabbedPane.tabAreaInsets", new InsetsUIResource(0, 0, 0, 0));

        cor("ComboBox.background", FUNDO_ESCURO);
        cor("ComboBox.foreground", TEXTO);
        cor("ComboBox.selectionBackground", DOURADO);
        cor("ComboBox.selectionForeground", ESCURO);
        cor("ComboBox.buttonBackground", FUNDO_ESCURO);
        cor("ComboBox.buttonDarkShadow", DOURADO);
        cor("ComboBox.disabledBackground", FUNDO_ESCURO);
        cor("ComboBox.disabledForeground", TEXTO_SUAVE);
        cor("FormattedTextField.background", FUNDO_ESCURO);
        cor("FormattedTextField.foreground", TEXTO);
        cor("FormattedTextField.inactiveBackground", FUNDO_ESCURO);
        cor("FormattedTextField.inactiveForeground", TEXTO_SUAVE);
        cor("Spinner.background", FUNDO_ESCURO);

        cor("RadioButton.foreground", TEXTO);
        cor("Table.background", FUNDO_ESCURO);
        cor("Table.foreground", TEXTO);
        cor("Table.gridColor", FUNDO);
        cor("Table.selectionBackground", FUNDO);
        cor("Table.selectionForeground", TEXTO);
        cor("TableHeader.background", FUNDO);
        cor("TableHeader.foreground", DOURADO);

        cor("ScrollBar.background", FUNDO_ESCURO);
        cor("ScrollBar.track", FUNDO_ESCURO);
        cor("ScrollBar.trackHighlight", FUNDO_ESCURO);
        cor("ScrollBar.thumb", DOURADO);
        cor("ScrollBar.thumbHighlight", DOURADO);
        cor("ScrollBar.thumbShadow", DOURADO);
        cor("ScrollBar.thumbDarkShadow", DOURADO);
        cor("ScrollBar.shadow", FUNDO_ESCURO);
        cor("ScrollBar.highlight", FUNDO_ESCURO);
        cor("ScrollBar.darkShadow", FUNDO_ESCURO);
        UIManager.put("ScrollBar.width", 12);
        cor("ScrollPane.background", FUNDO_ESCURO);
        cor("Viewport.background", FUNDO_ESCURO);
    }

    private static void cor(String chave, Color cor) {
        UIManager.put(chave, new ColorUIResource(cor));
    }

    public static void pintarCaixa(Graphics g, int x, int y, int w, int h, Color fundo, Color borda, int pixel) {
        if (fundo != null) {
            g.setColor(fundo);
            g.fillRect(x + pixel, y, w - 2 * pixel, h);
            g.fillRect(x, y + pixel, w, h - 2 * pixel);
        }
        if (borda != null) {
            g.setColor(borda);
            g.fillRect(x + pixel, y, w - 2 * pixel, pixel);
            g.fillRect(x + pixel, y + h - pixel, w - 2 * pixel, pixel);
            g.fillRect(x, y + pixel, pixel, h - 2 * pixel);
            g.fillRect(x + w - pixel, y + pixel, pixel, h - 2 * pixel);
        }
    }

    public static Border borda() {
        return new BordaPixel(DOURADO, PIXEL);
    }

    public static Border borda(int espaco) {
        return BorderFactory.createCompoundBorder(borda(), BorderFactory.createEmptyBorder(espaco, espaco, espaco, espaco));
    }

    private static class BordaPixel extends AbstractBorder {
        private final Color cor;
        private final int pixel;

        BordaPixel(Color cor, int pixel) {
            this.cor = cor;
            this.pixel = pixel;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            pintarCaixa(g, x, y, w, h, null, cor, pixel);
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(pixel, pixel, pixel, pixel);
        }

        @Override
        public Insets getBorderInsets(Component c, Insets insets) {
            insets.set(pixel, pixel, pixel, pixel);
            return insets;
        }
    }

    public static JLabel titulo(String texto, int tamanho) {
        JLabel l = new JLabel(texto, SwingConstants.CENTER);
        l.setFont(fonte(Font.PLAIN, tamanho));
        l.setForeground(DOURADO);
        return l;
    }

    public static JLabel rotulo(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(fonte(Font.PLAIN, NORMAL));
        l.setForeground(TEXTO);
        return l;
    }

    public static JLabel legenda(String texto) {
        JLabel l = new JLabel(texto, SwingConstants.CENTER);
        l.setFont(fonte(Font.PLAIN, PEQUENO));
        l.setForeground(TEXTO_SUAVE);
        return l;
    }

    public static void avisarFalhaAoSalvar(Component pai, PersistenciaException e) {
        JOptionPane.showMessageDialog(pai, e.getMessage() + "\nO progresso pode não estar salvo.",
                "Erro ao salvar", JOptionPane.WARNING_MESSAGE);
    }

    public static void mensagem(JLabel label, String texto, boolean erro) {
        label.setForeground(erro ? ERRO : SUCESSO);
        label.setText(texto);
    }

    public static JTextField campo(int colunas) {
        JTextField c = new JTextField(colunas);
        formatarCampo(c);
        return c;
    }

    public static JPasswordField campoSenha(int colunas) {
        JPasswordField c = new JPasswordField(colunas);
        formatarCampo(c);
        return c;
    }

    private static void formatarCampo(JTextField c) {
        c.setFont(fonte(Font.PLAIN, NORMAL));
        c.setBackground(FUNDO_ESCURO);
        c.setForeground(TEXTO);
        c.setCaretColor(DOURADO);
        c.setSelectionColor(DOURADO);
        c.setSelectedTextColor(ESCURO);
        c.setBorder(borda(6));
    }

    public static JButton botao(String texto) {
        return new Botao(texto, DOURADO, ESCURO);
    }

    public static JButton botaoSecundario(String texto) {
        return new Botao(texto, FUNDO_ESCURO, TEXTO);
    }

    private static class Botao extends JButton {
        private final Color fundo;

        Botao(String texto, Color fundo, Color letra) {
            super(texto);
            this.fundo = fundo;
            setForeground(letra);
            setFont(fonte(Font.PLAIN, NORMAL));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
            setPreferredSize(new Dimension(Math.max(160, getPreferredSize().width), 40));
            addActionListener(e -> Som.clique());
        }

        private static Color clarear(Color c) {
            return new Color(Math.min(255, c.getRed() + 28), Math.min(255, c.getGreen() + 28), Math.min(255, c.getBlue() + 28));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Color cor = fundo;
            Color borda = fundo == DOURADO ? null : DOURADO;
            if (!isEnabled()) {
                cor = DESABILITADO;
                borda = null;
            } else if (getModel().isPressed()) {
                cor = fundo.darker();
            } else if (getModel().isRollover()) {
                cor = clarear(fundo);
            }
            pintarCaixa(g, 0, 0, getWidth(), getHeight(), cor, borda, PIXEL);
            super.paintComponent(g);
        }
    }
}
