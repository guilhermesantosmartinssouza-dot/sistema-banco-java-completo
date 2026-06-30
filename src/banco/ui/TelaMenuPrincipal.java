package banco.ui;

import banco.model.Usuario;
import banco.util.AppTheme;
import banco.util.DialogUtil;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.GridLayout;

public class TelaMenuPrincipal extends JFrame {
    private final Usuario usuario;

    public TelaMenuPrincipal(Usuario usuario) {
        this.usuario = usuario;
        setTitle("Sistema Bancario - Menu Principal");
        setSize(760, 520);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        montarLayout();
        AppTheme.aplicarFrame(this);
    }

    private void montarLayout() {
        JPanel raiz = AppTheme.painelComMargem();
        raiz.setLayout(new BorderLayout(0, 18));

        JLabel cabecalho = new JLabel("Usuario: " + usuario.getNome() + " | Perfil: " + usuario.getPerfil());
        cabecalho.setFont(cabecalho.getFont().deriveFont(18f));
        raiz.add(cabecalho, BorderLayout.NORTH);

        JPanel menu = new JPanel(new GridLayout(0, 2, 14, 14));
        menu.setOpaque(false);

        JButton usuarios = botao("Gerenciar Usuarios");
        usuarios.setEnabled(usuario.isAdmin());
        usuarios.setToolTipText(usuario.isAdmin() ? "Administrar usuarios" : "Disponivel apenas para ADMIN");
        usuarios.addActionListener(event -> new TelaGerenciarUsuarios().setVisible(true));

        JButton clientes = botao("Cadastro de Clientes");
        clientes.addActionListener(event -> new TelaCadastroCliente().setVisible(true));

        JButton corrente = botao("Conta Corrente");
        corrente.addActionListener(event -> new TelaCadastroContaCorrente().setVisible(true));

        JButton poupanca = botao("Conta Poupanca");
        poupanca.addActionListener(event -> new TelaCadastroContaPoupanca().setVisible(true));

        JButton operacoes = botao("Operacoes Bancarias");
        operacoes.addActionListener(event -> new TelaOperacoes().setVisible(true));

        JButton extrato = botao("Extrato");
        extrato.addActionListener(event -> new TelaExtrato().setVisible(true));

        JButton relatorio = botao("Relatorio Geral");
        relatorio.addActionListener(event -> new TelaRelatorio().setVisible(true));

        JButton sair = botao("Sair");
        sair.addActionListener(event -> sair());

        menu.add(usuarios);
        menu.add(clientes);
        menu.add(corrente);
        menu.add(poupanca);
        menu.add(operacoes);
        menu.add(extrato);
        menu.add(relatorio);
        menu.add(sair);

        raiz.add(menu, BorderLayout.CENTER);
        setContentPane(raiz);
    }

    private JButton botao(String texto) {
        JButton botao = new JButton(texto);
        AppTheme.destacarBotao(botao);
        return botao;
    }

    private void sair() {
        if (DialogUtil.confirmar(this, "Deseja encerrar a sessao?")) {
            dispose();
            new TelaLogin().setVisible(true);
        }
    }
}
