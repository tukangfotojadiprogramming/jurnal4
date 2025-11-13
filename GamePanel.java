import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.sound.sampled.*;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.text.*;

public class GamePanel extends JPanel {
    private enum GameEndType { TIMER_UP, PARAGRAPH_COMPLETE, USER_QUIT }

    private Main mainApp;
    private String soal;
    private String[] wordsInSoal;
    private int currentWordIndex;
    private List<Point> wordPosList;
    private Thread gameThread, countdownThread;
    private int timeRemaining, countdownVal;
    private volatile boolean gameThreadRunning, countdownThreadRunning;
    private int totalCharBenar, totalCharKelik;
    private List<String> daftarSoal;
    private JTextPane soalTextPane;
    private JTextField inputField;
    private JLabel timerLabel, wpmLabel, countdownLabel, userLabel;
    private JPanel gamePlayPanel, resultPanel, centerPanelContainer;
    private CardLayout centerCardLayout;
    private JLabel resultTitleLabel, resultWpmLabel, resultAccuracyLabel;
    private Clip backgroundMusic;

    public GamePanel(Main mainApp) {
        this.mainApp = mainApp;
        setupGUI();
        loadSound();
    }

    private void setupGUI() {
        setLayout(new BorderLayout());
        setBackground(Theme.BACKGROUND);
        setBorder(new EmptyBorder(10, 20, 20, 20));

        // === TOP PANEL ===
        JPanel infoPanel = new JPanel(new GridBagLayout());
        infoPanel.setBackground(Theme.BACKGROUND);
        GridBagConstraints gbcInfo = new GridBagConstraints();
        JPanel centerStatsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 0));
        centerStatsPanel.setOpaque(false);

        timerLabel = new JLabel("Waktu: 60s");
        timerLabel.setFont(Theme.FONT_MEDIUM);
        timerLabel.setForeground(Theme.FOREGROUND);
        centerStatsPanel.add(timerLabel);

        wpmLabel = new JLabel("WPM: 0");
        wpmLabel.setFont(Theme.FONT_MEDIUM);
        wpmLabel.setForeground(Theme.FOREGROUND);
        centerStatsPanel.add(wpmLabel);

        userLabel = new JLabel("User: ...");
        userLabel.setFont(Theme.FONT_MEDIUM);
        userLabel.setForeground(Theme.FOREGROUND);
        userLabel.setBorder(new EmptyBorder(0, 0, 0, 20));

        gbcInfo.gridx = 0;
        gbcInfo.gridy = 0;
        gbcInfo.weightx = 1.0;
        gbcInfo.anchor = GridBagConstraints.CENTER;
        infoPanel.add(centerStatsPanel, gbcInfo);

        gbcInfo.gridx = 1;
        gbcInfo.weightx = 0;
        gbcInfo.anchor = GridBagConstraints.EAST;
        infoPanel.add(userLabel, gbcInfo);

        JButton menuButton = new JButton("« Menu");
        menuButton.setFont(Theme.FONT_BUTTON);
        menuButton.setBackground(Theme.PRIMARY);
        menuButton.setForeground(Color.BLACK);
        menuButton.setFocusPainted(false);
        menuButton.setBorderPainted(false);
        menuButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        menuButton.setOpaque(true);
        menuButton.setContentAreaFilled(true);
        menuButton.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        menuButton.addActionListener(e -> {
            if (gameThreadRunning || countdownThreadRunning) {
                int confirm = JOptionPane.showConfirmDialog(
                        this,
                        "Apakah Anda yakin ingin kembali ke menu? Progress akan hilang.",
                        "Konfirmasi",
                        JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    stopGame(GameEndType.USER_QUIT);
                    mainApp.showPanel("MAIN_MENU");
                }
            } else {
                stopGame(GameEndType.USER_QUIT);
                mainApp.showPanel("MAIN_MENU");
            }
        });

        JPanel topWrapperPanel = new JPanel(new BorderLayout());
        topWrapperPanel.setBackground(Theme.BACKGROUND);
        Border yellowLine = BorderFactory.createMatteBorder(0, 0, 2, 0, Theme.PRIMARY);
        Border padding = BorderFactory.createEmptyBorder(10, 10, 10, 10);
        topWrapperPanel.setBorder(BorderFactory.createCompoundBorder(yellowLine, padding));

        topWrapperPanel.add(menuButton, BorderLayout.WEST);
        topWrapperPanel.add(infoPanel, BorderLayout.CENTER);
        add(topWrapperPanel, BorderLayout.NORTH);

        // === CENTER PANEL ===
        gamePlayPanel = new JPanel(new BorderLayout(10, 10));
        gamePlayPanel.setBackground(Theme.BACKGROUND);

        soalTextPane = new JTextPane();
        soalTextPane.setEditable(false);
        soalTextPane.setFont(Theme.FONT_GAME);
        soalTextPane.setBackground(Theme.BACKGROUND);
        soalTextPane.setForeground(Theme.FOREGROUND);
        StyledDocument doc = soalTextPane.getStyledDocument();
        SimpleAttributeSet center = new SimpleAttributeSet();
        StyleConstants.setAlignment(center, StyleConstants.ALIGN_CENTER);
        doc.setParagraphAttributes(0, doc.getLength(), center, false);

        JScrollPane scrollPane = new JScrollPane(soalTextPane);
        scrollPane.setBorder(BorderFactory.createLineBorder(Theme.PRIMARY, 1));
        scrollPane.getViewport().setBackground(Theme.BACKGROUND);
        scrollPane.setPreferredSize(new Dimension(750, 200));
        gamePlayPanel.add(scrollPane, BorderLayout.CENTER);

        inputField = new JTextField();
        inputField.setFont(Theme.FONT_GAME);
        inputField.setHorizontalAlignment(SwingConstants.CENTER);
        inputField.setBackground(new Color(60, 60, 60));
        inputField.setForeground(Theme.FOREGROUND);
        inputField.setCaretColor(Theme.PRIMARY);
        inputField.setBorder(BorderFactory.createLineBorder(Theme.PRIMARY, 1));
        gamePlayPanel.add(inputField, BorderLayout.SOUTH);

        countdownLabel = new JLabel("3");
        countdownLabel.setFont(new Font("Tahoma", Font.BOLD, 150));
        countdownLabel.setForeground(Theme.PRIMARY);
        countdownLabel.setHorizontalAlignment(SwingConstants.CENTER);
        countdownLabel.setVerticalAlignment(SwingConstants.CENTER);

        createResultPanel();

        centerCardLayout = new CardLayout();
        centerPanelContainer = new JPanel(centerCardLayout);
        centerPanelContainer.setBackground(Theme.BACKGROUND);
        centerPanelContainer.add(gamePlayPanel, "Game");
        centerPanelContainer.add(countdownLabel, "Countdown");
        centerPanelContainer.add(resultPanel, "Result");

        JPanel centerWrapper = new JPanel(new GridBagLayout());
        centerWrapper.setBackground(Theme.BACKGROUND);
        centerWrapper.add(centerPanelContainer, new GridBagConstraints());
        add(centerWrapper, BorderLayout.CENTER);

        inputField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                if (gameThreadRunning) updateTyping(e);
            }
        });
    }

    private void createResultPanel() {
        resultPanel = new JPanel(new GridBagLayout());
        resultPanel.setBackground(Theme.BACKGROUND);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.gridwidth = 2;

        resultTitleLabel = new JLabel("Game Selesai!");
        resultTitleLabel.setFont(Theme.FONT_TITLE.deriveFont(40f));
        resultTitleLabel.setForeground(Theme.PRIMARY);
        gbc.gridx = 0;
        gbc.gridy = 0;
        resultPanel.add(resultTitleLabel, gbc);

        resultWpmLabel = new JLabel("WPM: 0");
        resultWpmLabel.setFont(Theme.FONT_MEDIUM);
        resultWpmLabel.setForeground(Theme.FOREGROUND);
        gbc.gridy = 1;
        resultPanel.add(resultWpmLabel, gbc);

        resultAccuracyLabel = new JLabel("Akurasi: 0.00%");
        resultAccuracyLabel.setFont(Theme.FONT_MEDIUM);
        resultAccuracyLabel.setForeground(Theme.FOREGROUND);
        gbc.gridy = 2;
        gbc.insets = new Insets(10, 10, 30, 10);
        resultPanel.add(resultAccuracyLabel, gbc);

        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JButton mainLagiButton = createResultButton("Main Lagi", new Color(60, 60, 60));
        mainLagiButton.addActionListener(e -> onPanelShown());
        gbc.gridx = 1;
        gbc.gridy = 3;
        resultPanel.add(mainLagiButton, gbc);

        JButton kembaliButton = createResultButton("Kembali ke Menu", new Color(60, 60, 60));
        kembaliButton.addActionListener(e -> mainApp.showPanel("MAIN_MENU"));
        gbc.gridx = 1;
        gbc.gridy = 6;
        resultPanel.add(kembaliButton, gbc);
    }

    private JButton createResultButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(Theme.FONT_BUTTON.deriveFont(Font.BOLD, 16f));
        button.setBackground(bgColor);
        button.setForeground(Theme.PRIMARY);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(260, 42));
        button.setContentAreaFilled(true);
        button.setOpaque(true);
        button.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { button.setBackground(bgColor.brighter()); }
            @Override public void mouseExited(MouseEvent e) { button.setBackground(bgColor); }
        });
        return button;
    }

    private void loadSound() {
        try {
            File audioFile = new File("assets/background_music.wav");
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(audioFile);
            backgroundMusic = AudioSystem.getClip();
            backgroundMusic.open(audioStream);
        } catch (Exception e) {
            System.err.println("Gagal memuat file audio:");
            e.printStackTrace();
        }
    }

    public void onPanelShown() {
        userLabel.setText("User: " + mainApp.getCurrentUsername());
        prepareGame();
    }

    private void prepareGame() {
        centerCardLayout.show(centerPanelContainer, "Countdown");
        resetGame();
        prepareNewSoal();
        startCountdown();
    }

    private void prepareNewSoal() {
        daftarSoal = KoneksiDataBase.getSoal();
        if (daftarSoal == null || daftarSoal.isEmpty()) {
            soalTextPane.setText("Gagal memuat soal dari database.");
            return;
        }
        
        Random rand = new Random();
        int randomIndex = rand.nextInt(daftarSoal.size());
        soal = daftarSoal.get(randomIndex);

        wordsInSoal = soal.split("\\s+");
        wordPosList = new ArrayList<>();
        try {
            StyledDocument doc = soalTextPane.getStyledDocument();
            doc.remove(0, doc.getLength());
            int pos = 0;
            for (String word : wordsInSoal) {
                doc.insertString(pos, word + " ", Theme.STYLE_NORMAL);
                wordPosList.add(new Point(pos, pos + word.length()));
                pos += word.length() + 1;
            }
            highlightCurrWord();
        } catch (BadLocationException e) {
            e.printStackTrace();
        }
    }

    private void startCountdown() {
        countdownVal = 3;
        countdownThreadRunning = true;
        countdownThread = new Thread(() -> {
            try {
                while (countdownVal > 0) {
                    SwingUtilities.invokeLater(() -> countdownLabel.setText(String.valueOf(countdownVal)));
                    Thread.sleep(1000);
                    countdownVal--;
                }
                SwingUtilities.invokeLater(() -> countdownLabel.setText("Go!"));
                Thread.sleep(500);
                SwingUtilities.invokeLater(() -> {
                    centerCardLayout.show(centerPanelContainer, "Game");
                    startGame();
                });
            } catch (InterruptedException ignored) {
            } finally {
                countdownThreadRunning = false;
            }
        });
        countdownThread.start();
    }

    private void startGame() {
        timeRemaining = 60;
        gameThreadRunning = true;
        inputField.setEditable(true);
        inputField.requestFocusInWindow();
        if (backgroundMusic != null) backgroundMusic.loop(Clip.LOOP_CONTINUOUSLY);

        gameThread = new Thread(() -> {
            try {
                while (gameThreadRunning && timeRemaining > 0) {
                    Thread.sleep(1000);
                    timeRemaining--;
                    SwingUtilities.invokeLater(() -> {
                        timerLabel.setText("Waktu: " + timeRemaining + "s");
                        updateWPM();
                    });
                }
                if (gameThreadRunning) stopGame(GameEndType.TIMER_UP);
            } catch (InterruptedException ignored) {}
        });
        gameThread.start();
    }

    private void stopGame(GameEndType reason) {
        gameThreadRunning = false;
        if (gameThread != null) gameThread.interrupt();
        if (countdownThreadRunning && countdownThread != null) countdownThread.interrupt();
        if (backgroundMusic != null) {
            backgroundMusic.stop();
            backgroundMusic.setFramePosition(0);
        }
        inputField.setEditable(false);
        if (reason != GameEndType.USER_QUIT) {
            updateWPM();
             
            createResult(reason);
        }
    }


    private void createResult(GameEndType reason) {
        double finalWPM = calculateWPM(60 - timeRemaining);
        double finalAccuracy = (totalCharKelik == 0) ? 0 : ((double) totalCharBenar / totalCharKelik) * 100;
        saveScoreToDB(finalWPM, finalAccuracy);

        String title = (reason == GameEndType.TIMER_UP) ? "Waktu Habis!" : "Game Selesai!";
        resultTitleLabel.setText(title);
        resultWpmLabel.setText(String.format("WPM: %.0f", finalWPM));
        resultAccuracyLabel.setText(String.format("Akurasi: %.2f%%", finalAccuracy));

        centerCardLayout.show(centerPanelContainer, "Result");
    }

    private void resetGame() {
        currentWordIndex = 0;
        totalCharBenar = 0;
        totalCharKelik = 0;
        timeRemaining = 60;
        inputField.setText("");
        inputField.setEditable(false);
        timerLabel.setText("Waktu: 60s");
        wpmLabel.setText("WPM: 0");
    }

    private void updateTyping(KeyEvent e) {
        if (e.getKeyChar() == KeyEvent.VK_SPACE) cekAction();
    }

    private void cekAction() {
        if (currentWordIndex >= wordsInSoal.length) return;
        String typedWord = inputField.getText().trim();
        String targetWord = wordsInSoal[currentWordIndex];
        if (typedWord.isEmpty()) return;

        totalCharKelik += typedWord.length();
        boolean correct = typedWord.equals(targetWord);
        if (correct) {
            totalCharBenar += targetWord.length();
            setStyle(currentWordIndex, true);
        } else {
            setStyle(currentWordIndex, false);
            for (int i = 0; i < Math.min(typedWord.length(), targetWord.length()); i++) {
                if (typedWord.charAt(i) == targetWord.charAt(i)) totalCharBenar++;
            }
        }
        currentWordIndex++;
        inputField.setText("");
        if (currentWordIndex == wordsInSoal.length) stopGame(GameEndType.PARAGRAPH_COMPLETE);
        else highlightCurrWord();
    }

    private void setStyle(int wordIndex, boolean correct) {
        Point p = wordPosList.get(wordIndex);
        soalTextPane.getStyledDocument().setCharacterAttributes(
                p.x, p.y - p.x, correct ? Theme.STYLE_CORRECT : Theme.STYLE_WRONG, true);
    }

    private void highlightCurrWord() {
        if (currentWordIndex >= wordsInSoal.length) return;
        StyledDocument doc = soalTextPane.getStyledDocument();
        if (currentWordIndex > 0) {
            Point prev = wordPosList.get(currentWordIndex - 1);
            SimpleAttributeSet clear = new SimpleAttributeSet(doc.getCharacterElement(prev.x).getAttributes());
            clear.removeAttribute(StyleConstants.Background);
            doc.setCharacterAttributes(prev.x, prev.y - prev.x, clear, true);
        }
        Point p = wordPosList.get(currentWordIndex);
        SimpleAttributeSet highlight = new SimpleAttributeSet(doc.getCharacterElement(p.x).getAttributes());
        StyleConstants.setBackground(highlight, new Color(70, 70, 70));
        doc.setCharacterAttributes(p.x, p.y - p.x, highlight, true);
    }

    private void updateWPM() {
        int timeElapsed = 60 - timeRemaining;
        double wpm = calculateWPM(timeElapsed);
        wpmLabel.setText(String.format("WPM: %.0f", wpm));
    }

    private double calculateWPM(double timeElapsedSeconds) {
        if (timeElapsedSeconds <= 0) return 0;
        double timeMinutes = timeElapsedSeconds / 60.0;
        return (totalCharBenar / 5.0) / timeMinutes;
    }


    private void saveScoreToDB(double wpm, double accuracy) {
        new SwingWorker<Void, Void>() {
            @Override protected Void doInBackground() {
                KoneksiDataBase.saveScore(mainApp.getCurrentUserId(), wpm, accuracy, System.currentTimeMillis());
                return null;
            }
        }.execute();
    }
}