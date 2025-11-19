package game;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

/**
 * COMPLETE WORKING GAME - Based on proven ControlTest physics
 * Full MiniRoyale with grounded characters, combat, and AI
 */
public class FullGame extends JPanel implements ActionListener, KeyListener {
    
    // Players
    private GamePlayer humanPlayer;
    private GamePlayer aiPlayer;
    
    // Game state
    private boolean gameOver = false;
    private String winner = "";
    private int medkitsRemaining = 3;
    
    // Visual effects
    private List<BloodEffect> bloodEffects;
    private List<BulletEffect> bullets;
    
    // Battle log
    private List<String> battleLog;
    private static final int MAX_LOG_LINES = 8;
    
    // Timer
    private Timer timer;
    private int aiActionCooldown = 0;
    
    public FullGame() {
        // Initialize players
        humanPlayer = new GamePlayer("Player", 200, 500, true);
        aiPlayer = new GamePlayer("AI", 1000, 500, false);
        
        // Initialize lists
        bloodEffects = new ArrayList<>();
        bullets = new ArrayList<>();
        battleLog = new ArrayList<>();
        
        // Setup
        timer = new Timer(16, this); // 60 FPS
        timer.start();
        addKeyListener(this);
        setFocusable(true);
        setBackground(new Color(135, 206, 250));
        
        addLog("=== GAME START ===");
        addLog("Player vs AI - Fight!");
    }
    
    @Override
    public void actionPerformed(ActionEvent e) {
        if (gameOver) return;
        
        // Update human player
        humanPlayer.update();
        
        // Update AI player
        aiPlayer.update();
        updateAI();
        
        // Update effects
        updateEffects();
        
        // Check game over
        checkGameOver();
        
        repaint();
    }
    
    private void updateAI() {
        if (aiActionCooldown > 0) {
            aiActionCooldown--;
            return;
        }
        
        // AI decision making
        int distance = Math.abs(aiPlayer.x - humanPlayer.x);
        
        // Move toward player if far
        if (distance > 250) {
            if (aiPlayer.x < humanPlayer.x) {
                aiPlayer.moveRight();
            } else {
                aiPlayer.moveLeft();
            }
        } else if (distance < 150) {
            // Move away if too close
            if (aiPlayer.x < humanPlayer.x) {
                aiPlayer.moveLeft();
            } else {
                aiPlayer.moveRight();
            }
        }
        
        // AI shooting
        if (Math.random() < 0.02 && distance < 600) {
            aiShoot();
            aiActionCooldown = 60;
        }
        
        // AI jump randomly
        if (Math.random() < 0.01 && aiPlayer.onGround) {
            aiPlayer.jump();
        }
    }
    
    private void aiShoot() {
        if (aiPlayer.currentWeapon.equals("Knife") && Math.abs(aiPlayer.x - humanPlayer.x) > 100) {
            return; // Don't use knife from far
        }
        
        int damage = aiPlayer.currentWeapon.equals("Gun") ? 35 : 25;
        humanPlayer.health -= damage;
        
        // Create bullet effect
        bullets.add(new BulletEffect(aiPlayer.x, aiPlayer.y - 30, humanPlayer.x, humanPlayer.y - 30));
        
        // Create blood effect
        for (int i = 0; i < 15; i++) {
            bloodEffects.add(new BloodEffect(humanPlayer.x, humanPlayer.y - 30));
        }
        
        addLog("AI hits Player for " + damage + " damage!");
    }
    
    private void updateEffects() {
        // Update blood
        for (int i = bloodEffects.size() - 1; i >= 0; i--) {
            BloodEffect blood = bloodEffects.get(i);
            blood.update();
            if (blood.life <= 0) {
                bloodEffects.remove(i);
            }
        }
        
        // Update bullets
        for (int i = bullets.size() - 1; i >= 0; i--) {
            BulletEffect bullet = bullets.get(i);
            bullet.update();
            if (!bullet.active) {
                bullets.remove(i);
            }
        }
    }
    
    private void checkGameOver() {
        if (humanPlayer.health <= 0) {
            gameOver = true;
            winner = "AI WINS!";
            addLog("=== AI VICTORY ===");
        } else if (aiPlayer.health <= 0) {
            gameOver = true;
            winner = "PLAYER WINS!";
            addLog("=== PLAYER VICTORY ===");
        }
    }
    
