import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.format.DateTimeFormatter;
import java.time.LocalDate;
import javax.swing.border.EmptyBorder;

class DigitalWalletGUI extends JFrame implements ActionListener {
    private JButton cashInButton, sendMoneyButton, payBillButton, viewHistoryButton, userInfoButton;
    private JLabel balanceLabel;
    private UserDigitalWallet userWallet;

    // Modern color scheme
    private static final Color PRIMARY_COLOR = new Color(40, 53, 147);  // Dark blue
    private static final Color SECONDARY_COLOR = new Color(25, 118, 210);  // Medium blue
    private static final Color ACCENT_COLOR = new Color(255, 183, 77);  // Amber
    private static final Color BACKGROUND_COLOR = new Color(245, 245, 245);  // Light gray
    private static final Color TEXT_COLOR = Color.WHITE;

    private static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 20);
    private static final Font BUTTON_FONT = new Font("Segoe UI", Font.BOLD, 14);
    private static final Font BALANCE_FONT = new Font("Segoe UI", Font.BOLD, 18);

    public DigitalWalletGUI() {
        userWallet = new UserDigitalWallet();
        initializeUI();
    }

    private void initializeUI() {
        setTitle("Payvorite - Digital Wallet");
        setSize(420, 400);  // Maintain original size
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(BACKGROUND_COLOR);
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel headerPanel = createHeaderPanel();
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(BACKGROUND_COLOR);

        JPanel buttonGridPanel = createButtonGridPanel();
        centerPanel.add(buttonGridPanel, BorderLayout.CENTER);

        userInfoButton = createStyledButton("User Info", ACCENT_COLOR);
        userInfoButton.addActionListener(this);

        JPanel userInfoPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        userInfoPanel.setBackground(BACKGROUND_COLOR);
        userInfoPanel.add(userInfoButton);
        centerPanel.add(userInfoPanel, BorderLayout.SOUTH);

        mainPanel.add(centerPanel, BorderLayout.CENTER);
        add(mainPanel);
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBackground(PRIMARY_COLOR);
        headerPanel.setBorder(new EmptyBorder(10, 10, 10, 10));


        JLabel welcomeLabel = new JLabel("Welcome, " + userWallet.getUserName());
        welcomeLabel.setFont(TITLE_FONT);
        welcomeLabel.setForeground(TEXT_COLOR);
        welcomeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        headerPanel.add(welcomeLabel);


        balanceLabel = new JLabel("Current balance: Rs" + String.format("%.2f", userWallet.getBalance()));
        balanceLabel.setFont(BALANCE_FONT);
        balanceLabel.setForeground(TEXT_COLOR);
        balanceLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        balanceLabel.setBorder(new EmptyBorder(10, 0, 0, 0));
        userWallet.setBalanceLabel(balanceLabel);
        headerPanel.add(balanceLabel);

        return headerPanel;
    }

    private JPanel createButtonGridPanel() {
        JPanel gridPanel = new JPanel(new GridLayout(2, 2, 15, 15));
        gridPanel.setBackground(BACKGROUND_COLOR);
        gridPanel.setBorder(new EmptyBorder(15, 15, 15, 15));


        cashInButton = createStyledButton("Cash-In", SECONDARY_COLOR);
        sendMoneyButton = createStyledButton("Send Money", SECONDARY_COLOR);
        payBillButton = createStyledButton("Pay Bills", SECONDARY_COLOR);
        viewHistoryButton = createStyledButton("View History", SECONDARY_COLOR);

        cashInButton.addActionListener(this);
        sendMoneyButton.addActionListener(this);
        payBillButton.addActionListener(this);
        viewHistoryButton.addActionListener(this);


        gridPanel.add(cashInButton);
        gridPanel.add(sendMoneyButton);
        gridPanel.add(payBillButton);
        gridPanel.add(viewHistoryButton);

        return gridPanel;
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(BUTTON_FONT);
        button.setBackground(bgColor);
        button.setForeground(TEXT_COLOR);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));


        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor);
            }
        });

        return button;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == cashInButton) {
            showCashInDialog();
        } else if (e.getSource() == sendMoneyButton) {
            showSendMoneyDialog();
        } else if (e.getSource() == payBillButton) {
            showPayBillDialog();
        } else if (e.getSource() == viewHistoryButton) {
            userWallet.viewTransactionHistory();
        } else if (e.getSource() == userInfoButton) {
            showUserInfoDialog();
        }
    }

    private void showCashInDialog() {
        Object[] options = {"Over the Counter", "Bank Account"};
        int choice = JOptionPane.showOptionDialog(this,
                "Choose cash-in method:",
                "Cash-In",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]);

        if (choice == 0) {
            JOptionPane.showMessageDialog(this,
                    "<html><div style='width:300px;'><h3>Steps for Over the Counter Cash-In:</h3>" +
                            "<ol><li>Go to self-service machine and select 'e-money'</li>" +
                            "<li>Select Payvorite and enter your registered mobile number</li>" +
                            "<li>Enter the amount and confirm</li>" +
                            "<li>Present receipt to cashier and pay</li></ol>" +
                            "<p>You'll receive a text confirmation after successful Cash-In</p></div></html>",
                    "Cash-In Instructions",
                    JOptionPane.INFORMATION_MESSAGE);
        }
        else if (choice == 1) {
            JPanel panel = new JPanel(new GridLayout(0, 1, 5, 5));

            JTextField cardNumberField = new JTextField("5365 9562 7611 3090");
            JTextField expiryField = new JTextField("08/24");
            JPasswordField cvvField = new JPasswordField("392");
            JTextField amountField = new JTextField();

            panel.add(new JLabel("Card Number:"));
            panel.add(cardNumberField);
            panel.add(new JLabel("Expiry (MM/YY):"));
            panel.add(expiryField);
            panel.add(new JLabel("CVV:"));
            panel.add(cvvField);
            panel.add(new JLabel("Amount (min Rs.50):"));
            panel.add(amountField);

            int result = JOptionPane.showConfirmDialog(this, panel, "Bank Account Cash-In",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

            if (result == JOptionPane.OK_OPTION) {
                try {
                    String cardNumber = cardNumberField.getText().replaceAll("\\s+", "");
                    String expiry = expiryField.getText();
                    String cvv = new String(cvvField.getPassword());
                    double amount = Double.parseDouble(amountField.getText().trim());


                    if (cardNumber.length() != 16) {
                        throw new IllegalArgumentException("Card number must be 16 digits");
                    }
                    if (!expiry.matches("\\d{2}/\\d{2}")) {
                        throw new IllegalArgumentException("Invalid expiry date format (MM/YY)");
                    }
                    if (cvv.length() != 3 || !cvv.matches("\\d{3}")) {
                        throw new IllegalArgumentException("CVV must be 3 digits");
                    }
                    if (amount < 50) {
                        throw new IllegalArgumentException("Minimum cash-in amount is Rs.50");
                    }

                    userWallet.cashIn(amount);
                    JOptionPane.showMessageDialog(this,
                            "<html><div style='width:300px;'><h3>Cash-In Successful</h3>" +
                                    "<p>Rs." + String.format("%.2f", amount) + " credited from card " +
                                    cardNumberField.getText() + "</p></div></html>");

                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Please enter a valid amount", "Error", JOptionPane.ERROR_MESSAGE);
                } catch (IllegalArgumentException ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }

    private void showSendMoneyDialog() {
        JPanel panel = new JPanel(new GridLayout(0, 1, 5, 5));

        JTextField amountField = new JTextField();
        JTextField recipientField = new JTextField("Mr.xyz@gmail.com");

        panel.add(new JLabel("Amount (min Rs.50):"));
        panel.add(amountField);
        panel.add(new JLabel("Recipient:"));
        panel.add(recipientField);

        int result = JOptionPane.showConfirmDialog(this, panel, "Send Money",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try {
                double amount = Double.parseDouble(amountField.getText().trim());
                String recipient = recipientField.getText().trim();

                if (amount < 50) {
                    throw new IllegalArgumentException("Minimum send amount is Rs.50");
                }
                if (recipient.isEmpty()) {
                    throw new IllegalArgumentException("Recipient cannot be empty");
                }
                if (userWallet.getBalance() < amount) {
                    throw new IllegalArgumentException("Insufficient balance");
                }

                userWallet.sendMoney(amount, recipient);

                String timestamp = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
                JOptionPane.showMessageDialog(this,
                        "<html><div style='width:300px;'><h3>Transaction Receipt</h3>" +
                                "<p><b>Amount:</b> Rs." + String.format("%.2f", amount) + "</p>" +
                                "<p><b>Recipient:</b> " + recipient + "</p>" +
                                "<p><b>Date:</b> " + timestamp + "</p></div></html>",
                        "Successfully sent!",
                        JOptionPane.INFORMATION_MESSAGE);

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please enter a valid amount", "Error", JOptionPane.ERROR_MESSAGE);
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showPayBillDialog() {
        JPanel panel = new JPanel(new GridLayout(0, 1, 5, 5));

        JTextField accountNumberField = new JTextField("0317306482");
        JTextField amountField = new JTextField();
        JComboBox<String> billTypeComboBox = new JComboBox<>(
                new String[]{"Recharge", "Travel", "Utilities", "Electricity", "Water"});

        panel.add(new JLabel("Account Number:"));
        panel.add(accountNumberField);
        panel.add(new JLabel("Amount (min Rs.10):"));
        panel.add(amountField);
        panel.add(new JLabel("Bill Type:"));
        panel.add(billTypeComboBox);
        panel.add(new JLabel("Transaction Fee: 1%"));

        int result = JOptionPane.showConfirmDialog(this, panel, "Pay Bill",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try {
                String accountNumber = accountNumberField.getText().trim();
                double amount = Double.parseDouble(amountField.getText().trim());
                String billType = (String) billTypeComboBox.getSelectedItem();

                if (amount < 10) {
                    throw new IllegalArgumentException("Minimum payment amount is Rs.10");
                }
                if (accountNumber.isEmpty()) {
                    throw new IllegalArgumentException("Account number cannot be empty");
                }

                double fee = amount * 0.01;
                double total = amount + fee;

                if (userWallet.getBalance() < total) {
                    throw new IllegalArgumentException("Insufficient balance including fee");
                }

                userWallet.payBill(total, billType);

                JOptionPane.showMessageDialog(this,
                        "<html><div style='width:300px;'><h3>Payment Successful</h3>" +
                                "<p><b>Payment for:</b> " + billType + "</p>" +
                                "<p><b>Account Number:</b> " + accountNumber + "</p>" +
                                "<p><b>Amount:</b> Rs." + String.format("%.2f", amount) + "</p>" +
                                "<p><b>Fee (1%):</b> Rs." + String.format("%.2f", fee) + "</p>" +
                                "<p><b>Total Paid:</b> Rs." + String.format("%.2f", total) + "</p>" +
                                "<p>Your payment will be posted within 24 hours</p></div></html>",
                        "Transaction Receipt",
                        JOptionPane.INFORMATION_MESSAGE);

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please enter a valid amount", "Error", JOptionPane.ERROR_MESSAGE);
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showUserInfoDialog() {
        JOptionPane.showMessageDialog(this,
                "<html><div style='width:300px;'><h3>User Information</h3>" +
                        "<p><b>Name:</b> " + userWallet.getUserName() + "</p>" +
                        "<p><b>Number:</b> " + userWallet.getUserNumber() + "</p>" +
                        "<p><b>Birthdate:</b> " + userWallet.getBirthDate() + "</p></div></html>",
                "User Information",
                JOptionPane.INFORMATION_MESSAGE);
    }
}