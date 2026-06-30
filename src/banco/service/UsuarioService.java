package banco.service;

import banco.dao.UsuarioDAO;
import banco.model.Usuario;
import banco.util.PasswordUtil;
import banco.util.ValidacaoUtil;

import java.util.List;
import java.util.Optional;

public class UsuarioService {
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    public Optional<Usuario> autenticar(String login, String senha) {
        if (ValidacaoUtil.textoVazio(login) || ValidacaoUtil.textoVazio(senha)) {
            return Optional.empty();
        }
        Optional<Usuario> usuario = usuarioDAO.buscarPorLogin(login.trim());
        if (usuario.isEmpty()) {
            return Optional.empty();
        }
        String senhaHash = PasswordUtil.gerarHash(senha);
        return senhaHash.equals(usuario.get().getSenhaHash()) ? usuario : Optional.empty();
    }

    public Usuario cadastrarUsuario(String nome, String login, String senha, String confirmacaoSenha, String perfil) {
        validarCamposObrigatorios(nome, login, perfil);
        validarConfirmacaoSenha(senha, confirmacaoSenha);
        validarPerfil(perfil);
        if (usuarioDAO.loginExiste(login.trim(), 0)) {
            throw new IllegalArgumentException("Login ja cadastrado.");
        }

        Usuario usuario = new Usuario(login.trim(), PasswordUtil.gerarHash(senha), nome.trim(), perfil.trim().toUpperCase());
        return usuarioDAO.salvar(usuario);
    }

    public void atualizarUsuario(int id, String nome, String login, String senha, String confirmacaoSenha, String perfil) {
        validarCamposObrigatorios(nome, login, perfil);
        validarPerfil(perfil);
        if (usuarioDAO.loginExiste(login.trim(), id)) {
            throw new IllegalArgumentException("Login ja cadastrado.");
        }

        boolean alterarSenha = !ValidacaoUtil.textoVazio(senha) || !ValidacaoUtil.textoVazio(confirmacaoSenha);
        Usuario usuario = usuarioDAO.buscarPorId(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuario nao encontrado."));
        String perfilNormalizado = perfil.trim().toUpperCase();
        if (usuario.isAdmin() && !Usuario.PERFIL_ADMIN.equals(perfilNormalizado)) {
            throw new IllegalArgumentException("O usuario ADMIN deve permanecer com perfil ADMIN.");
        }

        usuario.setNome(nome.trim());
        usuario.setLogin(login.trim());
        usuario.setPerfil(perfilNormalizado);

        if (alterarSenha) {
            validarConfirmacaoSenha(senha, confirmacaoSenha);
            usuario.setSenhaHash(PasswordUtil.gerarHash(senha));
        }
        usuarioDAO.atualizar(usuario, alterarSenha);
    }

    public void excluirUsuario(int id) {
        Usuario usuario = usuarioDAO.buscarPorId(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuario nao encontrado."));
        if (usuario.isAdmin()) {
            throw new IllegalArgumentException("O usuario ADMIN nao pode ser excluido.");
        }
        usuarioDAO.excluir(id);
    }

    public List<Usuario> listarUsuarios() {
        return usuarioDAO.listarTodos();
    }

    private void validarCamposObrigatorios(String nome, String login, String perfil) {
        if (ValidacaoUtil.textoVazio(nome) || ValidacaoUtil.textoVazio(login) || ValidacaoUtil.textoVazio(perfil)) {
            throw new IllegalArgumentException("Preencha todos os campos obrigatorios.");
        }
    }

    private void validarConfirmacaoSenha(String senha, String confirmacaoSenha) {
        if (ValidacaoUtil.textoVazio(senha) || ValidacaoUtil.textoVazio(confirmacaoSenha)) {
            throw new IllegalArgumentException("Informe a senha e a confirmacao.");
        }
        if (!senha.equals(confirmacaoSenha)) {
            throw new IllegalArgumentException("Senha e confirmacao nao conferem.");
        }
    }

    private void validarPerfil(String perfil) {
        String valor = perfil == null ? "" : perfil.trim().toUpperCase();
        if (!Usuario.PERFIL_ADMIN.equals(valor) && !Usuario.PERFIL_OPERADOR.equals(valor)) {
            throw new IllegalArgumentException("Perfil invalido.");
        }
    }
}
