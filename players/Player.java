package players;

/**
 * Parent class for all player types
 * Demonstrates inheritance and encapsulation
 */
public abstract class Player {
    protected String name;
    protected int health;
    protected int maxHealth;
    protected int armor;
    protected int level;
    protected int experience;
    protected int x, y; // Position on screen
    protected Weapon currentWeapon;
    protected boolean isDefending;
    protected int animationFrame;
    protected double animationProgress;
    
    // Animation states
    protected static final int IDLE = 0;
    protected static final int ATTACKING = 1;
    protected static final int HIT = 2;
    protected static final int DEFENDING = 3;
    protected static final int VICTORY = 4;
    protected static final int DEFEAT = 5;
    
    protected int currentState;
    
    public Player(String name, int x, int y) {
        this.name = name;
        this.health = 100;
        this.maxHealth = 100;
        this.armor = 0;
        this.level = 1;
        this.experience = 0;
        this.x = x;
        this.y = y;
        this.isDefending = false;
        this.animationFrame = 0;
        this.animationProgress = 0;
        this.currentState = IDLE;
    }
    
    // Abstract method to be overridden by child classes
    public abstract void makeDecision(Player opponent);
    
    // Attack method - can be overridden
    public int attack(Player target) {
        if (currentWeapon == null) {
            return 0;
        }
        
        currentState = ATTACKING;
        animationProgress = 0;
        
        int damage = currentWeapon.getDamage() + (level * 2);
        int actualDamage = target.takeDamage(damage);
        
        // Gain experience
        gainExperience(actualDamage);
        
        return actualDamage;
    }
    
    public int takeDamage(int damage) {
        currentState = HIT;
        animationProgress = 0;
        
        int actualDamage = damage;
        
        if (isDefending) {
            actualDamage = (int)(damage * 0.5); // 50% damage reduction when defending
            isDefending = false;
        }
        
        // Armor reduces damage
        actualDamage = Math.max(1, actualDamage - armor);
        
        health -= actualDamage;
        if (health < 0) {
            health = 0;
            currentState = DEFEAT;
        }
        
        return actualDamage;
    }
    
    public void defend() {
        isDefending = true;
        currentState = DEFENDING;
        animationProgress = 0;
    }
    
    public void heal(int amount) {
        health += amount;
        if (health > maxHealth) {
            health = maxHealth;
        }
    }
    
    public void gainExperience(int exp) {
        experience += exp;
        
        // Level up every 100 XP
        while (experience >= 100) {
            levelUp();
            experience -= 100;
        }
    }
    
    private void levelUp() {
        level++;
        maxHealth += 10;
        health = maxHealth;
        armor += 2;
    }
    
    public void updateAnimation(double delta) {
        animationProgress += delta;
        
        if (animationProgress >= 1.0) {
            animationProgress = 0;
            if (currentState == ATTACKING || currentState == HIT || currentState == DEFENDING) {
                currentState = IDLE;
            }
        }
        
        animationFrame = (animationFrame + 1) % 60;
    }
    
    public void setVictory() {
        currentState = VICTORY;
        animationProgress = 0;
    }
    
    // Getters and setters
    public String getName() {
        return name;
    }
    
    public int getHealth() {
        return health;
    }
    
    public int getMaxHealth() {
        return maxHealth;
    }
    
    public int getArmor() {
        return armor;
    }
    
    public int getLevel() {
        return level;
    }
    
    public int getExperience() {
        return experience;
    }
    
    public int getX() {
        return x;
    }
    
    public int getY() {
        return y;
    }
    
    public Weapon getCurrentWeapon() {
        return currentWeapon;
    }
    
    public void setCurrentWeapon(Weapon weapon) {
        this.currentWeapon = weapon;
    }
    
    public boolean isAlive() {
        return health > 0;
    }
    
    public boolean isDefending() {
        return isDefending;
    }
    
    public int getCurrentState() {
        return currentState;
    }
    
    public double getAnimationProgress() {
        return animationProgress;
    }
    
    public int getAnimationFrame() {
        return animationFrame;
    }
    
    public void setCurrentState(int state) {
        this.currentState = state;
    }
}

