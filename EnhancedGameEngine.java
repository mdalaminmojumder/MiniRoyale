package game;

import java.util.ArrayList;
import java.util.List;

/**
 * Enhanced game engine with full character control and physics
 * Supports keyboard-controlled player and AI opponent
 */
public class EnhancedGameEngine {
    private ControllablePlayer humanPlayer;
    private AIControlledPlayer aiPlayer;
    private InputController inputController;
    
    private BattleLog battleLog;
    private Leaderboard leaderboard;
    private SoundManager soundManager;
    
    private boolean gameOver;
    private Player winner;
    
    private List<Projectile> projectiles;
    private List<BloodParticle> bloodParticles;
    private List<Particle> particles;
    
    private Gun gun;
    private Knife knife;
    private Rifle rifle;
    
    private int medkitsRemaining;
    private User currentUser;
    
    private int shootCooldown;
    private static final int SHOOT_DELAY = 15; // Frames between shots
    
    public EnhancedGameEngine(String playerName, User user) {
        this.currentUser = user;
        
        // Initialize players with physics - START ON GROUND
        humanPlayer = new ControllablePlayer(playerName, 200, (int)PhysicsEngine.GROUND_LEVEL);
        aiPlayer = new AIControlledPlayer("AI Opponent", 1000, (int)PhysicsEngine.GROUND_LEVEL);
        
        // Initialize input controller
        inputController = new InputController();
        
        // Initialize weapons
        gun = new Gun();
        knife = new Knife();
        rifle = new Rifle();
        
        // Set initial weapons - start with knife
        humanPlayer.setCurrentWeapon(knife);
        aiPlayer.setCurrentWeapon(new Knife());
        
        // Initialize systems
        battleLog = new BattleLog();
        leaderboard = new Leaderboard();
        soundManager = new SoundManager();
        
        // Initialize collections
        projectiles = new ArrayList<>();
        bloodParticles = new ArrayList<>();
        particles = new ArrayList<>();
        
        // Game state
        gameOver = false;
        winner = null;
        medkitsRemaining = 3;
        shootCooldown = 0;
        
        // Log game start
        battleLog.logGameStart(humanPlayer.getName(), aiPlayer.getName());
    }
    
    public void update() {
        if (gameOver) return;
        
        // Update shoot cooldown
        if (shootCooldown > 0) {
            shootCooldown--;
        }
        
        // Handle player input and physics
        humanPlayer.handleInput(inputController);
        humanPlayer.updatePhysics();
        
        // Update AI behavior and physics
        aiPlayer.updateAI(humanPlayer);
        aiPlayer.updatePhysics();
        
        // Handle shooting
        if (inputController.isShooting() && shootCooldown == 0) {
            playerShoot();
            shootCooldown = SHOOT_DELAY;
        }
        
        // Handle reload
        if (inputController.isReloading() && humanPlayer.getCurrentWeapon() instanceof Rifle) {
            ((Rifle)humanPlayer.getCurrentWeapon()).reload();
        }
        
        // Handle weapon switching - G key
        if (inputController.isSwitchingWeapon()) {
            switchWeapon();
            inputController.resetActions();
        }
        
        // AI shooting logic
        if (Math.random() < 0.02 && !gameOver) { // 2% chance per frame
            aiShoot();
        }
        
        // Update projectiles
        for (int i = projectiles.size() - 1; i >= 0; i--) {
            Projectile proj = projectiles.get(i);
            proj.update();
            if (!proj.isActive()) {
                projectiles.remove(i);
            }
        }
        
        // Update blood particles
        for (int i = bloodParticles.size() - 1; i >= 0; i--) {
            BloodParticle blood = bloodParticles.get(i);
            blood.update();
            if (!blood.isAlive()) {
                bloodParticles.remove(i);
            }
        }
        
        // Update particles
        for (int i = particles.size() - 1; i >= 0; i--) {
            Particle particle = particles.get(i);
            particle.update();
            if (!particle.isAlive()) {
                particles.remove(i);
            }
        }
        
        // Reset input actions
        inputController.resetActions();
    }
    
    private void playerShoot() {
        Weapon weapon = humanPlayer.getCurrentWeapon();
        if (weapon == null) return;
        
        // Create projectile
        int startX = humanPlayer.getX() + 50;
        int startY = humanPlayer.getY() - 50;
        int targetX = aiPlayer.getX();
        int targetY = aiPlayer.getY() - 50;
        
        Projectile proj = new Projectile(startX, startY, targetX, targetY, weapon.getAttackAnimation());
        projectiles.add(proj);
        
        // Deal damage
        int damage = weapon.getDamage() + (humanPlayer.getLevel() * 2);
        int actualDamage = aiPlayer.takeDamage(damage);
        
        // Create blood particles
        createBloodEffect(aiPlayer.getX(), aiPlayer.getY() - 50, 25, Math.PI);
        
        // Log attack
        battleLog.logAttack(humanPlayer.getName(), aiPlayer.getName(), actualDamage, weapon.getName());
        
        // Play sound
        soundManager.playSoundEffect("shoot");
        
        // Gain experience
        humanPlayer.gainExperience(actualDamage);
        
        // Check game over
        checkGameOver();
    }
    
