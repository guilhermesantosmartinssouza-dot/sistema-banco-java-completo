package banco.ui;

import banco.model.Usuario;
import banco.service.UsuarioService;
import banco.util.AppTheme;
import banco.util.DialogUtil;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;

public class TelaCadastroUsuario extends JDialog {
    private final UsuarioService usuarioService = new UsuarioService();
    private final Usuario usuarioEdicao;
    private final Runnable aoSalvar;
    private final JTextField campoNome = new JTextField(24);
    private final JTextField campoLogin = new JTextField(24);
    private final JPasswordField campoSenha = new JPasswordField(24);
    private final JPasswordField campoConfirmacao = new JPasswordField(24);
    private final JComboBox<String> comboPerfil = new JComboBox<>(new String[]{Usuario.PERFIL_OPERADOR, Usuario.PERFIL_ADMIN});

    public TelaCadastroUsuario(Window owner, Usuario usuarioEdicao, Runnable aoSalvar) {
        super(owner, usuarioEdicao == null ? "Cadastro de Usuario" : "Editar Usuario", ModalityType.APPLICATION_MODAL);
        this.usuarioEdicao = usuarioEdicao;
        this.aoSalvar = aoSalvar;
        setSize(460, 360);
        setLocationRelativeTo(owner);
        montarLayout();
        preencherEdicao();
    }

    private void montarLayout() {
        JPanel raiz = AppTheme.painelComMargem();
        raiz.setLayout(new BorderLayout(0, 12));

        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 7, 7, 7);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        adicionarCampo(formulario, gbc, 0, "Nome", campoNome);
        adicionarCampo(formulario, gbc, 1, "Login", campoLogin);
        adicionarCampo(formulario, gbc, 2, "Senha", campoSenha);
        adicionarCampo(formulario, gbc, 3, "Confirmar senha", campoConfirmacao);
        adicionarCampo(formulario, gbc, 4, "Perfil", comboPerfil);
        raiz.add(formulario, BorderLayout.CENTER);

        JButton salvar = new JButton("Salvar");
        AppTheme.destacarBotao(salvar);
        salvar.addActionListener(event -> salvar());
        raiz.add(salvar, BorderLayout.SOUTH);
        setContentPane(raiz);
    }

    private void adicionarCampo(JPanel painel, GridBagConstraints gbc, int linha, String label, java.awt.Component campo) {
        gbc.gridx = 0;
        gbc.gridy = linha;
        gbc.weightx = 0;
        painel.add(new JLabel(label), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        painel.add(campo, gbc);
    }

    private void preencherEdicao() {
        if (usuarioEdicao == null) {
            return;
        }
        campoNome.setText(usuarioEdicao.getNome());
        campoLogin.setText(usuarioEdicao.getLogin());
        comboPerfil.setSelectedItem(usuarioEdicao.getPerfil());
    }

    private void salvar() {
        try {
            String senha = new String(campoSenha.getPassword());
            String confirmacao = new String(campoConfirmacao.getPassword());
            if (usuarioEdicao == null) {
                usuarioService.cadastrarUsuario(campoNome.getText(), campoLogin.getText(), senha, confirmacao, (String) comboPerfil.getSelectedItem());
            } else {
                usuarioService.atualizarUsuario(usuarioEdicao.getId(), campoNome.getText(), campoLogin.getText(), senha, confirmacao, (String) comboPerfil.getSelectedItem());
            }
            DialogUtil.sucesso(this, "Usuario salvo com sucesso.");
            if (aoSalvar != null) {
                aoSalvar.run();
            }
            dispose();
        } catch (Exception e) {
            DialogUtil.erro(this, e);
        }
    }
}
