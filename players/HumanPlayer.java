package players;

/**
 * Human player controlled by user input
 * Child class demonstrating inheritance
 */
public class HumanPlayer extends Player {
    
    public HumanPlayer(String name, int x, int y) {
        super(name, x, y);
    }
    
    @Override
    public void makeDecision(Player opponent) {
        // Human player decisions are made through UI buttons
        // This method is here to satisfy the abstract requirement
        // but actual decisions come from user input
    }
    
    // Human players can override attack for special effects
    @Override
    public int attack(Player target) {
        int damage = super.attack(target);
        return damage;
    }
}

