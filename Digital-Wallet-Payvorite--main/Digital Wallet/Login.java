import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.text.MaskFormatter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class Login extends JFrame implements ActionListener {
    private JTextField usernameField;
    private JFormattedTextField passwordField;
    private JButton loginButton;
    private DigitalWalletGUI digitalWalletGUI;

    private static final Color PRIMARY_COLOR = new Color(0, 102, 204);
    private static final Color SECONDARY_COLOR = new Color(240, 240, 240);
    private static final Color ERROR_COLOR = new Color(204, 0, 0);
    private static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 18);
    private static final Font LABEL_FONT = new Font("Segoe UI", Font.PLAIN, 14);

    public Login() {
        initializeUI();
    }

    private void initializeUI() {
        setTitle("Payvorite - Digital Wallet Login");
        setSize(350, 300);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        mainPanel.setBackground(SECONDARY_COLOR);

        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(SECONDARY_COLOR);
        ImageIcon originalIcon = new ImageIcon("payvorite.png");
        Image scaledImage = originalIcon.getImage().getScaledInstance(100, 100, Image.SCALE_SMOOTH);
        JLabel logoLabel = new JLabel(new ImageIcon(scaledImage));
        headerPanel.add(logoLabel);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.weightx = 1;

        JLabel usernameLabel = new JLabel("Phone Number:");
        usernameLabel.setFont(LABEL_FONT);
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(usernameLabel, gbc);

        usernameField = new JTextField("8302141521");
        usernameField.setFont(LABEL_FONT);
        gbc.gridx = 1;
        gbc.gridy = 0;
        formPanel.add(usernameField, gbc);

        JLabel passwordLabel = new JLabel("4-Digit PIN:");
        passwordLabel.setFont(LABEL_FONT);
        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(passwordLabel, gbc);

        try {
            MaskFormatter mpinMask = new MaskFormatter("####");
            mpinMask.setPlaceholderCharacter('•');
            passwordField = new JFormattedTextField(mpinMask);
            passwordField.setFont(LABEL_FONT);
            passwordField.setValue("1234");
        } catch (java.text.ParseException ex) {
            ex.printStackTrace();
            passwordField = new JFormattedTextField();
        }
        gbc.gridx = 1;
        gbc.gridy = 1;
        formPanel.add(passwordField, gbc);

        loginButton = new JButton("LOGIN");
        styleButton(loginButton, PRIMARY_COLOR);
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        formPanel.add(loginButton, gbc);

        loginButton.addActionListener(this);

        mainPanel.add(formPanel, BorderLayout.CENTER);
        add(mainPanel);
    }

    private void styleButton(JButton button, Color bgColor) {
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFont(LABEL_FONT);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    public void displayLoginForm() {
        setVisible(true);
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == loginButton) {
            loginButton.setEnabled(false); // Prevent double clicks
            boolean isAuthenticated = authenticateUser();

            if (isAuthenticated) {
                String otp = generateOTP();
                System.out.println("Generated OTP: " + otp);
                saveOTP(otp);
                showOTPField(otp);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Invalid phone number or PIN",
                        "Login Failed",
                        JOptionPane.ERROR_MESSAGE);
            }
            loginButton.setEnabled(true);
        }
    }

    private boolean authenticateUser() {
        String username = usernameField.getText();
        String password = passwordField.getText();
        return "8302141521".equals(username) && "1234".equals(password);
    }

    private String generateOTP() {
        Random random = new Random();
        return String.format("%06d", random.nextInt(1000000));
    }

    private void saveOTP(String otp) {
        try (FileWriter writer = new FileWriter("otp.txt")) {
            writer.write(otp);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                    "Error saving OTP",
                    "System Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showOTPField(String otp) {
        JDialog otpDialog = new JDialog(this, "OTP Verification", true);
        otpDialog.setSize(350, 250);
        otpDialog.setLocationRelativeTo(this);
        otpDialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        panel.setBackground(SECONDARY_COLOR);

        JLabel messageLabel = new JLabel(
                "<html><center>We've sent a 6-digit OTP to your registered phone number<br>Please enter it below:</center></html>");
        messageLabel.setFont(LABEL_FONT);
        messageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(messageLabel, BorderLayout.NORTH);

        JPanel otpPanel = new JPanel(new GridBagLayout());
        otpPanel.setBackground(Color.WHITE);
        otpPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        JLabel otpLabel = new JLabel("Enter OTP:");
        otpLabel.setFont(LABEL_FONT);
        gbc.gridx = 0;
        gbc.gridy = 0;
        otpPanel.add(otpLabel, gbc);

        JTextField otpField = new JTextField(10);
        otpField.setFont(LABEL_FONT);
        gbc.gridx = 1;
        gbc.gridy = 0;
        otpPanel.add(otpField, gbc);

        JButton verifyButton = new JButton("VERIFY OTP");
        styleButton(verifyButton, PRIMARY_COLOR);
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        otpPanel.add(verifyButton, gbc);

        verifyButton.addActionListener(e -> {
            String enteredOTP = otpField.getText().trim();
            if (enteredOTP.equals(otp)) {
                performSecondFactorAuth(otpDialog);
            } else {
                JOptionPane.showMessageDialog(otpDialog,
                        "Invalid OTP entered",
                        "Verification Failed",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        panel.add(otpPanel, BorderLayout.CENTER);
        otpDialog.add(panel);
        otpDialog.setVisible(true);
    }

    private void performSecondFactorAuth(JDialog parentDialog) {
        Random rand = new Random();
        Set<Integer> numbers = new HashSet<>();
        while (numbers.size() < 3) {
            numbers.add(rand.nextInt(90) + 10);
        }
        List<Integer> options = new ArrayList<>(numbers);
        int correctIndex = rand.nextInt(3);
        int correctNumber = options.get(correctIndex);

        try (FileWriter writer = new FileWriter("authkey.txt")) {
            System.out.println("Two-Factor Number :" + correctNumber);
            writer.write(String.valueOf(correctNumber));
        } catch (IOException ioEx) {
            JOptionPane.showMessageDialog(parentDialog,
                    "Error saving authentication key",
                    "System Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        Object[] selectionValues = options.toArray();
        Object selection = JOptionPane.showInputDialog(parentDialog,
                "Select the correct authentication number:",
                "Second Factor Verification",
                JOptionPane.PLAIN_MESSAGE,
                null,
                selectionValues,
                selectionValues[0]);

        if (selection == null) {
            JOptionPane.showMessageDialog(parentDialog,
                    "Authentication cancelled",
                    "Verification",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        try {
            int stored = Integer.parseInt(Files.readString(Paths.get("authkey.txt")));
            int selected = Integer.parseInt(selection.toString());

            if (selected == stored) {
                JOptionPane.showMessageDialog(parentDialog,
                        "Authentication successful!",
                        "Welcome",
                        JOptionPane.INFORMATION_MESSAGE);

                parentDialog.dispose();
                this.setVisible(false);
                digitalWalletGUI = new DigitalWalletGUI();
                digitalWalletGUI.setVisible(true);
            } else {
                JOptionPane.showMessageDialog(parentDialog,
                        "Authentication failed",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        } catch (IOException ioEx) {
            JOptionPane.showMessageDialog(parentDialog,
                    "Error reading authentication key",
                    "System Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}