package particles;

import java.awt.*;

/**
 * Projectile class for animated bullets and thrown weapons
 */
public class Projectile {
    private double x, y;
    private double targetX, targetY;
    private double velocityX, velocityY;
    private String type; // "BULLET" or "SLASH"
    private boolean active;
    private double rotation;
    private int trailLength;
    
    public Projectile(double startX, double startY, double targetX, double targetY, String type) {
        this.x = startX;
        this.y = startY;
        this.targetX = targetX;
        this.targetY = targetY;
        this.type = type;
        this.active = true;
        this.rotation = 0;
        this.trailLength = 5;
        
        // Calculate velocity - more stable
        double dx = targetX - startX;
        double dy = targetY - startY;
        double distance = Math.sqrt(dx * dx + dy * dy);
        
        // Prevent division by zero
        if (distance < 1) distance = 1;
        
        double speed = type.equals("BULLET") ? 18 : 14;
        velocityX = (dx / distance) * speed;
        velocityY = (dy / distance) * speed;
    }
    
    public void update() {
        x += velocityX;
        y += velocityY;
        
        if (type.equals("SLASH")) {
            rotation += 0.25; // Slightly slower rotation for stability
        }
        
        // Check if reached target
        double dx = targetX - x;
        double dy = targetY - y;
        double distance = Math.sqrt(dx * dx + dy * dy);
        
        if (distance < 25) {
            active = false;
        }
        
        // Deactivate if off screen
        if (x < -100 || x > 1500 || y < -100 || y > 1000) {
            active = false;
        }
    }
    
    public void render(Graphics2D g2d) {
        if (!active) return;
        
        if (type.equals("BULLET")) {
            // Draw bullet with trail
            g2d.setColor(new Color(255, 200, 0));
            g2d.setStroke(new BasicStroke(3));
            
            // Trail effect
            for (int i = 0; i < trailLength; i++) {
                double trailX = x - velocityX * i * 0.5;
                double trailY = y - velocityY * i * 0.5;
                int alpha = 255 - (i * 40);
                alpha = Math.max(0, alpha);
                
                g2d.setColor(new Color(255, 200, 0, alpha));
                g2d.fillOval((int)trailX - 2, (int)trailY - 2, 4, 4);
            }
            
            // Main bullet
            g2d.setColor(new Color(255, 220, 0));
            g2d.fillOval((int)x - 3, (int)y - 3, 6, 6);
            
        } else if (type.equals("SLASH")) {
            // Draw spinning knife
            Graphics2D g2dCopy = (Graphics2D) g2d.create();
            g2dCopy.translate(x, y);
            g2dCopy.rotate(rotation);
            
            // Knife blade
            g2dCopy.setColor(new Color(192, 192, 192));
            int[] xPoints = {-8, 8, 0};
            int[] yPoints = {0, 0, -15};
            g2dCopy.fillPolygon(xPoints, yPoints, 3);
            
            // Knife handle
            g2dCopy.setColor(new Color(101, 67, 33));
            g2dCopy.fillRect(-3, 0, 6, 10);
            
            g2dCopy.dispose();
        }
    }
    
    public boolean isActive() {
        return active;
    }
    
    public double getX() {
        return x;
    }
    
    public double getY() {
        return y;
    }
}

