package players;

import java.util.Random;

/**
 * AI-controlled player with smart decision making
 * Child class demonstrating inheritance and polymorphism
 */
public class AIPlayer extends Player {
    private Random random;
    private int difficulty; // 1-3, higher is smarter
    
    public AIPlayer(String name, int x, int y) {
        super(name, x, y);
        this.random = new Random();
        this.difficulty = 2; // Medium difficulty by default
    }
    
    @Override
    public void makeDecision(Player opponent) {
        // Smart AI decision making based on game state
        
        double healthPercent = (double) health / maxHealth;
        double opponentHealthPercent = (double) opponent.getHealth() / opponent.getMaxHealth();
        
        // Critical health - prioritize healing or defending
        if (healthPercent < 0.3) {
            if (random.nextDouble() < 0.6) {
                // Try to heal (will be handled by game engine)
                return;
            } else {
                defend();
                return;
            }
        }
        
        // Opponent is low health - aggressive attack
        if (opponentHealthPercent < 0.4) {
            // Choose weapon strategically
            if (random.nextDouble() < 0.7) {
                // Prefer gun for finishing
                return;
            }
        }
        
        // Medium health - balanced approach
        if (healthPercent < 0.6 && random.nextDouble() < 0.3) {
            defend();
            return;
        }
        
        // Default: attack with random weapon choice
        // Weapon selection will be handled by game engine
    }
    
    public boolean shouldHeal() {
        double healthPercent = (double) health / maxHealth;
        return healthPercent < 0.4 && random.nextDouble() < 0.7;
    }
    
    public boolean shouldDefend() {
        double healthPercent = (double) health / maxHealth;
        return healthPercent < 0.5 && random.nextDouble() < 0.4;
    }
    
    public boolean shouldUseGun() {
        // AI prefers gun 60% of the time
        return random.nextDouble() < 0.6;
    }
    
    @Override
    public int attack(Player target) {
        // AI can have slightly different attack patterns
        int damage = super.attack(target);
        
        // AI has chance for critical hit based on difficulty
        if (random.nextDouble() < (difficulty * 0.1)) {
            damage = (int)(damage * 1.5);
        }
        
        return damage;
    }
    
    public void setDifficulty(int difficulty) {
        this.difficulty = Math.max(1, Math.min(3, difficulty));
    }
}

