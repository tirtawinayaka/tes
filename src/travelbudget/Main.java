package travelbudget;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import travelbudget.ui.MainFrame;

/**
 * Entry point aplikasi desktop TravelBudget.
 */
public class Main {
    public static void main(String[] args) {
        try {
            boolean nimbusSet = false;
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    nimbusSet = true;
                    break;
                }
            }
            if (!nimbusSet) {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            }
        } catch (Exception ignored) {
            // Gunakan Look and Feel default Swing jika Nimbus gagal dimuat.
        }

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
