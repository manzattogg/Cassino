package src.main.java.interface_grafica;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;

// efeitos sonoros gerados por código (sem arquivos de áudio)
public final class Som {

    private static final float TAXA = 22050f;
    private static boolean ligado = true;

    private Som() {
    }

    public static boolean isLigado() {
        return ligado;
    }

    public static void setLigado(boolean valor) {
        ligado = valor;
    }

    public static void clique() {
        tocar(new int[] {900}, new int[] {35}, 0.25);
    }

    public static void giro() {
        tocar(new int[] {300, 360, 420, 480}, new int[] {45, 45, 45, 45}, 0.2);
    }

    public static void carta() {
        tocar(new int[] {200, 140}, new int[] {30, 40}, 0.3);
    }

    public static void vitoria() {
        tocar(new int[] {523, 659, 784, 1047}, new int[] {110, 110, 110, 260}, 0.3);
    }

    public static void derrota() {
        tocar(new int[] {330, 262, 196}, new int[] {160, 160, 300}, 0.3);
    }

    public static void empate() {
        tocar(new int[] {440, 440}, new int[] {90, 90}, 0.25);
    }

    // toca uma sequência de notas (frequência em Hz, duração em ms) numa thread à parte
    private static void tocar(int[] freqs, int[] duracoes, double volume) {
        if (!ligado) {
            return;
        }
        Thread t = new Thread(() -> {
            try {
                int total = 0;
                for (int d : duracoes) {
                    total += (int) (TAXA * d / 1000);
                }
                byte[] dados = new byte[total * 2];
                int pos = 0;
                for (int n = 0; n < freqs.length; n++) {
                    int amostras = (int) (TAXA * duracoes[n] / 1000);
                    for (int i = 0; i < amostras; i++) {
                        double envelope = Math.min(1.0, Math.min(i, amostras - i) / 120.0);
                        double v = Math.sin(2 * Math.PI * freqs[n] * i / TAXA) * volume * envelope;
                        short s = (short) (v * Short.MAX_VALUE);
                        dados[pos++] = (byte) (s & 0xFF);
                        dados[pos++] = (byte) ((s >> 8) & 0xFF);
                    }
                }
                AudioFormat formato = new AudioFormat(TAXA, 16, 1, true, false);
                Clip clip = AudioSystem.getClip();
                clip.open(formato, dados, 0, dados.length);
                clip.addLineListener(ev -> {
                    if (ev.getType() == javax.sound.sampled.LineEvent.Type.STOP) {
                        clip.close();
                    }
                });
                clip.start();
            } catch (Exception | Error e) {
                // sem placa de som: o jogo segue normalmente, só sem áudio
            }
        });
        t.setDaemon(true);
        t.start();
    }
}
