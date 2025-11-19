package game;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Main game window containing all UI elements
 */
public class GameFrame extends JFrame {
    private GameEngine gameEngine;
    private GamePanel gamePanel;
    private JPanel controlPanel;
    private JTextArea battleLogArea;
    private JScrollPane logScrollPane;
    
    private JButton attackGunButton;
    private JButton attackKnifeButton;
    private JButton defendButton;
    private JButton healButton;
    private JButton replayButton;
    private JButton leaderboardButton;
    
    private static final Color DARK_BG = new Color(20, 25, 35);
    private static final Color PANEL_BG = new Color(30, 35, 45);
    private static final Color ACCENT_COLOR = new Color(0, 255, 170);
    private static final Color BUTTON_HOVER = new Color(0, 200, 140);
    private static final Color TEXT_COLOR = new Color(220, 220, 220);
    
    private User currentUser;
    private boolean gameOverDialogShown;
    
    public GameFrame(User user) {
        this.currentUser = user;
        this.gameOverDialogShown = false;
        
        setTitle("MiniRoyale - " + user.getUsername());
        setSize(1600, 900);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        
        // Initialize game engine
        gameEngine = new GameEngine(user.getUsername(), user);
        
        // Main layout
        setLayout(new BorderLayout());
        
        // Game panel (center)
        gamePanel = new GamePanel(gameEngine);
        add(gamePanel, BorderLayout.CENTER);
        
        // Control panel (bottom)
        controlPanel = createControlPanel();
        add(controlPanel, BorderLayout.SOUTH);
        
        // Battle log panel (right)
        JPanel logPanel = createBattleLogPanel();
        add(logPanel, BorderLayout.EAST);
        
        // Update timer for UI elements
        Timer uiTimer = new Timer(100, e -> updateUI());
        uiTimer.start();
    }
    
