package src.main.java.interface_grafica;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import java.awt.image.BufferedImage;

import javax.swing.JComponent;

public class DadoVisual extends JComponent {

    // posição dos pontos numa grade 3x3 (índice = linha * 3 + coluna), uma linha por face
    private static final int[][] FACES = {
        {4},
        {0, 8},
        {0, 4, 8},
        {0, 2, 6, 8},
        {0, 2, 4, 6, 8},
        {0, 2, 3, 5, 6, 8}
    };

    private int valor = 1;

    public DadoVisual() {
        setPreferredSize(new Dimension(110, 110));
        setOpaque(false);
    }

    public void setValor(int valor) {
        this.valor = Math.max(1, Math.min(6, valor));
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        BufferedImage imagem = Imagens.get("dados/dado_" + valor + ".png");
        if (imagem != null) {
            g2.drawImage(imagem, (getWidth() - imagem.getWidth()) / 2, (getHeight() - imagem.getHeight()) / 2, null);
            g2.dispose();
            return;
        }
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int lado = Math.min(getWidth(), getHeight()) - 6;
        int x = (getWidth() - lado) / 2;
        int y = (getHeight() - lado) / 2;
        g2.setColor(Color.WHITE);
        g2.fillRoundRect(x, y, lado, lado, 22, 22);
        g2.setColor(new Color(0x888888));
        g2.drawRoundRect(x, y, lado, lado, 22, 22);

        g2.setColor(new Color(0x1B1B1B));
        int d = lado / 6;
        for (int ponto : FACES[valor - 1]) {
            int cx = x + lado * (ponto % 3 * 2 + 1) / 6;
            int cy = y + lado * (ponto / 3 * 2 + 1) / 6;
            g2.fillOval(cx - d / 2, cy - d / 2, d, d);
        }
        g2.dispose();
    }
}
