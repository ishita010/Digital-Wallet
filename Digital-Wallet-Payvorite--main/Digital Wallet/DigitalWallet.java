import java.awt.*;
import java.util.ArrayList;
import java.util.Date;
import javax.swing.*;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;


// Abstract class for the digital wallet
abstract class DigitalWallet {

    // Properties
    protected double balance;
    protected ArrayList<Transaction> transactionHistory;
    protected String userName;
    protected String userNumber;
    protected String birthDate;
    protected String refNumber;

    // Constructor
    public DigitalWallet() {
        this.balance = 1000.0;
        this.transactionHistory = new ArrayList<>();
        this.userName = "Ishita Mathur";
        this.userNumber = "9413936503";
        this.birthDate = "Jan 01, 2003";
    }
    // Getters
    public String getUserName() {
        return userName;
    }

    public String getUserNumber() {
        return userNumber;
    }

    public String getBirthDate() {
        return birthDate;
    }


    // Abstract methods to be implemented by subclasses
    abstract void cashIn(double amount);
    abstract void sendMoney(double amount, String recipient);
    abstract void payBill(double amount, String billType);
    abstract void viewTransactionHistory();

    // Inner class to represent a transaction
    protected class Transaction {
        private double amount;
        private String description;
        private Date date;

        // Constructor
        public Transaction(double amount, String description) {
            this.amount = amount;
            this.description = description;
            this.date = new Date();
        }

        // Getters
        public double getAmount() {
            return amount;
        }

        public String getDescription() {
            return description;
        }

        public Date getDate() {
            return date;
        }

        // Override toString() method to return a string representation of the transaction
        @Override
        public String toString() {
            return "[" + date.toString() + "] " + description + ": Rs" + amount;
        }
    }
}

class UserDigitalWallet extends DigitalWallet {
    private JLabel balanceLabel;
    private DecimalFormat decimalFormat;
    private SimpleDateFormat dateFormat;

    public UserDigitalWallet() {
        decimalFormat = new DecimalFormat("#,##0.00");
        dateFormat = new SimpleDateFormat("dd-MMM-yyyy HH:mm:ss");
    }

    public double getBalance() {
        return balance;
    }

    public void setBalanceLabel(JLabel label) {
        this.balanceLabel = label;
        updateBalanceDisplay();
    }

    @Override
    void cashIn(double amount) {
        if (amount <= 0) {
            showErrorDialog("Invalid amount", "Please enter a positive value for cash-in");
            return;
        }

        balance += amount;
        transactionHistory.add(new Transaction(amount, "Cash-In"));
        updateBalanceDisplay();
        showSuccessDialog("Cash-In Successful",
                String.format("Rs%s has been added to your wallet", decimalFormat.format(amount)));
    }

    @Override
    void sendMoney(double amount, String recipient) {
        if (amount <= 0) {
            showErrorDialog("Invalid amount", "Please enter a positive value to send");
            return;
        }

        if (recipient == null || recipient.trim().isEmpty()) {
            showErrorDialog("Invalid recipient", "Please enter a valid recipient");
            return;
        }

        if (balance < amount) {
            showErrorDialog("Insufficient Balance",
                    String.format("Your current balance is Rs%s\nRequired: Rs%s",
                            decimalFormat.format(balance), decimalFormat.format(amount)));
            return;
        }

        balance -= amount;
        transactionHistory.add(new Transaction(amount, String.format("Sent to %s", recipient)));
        updateBalanceDisplay();
        showSuccessDialog("Transfer Successful",
                String.format("Rs%s successfully sent to %s", decimalFormat.format(amount), recipient));
    }

    @Override
    void payBill(double amount, String billType) {
        if (amount <= 0) {
            showErrorDialog("Invalid amount", "Please enter a positive bill amount");
            return;
        }

        if (billType == null || billType.trim().isEmpty()) {
            showErrorDialog("Invalid bill type", "Please select a valid bill type");
            return;
        }

        if (balance < amount) {
            showErrorDialog("Insufficient Balance",
                    String.format("Your current balance is Rs%s\nBill amount: Rs%s",
                            decimalFormat.format(balance), decimalFormat.format(amount)));
            return;
        }

        balance -= amount;
        transactionHistory.add(new Transaction(amount, String.format("Paid %s bill", billType)));
        updateBalanceDisplay();
        showSuccessDialog("Payment Successful",
                String.format("Rs%s paid for %s", decimalFormat.format(amount), billType));
    }

    @Override
    void viewTransactionHistory() {
        if (transactionHistory.isEmpty()) {
            showInfoDialog("No Transactions", "You haven't made any transactions yet.");
            return;
        }

        StringBuilder history = new StringBuilder("<html><h2>Transaction History</h2><table border='0'>");
        history.append("<tr><th>Date</th><th>Description</th><th align='right'>Amount</th></tr>");

        for (DigitalWallet.Transaction t : transactionHistory) {
            history.append(String.format(
                    "<tr><td>%s</td><td>%s</td><td align='right'>Rs%s</td></tr>",
                    dateFormat.format(t.getDate()),
                    t.getDescription(),
                    decimalFormat.format(t.getAmount())
            ));
        }

        history.append("</table></html>");

        JTextPane textPane = new JTextPane();
        textPane.setContentType("text/html");
        textPane.setText(history.toString());
        textPane.setEditable(false);

        JScrollPane scrollPane = new JScrollPane(textPane);
        scrollPane.setPreferredSize(new Dimension(500, 300));

        JOptionPane.showMessageDialog(
                null,
                scrollPane,
                "Transaction History",
                JOptionPane.PLAIN_MESSAGE
        );
    }

    private void updateBalanceDisplay() {
        if (balanceLabel != null) {
            balanceLabel.setText(String.format("Current balance: Rs%s", decimalFormat.format(balance)));
        }
    }

    private void showSuccessDialog(String title, String message) {
        JOptionPane.showMessageDialog(
                null,
                String.format("<html><div style='width:300px;'>%s</div></html>", message),
                title,
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void showErrorDialog(String title, String message) {
        JOptionPane.showMessageDialog(
                null,
                String.format("<html><div style='width:300px;color:red;'>%s</div></html>", message),
                title,
                JOptionPane.ERROR_MESSAGE
        );
    }

    private void showInfoDialog(String title, String message) {
        JOptionPane.showMessageDialog(
                null,
                String.format("<html><div style='width:300px;'>%s</div></html>", message),
                title,
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    protected class Transaction extends DigitalWallet.Transaction {
        public Transaction(double amount, String description) {
            super(amount, description);
        }

        @Override
        public String toString() {
            return String.format("[%s] %s: Rs%s",
                    dateFormat.format(getDate()),
                    getDescription(),
                    decimalFormat.format(getAmount()));
        }
    }
}