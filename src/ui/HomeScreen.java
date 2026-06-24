package ui;

import model.Account;
import service.BankService;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;

public class HomeScreen extends JFrame {

    private static final String CARD_DEFAULT = "default";
    private static final String CARD_DEPOSIT = "deposit";
    private static final String CARD_WITHDRAW = "withdraw";
    private static final String CARD_TRANSFER = "transfer";

    private final Account account;
    private final Runnable onExit;
    private final JLabel balanceLabel;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final List<JButton> navButtons = new ArrayList<>();

    public HomeScreen(BankService bankService, Account account, Runnable onExit) {
        super("MiniBank - Home");
        this.account = account;
        this.onExit = onExit;

        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                handleExit();
            }
        });
        setSize(820, 560);
        setResizable(false);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(0, 16));
        root.setBackground(UITheme.WHITE);
        root.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BLACK, 2),
                BorderFactory.createEmptyBorder(20, 24, 24, 24)));

        balanceLabel = new JLabel();
        balanceLabel.setFont(UITheme.HEADER_FONT);
        balanceLabel.setForeground(UITheme.BLACK);
        refreshBalance();

        root.add(buildHeader(), BorderLayout.NORTH);
        root.add(buildBody(bankService), BorderLayout.CENTER);

        setContentPane(root);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.WHITE);

        JPanel leftSide = new JPanel();
        leftSide.setBackground(UITheme.WHITE);
        leftSide.setLayout(new BoxLayout(leftSide, BoxLayout.Y_AXIS));

        JPanel brand = new JPanel();
        brand.setBackground(UITheme.WHITE);
        brand.setLayout(new BoxLayout(brand, BoxLayout.X_AXIS));
        LogoPanel logo = new LogoPanel(44);
        JLabel brandLabel = new JLabel("  MINIBANK");
        brandLabel.setFont(UITheme.HEADER_FONT);
        brandLabel.setForeground(UITheme.BLACK);
        brand.add(logo);
        brand.add(brandLabel);

        leftSide.add(brand);
        leftSide.add(javax.swing.Box.createVerticalStrut(10));
        leftSide.add(balanceLabel);

        JPanel rightSide = new JPanel();
        rightSide.setBackground(UITheme.WHITE);
        rightSide.setLayout(new BoxLayout(rightSide, BoxLayout.Y_AXIS));
        JLabel nameLabel = new JLabel("Account Name: " + account.getAccountName(), SwingConstants.RIGHT);
        JLabel idLabel = new JLabel("Account ID: " + account.getAccountNumber(), SwingConstants.RIGHT);
        nameLabel.setFont(UITheme.LABEL_FONT);
        idLabel.setFont(UITheme.LABEL_FONT);
        nameLabel.setForeground(UITheme.BLACK);
        idLabel.setForeground(UITheme.BLACK);
        nameLabel.setAlignmentX(Component.RIGHT_ALIGNMENT);
        idLabel.setAlignmentX(Component.RIGHT_ALIGNMENT);
        rightSide.add(nameLabel);
        rightSide.add(idLabel);

        header.add(leftSide, BorderLayout.WEST);
        header.add(rightSide, BorderLayout.EAST);
        return header;
    }

    private JPanel buildBody(BankService bankService) {
        JPanel body = new JPanel(new BorderLayout(20, 0));
        body.setBackground(UITheme.WHITE);

        body.add(buildSidebar(bankService), BorderLayout.WEST);

        contentPanel.setBackground(UITheme.WHITE);
        contentPanel.setBorder(BorderFactory.createLineBorder(UITheme.BLACK, 1));

        JLabel placeholder = new JLabel("Please select your operation on the left sidebar", SwingConstants.CENTER);
        placeholder.setFont(UITheme.LABEL_FONT);
        placeholder.setForeground(UITheme.BLACK);

        contentPanel.add(wrapCentered(placeholder), CARD_DEFAULT);
        contentPanel.add(new DepositPanel(bankService, account, this::refreshBalance), CARD_DEPOSIT);
        contentPanel.add(new WithdrawPanel(bankService, account, this::refreshBalance), CARD_WITHDRAW);
        contentPanel.add(new TransferPanel(bankService, account, this::refreshBalance), CARD_TRANSFER);

        body.add(contentPanel, BorderLayout.CENTER);
        return body;
    }

    private JPanel wrapCentered(Component component) {
        JPanel wrapper = new JPanel();
        wrapper.setBackground(UITheme.WHITE);
        wrapper.add(component);
        return wrapper;
    }

    private JPanel buildSidebar(BankService bankService) {
        JPanel sidebar = new JPanel(new GridLayout(4, 1, 0, 12));
        sidebar.setBackground(UITheme.WHITE);
        sidebar.setPreferredSize(new Dimension(160, 0));

        JButton depositButton = UITheme.outlineButton("Deposit");
        JButton withdrawButton = UITheme.outlineButton("Withdraw");
        JButton transferButton = UITheme.outlineButton("Transfer");
        JButton exitButton = UITheme.outlineButton("Exit");

        navButtons.add(depositButton);
        navButtons.add(withdrawButton);
        navButtons.add(transferButton);

        depositButton.addActionListener(e -> selectNav(depositButton, CARD_DEPOSIT));
        withdrawButton.addActionListener(e -> selectNav(withdrawButton, CARD_WITHDRAW));
        transferButton.addActionListener(e -> selectNav(transferButton, CARD_TRANSFER));
        exitButton.addActionListener(e -> handleExit());

        sidebar.add(depositButton);
        sidebar.add(withdrawButton);
        sidebar.add(transferButton);
        sidebar.add(exitButton);
        return sidebar;
    }

    private void selectNav(JButton active, String cardName) {
        for (JButton button : navButtons) {
            UITheme.styleButton(button, button == active ? UITheme.BLACK : UITheme.WHITE,
                    button == active ? UITheme.WHITE : UITheme.BLACK);
        }
        cardLayout.show(contentPanel, cardName);
    }

    private void refreshBalance() {
        balanceLabel.setText("Your Balance: " + String.format("%.2f$", account.getBalance()));
    }

    private void handleExit() {
        dispose();
        onExit.run();
    }
}
