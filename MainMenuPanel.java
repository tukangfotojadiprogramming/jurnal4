import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class MainMenuPanel extends JPanel {
    private JLabel welcomeLabel;

    public MainMenuPanel(Main mainApp) {
        setLayout(new GridBagLayout());
        setBackground(Theme.BACKGROUND);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);

        welcomeLabel = new JLabel("Selamat datang, User");
        welcomeLabel.setFont(Theme.FONT_TITLE);
        welcomeLabel.setForeground(Theme.PRIMARY);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.CENTER;
        add(welcomeLabel, gbc);

        JButton mulaiMainButton = createStyledButton("Mulai Main", Theme.PRIMARY);
        mulaiMainButton.addActionListener(e -> mainApp.showPanel("GAME"));
        gbc.gridy = 1;
        add(mulaiMainButton, gbc);

        JButton leaderboardButton = createStyledButton("Lihat Leaderboard", Theme.PRIMARY);
        leaderboardButton.addActionListener(e -> mainApp.showPanel("LEADERBOARD"));
        gbc.gridy = 2;
        add(leaderboardButton, gbc);

        JButton logoutButton = createStyledButton("Logout", new Color(60, 60, 60));
        logoutButton.setForeground(Color.WHITE);
        logoutButton.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(
                this,
                "Apakah Anda yakin ingin logout?",
                "Konfirmasi Logout",
                JOptionPane.YES_NO_OPTION
            );
            if (confirm == JOptionPane.YES_OPTION) {
                mainApp.logout();
            }
        });
        gbc.gridy = 3;
        add(logoutButton, gbc);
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

    public void setWelcomeMessage(String username) {
        welcomeLabel.setText("Selamat datang, " + username);
    }
}