    private void aiShoot() {
        Weapon weapon = aiPlayer.getCurrentWeapon();
        if (weapon == null) return;
        
        // Create projectile
        int startX = aiPlayer.getX() - 50;
        int startY = aiPlayer.getY() - 50;
        int targetX = humanPlayer.getX();
        int targetY = humanPlayer.getY() - 50;
        
        Projectile proj = new Projectile(startX, startY, targetX, targetY, weapon.getAttackAnimation());
        projectiles.add(proj);
        
        // Deal damage
        int damage = weapon.getDamage() + (aiPlayer.getLevel() * 2);
        int actualDamage = humanPlayer.takeDamage(damage);
        
        // Create blood particles
        createBloodEffect(humanPlayer.getX(), humanPlayer.getY() - 50, 25, 0);
        
        // Log attack
        battleLog.logAttack(aiPlayer.getName(), humanPlayer.getName(), actualDamage, weapon.getName());
        
        // Play sound
        soundManager.playSoundEffect("shoot");
        
        // Gain experience
        aiPlayer.gainExperience(actualDamage);
        
        // Check game over
        checkGameOver();
    }
    
    private void createBloodEffect(int x, int y, int count, double angle) {
        for (int i = 0; i < count; i++) {
            BloodParticle blood = new BloodParticle(x, y, 3.0, angle);
            bloodParticles.add(blood);
        }
    }
    
    private void switchWeapon() {
        Weapon current = humanPlayer.getCurrentWeapon();
        
        // Switch between knife and gun
        if (current instanceof Knife) {
            humanPlayer.setCurrentWeapon(gun);
            battleLog.addEntry(humanPlayer.getName() + " switched to Gun");
        } else {
            humanPlayer.setCurrentWeapon(knife);
            battleLog.addEntry(humanPlayer.getName() + " switched to Knife");
        }
        
        soundManager.playSoundEffect("switch");
    }
    
    private void checkGameOver() {
        if (!humanPlayer.isAlive()) {
            gameOver = true;
            winner = aiPlayer;
            aiPlayer.setVictory();
            battleLog.logVictory(aiPlayer.getName());
            
            // Update user stats
            currentUser.incrementGames();
            FileHandler.saveUser(currentUser);
            leaderboard.addOrUpdateEntry(currentUser.getUsername(), 
                currentUser.getTotalWins(), currentUser.getTotalGames(), 
                humanPlayer.getLevel());
            
        } else if (!aiPlayer.isAlive()) {
            gameOver = true;
            winner = humanPlayer;
            humanPlayer.setVictory();
            battleLog.logVictory(humanPlayer.getName());
            
            // Update user stats
            currentUser.incrementGames();
            currentUser.incrementWins();
            if (humanPlayer.getLevel() > currentUser.getHighestLevel()) {
                currentUser.setHighestLevel(humanPlayer.getLevel());
            }
            FileHandler.saveUser(currentUser);
            leaderboard.addOrUpdateEntry(currentUser.getUsername(), 
                currentUser.getTotalWins(), currentUser.getTotalGames(), 
                humanPlayer.getLevel());
        }
    }
    
    public void reset() {
        // Reset players - START ON GROUND
        humanPlayer = new ControllablePlayer(humanPlayer.getName(), 200, (int)PhysicsEngine.GROUND_LEVEL);
        aiPlayer = new AIControlledPlayer("AI Opponent", 1000, (int)PhysicsEngine.GROUND_LEVEL);
        
        humanPlayer.setCurrentWeapon(rifle);
        aiPlayer.setCurrentWeapon(new Gun());
        
        // Reset state
        gameOver = false;
        winner = null;
        medkitsRemaining = 3;
        shootCooldown = 0;
        
        // Clear collections
        projectiles.clear();
        bloodParticles.clear();
        particles.clear();
        
        // Clear log
        battleLog.clear();
        battleLog.logGameStart(humanPlayer.getName(), aiPlayer.getName());
    }
    
    // Getters
    public ControllablePlayer getHumanPlayer() {
        return humanPlayer;
    }
    
    public AIControlledPlayer getAIPlayer() {
        return aiPlayer;
    }
    
    public InputController getInputController() {
        return inputController;
    }
    
    public BattleLog getBattleLog() {
        return battleLog;
    }
    
    public Leaderboard getLeaderboard() {
        return leaderboard;
    }
    
    public boolean isGameOver() {
        return gameOver;
    }
    
    public Player getWinner() {
        return winner;
    }
    
    public List<Projectile> getProjectiles() {
        return projectiles;
    }
    
    public List<BloodParticle> getBloodParticles() {
        return bloodParticles;
    }
    
    public List<Particle> getParticles() {
        return particles;
    }
    
    public Gun getGun() {
        return gun;
    }
    
    public Knife getKnife() {
        return knife;
    }
    
    public Rifle getRifle() {
        return rifle;
    }
    
    public int getMedkitsRemaining() {
        return medkitsRemaining;
    }
    
    public SoundManager getSoundManager() {
        return soundManager;
    }
}

