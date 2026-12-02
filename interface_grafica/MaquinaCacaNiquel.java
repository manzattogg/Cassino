package src.main.java.interface_grafica;

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.image.BufferedImage;

import javax.swing.JComponent;

import src.main.java.jogos.SimbolosCacaNiquel;

// desenha a máquina em camadas: fundo das janelas, símbolos, moldura e alavanca
public class MaquinaCacaNiquel extends JComponent {

    // posição das janelas na arte original (615 px de largura); a imagem usada é uma versão reduzida
    private static final int[] JANELAS_X = {92, 222, 352};
    private static final int JANELA_Y = 246;
    private static final int JANELA_LARGURA = 108;
    private static final int JANELA_ALTURA = 210;
    private static final double LARGURA_ORIGINAL = 615.0;

    private final BufferedImage fundo = Imagens.get("cacaniquel/fundo.png");
    private final BufferedImage moldura = Imagens.get("cacaniquel/moldura.png");
    private final BufferedImage alavancaCima = Imagens.get("cacaniquel/alavanca_cima.png");
    private final BufferedImage alavancaBaixo = Imagens.get("cacaniquel/alavanca_baixo.png");
    private final SimbolosCacaNiquel[] simbolos = new SimbolosCacaNiquel[3];
    private boolean alavancaPuxada;

    public MaquinaCacaNiquel() {
        setPreferredSize(new Dimension(moldura.getWidth(), moldura.getHeight()));
        setOpaque(false);
    }

    public static boolean disponivel() {
        return Imagens.get("cacaniquel/moldura.png") != null && Imagens.get("cacaniquel/fundo.png") != null
                && Imagens.get("cacaniquel/alavanca_cima.png") != null
                && Imagens.get("cacaniquel/alavanca_baixo.png") != null;
    }

    public static String nomeImagem(SimbolosCacaNiquel simbolo) {
        switch (simbolo) {
            case CEREJA: return "cereja";
            case LIMAO: return "limao";
            case SINO: return "sino";
            case DIAMANTE: return "bar";
            case SETE: return "sete";
            default: return null;
        }
    }

    public void setSimbolo(int rolo, SimbolosCacaNiquel simbolo) {
        simbolos[rolo] = simbolo;
        repaint();
    }

    public void setAlavancaPuxada(boolean puxada) {
        this.alavancaPuxada = puxada;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        int x0 = (getWidth() - moldura.getWidth()) / 2;
        int y0 = (getHeight() - moldura.getHeight()) / 2;
        double escala = moldura.getWidth() / LARGURA_ORIGINAL;
        g.drawImage(fundo, x0, y0, null);
        for (int i = 0; i < simbolos.length; i++) {
            String nome = simbolos[i] == null ? null : nomeImagem(simbolos[i]);
            BufferedImage img = nome == null ? null : Imagens.get("cacaniquel/" + nome + ".png");
            if (img != null) {
                int x = x0 + (int) Math.round(JANELAS_X[i] * escala) + ((int) Math.round(JANELA_LARGURA * escala) - img.getWidth()) / 2;
                int y = y0 + (int) Math.round(JANELA_Y * escala) + ((int) Math.round(JANELA_ALTURA * escala) - img.getHeight()) / 2;
                g.drawImage(img, x, y, null);
            }
        }
        g.drawImage(moldura, x0, y0, null);
        g.drawImage(alavancaPuxada ? alavancaBaixo : alavancaCima, x0, y0, null);
    }
}
