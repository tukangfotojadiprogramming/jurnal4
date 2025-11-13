import java.awt.*;
import javax.swing.*;

public class Main extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainPanelContainer;
    
    private LoginPanel loginPanel;
    private MainMenuPanel mainMenuPanel;
    private GamePanel gamePanel;
    private LeaderboardPanel leaderboardPanel;
    
    private int currentUserId = -1;
    private String currentUsername = "";
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            new Main();
        });
    }
    
    public Main() {
        setTitle("Typing Dash - Adu kecepatan jari dalam mengetik!");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 650);
        setLocationRelativeTo(null);
        setResizable(false);
        
        KoneksiDataBase.initialize();
        
        cardLayout = new CardLayout();
        mainPanelContainer = new JPanel(cardLayout);
        
        loginPanel = new LoginPanel(this);
        mainMenuPanel = new MainMenuPanel(this);
        gamePanel = new GamePanel(this);
        leaderboardPanel = new LeaderboardPanel(this);
        
        mainPanelContainer.add(loginPanel, "LOGIN");
        mainPanelContainer.add(mainMenuPanel, "MAIN_MENU");
        mainPanelContainer.add(gamePanel, "GAME");
        mainPanelContainer.add(leaderboardPanel, "LEADERBOARD");
        
        add(mainPanelContainer);
        
        showPanel("LOGIN");
        
        setVisible(true);
    }
    
    public void showPanel(String panelName) {
        cardLayout.show(mainPanelContainer, panelName);
        
        if (panelName.equals("GAME")) {
            gamePanel.onPanelShown();
        } else if (panelName.equals("LEADERBOARD")) {
            leaderboardPanel.onPanelShown();
        }
    }
    
    public boolean onLoginSuccess(int userId, String username) {
        this.currentUserId = userId;
        this.currentUsername = username;
        mainMenuPanel.setWelcomeMessage(username);
        showPanel("MAIN_MENU");
        return true;
    }
    
    public void logout() {
        currentUserId = -1;
        currentUsername = "";
        showPanel("LOGIN");
    }
    
    public int getCurrentUserId() {
        return currentUserId;
    }
    
    public String getCurrentUsername() {
        return currentUsername;
    }
    
}