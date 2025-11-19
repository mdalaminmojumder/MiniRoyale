package particles;

import java.awt.*;
import java.util.Random;

/**
 * Particle class for visual effects
 * Used for blood splatter, healing effects, explosions, etc.
 */
public class Particle {
    private double x, y;
    private double velocityX, velocityY;
    private Color color;
    private int life;
    private int maxLife;
    private int size;
    private double gravity;
    private double fade;
    
    public Particle(double x, double y, Color color, int life) {
        Random rand = new Random();
        
        this.x = x;
        this.y = y;
        this.color = color;
        this.life = life;
        this.maxLife = life;
        this.size = rand.nextInt(4) + 2;
        
        // Random velocity - more controlled
        double angle = rand.nextDouble() * Math.PI * 2;
        double speed = rand.nextDouble() * 2 + 0.5;
        this.velocityX = Math.cos(angle) * speed;
        this.velocityY = Math.sin(angle) * speed - 1; // Initial upward bias
        
        this.gravity = 0.15;
        this.fade = 1.0;
    }
    
    public void update() {
        x += velocityX;
        y += velocityY;
        velocityY += gravity;
        
        life--;
        fade = (double) life / maxLife;
        
        // Slow down over time - more realistic
        velocityX *= 0.96;
        
        // Don't slow down vertical velocity as much (gravity effect)
        if (velocityY < 0) {
            velocityY *= 0.98;
        }
    }
    
    public void render(Graphics2D g2d) {
        int alpha = (int)(fade * 255);
        alpha = Math.max(0, Math.min(255, alpha));
        
        Color particleColor = new Color(
            color.getRed(),
            color.getGreen(),
            color.getBlue(),
            alpha
        );
        
        g2d.setColor(particleColor);
        g2d.fillOval((int)x, (int)y, size, size);
    }
    
    public boolean isAlive() {
        return life > 0;
    }
    
    public double getX() {
        return x;
    }
    
    public double getY() {
        return y;
    }
}

