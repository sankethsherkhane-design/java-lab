import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        // Try to set system look and feel for better integration, 
        // though we custom style most things
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            StudentUI ui = new StudentUI();
            ui.addSampleData();
            ui.setVisible(true);
        });
    }
}
