package src.main.java.controle;

import java.util.List;

import src.main.java.excecoes.LoginInvalidoException;
import src.main.java.jogos.TipoJogo;
import src.main.java.modelos.Jogador;
import src.main.java.modelos.Ranking;
import src.main.java.modelos.RegistroJogada;

public class CassinoController {

    private static final int FICHAS_INICIAIS = 1000;
    private static final int BONUS = 500;

    private final GerenciarArquivos arquivos = new GerenciarArquivos();
    private Jogador jogadorAtual;

    public Jogador getJogador() {
        return jogadorAtual;
    }

    public Jogador autenticar(String usuario, String senha) throws LoginInvalidoException {
        String nome = usuario == null ? "" : usuario.trim();
        if (nome.isEmpty() || senha == null || senha.isEmpty()) {
            throw new LoginInvalidoException("Informe o usuário e a senha.");
        }
        Jogador jogador = buscarIgnorandoMaiusculas(nome);
        if (jogador == null || !jogador.getSenha().equals(senha)) {
            throw new LoginInvalidoException("Usuário ou senha incorretos.");
        }
        jogadorAtual = jogador;
        return jogador;
    }

    public Jogador cadastrarNovoJogador(String usuario, String senha) throws LoginInvalidoException {
        String nome = usuario == null ? "" : usuario.trim();
        if (nome.length() < 3 || nome.length() > 15) {
            throw new LoginInvalidoException("O usuário deve ter entre 3 e 15 caracteres.");
        }
        if (senha == null || senha.length() < 3) {
            throw new LoginInvalidoException("A senha deve ter pelo menos 3 caracteres.");
        }
        if (buscarIgnorandoMaiusculas(nome) != null) {
            throw new LoginInvalidoException("Esse usuário já existe.");
        }
        Jogador novo = new Jogador(nome, senha, FICHAS_INICIAIS);
        if (!arquivos.cadastrarJogador(novo)) {
            throw new LoginInvalidoException("Esse usuário já existe.");
        }
        jogadorAtual = novo;
        return novo;
    }

    // "diego" e "Diego" são o mesmo usuário; se houver nome idêntico, ele tem prioridade
    private Jogador buscarIgnorandoMaiusculas(String nome) {
        Jogador exato = arquivos.buscarJogador(nome);
        if (exato != null) {
            return exato;
        }
        for (Jogador j : arquivos.carregarJogadores()) {
            if (j.getUsuario().equalsIgnoreCase(nome)) {
                return j;
            }
        }
        return null;
    }

    public void sair() {
        salvar();
        jogadorAtual = null;
    }

    // só libera o bônus quando o jogador está sem fichas
    public boolean resgatarBonusDiario() {
        if (jogadorAtual == null || jogadorAtual.getFichas() > 0) {
            return false;
        }
        jogadorAtual.adicionarFichas(BONUS);
        salvar();
        return true;
    }

    public int getValorBonus() {
        return BONUS;
    }

    // registra a jogada no histórico e grava o jogador no arquivo
    public void registrarJogada(TipoJogo jogo, int aposta, int premio) {
        jogadorAtual.adicionarRegistro(new RegistroJogada(jogo, aposta, premio > aposta, premio));
        salvar();
    }

    public void salvar() {
        if (jogadorAtual != null) {
            arquivos.atualizarJogador(jogadorAtual);
        }
    }

    public List<Jogador> getRanking(int limite) {
        List<Jogador> ordenados = new Ranking(arquivos.carregarJogadores()).getJogadoresOrdenados();
        return ordenados.subList(0, Math.min(limite, ordenados.size()));
    }
}
