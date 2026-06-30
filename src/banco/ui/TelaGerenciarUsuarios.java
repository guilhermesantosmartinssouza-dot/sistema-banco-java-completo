package banco.ui;

import banco.model.Usuario;
import banco.service.UsuarioService;
import banco.util.AppTheme;
import banco.util.DialogUtil;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;

public class TelaGerenciarUsuarios extends JFrame {
    private final UsuarioService usuarioService = new UsuarioService();
    private final DefaultTableModel modelo = new DefaultTableModel(new Object[]{"ID", "Nome", "Login", "Perfil"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabela = new JTable(modelo);
    private List<Usuario> usuarios = new ArrayList<>();

    public TelaGerenciarUsuarios() {
        setTitle("Gerenciar Usuarios");
        setSize(760, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        montarLayout();
        carregarUsuarios();
        AppTheme.aplicarFrame(this);
    }

    private void montarLayout() {
        JPanel raiz = AppTheme.painelComMargem();
        raiz.setLayout(new BorderLayout(0, 12));
        tabela.setRowHeight(26);
        raiz.add(new JScrollPane(tabela), BorderLayout.CENTER);

        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        acoes.setOpaque(false);
        JButton novo = new JButton("Novo");
        JButton editar = new JButton("Editar");
        JButton excluir = new JButton("Excluir");
        JButton atualizar = new JButton("Atualizar");
        AppTheme.destacarBotao(novo);
        novo.addActionListener(event -> abrirCadastro(null));
        editar.addActionListener(event -> editarSelecionado());
        excluir.addActionListener(event -> excluirSelecionado());
        atualizar.addActionListener(event -> carregarUsuarios());
        acoes.add(novo);
        acoes.add(editar);
        acoes.add(excluir);
        acoes.add(atualizar);
        raiz.add(acoes, BorderLayout.SOUTH);

        setContentPane(raiz);
    }

    private void carregarUsuarios() {
        try {
            usuarios = usuarioService.listarUsuarios();
            modelo.setRowCount(0);
            for (Usuario usuario : usuarios) {
                modelo.addRow(new Object[]{usuario.getId(), usuario.getNome(), usuario.getLogin(), usuario.getPerfil()});
            }
        } catch (Exception e) {
            DialogUtil.erro(this, e);
        }
    }

    private void abrirCadastro(Usuario usuario) {
        new TelaCadastroUsuario(this, usuario, this::carregarUsuarios).setVisible(true);
    }

    private void editarSelecionado() {
        Usuario usuario = usuarioSelecionado();
        if (usuario != null) {
            abrirCadastro(usuario);
        }
    }

    private void excluirSelecionado() {
        Usuario usuario = usuarioSelecionado();
        if (usuario == null) {
            return;
        }
        if (DialogUtil.confirmar(this, "Excluir usuario selecionado?")) {
            try {
                usuarioService.excluirUsuario(usuario.getId());
                DialogUtil.sucesso(this, "Usuario excluido.");
                carregarUsuarios();
            } catch (Exception e) {
                DialogUtil.erro(this, e);
            }
        }
    }

    private Usuario usuarioSelecionado() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            DialogUtil.aviso(this, "Selecione um usuario.");
            return null;
        }
        int modeloLinha = tabela.convertRowIndexToModel(linha);
        return usuarios.get(modeloLinha);
    }
}
