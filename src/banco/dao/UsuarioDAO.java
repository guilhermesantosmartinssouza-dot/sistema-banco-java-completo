package banco.dao;

import banco.model.Usuario;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class UsuarioDAO {
    public Usuario salvar(Usuario usuario) {
        usuario.setId(MemoriaBanco.novoUsuarioId());
        MemoriaBanco.usuarios.add(usuario);
        return usuario;
    }

    public void atualizar(Usuario usuario, boolean atualizarSenha) {
        buscarPorId(usuario.getId()).ifPresent(u -> {
            u.setNome(usuario.getNome());
            u.setLogin(usuario.getLogin());
            u.setPerfil(usuario.getPerfil());
            if (atualizarSenha) {
                u.setSenhaHash(usuario.getSenhaHash());
            }
        });
    }

    public void excluir(int id) {
        MemoriaBanco.usuarios.removeIf(usuario -> usuario.getId() == id);
    }

    public Optional<Usuario> buscarPorId(int id) {
        return MemoriaBanco.usuarios.stream()
                .filter(usuario -> usuario.getId() == id)
                .findFirst();
    }

    public Optional<Usuario> buscarPorLogin(String login) {
        return MemoriaBanco.usuarios.stream()
                .filter(usuario -> usuario.getLogin().equalsIgnoreCase(login))
                .findFirst();
    }

    public boolean loginExiste(String login, int idIgnorado) {
        return MemoriaBanco.usuarios.stream()
                .anyMatch(usuario -> usuario.getId() != idIgnorado
                        && usuario.getLogin().equalsIgnoreCase(login));
    }

    public List<Usuario> listarTodos() {
        List<Usuario> lista = new ArrayList<>(MemoriaBanco.usuarios);
        lista.sort(Comparator.comparing(Usuario::getNome, String.CASE_INSENSITIVE_ORDER));
        return lista;
    }
}
