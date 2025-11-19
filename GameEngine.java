package game;

import java.util.ArrayList;
import java.util.List;

/**
 * Core game engine managing game logic and state
 */
public class GameEngine {
    private HumanPlayer humanPlayer;
    private AIPlayer aiPlayer;
    private BattleLog battleLog;
    private Leaderboard leaderboard;
    private SoundManager soundManager;
    
    private boolean isPlayerTurn;
    private boolean gameOver;
    private Player winner;
    
    private List<Projectile> projectiles;
    private List<Particle> particles;
    
    private Gun gun;
    private Knife knife;
    
    private int medkitsRemaining;
    private User currentUser;
    
    private int aiTurnDelay;
    private static final int AI_DELAY_FRAMES = 60; // 1 second at 60 FPS
    
    public GameEngine(String playerName, User user) {
        this.currentUser = user;
        
        // Initialize players
        humanPlayer = new HumanPlayer(playerName, 200, 400);
        aiPlayer = new AIPlayer("AI Opponent", 1000, 400);
        
        // Initialize weapons
        gun = new Gun();
        knife = new Knife();
        
        // Set initial weapons
        humanPlayer.setCurrentWeapon(gun);
        aiPlayer.setCurrentWeapon(new Gun());
        
        // Initialize systems
        battleLog = new BattleLog();
        leaderboard = new Leaderboard();
        soundManager = new SoundManager();
        
        // Initialize collections
        projectiles = new ArrayList<>();
        particles = new ArrayList<>();
        
        // Game state
        isPlayerTurn = true;
        gameOver = false;
        winner = null;
        medkitsRemaining = 3;
        aiTurnDelay = 0;
        
        // Log game start
        battleLog.logGameStart(humanPlayer.getName(), aiPlayer.getName());
    }
    