    private void addLog(String message) {
        battleLog.add(message);
        if (battleLog.size() > MAX_LOG_LINES) {
            battleLog.remove(0);
        }
    }
    
    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Draw background
        drawBackground(g2d);
        
        // Draw effects
        for (BulletEffect bullet : bullets) {
            bullet.draw(g2d);
        }
        for (BloodEffect blood : bloodEffects) {
            blood.draw(g2d);
        }
        
        // Draw players
        humanPlayer.draw(g2d);
        aiPlayer.draw(g2d);
        
        // Draw UI
        drawUI(g2d);
        
        // Draw game over
        if (gameOver) {
            drawGameOver(g2d);
        }
    }
    
    private void drawBackground(Graphics2D g2d) {
        // Ground line
        g2d.setColor(Color.BLACK);
        g2d.setStroke(new BasicStroke(3));
        g2d.drawLine(0, 500, getWidth(), 500);
        
        // Grass
        g2d.setColor(new Color(34, 139, 34));
        g2d.fillRect(0, 500, getWidth(), 220);
        
        // Dirt
        g2d.setColor(new Color(101, 67, 33));
        g2d.fillRect(0, 600, getWidth(), 120);
    }
    
    private void drawUI(Graphics2D g2d) {
        // Health bars
        drawHealthBar(g2d, humanPlayer, 50, 30);
        drawHealthBar(g2d, aiPlayer, getWidth() - 350, 30);
        
        // Weapon display
        g2d.setFont(new Font("Arial", Font.BOLD, 14));
        g2d.setColor(Color.YELLOW);
        g2d.drawString("Weapon: " + humanPlayer.currentWeapon, 50, 80);
        g2d.drawString("Medkits: " + medkitsRemaining, 50, 100);
        
        // Battle log
        g2d.setColor(new Color(0, 0, 0, 180));
        g2d.fillRect(getWidth() - 320, 100, 300, 250);
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Courier", Font.PLAIN, 12));
        int logY = 120;
        for (String line : battleLog) {
            g2d.drawString(line, getWidth() - 310, logY);
            logY += 20;
        }
        
        // Controls
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 12));
        g2d.drawString("W:Jump A:Back D:Forward F:Run Z:Crouch", 20, getHeight() - 60);
        g2d.drawString("SPACE:Shoot G:Switch H:Heal R:Restart", 20, getHeight() - 40);
    }
    
    private void drawHealthBar(Graphics2D g2d, GamePlayer player, int x, int y) {
        // Background
        g2d.setColor(new Color(40, 40, 40));
        g2d.fillRoundRect(x, y, 300, 30, 10, 10);
        
        // Health fill
        double healthPercent = (double) player.health / player.maxHealth;
        int fillWidth = (int) (300 * healthPercent);
        
        Color healthColor = healthPercent > 0.6 ? new Color(0, 255, 100) :
                           healthPercent > 0.3 ? new Color(255, 200, 0) :
                           new Color(255, 50, 50);
        
        g2d.setColor(healthColor);
        g2d.fillRoundRect(x, y, fillWidth, 30, 10, 10);
        
        // Border
        g2d.setColor(Color.WHITE);
        g2d.setStroke(new BasicStroke(2));
        g2d.drawRoundRect(x, y, 300, 30, 10, 10);
        
        // Text
        g2d.setFont(new Font("Arial", Font.BOLD, 14));
        String text = player.name + ": " + player.health + "/" + player.maxHealth;
        g2d.drawString(text, x + 10, y + 20);
    }
    
    private void drawGameOver(Graphics2D g2d) {
        g2d.setColor(new Color(0, 0, 0, 200));
        g2d.fillRect(0, 0, getWidth(), getHeight());
        
        g2d.setColor(Color.YELLOW);
        g2d.setFont(new Font("Arial", Font.BOLD, 72));
        FontMetrics fm = g2d.getFontMetrics();
        int textWidth = fm.stringWidth(winner);
        g2d.drawString(winner, (getWidth() - textWidth) / 2, getHeight() / 2);
        
        g2d.setFont(new Font("Arial", Font.BOLD, 24));
        String restart = "Press R to Restart";
        textWidth = g2d.getFontMetrics().stringWidth(restart);
        g2d.drawString(restart, (getWidth() - textWidth) / 2, getHeight() / 2 + 60);
    }
    
    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();
        
        if (gameOver) {
            if (key == KeyEvent.VK_R) {
                restart();
            }
            return;
        }
        
        // Movement
        if (key == KeyEvent.VK_W) humanPlayer.jump();
        if (key == KeyEvent.VK_A) humanPlayer.movingLeft = true;
        if (key == KeyEvent.VK_D) humanPlayer.movingRight = true;
        if (key == KeyEvent.VK_F) humanPlayer.running = true;
        if (key == KeyEvent.VK_Z) humanPlayer.crouching = true;
        
        // Actions
        if (key == KeyEvent.VK_SPACE) {
            playerShoot();
        }
        
        if (key == KeyEvent.VK_G) {
            humanPlayer.switchWeapon();
            addLog("Switched to " + humanPlayer.currentWeapon);
        }
        
        if (key == KeyEvent.VK_H && medkitsRemaining > 0) {
            medkitsRemaining--;
            humanPlayer.health = Math.min(humanPlayer.health + 40, humanPlayer.maxHealth);
            addLog("Player healed! +" + 40 + " HP");
        }
    }
    
    @Override
    public void keyReleased(KeyEvent e) {
        int key = e.getKeyCode();
        
        if (key == KeyEvent.VK_A) humanPlayer.movingLeft = false;
        if (key == KeyEvent.VK_D) humanPlayer.movingRight = false;
        if (key == KeyEvent.VK_F) humanPlayer.running = false;
        if (key == KeyEvent.VK_Z) humanPlayer.crouching = false;
    }
    
    @Override
    public void keyTyped(KeyEvent e) {}
    
    private void playerShoot() {
        if (humanPlayer.currentWeapon.equals("Knife") && Math.abs(humanPlayer.x - aiPlayer.x) > 100) {
            addLog("Too far for knife!");
            return;
        }
        
        int damage = humanPlayer.currentWeapon.equals("Gun") ? 35 : 25;
        aiPlayer.health -= damage;
        
        bullets.add(new BulletEffect(humanPlayer.x, humanPlayer.y - 30, aiPlayer.x, aiPlayer.y - 30));
        
        for (int i = 0; i < 15; i++) {
            bloodEffects.add(new BloodEffect(aiPlayer.x, aiPlayer.y - 30));
        }
        
        addLog("Player hits AI for " + damage + " damage!");
    }
    
    private void restart() {
        humanPlayer = new GamePlayer("Player", 200, 500, true);
        aiPlayer = new GamePlayer("AI", 1000, 500, false);
        gameOver = false;
        winner = "";
        medkitsRemaining = 3;
        bloodEffects.clear();
        bullets.clear();
        battleLog.clear();
        addLog("=== GAME RESTART ===");
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("MiniRoyale - Full Game");
            FullGame game = new FullGame();
            frame.add(game);
            frame.setSize(1280, 720);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
            game.requestFocus();
            
            System.out.println("=== MINIROYALE STARTED ===");
            System.out.println("Controls:");
            System.out.println("W = Jump | A = Back | D = Forward");
            System.out.println("F = Run | Z = Crouch");
            System.out.println("SPACE = Shoot | G = Switch Weapon");
            System.out.println("H = Heal | R = Restart");
        });
    }
}

