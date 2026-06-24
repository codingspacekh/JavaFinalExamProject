package ui;

import model.Account;
import service.BankException;
import service.BankService;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.Component;
import java.awt.Dimension;

public class LoginScreen extends JFrame {

    private final BankService bankService;
    private final PlaceholderTextField accountField;
    private final PlaceholderPasswordField passwordField;
    private final JLabel statusLabel;

    public LoginScreen(BankService bankService) {
        super("MiniBank - Login");
        this.bankService = bankService;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(420, 520);
        setResizable(false);
        setLocationRelativeTo(null);

        JPanel root = new JPanel();
        root.setBackground(UITheme.WHITE);
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BLACK, 2),
                BorderFactory.createEmptyBorder(32, 36, 32, 36)));

        LogoPanel logo = new LogoPanel(80);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = new JLabel("MINIBANK");
        title.setFont(UITheme.TITLE_FONT);
        title.setForeground(UITheme.BLACK);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        accountField = new PlaceholderTextField("Enter your bank account");
        passwordField = new PlaceholderPasswordField("Enter your password");
        accountField.setAlignmentX(Component.CENTER_ALIGNMENT);
        passwordField.setAlignmentX(Component.CENTER_ALIGNMENT);
        accountField.setMaximumSize(new Dimension(320, 44));
        passwordField.setMaximumSize(new Dimension(320, 44));

        JButton loginButton = UITheme.primaryButton("Log In");
        loginButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginButton.addActionListener(e -> handleLogin());

        statusLabel = new JLabel(" ", SwingConstants.CENTER);
        statusLabel.setFont(UITheme.STATUS_FONT);
        statusLabel.setForeground(UITheme.BLACK);
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        root.add(logo);
        root.add(verticalGap(12));
        root.add(title);
        root.add(verticalGap(36));
        root.add(accountField);
        root.add(verticalGap(16));
        root.add(passwordField);
        root.add(verticalGap(28));
        root.add(loginButton);
        root.add(verticalGap(16));
        root.add(statusLabel);

        setContentPane(root);

        getRootPane().setDefaultButton(loginButton);
    }

    private Component verticalGap(int height) {
        return javax.swing.Box.createVerticalStrut(height);
    }

    private void handleLogin() {
        String accountNumber = accountField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (!accountNumber.matches("\\d{9}")) {
            statusLabel.setText("Account number must be exactly 9 digits.");
            return;
        }
        if (!password.matches("\\d{6}")) {
            statusLabel.setText("Password must be exactly 6 digits.");
            return;
        }

        try {
            Account account = bankService.login(accountNumber, password);
            statusLabel.setText(" ");
            openHomeScreen(account);
        } catch (BankException ex) {
            statusLabel.setText(ex.getMessage());
        }
    }

    private void openHomeScreen(Account account) {
        HomeScreen homeScreen = new HomeScreen(bankService, account, this::reopenLogin);
        homeScreen.setVisible(true);
        dispose();
    }

    private void reopenLogin() {
        LoginScreen loginScreen = new LoginScreen(bankService);
        loginScreen.setVisible(true);
    }
}
