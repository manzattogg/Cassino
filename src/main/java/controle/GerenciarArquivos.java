package src.main.java.controle;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;

import src.main.java.excecoes.PersistenciaException;
import src.main.java.modelos.Jogador;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

public class GerenciarArquivos {

    private static final Path ARQUIVO = Path.of("jogadores.json");
    // arquivo temporário usado na gravação
    private static final Path TEMPORARIO = Path.of("jogadores.json.tmp");
    // para onde vai um arquivo corrompido
    private static final Path CORROMPIDO = Path.of("jogadores.json.corrompido");

    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    // lê o arquivo e retorna a lista de jogadores
    public List<Jogador> carregarJogadores() {
        if (!Files.exists(ARQUIVO)) {
            return new ArrayList<>();
        }

        List<Jogador> lista;
        try (Reader reader = Files.newBufferedReader(ARQUIVO, StandardCharsets.UTF_8)) {
            Type tipo = new TypeToken<List<Jogador>>(){}.getType();
            lista = gson.fromJson(reader, tipo);
        } catch (JsonParseException e) {
            // JSON inválido
            separarArquivoCorrompido();
            return new ArrayList<>();
        } catch (IOException e) {
            return new ArrayList<>();
        }

        List<Jogador> validos = new ArrayList<>();
        if (lista != null) {
            for (Jogador j : lista) {
                // ignora entradas sem nome de usuário
                if (j != null && j.getUsuario() != null) {
                    validos.add(j);
                }
            }
        }
        return validos;
    }

    private void separarArquivoCorrompido() {
        try {
            Files.move(ARQUIVO, CORROMPIDO, StandardCopyOption.REPLACE_EXISTING);
            System.err.println("Aviso: " + ARQUIVO + " estava corrompido e foi movido para " + CORROMPIDO);
        } catch (IOException e) {
            System.err.println("Aviso: " + ARQUIVO + " está corrompido e não pôde ser movido: " + e.getMessage());
        }
    }

    // salva a lista inteira grava primeiro num arquivo temporário e depois troca pelo original
    public void salvarJogadores(List<Jogador> jogadores) throws PersistenciaException {
        try {
            try (Writer writer = Files.newBufferedWriter(TEMPORARIO, StandardCharsets.UTF_8)) {
                gson.toJson(jogadores, writer);
            }
            try {
                Files.move(TEMPORARIO, ARQUIVO, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(TEMPORARIO, ARQUIVO, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            try {
                Files.deleteIfExists(TEMPORARIO);
            } catch (IOException ignorada) {
                // o temporário é sobrescrito na próxima gravação
            }
            throw new PersistenciaException("Não foi possível salvar os dados: " + e.getMessage(), e);
        }
    }

    // busca um jogador pelo nome de usuário
    public Jogador buscarJogador(String usuario) {
        for (Jogador j : carregarJogadores()) {
            if (j.getUsuario().equals(usuario)) {
                return j;
            }
        }
        return null;
    }

    // adiciona novo jogador se o usuário ainda não existir
    public boolean cadastrarJogador(Jogador jogador) throws PersistenciaException {
        List<Jogador> jogadores = carregarJogadores();
        for (Jogador j : jogadores) {
            if (j.getUsuario().equals(jogador.getUsuario())) {
                return false; // usuário já existe
            }
        }
        jogadores.add(jogador);
        salvarJogadores(jogadores);
        return true;
    }

    // substitui os dados do jogador no arquivo
    public void atualizarJogador(Jogador jogador) throws PersistenciaException {
        List<Jogador> jogadores = carregarJogadores();
        for (int i = 0; i < jogadores.size(); i++) {
            if (jogadores.get(i).getUsuario().equals(jogador.getUsuario())) {
                jogadores.set(i, jogador);
                salvarJogadores(jogadores);
                return;
            }
        }
    }
}
