package src.main.java.interface_grafica;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

import javax.imageio.ImageIO;

// carrega as imagens de src/main/resources/imagens; se alguma faltar devolve null e a tela usa o desenho em código
public final class Imagens {

    private static final Map<String, BufferedImage> CACHE = new HashMap<>();

    private Imagens() {
    }

    public static BufferedImage get(String caminho) {
        if (!CACHE.containsKey(caminho)) {
            CACHE.put(caminho, carregar(caminho));
        }
        return CACHE.get(caminho);
    }

    private static BufferedImage carregar(String caminho) {
        try (InputStream in = Imagens.class.getResourceAsStream("/imagens/" + caminho)) {
            return in == null ? null : ImageIO.read(in);
        } catch (IOException e) {
            return null;
        }
    }
}
