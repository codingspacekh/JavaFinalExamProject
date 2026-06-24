import db.BankDatabase;
import service.BankService;
import ui.LoginScreen;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) {
                // Fall back to the platform default if Metal is unavailable.
            }

            BankDatabase database = new BankDatabase();
            BankService bankService = new BankService(database);
            new LoginScreen(bankService).setVisible(true);
        });
    }
}
