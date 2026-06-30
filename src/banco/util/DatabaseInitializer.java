package banco.util;

import banco.dao.UsuarioDAO;
import banco.model.Usuario;

public final class DatabaseInitializer {
    private DatabaseInitializer() {}

    public static void inicializar() {
        UsuarioDAO usuarioDAO = new UsuarioDAO();
        if (usuarioDAO.listarTodos().isEmpty()) {
            usuarioDAO.salvar(new Usuario(
                    "guilherme",
                    PasswordUtil.gerarHash("123456"),
                    "Guilherme Santos",
                    Usuario.PERFIL_ADMIN
            ));
        }
    }
}