// ===== GAME PLAYER CLASS =====
class GamePlayer {
    String name;
    int x, y;
    double velocityX, velocityY;
    int health, maxHealth;
    boolean onGround;
    boolean isHuman;
    String currentWeapon;
    
    // Movement states
    boolean movingLeft, movingRight, running, crouching;
    
    // Constants
    static final double GRAVITY = 0.8;
    static final int GROUND_Y = 500;
    static final double WALK_SPEED = 4.0;
    static final double RUN_SPEED = 7.0;
    static final double CROUCH_SPEED = 2.0;
    static final double JUMP_POWER = -16.0;
    
    public GamePlayer(String name, int x, int y, boolean isHuman) {
        this.name = name;
        this.x = x;
        this.y = y;
        this.isHuman = isHuman;
        this.health = 100;
        this.maxHealth = 100;
        this.currentWeapon = "Knife";
        this.velocityX = 0;
        this.velocityY = 0;
        this.onGround = true;
    }
    
    public void update() {
        // Determine speed
        double speed = WALK_SPEED;
        if (running) speed = RUN_SPEED;
        if (crouching) speed = CROUCH_SPEED;
        
        // Horizontal movement
        if (movingLeft) {
            velocityX = -speed;
        } else if (movingRight) {
            velocityX = speed;
        } else {
            velocityX = 0;
        }
        
        // Apply gravity
        if (!onGround) {
            velocityY += GRAVITY;
            if (velocityY > 20) velocityY = 20;
        }
        
        // Update Y position
        y += (int)velocityY;
        
        // Ground collision
        if (y >= GROUND_Y) {
            y = GROUND_Y;
            velocityY = 0;
            onGround = true;
        } else {
            onGround = false;
        }
        
        // Update X position
        x += (int)velocityX;
        if (x < 50) x = 50;
        if (x > 1200) x = 1200;
    }
    
