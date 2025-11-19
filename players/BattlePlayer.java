package players;

import java.awt.Graphics2D;
import java.awt.geom.Point2D;

public class BattlePlayer {
    private double x, y;
    private double health;
    private boolean isAlive;
    
    public BattlePlayer(double x, double y) {
        this.x = x;
        this.y = y;
        this.health = 100;
        this.isAlive = true;
    }
    
    public void update(double deltaTime) {
        // Update player logic here
    }
    
    public void render(Graphics2D g2d) {
        // Render player
        g2d.setColor(Color.BLUE);
        g2d.fillOval((int)x - 15, (int)y - 15, 30, 30);
    }
    
    public Point2D.Double getPosition() {
        return new Point2D.Double(x, y);
    }
    
    public boolean isAlive() {
        return isAlive;
    }
    
    public void takeDamage(double damage) {
        health -= damage;
        if (health <= 0) {
            health = 0;
            isAlive = false;
        }
    }
}

