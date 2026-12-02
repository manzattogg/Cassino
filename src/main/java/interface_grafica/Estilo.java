package src.main.java.interface_grafica;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

public final class Estilo {

    public static final Color FUNDO = new Color(0x0B3D2E);
    public static final Color FUNDO_ESCURO = new Color(0x072A20);
    public static final Color DOURADO = new Color(0xD4AF37);
    public static final Color TEXTO = new Color(0xF4F1E8);
    public static final Color ERRO = new Color(0xFF8A80);
    public static final Color SUCESSO = new Color(0x9BE7A5);

    private Estilo() {
    }

    public static Font fonte(int estilo, int tamanho) {
        return new Font("SansSerif", estilo, tamanho);
    }

    public static JLabel titulo(String texto, int tamanho) {
        JLabel l = new JLabel(texto, SwingConstants.CENTER);
        l.setFont(fonte(Font.BOLD, tamanho));
        l.setForeground(DOURADO);
        return l;
    }

    public static JLabel rotulo(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(fonte(Font.PLAIN, 15));
        l.setForeground(TEXTO);
        return l;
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
        c.setFont(fonte(Font.PLAIN, 16));
        c.setBackground(Color.WHITE);
        c.setForeground(Color.BLACK);
        c.setCaretColor(Color.BLACK);
        c.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(DOURADO, 1), BorderFactory.createEmptyBorder(4, 8, 4, 8)));
    }

    public static JButton botao(String texto) {
        return new Botao(texto, DOURADO, new Color(0x1B1B1B));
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
            setFont(fonte(Font.BOLD, 15));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(10, 22, 10, 22));
            setPreferredSize(new Dimension(Math.max(160, getPreferredSize().width), 42));
            addActionListener(e -> Som.clique());
        }

        private static Color clarear(Color c) {
            return new Color(Math.min(255, c.getRed() + 28), Math.min(255, c.getGreen() + 28), Math.min(255, c.getBlue() + 28));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color cor = fundo;
            if (!isEnabled()) {
                cor = new Color(0x4A5A53);
            } else if (getModel().isPressed()) {
                cor = fundo.darker();
            } else if (getModel().isRollover()) {
                cor = clarear(fundo);
            }
            g2.setColor(cor);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
            if (fundo == FUNDO_ESCURO) {
                g2.setColor(DOURADO);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
