package src.main.java.interface_grafica;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.JComponent;

import src.main.java.modelos.Carta;
import src.main.java.modelos.Naipe;

public class CartaVisual extends JComponent {

    private final Carta carta;
    private final boolean virada;

    // virada = true desenha o verso da carta
    public CartaVisual(Carta carta, boolean virada) {
        this.carta = carta;
        this.virada = virada;
        setPreferredSize(new Dimension(76, 108));
        setOpaque(false);
    }

    static String simbolo(Naipe naipe) {
        switch (naipe) {
            case COPAS: return "♥";
            case OUROS: return "♦";
            case PAUS: return "♣";
            default: return "♠";
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth() - 4;
        int h = getHeight() - 4;
        if (virada) {
            g2.setColor(new Color(0x8B1E2D));
            g2.fillRoundRect(2, 2, w, h, 14, 14);
            g2.setColor(Estilo.DOURADO);
            g2.drawRoundRect(8, 8, w - 12, h - 12, 8, 8);
            g2.dispose();
            return;
        }
        g2.setColor(Color.WHITE);
        g2.fillRoundRect(2, 2, w, h, 14, 14);
        g2.setColor(new Color(0x888888));
        g2.drawRoundRect(2, 2, w, h, 14, 14);

        boolean vermelha = carta.getNaipe() == Naipe.COPAS || carta.getNaipe() == Naipe.OUROS;
        g2.setColor(vermelha ? new Color(0xC62828) : new Color(0x1B1B1B));
        g2.setFont(new Font("SansSerif", Font.BOLD, 20));
        g2.drawString(carta.getValor().getSimbolo(), 10, 26);
        g2.setFont(new Font("SansSerif", Font.PLAIN, 40));
        FontMetrics fm = g2.getFontMetrics();
        String naipe = simbolo(carta.getNaipe());
        g2.drawString(naipe, (getWidth() - fm.stringWidth(naipe)) / 2, getHeight() / 2 + 18);
        g2.dispose();
    }
}
