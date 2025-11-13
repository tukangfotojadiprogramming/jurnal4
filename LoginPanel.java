import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class LoginPanel extends JPanel {
    private Main mainApp;
    private JTextField usnField;
    private JPasswordField passField;

    public LoginPanel(Main mainApp) {
        this.mainApp = mainApp;
        setLayout(new GridBagLayout());
        setBackground(Theme.BACKGROUND);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        JLabel titleLabel = new JLabel("Welcome to Typing Dash");
        titleLabel.setFont(Theme.FONT_TITLE);
        titleLabel.setForeground(Theme.PRIMARY);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        add(titleLabel, gbc);

        JLabel userLabel = new JLabel("Username:");
        userLabel.setFont(Theme.FONT_BUTTON.deriveFont(Font.PLAIN));
        userLabel.setForeground(Theme.FOREGROUND);
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.WEST;
        add(userLabel, gbc);

        usnField = new JTextField(20);
        usnField.setFont(Theme.FONT_BUTTON.deriveFont(Font.PLAIN));
        usnField.setBackground(new Color(60, 60, 60));
        usnField.setForeground(Theme.FOREGROUND);
        usnField.setCaretColor(Theme.PRIMARY);
        usnField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.PRIMARY, 1),
            new EmptyBorder(5, 10, 5, 10)
        ));
        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        add(usnField, gbc);

        JLabel passLabel = new JLabel("Password:");
        passLabel.setFont(Theme.FONT_BUTTON.deriveFont(Font.PLAIN));
        passLabel.setForeground(Theme.FOREGROUND);
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.NONE;
        add(passLabel, gbc);

        passField = new JPasswordField(20);
        passField.setFont(Theme.FONT_BUTTON.deriveFont(Font.PLAIN));
        passField.setBackground(new Color(60, 60, 60));
        passField.setForeground(Theme.FOREGROUND);
        passField.setCaretColor(Theme.PRIMARY);
        passField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.PRIMARY, 1),
            new EmptyBorder(5, 10, 5, 10)
        ));
        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        add(passField, gbc);

        JButton loginButton = createStyledButton("Login", Theme.PRIMARY);
        loginButton.addActionListener(e -> processLogin());
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        add(loginButton, gbc);

        JButton registerButton = createStyledButton("Register", Theme.PRIMARY);
        registerButton.addActionListener(e -> processRegister());
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        add(registerButton, gbc);

        KeyAdapter enterListener = new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    processLogin();
                }
            }
        };
        usnField.addKeyListener(enterListener);
        passField.addKeyListener(enterListener);
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(Theme.FONT_BUTTON.deriveFont(20f));
        button.setBackground(bgColor);
        button.setForeground(Color.BLACK);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(300, 45));
        button.setContentAreaFilled(true);
        button.setOpaque(true);
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(bgColor.brighter());
            }
            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(bgColor);
            }
        });
        return button;
    }

    private void processLogin() {
        String username = usnField.getText().trim();
        String password = new String(passField.getPassword());
        if (username.isEmpty() || password.isEmpty()) {
            showMessage("Username atau password salah.", "Login gagal!", JOptionPane.ERROR_MESSAGE);
            return;
        }
        int userId = KoneksiDataBase.loginUser(username, password);
        if (userId != -1) {
            showMessage("Login berhasil!", "Message", JOptionPane.INFORMATION_MESSAGE);
            mainApp.onLoginSuccess(userId, username);
            resetField();
        } else {
            showMessage("Username atau password salah.", "Login gagal!", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void processRegister() {
        String username = usnField.getText().trim();
        String password = new String(passField.getPassword());
        if (username.isEmpty() || password.isEmpty()) {
            showMessage("Username dan password tidak boleh kosong!", "Registrasi gagal!", JOptionPane.ERROR_MESSAGE);
            return;
        }
        boolean success = KoneksiDataBase.registerUser(username, password);
        if (success) {
            showMessage("Registrasi berhasil! Silakan login.", "Message", JOptionPane.INFORMATION_MESSAGE);
            resetField();
        } else {
            showMessage("Registrasi gagal! Username mungkin sudah digunakan.", "Registrasi gagal!", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showMessage(String message, String title, int messageType) {
        JOptionPane.showMessageDialog(this, message, title, messageType);
    }

    public void resetField() {
        usnField.setText("");
        passField.setText("");
    }
}
