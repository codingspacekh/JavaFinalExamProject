package ui;

import model.Account;
import service.BankException;
import service.BankService;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.Component;
import java.awt.Dimension;

class TransferPanel extends JPanel {

    TransferPanel(BankService bankService, Account account, Runnable onBalanceChanged) {
        setBackground(UITheme.WHITE);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        PlaceholderTextField targetAccountField = new PlaceholderTextField("Enter the account to transfer");
        PlaceholderTextField amountField = new PlaceholderTextField("Enter the amount of money");
        targetAccountField.setAlignmentX(Component.CENTER_ALIGNMENT);
        amountField.setAlignmentX(Component.CENTER_ALIGNMENT);
        targetAccountField.setMaximumSize(new Dimension(420, 44));
        amountField.setMaximumSize(new Dimension(420, 44));

        JButton submitButton = UITheme.primaryButton("Submit");
        submitButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel statusLabel = new JLabel(" ", SwingConstants.CENTER);
        statusLabel.setFont(UITheme.STATUS_FONT);
        statusLabel.setForeground(UITheme.BLACK);
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        submitButton.addActionListener(e -> {
            String targetAccount = targetAccountField.getText().trim();
            if (!targetAccount.matches("\\d{9}")) {
                statusLabel.setText("Destination account must be exactly 9 digits.");
                return;
            }
            try {
                double amount = Double.parseDouble(amountField.getText().trim());
                bankService.transfer(account, targetAccount, amount);
                statusLabel.setText("Transfer successful. New balance: " + String.format("%.2f$", account.getBalance()));
                targetAccountField.setText("");
                amountField.setText("");
                onBalanceChanged.run();
            } catch (NumberFormatException ex) {
                statusLabel.setText("Please enter a valid amount.");
            } catch (BankException ex) {
                statusLabel.setText(ex.getMessage());
            }
        });

        add(targetAccountField);
        add(javax.swing.Box.createVerticalStrut(16));
        add(amountField);
        add(javax.swing.Box.createVerticalStrut(24));
        add(submitButton);
        add(javax.swing.Box.createVerticalStrut(16));
        add(statusLabel);
    }
}
