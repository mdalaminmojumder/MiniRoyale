import java.awt.Graphics2D;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

/**
 * CrouchAnimator - Handles smooth transitions between standing and crouching states
 * with 8-frame animation using easing functions.
 */
public class CrouchAnimator {
    private static final int TOTAL_FRAMES = 8;
    private static final int FRAME_DURATION_MS = 50; // 50ms per frame = 400ms total
    private long lastUpdateTime;
    private int currentFrame;
    private boolean isCrouching;
    private boolean isAnimating;
    private double progress; // 0.0 to 1.0
    private int x, y; // Position for particle effects
    
    // Dust particles for transition effects
    private List<DustParticle> dustParticles;
    
    // Defense bonus
    private static final double DEFENSE_BONUS = 0.15; // +15% defense
    private static final double SPEED_MULTIPLIER = 0.5; // 50% speed when crouched
    
    public CrouchAnimator() {
        this.currentFrame = 0;
        this.isCrouching = false;
        this.isAnimating = false;
        this.progress = 0.0;
        this.x = 0;
        this.y = 0;
        this.dustParticles = new ArrayList<>();
        this.lastUpdateTime = System.currentTimeMillis();
    }
    
    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }
    
    public int getX() { return x; }
    public int getY() { return y; }
    
    public void startCrouch() {
        if (!isCrouching && !isAnimating) {
            isCrouching = true;
            isAnimating = true;
            currentFrame = 0;
            lastUpdateTime = System.currentTimeMillis();
            addDustParticles();
        }
    }
    
    public void startStand() {
        if (isCrouching && !isAnimating) {
            isCrouching = false;
            isAnimating = true;
            currentFrame = TOTAL_FRAMES - 1;
            lastUpdateTime = System.currentTimeMillis();
            addDustParticles();
        }
    }
    
    public void toggle() {
        if (isCrouching) {
            startStand();
        } else {
            startCrouch();
        }
    }
    
    public void update() {
        // Update dust particles
        updateDustParticles();
        
        // Skip if not animating
        if (!isAnimating) return;
        
        long currentTime = System.currentTimeMillis();
        long elapsed = currentTime - lastUpdateTime;
        
        // Check if it's time to advance to the next frame
        if (elapsed >= FRAME_DURATION_MS) {
            if (isCrouching) {
                currentFrame++;
                if (currentFrame >= TOTAL_FRAMES) {
                    currentFrame = TOTAL_FRAMES - 1;
                    isAnimating = false;
                }
            } else {
                currentFrame--;
                if (currentFrame < 0) {
                    currentFrame = 0;
                    isAnimating = false;
                }
            }
            
            // Update progress (0.0 to 1.0)
            progress = (double)currentFrame / (TOTAL_FRAMES - 1);
            lastUpdateTime = currentTime;
        }
    }
    
    public double getProgress() {
        return easeInOutQuad(progress);
    }
    
    public boolean isCrouching() {
        return isCrouching;
    }
    
    public boolean isAnimating() {
        return isAnimating;
    }
    
    public double getDefenseBonus() {
        return isCrouching ? DEFENSE_BONUS : 0.0;
    }
    
    public double getSpeedMultiplier() {
        return isCrouching ? SPEED_MULTIPLIER : 1.0;
    }
    
    public void drawCrouchIndicator(Graphics2D g2d, int x, int y) {
        if (isCrouching) {
            String text = "CROUCHED +15% DEF";
            g2d.setColor(new Color(0, 0, 0, 200));
            g2d.fillRoundRect(x - 5, y - 20, 150, 25, 10, 10);
            
            g2d.setColor(Color.WHITE);
            g2d.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 14));
            g2d.drawString(text, x, y);
        }
    }
    
    public void draw(Graphics2D g2d, int x, int y) {
        // Draw dust particles
        drawDustParticles(g2d);
    }
    
    private void addDustParticles() {
        for (int i = 0; i < 10; i++) {
            dustParticles.add(new DustParticle(x, y));
        }
    }
    
    private void updateDustParticles() {
        dustParticles.removeIf(particle -> !particle.update());
    }
    
    private void drawDustParticles(Graphics2D g2d) {
        for (DustParticle particle : dustParticles) {
            particle.draw(g2d);
        }
    }
    
    private double easeInOutQuad(double t) {
        return t < 0.5 ? 2 * t * t : 1 - Math.pow(-2 * t + 2, 2) / 2;
    }
    
    // Dust particle for transition effects
    private static class DustParticle {
        private double x, y;
        private double vx, vy;
        private int life;
        private int size;
        private Color color;
        
        public DustParticle(int startX, int startY) {
            this.x = startX + (Math.random() - 0.5) * 20;
            this.y = startY + 10 + Math.random() * 10;
            this.vx = (Math.random() - 0.5) * 2;
            this.vy = -1 - Math.random() * 2;
            this.life = 30 + (int)(Math.random() * 20);
            this.size = 2 + (int)(Math.random() * 4);
            this.color = new Color(200, 200, 200, 200);
        }
        
        public boolean update() {
            x += vx;
            y += vy;
            vy += 0.05; // Gravity
            vx *= 0.98; // Air resistance
            
            return --life > 0;
        }
        
        public void draw(Graphics2D g2d) {
            int alpha = (int)(255 * (life / 30.0));
            g2d.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha));
            g2d.fillOval((int)x, (int)y, size, size);
        }
    }
}