    public void update() {
        if (gameOver) return;
        
        // Update animations
        humanPlayer.updateAnimation(0.016);
        aiPlayer.updateAnimation(0.016);
        
        // Update projectiles
        for (int i = projectiles.size() - 1; i >= 0; i--) {
            Projectile proj = projectiles.get(i);
            proj.update();
            if (!proj.isActive()) {
                projectiles.remove(i);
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
        
        // AI turn logic with delay
        if (!isPlayerTurn && !gameOver) {
            if (aiTurnDelay > 0) {
                aiTurnDelay--;
            } else {
                performAITurn();
            }
        }
    }
    
    private void performAITurn() {
        // Small delay before AI acts (handled by game panel timer)
        aiPlayer.makeDecision(humanPlayer);
        
        // AI decision making
        if (aiPlayer.shouldHeal() && aiPlayer.getHealth() < 60) {
            healPlayer(aiPlayer);
        } else if (aiPlayer.shouldDefend()) {
            defendPlayer(aiPlayer);
        } else {
            // AI attacks
            if (aiPlayer.shouldUseGun()) {
                aiPlayer.setCurrentWeapon(new Gun());
            } else {
                aiPlayer.setCurrentWeapon(new Knife());
            }
            attackPlayer(aiPlayer, humanPlayer);
        }
        
        // Switch back to player turn
        isPlayerTurn = true;
    }
    
    public void playerAttack(Weapon weapon) {
        if (!isPlayerTurn || gameOver) return;
        
        humanPlayer.setCurrentWeapon(weapon);
        attackPlayer(humanPlayer, aiPlayer);
        
        isPlayerTurn = false;
        aiTurnDelay = AI_DELAY_FRAMES; // Set delay before AI acts
    }
    
    public void playerDefend() {
        if (!isPlayerTurn || gameOver) return;
        
        defendPlayer(humanPlayer);
        isPlayerTurn = false;
        aiTurnDelay = AI_DELAY_FRAMES; // Set delay before AI acts
    }
    
    public void playerHeal() {
        if (!isPlayerTurn || gameOver || medkitsRemaining <= 0) return;
        
        medkitsRemaining--;
        healPlayer(humanPlayer);
        isPlayerTurn = false;
        aiTurnDelay = AI_DELAY_FRAMES; // Set delay before AI acts
    }
    
    private void attackPlayer(Player attacker, Player target) {
        Weapon weapon = attacker.getCurrentWeapon();
        if (weapon == null) return;
        
        // Create projectile
        int startX = attacker.getX() + (attacker == humanPlayer ? 50 : -50);
        int startY = attacker.getY() - 30;
        int targetX = target.getX();
        int targetY = target.getY() - 30;
        
        Projectile proj = new Projectile(startX, startY, targetX, targetY, weapon.getAttackAnimation());
        projectiles.add(proj);
        
        // Deal damage
        int damage = attacker.attack(target);
        
        // Create blood particles
        createBloodParticles(target.getX(), target.getY() - 30, 20);
        
        // Log attack
        battleLog.logAttack(attacker.getName(), target.getName(), damage, weapon.getName());
        
        // Play sound
        soundManager.playSoundEffect("attack");
        
        // Check for level up
        if (attacker.getExperience() == 0 && attacker.getLevel() > 1) {
            battleLog.logLevelUp(attacker.getName(), attacker.getLevel());
        }
        
        // Check game over
        checkGameOver();
    }
    
    private void defendPlayer(Player player) {
        player.defend();
        battleLog.logDefend(player.getName());
        
        // Create shield particles
        createShieldParticles(player.getX(), player.getY() - 30, 15);
        
        soundManager.playSoundEffect("defend");
    }
    
    private void healPlayer(Player player) {
        int healAmount = 40;
        player.heal(healAmount);
        battleLog.logHeal(player.getName(), healAmount);
        
        // Create healing particles
        createHealParticles(player.getX(), player.getY() - 30, 25);
        
        soundManager.playSoundEffect("heal");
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
    
    private void createBloodParticles(int x, int y, int count) {
        for (int i = 0; i < count; i++) {
            particles.add(new Particle(x, y, new java.awt.Color(200, 0, 0), 30));
        }
    }
    
    private void createHealParticles(int x, int y, int count) {
        for (int i = 0; i < count; i++) {
            particles.add(new Particle(x, y, new java.awt.Color(0, 255, 100), 40));
        }
    }
    
    private void createShieldParticles(int x, int y, int count) {
        for (int i = 0; i < count; i++) {
            particles.add(new Particle(x, y, new java.awt.Color(255, 215, 0), 25));
        }
    }
    
    public void reset() {
        // Reset players
        humanPlayer = new HumanPlayer(humanPlayer.getName(), 200, 400);
        aiPlayer = new AIPlayer("AI Opponent", 1000, 400);
        
        humanPlayer.setCurrentWeapon(gun);
        aiPlayer.setCurrentWeapon(new Gun());
        
        // Reset state
        isPlayerTurn = true;
        gameOver = false;
        winner = null;
        medkitsRemaining = 3;
        aiTurnDelay = 0;
        
        // Clear collections
        projectiles.clear();
        particles.clear();
        
        // Clear log
        battleLog.clear();
        battleLog.logGameStart(humanPlayer.getName(), aiPlayer.getName());
    }
    
    // Getters
    public HumanPlayer getHumanPlayer() {
        return humanPlayer;
    }
    
    public AIPlayer getAIPlayer() {
        return aiPlayer;
    }
    
    public BattleLog getBattleLog() {
        return battleLog;
    }
    
    public Leaderboard getLeaderboard() {
        return leaderboard;
    }
    
    public boolean isPlayerTurn() {
        return isPlayerTurn;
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
    
    public List<Particle> getParticles() {
        return particles;
    }
    
    public Gun getGun() {
        return gun;
    }
    
    public Knife getKnife() {
        return knife;
    }
    
    public int getMedkitsRemaining() {
        return medkitsRemaining;
    }
    
    public SoundManager getSoundManager() {
        return soundManager;
    }
}

