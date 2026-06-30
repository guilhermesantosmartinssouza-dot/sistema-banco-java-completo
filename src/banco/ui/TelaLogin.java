package banco.ui;

import banco.model.Usuario;
import banco.service.UsuarioService;
import banco.util.AppTheme;
import banco.util.DialogUtil;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Optional;

public class TelaLogin extends JFrame {
    private final UsuarioService usuarioService = new UsuarioService();
    private final JTextField campoLogin = new JTextField(20);
    private final JPasswordField campoSenha = new JPasswordField(20);
    private final JLabel mensagem = new JLabel(" ");
    private final JButton botaoEntrar = new JButton("Entrar");
    private int tentativas;
    private LocalDateTime bloqueadoAte;
    private Timer timerBloqueio;

    public TelaLogin() {
        setTitle("Sistema Bancario - Login");
        setSize(430, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        montarLayout();
        configurarEventos();
        AppTheme.aplicarFrame(this);
    }

    private void montarLayout() {
        JPanel raiz = AppTheme.painelComMargem();
        raiz.setLayout(new BorderLayout(0, 18));

        JLabel titulo = new JLabel("Sistema Bancario", SwingConstants.CENTER);
        titulo.setFont(titulo.getFont().deriveFont(24f));
        raiz.add(titulo, BorderLayout.NORTH);

        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        formulario.add(new JLabel("Login"), gbc);
        gbc.gridx = 1;
        formulario.add(campoLogin, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        formulario.add(new JLabel("Senha"), gbc);
        gbc.gridx = 1;
        formulario.add(campoSenha, gbc);

        mensagem.setHorizontalAlignment(SwingConstants.CENTER);
        mensagem.setForeground(java.awt.Color.RED);
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        formulario.add(mensagem, gbc);

        AppTheme.destacarBotao(botaoEntrar);
        gbc.gridy = 3;
        formulario.add(botaoEntrar, gbc);
        raiz.add(formulario, BorderLayout.CENTER);

        setContentPane(raiz);
    }

    private void configurarEventos() {
        botaoEntrar.addActionListener(event -> autenticar());
        campoSenha.addActionListener(event -> autenticar());
    }

    private void autenticar() {
        if (estaBloqueado()) {
            atualizarMensagemBloqueio();
            return;
        }

        try {
            Optional<Usuario> usuario = usuarioService.autenticar(
                    campoLogin.getText(),
                    new String(campoSenha.getPassword())
            );
            if (usuario.isPresent()) {
                abrirMenu(usuario.get());
                return;
            }
            registrarTentativaInvalida();
        } catch (Exception e) {
            DialogUtil.erro(this, e);
        }
    }

    private boolean estaBloqueado() {
        return bloqueadoAte != null && LocalDateTime.now().isBefore(bloqueadoAte);
    }

    private void registrarTentativaInvalida() {
        tentativas++;
        if (tentativas >= 3) {
            bloqueadoAte = LocalDateTime.now().plusSeconds(30);
            botaoEntrar.setEnabled(false);
            iniciarTimerBloqueio();
            atualizarMensagemBloqueio();
        } else {
            mensagem.setText("Login ou senha invalidos. Tentativas restantes: " + (3 - tentativas));
        }
        campoSenha.setText("");
    }

    private void iniciarTimerBloqueio() {
        if (timerBloqueio != null && timerBloqueio.isRunning()) {
            timerBloqueio.stop();
        }
        timerBloqueio = new Timer(1000, event -> {
            if (!estaBloqueado()) {
                tentativas = 0;
                bloqueadoAte = null;
                botaoEntrar.setEnabled(true);
                mensagem.setText(" ");
                timerBloqueio.stop();
            } else {
                atualizarMensagemBloqueio();
            }
        });
        timerBloqueio.start();
    }

    private void atualizarMensagemBloqueio() {
        long segundos = Duration.between(LocalDateTime.now(), bloqueadoAte).toSeconds() + 1;
        mensagem.setText("Acesso bloqueado. Aguarde " + segundos + "s.");
    }

    private void abrirMenu(Usuario usuario) {
        dispose();
        new TelaMenuPrincipal(usuario).setVisible(true);
    }
}
