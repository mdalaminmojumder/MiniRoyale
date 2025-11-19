package entities;

import java.awt.Graphics2D;
import java.awt.Color;
import java.awt.BasicStroke;
import java.awt.Font;
import java.awt.FontMetrics;

/**
 * PowerUp - Fun collectible power-ups that give temporary bonuses
 * Types: SPEED, DAMAGE, HEALTH, SHIELD
 */
public class PowerUp extends GameObject {
    public enum Type {
        SPEED,      // Increases movement speed
        DAMAGE,     // Increases damage dealt
        HEALTH,     // Restores health
        SHIELD      // Temporary invincibility
    }
    
    private Type type;
    private boolean collected;
    private int animFrame;
    private float rotation;
    
    public PowerUp(int x, int y, Type type) {
        super(x, y, 35, 35);
        this.type = type;
        this.collected = false;
        this.animFrame = 0;
        this.rotation = 0;
    }
    
    @Override
    public void update() {
        if (!collected) {
            animFrame++;
            rotation += 0.05f;
        }
    }
    
    public boolean checkCollision(int playerX, int playerY, int playerWidth, int playerHeight) {
        if (collected) return false;
        
        return playerX < x + width &&
               playerX + playerWidth > x &&
               playerY < y + height &&
               playerY + playerHeight > y;
    }
    
    public Type collect() {
        if (collected) return null;
        collected = true;
        return type;
    }
    
    public boolean isCollected() {
        return collected;
    }
    
    public Type getType() {
        return type;
    }
    
    @Override
    public void draw(Graphics2D g2d) {
        if (collected) return;
        
        // Pulsing glow effect
        double pulse = 1.0 + Math.sin(animFrame * 0.15) * 0.2;
        int glowSize = (int)(width * pulse);
        int glowOffset = (glowSize - width) / 2;
        
        // Get color based on type
        Color mainColor, glowColor;
        String symbol;
        switch (type) {
            case SPEED:
                mainColor = new Color(100, 200, 255); // Light blue
                glowColor = new Color(100, 200, 255, 100);
                symbol = "⚡";
                break;
            case DAMAGE:
                mainColor = new Color(255, 100, 100); // Red
                glowColor = new Color(255, 100, 100, 100);
                symbol = "⚔";
                break;
            case HEALTH:
                mainColor = new Color(100, 255, 100); // Green
                glowColor = new Color(100, 255, 100, 100);
                symbol = "❤";
                break;
            case SHIELD:
                mainColor = new Color(255, 200, 100); // Gold
                glowColor = new Color(255, 200, 100, 100);
                symbol = "🛡";
                break;
            default:
                mainColor = Color.WHITE;
                glowColor = new Color(255, 255, 255, 100);
                symbol = "?";
        }
        
        // Outer glow
        g2d.setColor(glowColor);
        g2d.fillOval(x - glowOffset, y - glowOffset, glowSize, glowSize);
        
        // Rotating background circle
        g2d.setColor(new Color(mainColor.getRed(), mainColor.getGreen(), mainColor.getBlue(), 200));
        g2d.fillOval(x, y, width, height);
        
        // Border
        g2d.setColor(mainColor);
        g2d.setStroke(new BasicStroke(2.5f));
        g2d.drawOval(x, y, width, height);
        
        // Symbol/icon
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Segoe UI Emoji", Font.BOLD, 20));
        FontMetrics fm = g2d.getFontMetrics();
        int symbolWidth = fm.stringWidth(symbol);
        g2d.drawString(symbol, x + (width - symbolWidth) / 2, y + height - 8);
        
        // Sparkle effect
        if (animFrame % 10 < 5) {
            g2d.setColor(new Color(255, 255, 255, 200));
            g2d.fillOval(x + 5, y + 5, 4, 4);
            g2d.fillOval(x + width - 9, y + 5, 4, 4);
            g2d.fillOval(x + 5, y + height - 9, 4, 4);
            g2d.fillOval(x + width - 9, y + height - 9, 4, 4);
        }
    }
}