    private JPanel createControlPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 15));
        panel.setBackground(DARK_BG);
        panel.setPreferredSize(new Dimension(1600, 120));
        
        // Attack with Gun button
        attackGunButton = createActionButton("ATTACK (GUN)", new Color(255, 100, 100));
        attackGunButton.addActionListener(e -> {
            if (!gameEngine.isGameOver()) {
                gameEngine.playerAttack(gameEngine.getGun());
                updateBattleLog();
            }
        });
        panel.add(attackGunButton);
        
        // Attack with Knife button
        attackKnifeButton = createActionButton("ATTACK (KNIFE)", new Color(255, 150, 50));
        attackKnifeButton.addActionListener(e -> {
            if (!gameEngine.isGameOver()) {
                gameEngine.playerAttack(gameEngine.getKnife());
                updateBattleLog();
            }
        });
        panel.add(attackKnifeButton);
        
        // Defend button
        defendButton = createActionButton("DEFEND", new Color(100, 150, 255));
        defendButton.addActionListener(e -> {
            if (!gameEngine.isGameOver()) {
                gameEngine.playerDefend();
                updateBattleLog();
            }
        });
        panel.add(defendButton);
        
        // Heal button
        healButton = createActionButton("HEAL", new Color(0, 255, 100));
        healButton.addActionListener(e -> {
            if (!gameEngine.isGameOver()) {
                gameEngine.playerHeal();
                updateBattleLog();
            }
        });
        panel.add(healButton);
        
        // Replay button
        replayButton = createActionButton("REPLAY", new Color(200, 200, 0));
        replayButton.addActionListener(e -> {
            gameEngine.reset();
            updateBattleLog();
            gameOverDialogShown = false;
            replayButton.setEnabled(false);
        });
        replayButton.setEnabled(false);
        panel.add(replayButton);
        
        // Leaderboard button
        leaderboardButton = createActionButton("LEADERBOARD", ACCENT_COLOR);
        leaderboardButton.addActionListener(e -> showLeaderboard());
        panel.add(leaderboardButton);
        
        // Info labels
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setBackground(DARK_BG);
        
        JLabel medkitLabel = new JLabel("Medkits: " + gameEngine.getMedkitsRemaining());
        medkitLabel.setForeground(TEXT_COLOR);
        medkitLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        infoPanel.add(medkitLabel);
        
        JLabel ammoLabel = new JLabel("Gun Ammo: " + gameEngine.getGun().getAmmo());
        ammoLabel.setForeground(TEXT_COLOR);
        ammoLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        infoPanel.add(ammoLabel);
        
        panel.add(infoPanel);
        
        return panel;
    }
    
    private JButton createActionButton(String text, Color color) {
        JButton button = new JButton(text) {
            private boolean hover = false;
            
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                Color btnColor = hover ? color.brighter() : color;
                if (!isEnabled()) {
                    btnColor = new Color(80, 80, 80);
                }
                
                g2d.setColor(btnColor);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                
                // Border
                g2d.setColor(Color.WHITE);
                g2d.setStroke(new BasicStroke(2));
                g2d.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 15, 15);
                
                // Text
                g2d.setColor(isEnabled() ? Color.WHITE : new Color(150, 150, 150));
                g2d.setFont(getFont());
                FontMetrics fm = g2d.getFontMetrics();
                int textX = (getWidth() - fm.stringWidth(getText())) / 2;
                int textY = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2d.drawString(getText(), textX, textY);
            }
        };
        
        button.setPreferredSize(new Dimension(180, 60));
        button.setFont(new Font("Arial Black", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (button.isEnabled()) {
                    button.putClientProperty("hover", true);
                    button.repaint();
                }
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                button.putClientProperty("hover", false);
                button.repaint();
            }
        });
        
        return button;
    }
    
    private JPanel createBattleLogPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        panel.setBackground(PANEL_BG);
        panel.setPreferredSize(new Dimension(320, 900));
        
        // Title
        JLabel titleLabel = new JLabel("BATTLE LOG");
        titleLabel.setFont(new Font("Arial Black", Font.BOLD, 18));
        titleLabel.setForeground(ACCENT_COLOR);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.add(titleLabel, BorderLayout.NORTH);
        
        // Battle log text area
        battleLogArea = new JTextArea();
        battleLogArea.setEditable(false);
        battleLogArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        battleLogArea.setBackground(DARK_BG);
        battleLogArea.setForeground(TEXT_COLOR);
        battleLogArea.setLineWrap(true);
        battleLogArea.setWrapStyleWord(true);
        battleLogArea.setMargin(new Insets(10, 10, 10, 10));
        
        logScrollPane = new JScrollPane(battleLogArea);
        logScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        logScrollPane.setBorder(BorderFactory.createLineBorder(ACCENT_COLOR, 2));
        panel.add(logScrollPane, BorderLayout.CENTER);
        
        updateBattleLog();
        
        return panel;
    }
    
    private void updateBattleLog() {
        StringBuilder logText = new StringBuilder();
        for (String entry : gameEngine.getBattleLog().getAllEntries()) {
            logText.append(entry).append("\n");
        }
        battleLogArea.setText(logText.toString());
        
        // Auto-scroll to bottom
        battleLogArea.setCaretPosition(battleLogArea.getDocument().getLength());
    }
    
    private void updateUI() {
        // Update button states
        boolean playerTurn = gameEngine.isPlayerTurn();
        boolean gameOver = gameEngine.isGameOver();
        
        attackGunButton.setEnabled(playerTurn && !gameOver);
        attackKnifeButton.setEnabled(playerTurn && !gameOver);
        defendButton.setEnabled(playerTurn && !gameOver);
        healButton.setEnabled(playerTurn && !gameOver && gameEngine.getMedkitsRemaining() > 0);
        replayButton.setEnabled(gameOver);
        
        // Update info labels
        Component[] components = controlPanel.getComponents();
        for (Component comp : components) {
            if (comp instanceof JPanel) {
                JPanel infoPanel = (JPanel) comp;
                Component[] labels = infoPanel.getComponents();
                if (labels.length >= 2) {
                    ((JLabel)labels[0]).setText("Medkits: " + gameEngine.getMedkitsRemaining());
                    ((JLabel)labels[1]).setText("Gun Ammo: " + gameEngine.getGun().getAmmo());
                }
            }
        }
        
        // Update battle log
        if (gameEngine.getBattleLog().getEntryCount() > 0) {
            updateBattleLog();
        }
        
        // Show game over dialog only once
        if (gameOver && !gameOverDialogShown) {
            gameOverDialogShown = true;
            showGameOverDialog();
        }
    }
    
    private void showGameOverDialog() {
        SwingUtilities.invokeLater(() -> {
            Player winner = gameEngine.getWinner();
            String message;
            
            if (winner == gameEngine.getHumanPlayer()) {
                message = "🎉 VICTORY! 🎉\n\n" +
                         "You defeated the AI!\n" +
                         "Final Level: " + gameEngine.getHumanPlayer().getLevel() + "\n" +
                         "Total Wins: " + currentUser.getTotalWins() + "\n" +
                         "Win Rate: " + String.format("%.1f%%", currentUser.getWinRate());
            } else {
                message = "💀 DEFEAT 💀\n\n" +
                         "The AI has won this battle.\n" +
                         "Final Level: " + gameEngine.getHumanPlayer().getLevel() + "\n" +
                         "Total Wins: " + currentUser.getTotalWins() + "\n" +
                         "Win Rate: " + String.format("%.1f%%", currentUser.getWinRate());
            }
            
            JOptionPane.showMessageDialog(this, message, "Game Over", 
                JOptionPane.INFORMATION_MESSAGE);
        });
    }
    
    private void showLeaderboard() {
        JDialog leaderboardDialog = new JDialog(this, "Leaderboard", true);
        leaderboardDialog.setSize(600, 500);
        leaderboardDialog.setLocationRelativeTo(this);
        leaderboardDialog.setLayout(new BorderLayout());
        
        // Title
        JLabel titleLabel = new JLabel("TOP PLAYERS");
        titleLabel.setFont(new Font("Arial Black", Font.BOLD, 24));
        titleLabel.setForeground(ACCENT_COLOR);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        titleLabel.setOpaque(true);
        titleLabel.setBackground(DARK_BG);
        leaderboardDialog.add(titleLabel, BorderLayout.NORTH);
        
        // Leaderboard content
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(PANEL_BG);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        gameEngine.getLeaderboard().loadFromFile();
        java.util.List<Leaderboard.LeaderboardEntry> entries = 
            gameEngine.getLeaderboard().getTopEntries(10);
        
        if (entries.isEmpty()) {
            JLabel noDataLabel = new JLabel("No leaderboard data yet!");
            noDataLabel.setForeground(TEXT_COLOR);
            noDataLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
            noDataLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            contentPanel.add(noDataLabel);
        } else {
            for (int i = 0; i < entries.size(); i++) {
                Leaderboard.LeaderboardEntry entry = entries.get(i);
                
                JPanel entryPanel = new JPanel();
                entryPanel.setLayout(new FlowLayout(FlowLayout.LEFT));
                entryPanel.setBackground(i % 2 == 0 ? DARK_BG : PANEL_BG);
                entryPanel.setMaximumSize(new Dimension(550, 40));
                
                String rankText = String.format("#%d  %s", i + 1, entry.getUsername());
                String statsText = String.format("Wins: %d | Games: %d | Level: %d | WR: %.1f%%",
                    entry.getWins(), entry.getGames(), entry.getLevel(), entry.getWinRate());
                
                JLabel rankLabel = new JLabel(rankText);
                rankLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
                rankLabel.setForeground(i < 3 ? ACCENT_COLOR : TEXT_COLOR);
                rankLabel.setPreferredSize(new Dimension(200, 30));
                
                JLabel statsLabel = new JLabel(statsText);
                statsLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                statsLabel.setForeground(TEXT_COLOR);
                
                entryPanel.add(rankLabel);
                entryPanel.add(statsLabel);
                contentPanel.add(entryPanel);
            }
        }
        
        JScrollPane scrollPane = new JScrollPane(contentPanel);
        scrollPane.setBorder(null);
        leaderboardDialog.add(scrollPane, BorderLayout.CENTER);
        
        // Close button
        JButton closeButton = createActionButton("CLOSE", ACCENT_COLOR);
        closeButton.addActionListener(e -> leaderboardDialog.dispose());
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(DARK_BG);
        buttonPanel.add(closeButton);
        leaderboardDialog.add(buttonPanel, BorderLayout.SOUTH);
        
        leaderboardDialog.getContentPane().setBackground(DARK_BG);
        leaderboardDialog.setVisible(true);
    }
    
    @Override
    public void dispose() {
        if (gamePanel != null) {
            gamePanel.stopTimer();
        }
        if (gameEngine != null && gameEngine.getSoundManager() != null) {
            gameEngine.getSoundManager().dispose();
        }
        super.dispose();
    }
}

