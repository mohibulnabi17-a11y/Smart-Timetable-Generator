import gui.MainFrame;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Set system look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        // Dark UI defaults
        UIManager.put("OptionPane.background", new java.awt.Color(26, 32, 52));
        UIManager.put("Panel.background", new java.awt.Color(26, 32, 52));
        UIManager.put("OptionPane.messageForeground", new java.awt.Color(237, 242, 247));

        SwingUtilities.invokeLater(MainFrame::new);
    }
}
