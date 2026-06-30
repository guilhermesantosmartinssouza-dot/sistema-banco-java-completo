package banco.util;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;

public final class AppTheme {
    public static final Color FUNDO = new Color(245, 247, 250);
    public static final Color TEXTO = new Color(32, 37, 43);
    public static final Color PRIMARIA = new Color(24, 93, 126);
    public static final Color DESTAQUE = new Color(38, 166, 154);

    private AppTheme() {
    }

    public static void configurarLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            UIManager.put("Label.font", fontePadrao());
        }
        UIManager.put("Button.font", fontePadrao());
        UIManager.put("Label.font", fontePadrao());
        UIManager.put("TextField.font", fontePadrao());
        UIManager.put("PasswordField.font", fontePadrao());
        UIManager.put("ComboBox.font", fontePadrao());
        UIManager.put("Table.font", fontePadrao());
        UIManager.put("TableHeader.font", fontePadrao().deriveFont(Font.BOLD));
    }

    public static JPanel painelComMargem() {
        JPanel painel = new JPanel();
        painel.setBackground(FUNDO);
        painel.setBorder(new EmptyBorder(18, 18, 18, 18));
        return painel;
    }

    public static void aplicarFrame(JFrame frame) {
        frame.getContentPane().setBackground(FUNDO);
        frame.setLocationRelativeTo(null);
    }

    public static void destacarBotao(JButton botao) {
        botao.setBackground(PRIMARIA);
        botao.setForeground(Color.WHITE);
        botao.setFocusPainted(false);
        botao.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
    }

    public static void padronizar(Component component) {
        component.setFont(fontePadrao());
        if (component instanceof JComponent jComponent) {
            jComponent.setForeground(TEXTO);
        }
    }

    private static Font fontePadrao() {
        return new Font("Segoe UI", Font.PLAIN, 14);
    }
}