    public void jump() {
        if (onGround) {
            velocityY = JUMP_POWER;
            onGround = false;
        }
    }
    
    public void moveLeft() {
        movingLeft = true;
        movingRight = false;
    }
    
    public void moveRight() {
        movingRight = true;
        movingLeft = false;
    }
    
    public void switchWeapon() {
        currentWeapon = currentWeapon.equals("Knife") ? "Gun" : "Knife";
    }
    
    public void draw(Graphics2D g2d) {
        // Draw stick figure
        g2d.setColor(isHuman ? new Color(255, 100, 100) : new Color(100, 100, 255));
        g2d.setStroke(new BasicStroke(6));
        
        int height = crouching ? 40 : 60;
        int headY = y - height - 30;
        
        // Head
        g2d.fillOval(x - 20, headY, 40, 40);
        
        // Body
        g2d.drawLine(x, headY + 40, x, y - 10);
        
        // Arms
        if (movingLeft || movingRight) {
            g2d.drawLine(x, headY + 50, x - 30, headY + 60);
            g2d.drawLine(x, headY + 50, x + 30, headY + 40);
        } else {
            g2d.drawLine(x, headY + 50, x - 25, headY + 70);
            g2d.drawLine(x, headY + 50, x + 25, headY + 70);
        }
        
        // Legs
        if (crouching) {
            g2d.drawLine(x, y - 10, x - 20, y + 10);
            g2d.drawLine(x, y - 10, x + 20, y + 10);
        } else {
            g2d.drawLine(x, y - 10, x - 15, y + 35);
            g2d.drawLine(x, y - 10, x + 15, y + 35);
        }
        
        // Weapon label
        g2d.setFont(new Font("Arial", Font.BOLD, 12));
        g2d.setColor(Color.YELLOW);
        g2d.drawString(currentWeapon, x - 20, headY - 5);
    }
}

// ===== BLOOD EFFECT CLASS =====
class BloodEffect {
    double x, y, vx, vy;
    int life;
    
    public BloodEffect(int startX, int startY) {
        this.x = startX;
        this.y = startY;
        this.vx = (Math.random() - 0.5) * 4;
        this.vy = (Math.random() - 0.5) * 4 - 2;
        this.life = 30;
    }
    
    public void update() {
        x += vx;
        y += vy;
        vy += 0.3; // Gravity
        life--;
    }
    
    public void draw(Graphics2D g2d) {
        int alpha = (int)(life * 8.5);
        g2d.setColor(new Color(200, 0, 0, Math.min(alpha, 255)));
        g2d.fillOval((int)x, (int)y, 6, 6);
    }
}

// ===== BULLET EFFECT CLASS =====
class BulletEffect {
    double x, y, targetX, targetY, vx, vy;
    boolean active;
    
    public BulletEffect(int startX, int startY, int targetX, int targetY) {
        this.x = startX;
        this.y = startY;
        this.targetX = targetX;
        this.targetY = targetY;
        this.active = true;
        
        double dx = targetX - startX;
        double dy = targetY - startY;
        double dist = Math.sqrt(dx * dx + dy * dy);
        if (dist < 1) dist = 1;
        
        double speed = 20;
        this.vx = (dx / dist) * speed;
        this.vy = (dy / dist) * speed;
    }
    
    public void update() {
        x += vx;
        y += vy;
        
        double dx = targetX - x;
        double dy = targetY - y;
        if (Math.sqrt(dx * dx + dy * dy) < 30) {
            active = false;
        }
    }
    
    public void draw(Graphics2D g2d) {
        g2d.setColor(new Color(255, 200, 0));
        g2d.fillOval((int)x - 5, (int)y - 5, 10, 10);
    }
}

