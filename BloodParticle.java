package particles;

import java.awt.*;
import java.util.Random;

/**
 * Enhanced blood particle with realistic physics
 * Splatters and drips like real blood
 */
public class BloodParticle {
    private double x, y;
    private double velocityX, velocityY;
    private Color color;
    private int life;
    private int maxLife;
    private int size;
    private double gravity;
    private boolean isDroplet;
    private double rotation;
    private double rotationSpeed;
    
    public BloodParticle(double x, double y, double impactForce, double angle) {
        Random rand = new Random();
        
        this.x = x;
        this.y = y;
        this.life = 40 + rand.nextInt(20);
        this.maxLife = life;
        this.size = 2 + rand.nextInt(4);
        
        // Blood color variations (dark red to bright red)
        int redVariation = 150 + rand.nextInt(106);
        this.color = new Color(redVariation, 0, 0);
        
        // Calculate velocity based on impact
        double speed = impactForce * (0.5 + rand.nextDouble() * 1.5);
        double spreadAngle = angle + (rand.nextDouble() - 0.5) * Math.PI / 3;
        
        this.velocityX = Math.cos(spreadAngle) * speed;
        this.velocityY = Math.sin(spreadAngle) * speed - 2; // Initial upward force
        
        this.gravity = 0.25 + rand.nextDouble() * 0.15;
        this.isDroplet = rand.nextDouble() < 0.3; // 30% chance to be droplet
        
        this.rotation = rand.nextDouble() * Math.PI * 2;
        this.rotationSpeed = (rand.nextDouble() - 0.5) * 0.3;
    }
    
    public void update() {
        // Apply physics
        x += velocityX;
        y += velocityY;
        velocityY += gravity;
        
        // Air resistance
        velocityX *= 0.98;
        
        // Rotation
        rotation += rotationSpeed;
        
        // Life decay
        life--;
        
        // Slow down when hitting ground
        if (y >= PhysicsEngine.GROUND_LEVEL - 5) {
            velocityY *= -0.3; // Bounce
            velocityX *= 0.7; // Friction
            if (Math.abs(velocityY) < 0.5) {
                velocityY = 0;
                y = PhysicsEngine.GROUND_LEVEL - 5;
            }
        }
    }
    
    public void render(Graphics2D g2d) {
        double fade = (double) life / maxLife;
        int alpha = (int)(fade * 200); // Blood fades to darker
        alpha = Math.max(0, Math.min(200, alpha));
        
        Color bloodColor = new Color(
            color.getRed(),
            color.getGreen(),
            color.getBlue(),
            alpha
        );
        
        g2d.setColor(bloodColor);
        
        if (isDroplet) {
            // Draw droplet shape
            Graphics2D g2dCopy = (Graphics2D) g2d.create();
            g2dCopy.translate(x, y);
            g2dCopy.rotate(rotation);
            g2dCopy.fillOval(-size/2, -size, size, size * 2);
            g2dCopy.dispose();
        } else {
            // Draw splatter
            g2d.fillOval((int)x - size/2, (int)y - size/2, size, size);
            
            // Add small splatter marks
            if (life > maxLife * 0.7) {
                for (int i = 0; i < 3; i++) {
                    double offsetX = Math.cos(rotation + i * Math.PI / 1.5) * size;
                    double offsetY = Math.sin(rotation + i * Math.PI / 1.5) * size;
                    g2d.fillOval((int)(x + offsetX) - 1, (int)(y + offsetY) - 1, 2, 2);
                }
            }
        }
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

