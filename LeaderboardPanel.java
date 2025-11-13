import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;

public class LeaderboardPanel extends JPanel {
    private Main mainApp;
    private JTable leaderboard;
    private DefaultTableModel modelTabel;

    public LeaderboardPanel(Main mainApp) {
        this.mainApp = mainApp;
        setLayout(new BorderLayout());
        setBackground(Theme.BACKGROUND);
        initComponents();
    }

    private void initComponents() {
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(Theme.BACKGROUND); 
        topPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("Top 10 Leaderboard", SwingConstants.CENTER);
        titleLabel.setFont(Theme.FONT_TITLE); 
        titleLabel.setForeground(Theme.PRIMARY); 
        topPanel.add(titleLabel, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(Theme.BACKGROUND);
        centerPanel.setBorder(new EmptyBorder(30, 50, 30, 50));

        String[] columnNames = {"Rank", "Username", "WPM", "Akurasi", "Waktu"};
        modelTabel = new DefaultTableModel(columnNames, 0) { 
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        leaderboard = new JTable(modelTabel); 
        leaderboard.setFont(Theme.FONT_BUTTON.deriveFont(Font.PLAIN)); 
        leaderboard.setRowHeight(35);
        leaderboard.setBackground(Theme.BACKGROUND);
        leaderboard.setForeground(Theme.FOREGROUND);
        leaderboard.setSelectionBackground(Theme.PRIMARY);
        leaderboard.setSelectionForeground(Color.BLACK);
        leaderboard.setGridColor(new Color(60, 60, 65));
        leaderboard.setShowGrid(true);

        JTableHeader header = leaderboard.getTableHeader(); 
        header.setFont(Theme.FONT_MEDIUM); 
        header.setBackground(Theme.PRIMARY);
        header.setForeground(Color.BLACK);
        header.setReorderingAllowed(false);

        leaderboard.getColumnModel().getColumn(0).setPreferredWidth(60);
        leaderboard.getColumnModel().getColumn(1).setPreferredWidth(150);
        leaderboard.getColumnModel().getColumn(2).setPreferredWidth(80);
        leaderboard.getColumnModel().getColumn(3).setPreferredWidth(100);
        leaderboard.getColumnModel().getColumn(4).setPreferredWidth(200);

        JScrollPane scrollPane = new JScrollPane(leaderboard); 
        scrollPane.setBackground(Theme.BACKGROUND);
        scrollPane.getViewport().setBackground(Theme.BACKGROUND);
        scrollPane.setBorder(BorderFactory.createLineBorder(Theme.PRIMARY, 2)); 

        centerPanel.add(scrollPane, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel();
        bottomPanel.setBackground(Theme.BACKGROUND);
        bottomPanel.setBorder(new EmptyBorder(20, 0, 30, 0));

        JButton backButton = new JButton("« Kembali ke Menu");
        backButton.setFont(Theme.FONT_BUTTON); 
        backButton.setBackground(Theme.PRIMARY); 
        backButton.setOpaque(true);
        backButton.setContentAreaFilled(true);
        backButton.setForeground(Color.BLACK);
        backButton.setFocusPainted(false);
        backButton.setBorderPainted(false);
        backButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backButton.setPreferredSize(new Dimension(250, 45));
        backButton.addActionListener(e -> mainApp.showPanel("MAIN_MENU"));
        bottomPanel.add(backButton);
        add(bottomPanel, BorderLayout.SOUTH);

        loadLeaderboard();
    }

    private void loadLeaderboard() {
        modelTabel.setRowCount(0); 
        List<Object[]> data = KoneksiDataBase.getLeaderboard();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        int rank = 1;
        for (Object[] row : data) {
            String username = (String) row[0];
            double wpm = (Double) row[1];
            double accuracy = (Double) row[2];
            String timestamp = dateFormat.format(row[3]);

            modelTabel.addRow(new Object[]{ 
                rank++,
                username,
                String.format("%.0f", wpm),
                String.format("%.2f%%", accuracy),
                timestamp
            });
        }

        if (data.isEmpty()) {
            modelTabel.addRow(new Object[]{"-", "Belum ada data", "-", "-", "-"}); 
        }
    }

    public void onPanelShown() {
        loadLeaderboard();
    }
}
