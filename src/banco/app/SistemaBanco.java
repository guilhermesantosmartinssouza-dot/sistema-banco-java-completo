package banco.app;

import banco.ui.TelaLogin;
import banco.util.AppTheme;
import banco.util.DatabaseInitializer;
import banco.util.DialogUtil;

import javax.swing.SwingUtilities;

public class SistemaBanco {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            AppTheme.configurarLookAndFeel();
            try {
                DatabaseInitializer.inicializar();
                new TelaLogin().setVisible(true);
            } catch (Exception e) {
                DialogUtil.erro(null, e);
            }
        });
    }
}
