package banco.util;

import javax.swing.JOptionPane;
import java.awt.Component;

public final class DialogUtil {
    private DialogUtil() {
    }

    public static void sucesso(Component parent, String mensagem) {
        JOptionPane.showMessageDialog(parent, mensagem, "Sucesso", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void aviso(Component parent, String mensagem) {
        JOptionPane.showMessageDialog(parent, mensagem, "Atencao", JOptionPane.WARNING_MESSAGE);
    }

    public static void erro(Component parent, Exception exception) {
        String mensagem = exception.getMessage() == null ? "Ocorreu um erro inesperado." : exception.getMessage();
        JOptionPane.showMessageDialog(parent, mensagem, "Erro", JOptionPane.ERROR_MESSAGE);
    }

    public static boolean confirmar(Component parent, String mensagem) {
        int opcao = JOptionPane.showConfirmDialog(parent, mensagem, "Confirmar", JOptionPane.YES_NO_OPTION);
        return opcao == JOptionPane.YES_OPTION;
    }
}
