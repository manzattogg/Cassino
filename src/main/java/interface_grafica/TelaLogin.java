package src.main.java.interface_grafica;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import src.main.java.controle.CassinoController;
import src.main.java.excecoes.LoginInvalidoException;

public class TelaLogin extends JPanel {

    private final JanelaPrincipal janela;
    private final CassinoController controller;
    private final JTextField campoUsuario = Estilo.campo(18);
    private final JPasswordField campoSenha = Estilo.campoSenha(18);
    private final JLabel mensagem = new JLabel(" ", SwingConstants.CENTER);

    public TelaLogin(JanelaPrincipal janela, CassinoController controller) {
        this.janela = janela;
        this.controller = controller;
        setLayout(new GridBagLayout());
        setBackground(Estilo.FUNDO);

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridwidth = 2;
        c.insets = new Insets(6, 0, 6, 0);
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridy = 0;
        c.insets = new Insets(0, 0, 24, 0);
        add(Estilo.titulo("Entrar", 40), c);

        c.insets = new Insets(6, 0, 2, 0);
        c.gridy = 1;
        add(Estilo.rotulo("Usuário"), c);
        c.gridy = 2;
        add(campoUsuario, c);
        c.gridy = 3;
        add(Estilo.rotulo("Senha"), c);
        c.gridy = 4;
        add(campoSenha, c);

        mensagem.setFont(Estilo.fonte(java.awt.Font.BOLD, 14));
        c.gridy = 5;
        c.insets = new Insets(12, 0, 12, 0);
        add(mensagem, c);

        JButton entrar = Estilo.botao("Entrar");
        JButton cadastrar = Estilo.botaoSecundario("Criar conta");
        JButton voltar = Estilo.botaoSecundario("Voltar");
        c.gridwidth = 1;
        c.gridy = 6;
        c.gridx = 0;
        c.insets = new Insets(4, 0, 4, 6);
        add(entrar, c);
        c.gridx = 1;
        c.insets = new Insets(4, 6, 4, 0);
        add(cadastrar, c);
        c.gridx = 0;
        c.gridy = 7;
        c.gridwidth = 2;
        c.insets = new Insets(12, 0, 0, 0);
        add(voltar, c);

        entrar.addActionListener(e -> entrar());
        campoUsuario.addActionListener(e -> campoSenha.requestFocusInWindow());
        campoSenha.addActionListener(e -> entrar());
        cadastrar.addActionListener(e -> cadastrar());
        voltar.addActionListener(e -> {
            limpar();
            janela.trocarPainel(JanelaPrincipal.INICIAL);
        });
    }

    private void entrar() {
        try {
            controller.autenticar(campoUsuario.getText(), new String(campoSenha.getPassword()));
            entrouNoCassino();
        } catch (LoginInvalidoException ex) {
            Estilo.mensagem(mensagem, ex.getMessage(), true);
        }
    }

    private void cadastrar() {
        try {
            controller.cadastrarNovoJogador(campoUsuario.getText(), new String(campoSenha.getPassword()));
            entrouNoCassino();
        } catch (LoginInvalidoException ex) {
            Estilo.mensagem(mensagem, ex.getMessage(), true);
        }
    }

    private void entrouNoCassino() {
        limpar();
        janela.trocarPainel(JanelaPrincipal.LOBBY);
    }

    private void limpar() {
        campoUsuario.setText("");
        campoSenha.setText("");
        mensagem.setText(" ");
    }
}
