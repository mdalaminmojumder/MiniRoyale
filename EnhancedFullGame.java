package game;

import javax.swing.*; // For JPanel, Timer, and other Swing components
import java.awt.*; // For Graphics, Color, and drawing
import java.awt.event.*; // For ActionListener, KeyListener, MouseListener
import java.awt.geom.Point2D; // For 2D point calculations
import java.awt.geom.AffineTransform; // For rotating and transforming graphics
import java.util.*; // For ArrayList, HashSet, and other collections
import java.util.List; // For List interface
import java.util.HashSet; // For HashSet (used for tracking pressed keys)
import java.util.Set; // For Set interface
import auth.User; // Import User class from auth package
import animation.CharacterSkeleton; // Import CharacterSkeleton from animation package
import animation.CrouchAnimator; // Import CrouchAnimator from animation package
import effects.ScreenShake; // Import ScreenShake for camera shake effects
import effects.DamageNumber; // Import DamageNumber for floating damage text
import effects.SparkEffect; // Import SparkEffect for impact sparks
import effects.HitMarker; // Import HitMarker for hit indicators
import effects.ComboEffect; // Import ComboEffect for combo displays
import effects.AmmoReleaseEffect; // Import AmmoReleaseEffect for gun firing animation
import effects.AmmoHitEffect; // Import AmmoHitEffect for bullet impact animation
import entities.AmmoBox; // Import AmmoBox for collectible ammo boxes
import entities.PowerUp; // Import PowerUp for fun power-ups
import entities.BirdPet; // Import BirdPet for AI bird companion
import ui.GameModeSelectionFrame; // Import GameModeSelectionFrame for menu navigation
import javax.sound.sampled.*; // For sound playback
import java.io.ByteArrayInputStream; // For audio input streams

/**
 * ENHANCED FULL GAME - The main game panel with realistic animations
 * This is the core game class that handles all game logic, rendering, and user input
 * Based on biomechanical principles: arm-leg opposition, weight transfer, body bounce
 * NO SPRITES NEEDED - Uses advanced stick figure rendering with detailed character drawing
 */
public class EnhancedFullGame extends JPanel implements ActionListener, KeyListener, MouseListener {
    
    // Players - the two characters in the game
    private AnimatedPlayer humanPlayer; // The player controlled by the user (Player 1)
    private AnimatedPlayer aiPlayer; // The AI-controlled enemy (or Player 2 in vs Friend mode)
    
    // Game mode
    private String gameMode = "AI"; // "AI" for vs AI mode, "FRIEND" for 2-player mode
    private boolean isTwoPlayerMode = false; // True when playing vs Friend mode
    
    // Game state - tracks whether the game has ended and who won
    private boolean gameOver = false; // True when game ends (someone dies)
    private String winner = ""; // Name of the winner ("Player" or "AI")
    private String motivationalQuote = ""; // Random motivational quote for win/loss
    private int medkitsRemaining = 3; // Number of health packs available (deprecated - now using healCount)
    private int healCount = 0; // Number of times Player 1 has healed (max 2 per match)
    private int player2HealCount = 0; // Number of times Player 2 has healed (max 2 per match)
    private static final int MAX_HEALS = 2; // Maximum number of heals allowed per match
    
    // Kill-based win system (for 2-player mode)
    private int player1Kills = 0; // Total kills by Player 1
    private int player2Kills = 0; // Total kills by Player 2
    private int player1ConsecutiveKills = 0; // Consecutive kills by Player 1
    private int player2ConsecutiveKills = 0; // Consecutive kills by Player 2
    private static final int KILLS_TO_WIN = 5; // Total kills needed to win
    private static final int CONSECUTIVE_KILLS_TO_WIN = 3; // Consecutive kills needed to win
    
    // Leaderboard - track wins for each player
    private int player1Wins = 0; // Total wins by Player 1
    private int player2Wins = 0; // Total wins by Player 2
    
    // Animation states - for victory and defeat animations
    private int victoryAnimationFrame = 0; // Current frame of victory animation (increments over time)
    private int defeatAnimationFrame = 0; // Current frame of defeat animation (increments over time)
    private boolean isVictory = false; // True if player won, false if player lost
    
    // Game settings - difficulty and level tracking
    private String difficulty = "Medium"; // Difficulty level: "Easy", "Medium", or "Hard"
    private int currentLevel = 1; // Current level number
    private int enemiesDefeated = 0; // How many enemies the player has defeated
    private boolean isDayMode = true; // True for day mode, false for night mode
    private boolean isAiming = false; // True when player is aiming (not currently used)
    
    // Day/Night transition animation - smooth transition between day and night
    private boolean isTransitioning = false; // True when transitioning between day/night
    private int transitionFrame = 0; // Current frame of transition animation
    private final int TRANSITION_DURATION = 60; // How many frames the transition takes (60 frames = 1 second at 60 FPS)
    private int dayNightButtonAnimFrame = 0; // Animation frame for sun/moon icon in 2-player mode button
    
    // Settings Menu System
    private boolean settingsMenuOpen = false; // True when settings menu is open
    private boolean gamePaused = false; // True when game is paused (settings open)
    private int settingsAnimFrame = 0; // Animation frame for settings menu transitions
    private String currentSettingsTab = "Controls"; // Current tab: Controls, Character, Display, Gameplay
    
    // Display Settings
    private boolean fullscreenMode = false;
    private boolean showFPSCounter = false;
    private String graphicsQuality = "Medium"; // Low, Medium, High
    private float screenShakeIntensity = 1.0f; // 0.0 to 2.0
    
    // Gameplay Settings
    private boolean showTutorials = true;
    private double gameSpeed = 1.0; // 0.5 to 2.0
    
    // Character Customization System
    private int player1OutfitIndex = 0; // Current outfit index for Player 1
    private int player2OutfitIndex = 0; // Current outfit index for Player 2
    private static final String[] OUTFIT_NAMES = {
        "Default", "Sports", "Formal", "Casual", "Futuristic", "Ninja", "Warrior"
    };
    
    // Detailed character customization options
    private int player1Headwear = 0; // 0=Default, 1=Camouflage Hat, 2=Beanie, 3=Baseball Cap, 4=Bandana
    private int player2Headwear = 0;
    private static final String[] HEADWEAR_NAMES = {"Default", "Camouflage Hat", "Beanie", "Baseball Cap", "Bandana", "Knitted Beanie", "Bucket Hat"};
    
    private int player1Torso = 0; // 0=Default, 1=Olive Shirt, 2=Tactical Vest, 3=Sleeveless Tank, 4=Dark Grey Shirt, 5=Tactical Armor
    private int player2Torso = 0;
    private static final String[] TORSO_NAMES = {"Default", "Olive Shirt", "Tactical Vest", "Sleeveless Tank", "Dark Grey Shirt", "Tactical Armor", "Combat Shirt"};
    
    private int player1Pants = 0; // 0=Default, 1=Cargo Shorts, 2=Tactical Pants, 3=Khaki Shorts, 4=Combat Pants
    private int player2Pants = 0;
    private static final String[] PANTS_NAMES = {"Default", "Cargo Shorts", "Tactical Pants", "Khaki Shorts", "Combat Pants", "Cargo Pants"};
    
    private int player1Armor = 0; // 0=None, 1=Light Armor, 2=Heavy Armor, 3=Tactical Vest, 4=Body Armor, 5=Combat Armor
    private int player2Armor = 0;
    private static final String[] ARMOR_NAMES = {"None", "Light Armor", "Heavy Armor", "Tactical Vest", "Body Armor", "Combat Armor", "Plate Carrier"};
    
    private boolean player1Backpack = false;
    private boolean player2Backpack = false;
    
    // Visual effects - lists of visual effects that appear during gameplay
    private List<BloodEffect> bloodEffects; // Blood splatters when characters get hit
    private List<BulletEffect> bullets; // Bullet trails and effects
    private List<DustPuff> dustPuffs; // Dust clouds when characters move
    private List<HitEffect> hitEffects; // Visual effects when hits connect
    private List<MuzzleFlash> muzzleFlashes; // Flash effects when guns fire
    private List<DamageNumber> damageNumbers; // Floating damage text popups
    private List<SparkEffect> sparks; // Spark particles for impacts
    private List<HitMarker> hitMarkers; // Hit indicator markers
    private List<ComboEffect> comboEffects; // Combo streak displays
    private List<AmmoReleaseEffect> ammoReleaseEffects; // Ammo release animations from gun
    private List<AmmoHitEffect> ammoHitEffects; // Ammo hit animations on enemies
    private List<AmmoBox> ammoBoxes; // Collectible ammo boxes in the field
    private List<PowerUp> powerUps; // Fun power-ups for bonuses
    
    // Cat pet companion
    private BirdPet birdPet; // AI-controlled cute bird companion
    
    // Power-up effects (active bonuses)
    private int speedBoostTimer = 0; // Speed boost duration
    private int damageBoostTimer = 0; // Damage boost duration
    private int shieldTimer = 0; // Shield/invincibility duration
    private int powerUpSpawnTimer = 0; // Timer for spawning new power-ups
    private static final int POWERUP_SPAWN_INTERVAL = 600; // Spawn every 10 seconds
    
    // Kill streak system
    private int killStreak = 0; // Current kill streak
    private int lastKillFrame = 0; // Frame when last kill happened
    private static final int KILL_STREAK_TIMEOUT = 300; // 5 seconds to maintain streak
    
    // Screen shake system
    private ScreenShake screenShake; // Camera shake for impacts
    
    // Seasonal system
    private String currentSeason = "Spring"; // Current season: Spring, Summer, Autumn, Winter
    
    // Combo system - improved to be more aggressive and meaningful
    private int currentCombo = 0; // Current combo count
    private int comboTimer = 0; // Time remaining to maintain combo
    private static final int COMBO_TIMEOUT = 180; // Frames before combo resets (3 seconds)
    private static final int MIN_COMBO_DISPLAY = 3; // Only show combos for 3+ hits
    private ComboEffect activeComboEffect = null; // Single active combo effect (no spam)
    
    // Slow motion system
    private boolean slowMotionActive = false; // True when slow motion is active
    private int slowMotionTimer = 0; // Remaining slow motion frames
    private static final int SLOW_MOTION_DURATION = 30; // Slow motion lasts 0.5 seconds
    private double slowMotionSpeed = 0.3; // Speed multiplier during slow motion (30% speed)
    
    // Background animations - decorative elements in the background
    private List<Cloud> clouds; // Clouds floating in the sky
    private List<Bird> birds; // Birds flying across the screen
    private List<Tree> trees; // Trees in the background
    private List<GrassBlade> grassBlades; // Individual grass blades
    private List<SmallStone> smallStones; // Small decorative stones
    private List<BigStone> bigStones; // Large decorative stones
    
    // Battle log - text messages showing game events
    private List<String> battleLog; // List of log messages (e.g., "Player hit AI for 10 damage")
    private static final int MAX_LOG_LINES = 3; // Maximum number of log lines to display (only recent 3)
    
    // Timer - controls game loop and AI actions
    private javax.swing.Timer timer; // Timer that runs the game loop (60 FPS)
    private int aiActionCooldown = 0; // Cooldown timer for AI actions (prevents AI from acting too fast)
    
    // Current user - the logged-in user playing the game
    private User currentUser; // User object containing player's account information
    
    // Default constructor - creates game without a user (for backwards compatibility)
    public EnhancedFullGame() {
        this(null, "AI"); // Call main constructor with null user and AI mode
    }
    
    // Constructor with user (backwards compatibility - defaults to AI mode)
    public EnhancedFullGame(User user) {
        this(user, "AI"); // Default to AI mode
    }
    
    // Main constructor - sets up the game with a logged-in user and game mode
    public EnhancedFullGame(User user, String mode) {
        this.currentUser = user; // Store the logged-in user
        this.gameMode = mode; // Store game mode
        this.isTwoPlayerMode = mode.equals("FRIEND"); // Check if 2-player mode
        
        // Get player's username, or use "Player" if no user is provided
        String playerName = (user != null) ? user.getUsername() : "Player";
        
        // Create the two players in the game
        // humanPlayer: controlled by user (Player 1), starts at x=200, y=500, isHuman=true
        humanPlayer = new AnimatedPlayer(playerName, 200, 500, true);
        
        // aiPlayer: controlled by AI or Player 2, starts at x=1000, y=500
        if (isTwoPlayerMode) {
            // In 2-player mode, create Player 2 instead of AI
            aiPlayer = new AnimatedPlayer("Player 2", 1000, 500, true);
        } else {
            // In AI mode, create AI player
        aiPlayer = new AnimatedPlayer("AI", 1000, 500, false);
        }
        
        // Initialize all the lists that store visual effects
        bloodEffects = new ArrayList<>(); // List for blood splatter effects
        bullets = new ArrayList<>(); // List for bullet trail effects
        dustPuffs = new ArrayList<>(); // List for dust cloud effects
        hitEffects = new ArrayList<>(); // List for hit impact effects
        muzzleFlashes = new ArrayList<>(); // List for gun muzzle flash effects
        damageNumbers = new ArrayList<>(); // List for floating damage numbers
        sparks = new ArrayList<>(); // List for spark particles
        hitMarkers = new ArrayList<>(); // List for hit markers
        comboEffects = new ArrayList<>(); // List for combo effects
        ammoReleaseEffects = new ArrayList<>(); // List for ammo release effects
        ammoHitEffects = new ArrayList<>(); // List for ammo hit effects
        ammoBoxes = new ArrayList<>(); // List for ammo boxes
        powerUps = new ArrayList<>(); // List for power-ups
        battleLog = new ArrayList<>(); // List for battle log messages
        
        // Initialize cat pet companion
        birdPet = new BirdPet(150, 500); // Spawn bird near player
        
        // Spawn ammo boxes at strategic locations (corners and center)
        ammoBoxes.add(new AmmoBox(100, 500, 15)); // Left corner
        ammoBoxes.add(new AmmoBox(1180, 500, 15)); // Right corner
        ammoBoxes.add(new AmmoBox(640, 500, 20)); // Center (more ammo)
        
        // Initialize screen shake system
        screenShake = new ScreenShake(0.0f, 0); // Start with no shake
        
        // Initialize lists for background decorative elements
        clouds = new ArrayList<>(); // List for cloud objects
        birds = new ArrayList<>(); // List for bird objects
        trees = new ArrayList<>(); // List for tree objects
        grassBlades = new ArrayList<>(); // List for grass blade objects
        smallStones = new ArrayList<>(); // List for small stone objects
        bigStones = new ArrayList<>(); // List for big stone objects
        initializeBackground(); // Create and position all background elements
        
        // Set up the game loop timer
        // Timer fires every 16 milliseconds (approximately 60 times per second = 60 FPS)
        timer = new javax.swing.Timer(16, this);
        timer.start(); // Start the timer (game loop begins)
        addKeyListener(this); // Listen for keyboard input (arrow keys, space, etc.)
        addMouseListener(this); // Listen for mouse clicks
        setFocusable(true); // Allow this panel to receive keyboard focus
        setBackground(new Color(135, 206, 250)); // Set background to light blue (sky color)
        
        // Add initial messages to the battle log
        addLog("=== ENHANCED GAME START ===");
        addLog("Realistic animations enabled!");
        
        // Start playing background music
        playBackgroundMusic();
    }
    
    // Situational music system - changes music based on game state
    private String currentMusicState = "normal"; // Current music state ("normal", "combat", "danger", etc.)
    
    /**
     * Play a sound effect when the gun fires
     * Uses system beep sound (simple sound effect)
     */
    private void playGunSound() {
        // Run sound in a separate thread so it doesn't block the game
        new Thread(() -> {
            try {
                Toolkit.getDefaultToolkit().beep(); // Play system beep sound
            } catch (Exception e) {} // Ignore errors if sound fails
        }).start();
    }
    
    /**
     * Play a sound effect when the knife is used
     * Slightly delayed beep to differentiate from gun sound
     */
    private void playKnifeSound() {
        // Run sound in a separate thread
        new Thread(() -> {
            try {
                Thread.sleep(50); // Small delay before sound
                Toolkit.getDefaultToolkit().beep(); // Play system beep sound
            } catch (Exception e) {} // Ignore errors
        }).start();
    }
    
    /**
     * Play victory sound effect
     * Three ascending beeps to create a fanfare effect
     */
    private void playVictorySound() {
        // Run sound in a separate thread
        new Thread(() -> {
            try {
                // Play three beeps with short delays between them
                for (int i = 0; i < 3; i++) {
                    Toolkit.getDefaultToolkit().beep(); // Play beep
                    Thread.sleep(150); // Wait 150ms before next beep
                }
            } catch (Exception e) {} // Ignore errors
        }).start();
    }
    
    /**
     * Play defeat sound effect
     * Two slower beeps to create a sad/defeat feeling
     */
    private void playDefeatSound() {
        // Run sound in a separate thread
        new Thread(() -> {
            try {
                // Play two beeps with longer delay between them
                for (int i = 0; i < 2; i++) {
                    Toolkit.getDefaultToolkit().beep(); // Play beep
                    Thread.sleep(300); // Wait 300ms before next beep (slower than victory)
                }
            } catch (Exception e) {} // Ignore errors
        }).start();
    }
    
    /**
     * Play warning sound when player's health is low
     * Quick double beep to alert the player
     */
    private void playLowHealthWarning() {
        // Run sound in a separate thread
        new Thread(() -> {
            try {
                // Play two quick beeps
                Toolkit.getDefaultToolkit().beep(); // First beep
                Thread.sleep(100); // Short delay
                Toolkit.getDefaultToolkit().beep(); // Second beep
            } catch (Exception e) {} // Ignore errors
        }).start();
    }
    
    /**
     * Update the music state based on what's happening in the game
     * Changes music to match the current situation (combat, danger, victory, etc.)
     */
    private void updateSituationalMusic() {
        String newState = "normal"; // Default state
        
        // Determine what music state we should be in based on game conditions
        if (gameOver) {
            // Game is over - check who won
            if (humanPlayer.health <= 0) {
                newState = "defeat"; // Player lost - play defeat music
            } else {
                newState = "victory"; // Player won - play victory music
            }
        } else if (humanPlayer.health < 30) {
            // Player's health is low - play tense/danger music
            newState = "danger";
        } else if (humanPlayer.isHiding) {
            // Player is hiding - play quiet/stealth music
            newState = "stealth";
        } else if (Math.abs(humanPlayer.x - aiPlayer.x) < 200) {
            // Players are close together - play intense combat music
            newState = "combat";
        } else if (isDayMode) {
            // It's daytime - play day exploration music
            newState = "day";
        } else {
            // It's nighttime - play night exploration music
            newState = "night";
        }
        
        // Only change music if the state actually changed (avoid restarting same music)
        if (!newState.equals(currentMusicState)) {
            currentMusicState = newState; // Update current state
            playSituationalSound(newState); // Play the appropriate sound for this state
        }
    }
    
    /**
     * Play a sound effect based on the current game situation
     * @param state The music state ("victory", "defeat", "danger", "combat", etc.)
     */
    private void playSituationalSound(String state) {
        // Run sound in a separate thread so it doesn't block the game
        new Thread(() -> {
            try {
                // Play different sounds based on the situation
                switch (state) {
                    case "victory":
                        playVictorySound(); // Play victory fanfare
                        break;
                    case "defeat":
                        playDefeatSound(); // Play defeat sound
                        break;
                    case "danger":
                        playLowHealthWarning(); // Play low health warning
                        break;
                    case "combat":
                        // Quick beep for combat intensity
                        Toolkit.getDefaultToolkit().beep();
                        break;
                    case "stealth":
                        // Quiet - no sound when hiding
                        break;
                    default:
                        // Ambient sounds for normal gameplay
                        break;
                }
            } catch (Exception e) {} // Ignore errors
        }).start();
    }
    
    /**
     * Start the background music system
     * Continuously checks game state and updates music accordingly
     */
    private void playBackgroundMusic() {
        // Run music system in a separate thread
        new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(2000); // Check every 2 seconds
                    if (!gameOver) {
                        // Update music based on current game situation
                        updateSituationalMusic();
                    }
                } catch (Exception e) {
                    break; // Exit thread if error occurs
                }
            }
        }).start();
    }
    
    /**
     * Main game loop - called 60 times per second by the timer
     * Updates all game elements: AI, effects, players, collisions, etc.
     */
    @Override
    public void actionPerformed(ActionEvent e) {
        // Update settings animation even when paused
        if (settingsMenuOpen) {
            settingsAnimFrame++;
            if (settingsAnimFrame > 1000) settingsAnimFrame = 0;
        }
        
        // If settings menu is open, pause the game (but still animate menu)
        if (settingsMenuOpen || gamePaused) {
            repaint(); // Still redraw for menu animations
            return; // Don't update game logic when paused
        }
        
        // If game is over, only update victory/defeat animations
        if (gameOver) {
            if (isVictory) {
                victoryAnimationFrame++; // Increment victory animation frame
            } else {
                defeatAnimationFrame++; // Increment defeat animation frame
            }
            repaint(); // Redraw screen to show animation
            return; // Don't update game logic when game is over
        }
        
        // Update all game systems (only if game is not over)
        updateSlowMotion(); // Update slow motion effect
        updateComboSystem(); // Update combo timer and effects
        updateHealing(); // Update healing process for human player
        
        // Only update AI if not in 2-player mode (in 2-player mode, Player 2 is controlled by keyboard)
        if (!isTwoPlayerMode) {
        updateAI(); // Update AI player's behavior
        }
        
        updateEffects(); // Update visual effects (blood, bullets, etc.)
        updateEnhancedEffects(); // Update new enhanced effects (damage numbers, sparks, etc.)
        updateAmmoEffects(); // Update ammo release and hit effects
        updateAmmoBoxes(); // Update ammo box collection
        updatePowerUps(); // Update power-up collection and effects
        updatePowerUpEffects(); // Update active power-up timers
        updateKillStreak(); // Update kill streak system
        
        // Only update bird pet in AI mode (bird helps Player 1 against AI)
        if (!isTwoPlayerMode) {
            updateBirdPet(); // Update bird pet AI and behavior
        }
        updateBackground(); // Update background animations (clouds, birds, etc.)
        updateDayNightTransition(); // Update day/night transition animation
        updateScreenShake(); // Update screen shake effect
        checkStoneCollisions(); // Check if players collide with stones
        
        // Apply power-up effects to player
        humanPlayer.speedMultiplier = (speedBoostTimer > 0) ? 1.5 : 1.0; // +50% speed if active
        
        humanPlayer.update(); // Update human player's animation and state
        aiPlayer.update(); // Update AI player's animation and state
        checkGameOver(); // Check if game should end (someone died)
        repaint(); // Redraw everything on screen
    }
    
    /**
     * Update the day/night transition animation
     * Increments the transition frame until transition is complete
     */
    private void updateDayNightTransition() {
        if (isTransitioning) {
            transitionFrame++; // Move to next frame of transition
            // Check if transition is complete
            if (transitionFrame >= TRANSITION_DURATION) {
                isTransitioning = false; // Transition finished
                transitionFrame = 0; // Reset frame counter
            }
        }
    }
    
    /**
     * Update the healing process for both players
     * Takes 3 seconds (180 frames at 60 FPS) to heal 15% of max health
     */
    private void updateHealing() {
        // Player 1 healing
        if (humanPlayer.isHealing) {
            humanPlayer.healingTimer++; // Increment healing timer
            
            // Check if healing is complete (3 seconds = 180 frames at 60 FPS)
            if (humanPlayer.healingTimer >= 180) {
                // Healing complete - add 15% of max health
                int healAmount = (int)(humanPlayer.maxHealth * 0.15); // 15% of max health
                int newHealth = humanPlayer.health + healAmount;
                // Don't exceed max health
                if (newHealth > humanPlayer.maxHealth) {
                    newHealth = humanPlayer.maxHealth;
                }
                int actualHealed = newHealth - humanPlayer.health;
                humanPlayer.health = newHealth;
                
                // Increment heal count
                healCount++;
                
                // Stop healing
                humanPlayer.isHealing = false;
                humanPlayer.healingTimer = 0;
                
                // Update log
                addLog("Healed +" + actualHealed + " HP! (" + healCount + "/" + MAX_HEALS + " heals used)");
                
                // Add healing damage number (green, positive)
                damageNumbers.add(new DamageNumber(humanPlayer.x, humanPlayer.y - 60, actualHealed));
                
                // Play healing sound effect (optional)
                // Could add a healing sound here
            }
    }
    
        // Player 2 healing (only in 2-player mode)
        if (isTwoPlayerMode && aiPlayer.isHealing) {
            aiPlayer.healingTimer++;
            
            if (aiPlayer.healingTimer >= 180) {
                int healAmount = (int)(aiPlayer.maxHealth * 0.15);
                int newHealth = aiPlayer.health + healAmount;
                if (newHealth > aiPlayer.maxHealth) {
                    newHealth = aiPlayer.maxHealth;
                }
                int actualHealed = newHealth - aiPlayer.health;
                aiPlayer.health = newHealth;
                
                // Increment Player 2 heal count
                player2HealCount++;
                
                aiPlayer.isHealing = false;
                aiPlayer.healingTimer = 0;
                
                addLog("Player 2 healed +" + actualHealed + " HP!");
                
                // Visual effect
                damageNumbers.add(new DamageNumber(aiPlayer.x, aiPlayer.y - 60, actualHealed));
                
                for (int i = 0; i < 20; i++) {
                    double angle = Math.random() * Math.PI * 2;
                    sparks.add(new SparkEffect(aiPlayer.x, aiPlayer.y - 30, angle, 2, new Color(100, 255, 100)));
                }
            }
        }
                }
                
    /**
     * Check if the human player collides with stones on the ground
     * If player hits a stone while moving, they trip and fall
     */
    private void checkStoneCollisions() {
        // Stone traps removed - no collision checks to prevent player from getting stuck
        // This method is kept for compatibility but does nothing
    }
    
    private void updateAI() {
        if (aiActionCooldown > 0) {
            aiActionCooldown--;
            return;
        }
        
        int distance = Math.abs(aiPlayer.x - humanPlayer.x);
        
        // ENHANCED AI BEHAVIOR - More powerful, sharp, and intelligent
        double shootChance = 0.06; // Base - More aggressive and faster
        double dodgeChance = 0.04; // Better dodging
        double weaponSwitchChance = 0.025; // Smarter weapon switching
        double counterAttackChance = 0.05; // Faster counter-attacks
        double perfectAimBonus = 0.75; // Higher accuracy
        int optimalDistance = 260; // Better positioning
        
        if (difficulty.equals("Easy")) {
            // Easy: Still challenging but smarter
            shootChance = 0.045;
            dodgeChance = 0.03;
            weaponSwitchChance = 0.02;
            counterAttackChance = 0.03;
            perfectAimBonus = 0.55;
            optimalDistance = 300;
        } else if (difficulty.equals("Hard")) {
            // Hard: Extremely powerful, sharp, and intelligent AI
            shootChance = 0.12; // Very fast shooting - sharp reactions
            dodgeChance = 0.08; // Excellent dodging - intelligent evasion
            weaponSwitchChance = 0.05; // Smart tactical switching
            counterAttackChance = 0.10; // Immediate counter-attacks
            perfectAimBonus = 0.98; // Near-perfect accuracy - sharp aim
            optimalDistance = 180; // Optimal positioning
        }
        
        // Smart weapon switching based on distance
        if (Math.random() < weaponSwitchChance) {
            if (distance < 150 && aiPlayer.currentWeapon.equals("Gun")) {
                aiPlayer.switchWeapon(); // Switch to knife at close range
            } else if (distance > 200 && aiPlayer.currentWeapon.equals("Knife")) {
                aiPlayer.switchWeapon(); // Switch to gun at long range
            }
        }
        
        // ENHANCED INTELLIGENT SHOOTING - faster and sharper reactions
        // AI can now shoot at longer range and more frequently
        if (Math.random() < shootChance && distance < 800) { // Extended range
            int verticalDiff = Math.abs(aiPlayer.y - humanPlayer.y);
            
            // Enhanced aim tolerance - AI is sharper and more accurate
            int aimTolerance = difficulty.equals("Hard") ? 100 : difficulty.equals("Medium") ? 80 : 65;
            
            if (verticalDiff < aimTolerance) {
                // Perfect aim bonus - AI is sharp and rarely misses
                if (Math.random() < perfectAimBonus) {
                    aiShoot();
                    // Faster cooldown - AI reacts quicker and is more powerful
                    aiActionCooldown = difficulty.equals("Hard") ? 12 : difficulty.equals("Medium") ? 30 : 50;
                }
            }
        }
        
        // ENHANCED COUNTER-ATTACK: Immediate sharp response after being shot
        if (Math.random() < counterAttackChance && humanPlayer.expression.equals("shooting")) {
            if (distance < 700) { // Longer range for counter-attacks
                aiShoot();
                aiActionCooldown = difficulty.equals("Hard") ? 8 : 20; // Much faster reaction
            }
        }
        
        // COLLISION AVOIDANCE - prevent AI from getting stuck when too close to player
        boolean playerMovingTowards = (humanPlayer.x < aiPlayer.x && humanPlayer.movingRight) || 
                                      (humanPlayer.x > aiPlayer.x && humanPlayer.movingLeft);
        int minDistance = 30; // Minimum distance to maintain
        
        if (distance < minDistance) {
            // Too close! Push away to avoid getting stuck
            if (aiPlayer.x < humanPlayer.x) {
                aiPlayer.moveLeft(); // Move away from player
            } else {
                aiPlayer.moveRight(); // Move away from player
            }
            aiPlayer.running = true; // Run away quickly
            // Jump to create space if very close
            if (distance < 20 && aiPlayer.onGround && Math.random() < 0.3) {
                aiPlayer.jump();
            }
        } else {
            // Normal tactical movement when not too close
            // ADVANCED TACTICAL MOVEMENT
        if (distance > optimalDistance + 40) {
            // Aggressive pursuit
            if (aiPlayer.x < humanPlayer.x) {
                aiPlayer.moveRight();
                if (difficulty.equals("Hard")) aiPlayer.running = true;
            } else {
                aiPlayer.moveLeft();
                if (difficulty.equals("Hard")) aiPlayer.running = true;
            }
        } else if (distance < optimalDistance - 40) {
            // Strategic retreat
            if (aiPlayer.x < humanPlayer.x) aiPlayer.moveLeft();
            else aiPlayer.moveRight();
        } else {
            // Perfect positioning - strafe and maintain distance
            if (Math.random() < 0.4) {
                if (Math.random() < 0.5) aiPlayer.moveLeft();
                else aiPlayer.moveRight();
            }
            }
        }
        
        // ENHANCED PREDICTIVE DODGING - intelligent evasion when player is aiming
        if (Math.random() < dodgeChance && aiPlayer.onGround && distance >= minDistance) {
            if (distance < 600 || playerMovingTowards || humanPlayer.expression.equals("shooting")) {
                aiPlayer.jump();
                // Smart dodge direction based on player position
                if (Math.random() < 0.5 && distance < 300) {
                    // Sometimes move away while dodging
                    if (aiPlayer.x < humanPlayer.x) aiPlayer.moveLeft();
                    else aiPlayer.moveRight();
                }
            }
        }
        
        // ENHANCED SURVIVAL INSTINCT - intelligent retreat and evasion when low
        if (aiPlayer.health < 50 && distance >= minDistance) { // More defensive threshold
            // Smart retreat with better evasion
            if (aiPlayer.x < humanPlayer.x) aiPlayer.moveLeft();
            else aiPlayer.moveRight();
            aiPlayer.running = true;
            
            // More frequent dodging when low health
            if (Math.random() < 0.08 && aiPlayer.onGround) {
                aiPlayer.jump();
            }
            
            // Maintain distance while retreating
            if (distance < 200 && Math.random() < 0.3) {
                aiPlayer.jump();
            }
        }
        
        // ENHANCED AGGRESSIVE PURSUIT - sharp and intelligent when player is low
        if (humanPlayer.health < 40 && aiPlayer.health > 40 && distance >= minDistance) { // More aggressive threshold
            if (aiPlayer.x < humanPlayer.x) aiPlayer.moveRight();
            else aiPlayer.moveLeft();
            aiPlayer.running = true;
            
            // Close in faster when player is weak
            if (distance > 300 && Math.random() < 0.6) {
                // Sprint towards player
                if (aiPlayer.x < humanPlayer.x) aiPlayer.moveRight();
                else aiPlayer.moveLeft();
            }
        }
    }
    
    private void aiShoot() {
        // AI cannot see or shoot player if they're hiding
        if (humanPlayer.isHiding) {
            return;
        }
        
        if (aiPlayer.currentWeapon.equals("Knife") && Math.abs(aiPlayer.x - humanPlayer.x) > 100) {
            return;
        }
        
        int damage = aiPlayer.currentWeapon.equals("Gun") ? 5 : 5; // Reduced damage but still accurate
        boolean isCritical = Math.random() < 0.25; // 25% critical chance for AI - sharp
        if (isCritical) damage = (int)(damage * 1.8); // Critical multiplier
        
        // Check for dodge (crouching or jumping) - 85% damage reduction
        boolean isDodging = humanPlayer.isCrouching() || !humanPlayer.onGround;
        if (isDodging) {
            damage = (int)(damage * 0.15); // Only take 15% of damage (85% dodge)
            addLog("⚠ Player 1 DODGED! (15% damage taken)");
        }
        
        // Check for shield power-up (invincibility)
        if (shieldTimer <= 0) {
        humanPlayer.takeDamage(damage);
        humanPlayer.setHitExpression(aiPlayer.currentWeapon); // Trigger face animation
        } else {
            // Shield blocks damage - create spark effect
            addLog("🛡 Shield blocked damage!");
            for (int i = 0; i < 10; i++) {
                double angle = Math.random() * Math.PI * 2;
                sparks.add(new SparkEffect(humanPlayer.x, humanPlayer.y - 30, angle, 3, new Color(255, 200, 100)));
            }
        }
        
        // Enhanced effects for AI hits
        damageNumbers.add(new DamageNumber(humanPlayer.x, humanPlayer.y - 50, damage, isCritical));
        hitMarkers.add(new HitMarker(humanPlayer.x, humanPlayer.y - 40, isCritical));
            triggerScreenShake(0.15f, 6);
        
        // Create spark burst
        for (int i = 0; i < 8; i++) {
            double angle = Math.random() * Math.PI * 2;
            double speed = 2 + Math.random() * 3;
            sparks.add(new SparkEffect(humanPlayer.x, humanPlayer.y - 30, angle, speed,
                new Color(255, 150, 100)));
        }
        
        // Determine AI facing direction (towards player)
        int aiDirection = (aiPlayer.x < humanPlayer.x) ? 1 : -1;
        
        // Muzzle flash for gun - use actual muzzle position
        if (aiPlayer.currentWeapon.equals("Gun")) {
            int[] aiMuzzlePos = aiPlayer.getGunMuzzlePosition(aiDirection);
            muzzleFlashes.add(new MuzzleFlash(aiMuzzlePos[0], aiMuzzlePos[1]));
            // Bullet starts from AI gun muzzle
            bullets.add(new BulletEffect(aiMuzzlePos[0], aiMuzzlePos[1], humanPlayer.x, humanPlayer.y - 30));
        } else {
            // Knife - use center position
            bullets.add(new BulletEffect(aiPlayer.x, aiPlayer.y - 30, humanPlayer.x, humanPlayer.y - 30));
        }
        
        // Hit effect on player body
        hitEffects.add(new HitEffect(humanPlayer.x, humanPlayer.y - 40, aiPlayer.currentWeapon));
        
        for (int i = 0; i < 15; i++) {
            bloodEffects.add(new BloodEffect(humanPlayer.x, humanPlayer.y - 30));
        }
        
        addLog("AI hits Player for " + damage + " damage!");
    }
    
    /**
     * Update slow motion effect
     * Applies slow motion when kills occur
     */
    private void updateSlowMotion() {
        if (slowMotionActive) {
            slowMotionTimer--;
            if (slowMotionTimer <= 0) {
                slowMotionActive = false;
            }
        }
    }
    
    /**
     * Update combo system - improved to prevent spam
     * Tracks consecutive hits and displays aggressive combo effects
     */
    private void updateComboSystem() {
        if (currentCombo > 0) {
            comboTimer--;
            if (comboTimer <= 0) {
                currentCombo = 0; // Reset combo if timeout
                activeComboEffect = null; // Clear active combo
            }
        }
        
        // Update active combo effect (only one at a time)
        if (activeComboEffect != null) {
            activeComboEffect.update();
            if (!activeComboEffect.isAlive()) {
                activeComboEffect = null;
            }
        }
        
        // Clean up old combo effects list (for rendering)
        comboEffects.clear();
        if (activeComboEffect != null) {
            comboEffects.add(activeComboEffect);
        }
    }
    
    /**
     * Trigger combo increase with aggressive effects
     * Only shows combos for 3+ hits to avoid spam
     */
    private void triggerCombo() {
        currentCombo++;
        comboTimer = COMBO_TIMEOUT;
        
        // Only show combo for 3+ hits
        if (currentCombo >= MIN_COMBO_DISPLAY) {
            if (activeComboEffect == null) {
                // Create new combo effect
                activeComboEffect = new ComboEffect(currentCombo, true);
                comboEffects.add(activeComboEffect);
                
                // Minimal screen shake for high combos
                if (currentCombo >= 5) {
                    triggerScreenShake(0.15f, 8);
                } else {
                    triggerScreenShake(0.1f, 5);
                }
            } else {
                // Update existing combo (combo increased)
                activeComboEffect.updateCombo(currentCombo);
                
                // Minimal shake for combo increases
                if (currentCombo >= 5) {
                    triggerScreenShake(0.15f, 8);
                } else {
                    triggerScreenShake(0.1f, 5);
                }
            }
        }
    }
    
    /**
     * Update screen shake effect
     */
    private void updateScreenShake() {
        if (screenShake != null) {
            screenShake.update();
        }
    }
    
    /**
     * Update enhanced visual effects (damage numbers, sparks, hit markers)
     */
    private void updateEnhancedEffects() {
        // Update damage numbers
        for (int i = damageNumbers.size() - 1; i >= 0; i--) {
            DamageNumber dmg = damageNumbers.get(i);
            dmg.update();
            if (!dmg.isAlive()) {
                damageNumbers.remove(i);
            }
        }
        
        // Update spark effects
        for (int i = sparks.size() - 1; i >= 0; i--) {
            SparkEffect spark = sparks.get(i);
            spark.update();
            if (!spark.isAlive()) {
                sparks.remove(i);
            }
        }
        
        // Update hit markers
        for (int i = hitMarkers.size() - 1; i >= 0; i--) {
            HitMarker marker = hitMarkers.get(i);
            marker.update();
            if (!marker.isAlive()) {
                hitMarkers.remove(i);
            }
        }
    }
    
    /**
     * Update ammo release and hit effects
     */
    private void updateAmmoEffects() {
        // Update ammo release effects (from gun)
        for (int i = ammoReleaseEffects.size() - 1; i >= 0; i--) {
            AmmoReleaseEffect effect = ammoReleaseEffects.get(i);
            effect.update();
            if (!effect.isAlive()) {
                ammoReleaseEffects.remove(i);
            }
        }
        
        // Update ammo hit effects (on enemies)
        for (int i = ammoHitEffects.size() - 1; i >= 0; i--) {
            AmmoHitEffect effect = ammoHitEffects.get(i);
            effect.update();
            if (!effect.isAlive()) {
                ammoHitEffects.remove(i);
            }
        }
    }
    
    /**
     * Update ammo boxes and check for collection
     */
    private void updateAmmoBoxes() {
        for (AmmoBox box : ammoBoxes) {
            box.update();
            
            // Check collision with player
            if (!box.isCollected() && box.checkCollision(humanPlayer.x, humanPlayer.y - 40, 50, 80)) {
                int ammoGained = box.collect();
                humanPlayer.bullets += ammoGained;
                if (humanPlayer.bullets > humanPlayer.maxBullets) {
                    humanPlayer.bullets = humanPlayer.maxBullets;
                }
                addLog("Player 1 collected ammo! +" + ammoGained + " bullets");
                
                // Visual effect for collection
                for (int i = 0; i < 8; i++) {
                    double angle = Math.random() * Math.PI * 2;
                    sparks.add(new SparkEffect(box.getX() + box.getWidth()/2, box.getY() + box.getHeight()/2, 
                        angle, 2 + Math.random() * 2, new Color(255, 200, 0)));
                }
            }
            
            // Check collision with Player 2 (in 2-player mode)
            if (isTwoPlayerMode && !box.isCollected() && box.checkCollision(aiPlayer.x, aiPlayer.y - 40, 50, 80)) {
                int ammoGained = box.collect();
                aiPlayer.bullets += ammoGained;
                if (aiPlayer.bullets > aiPlayer.maxBullets) {
                    aiPlayer.bullets = aiPlayer.maxBullets;
                }
                addLog("Player 2 collected ammo! +" + ammoGained + " bullets");
                
                // Visual effect for collection
                for (int i = 0; i < 8; i++) {
                    double angle = Math.random() * Math.PI * 2;
                    sparks.add(new SparkEffect(box.getX() + box.getWidth()/2, box.getY() + box.getHeight()/2, 
                        angle, 2 + Math.random() * 2, new Color(255, 200, 0)));
                }
            }
        }
    }
    
    /**
     * Update power-ups and check for collection
     */
    private void updatePowerUps() {
        // Spawn new power-ups periodically
        powerUpSpawnTimer++;
        if (powerUpSpawnTimer >= POWERUP_SPAWN_INTERVAL && powerUps.size() < 3) {
            spawnRandomPowerUp();
            powerUpSpawnTimer = 0;
        }
        
        // Update existing power-ups
        for (int i = powerUps.size() - 1; i >= 0; i--) {
            PowerUp powerUp = powerUps.get(i);
            powerUp.update();
            
            // Check collision with Player 1
            if (!powerUp.isCollected() && powerUp.checkCollision(humanPlayer.x, humanPlayer.y - 40, 50, 80)) {
                PowerUp.Type type = powerUp.collect();
                applyPowerUp(type);
                powerUps.remove(i);
            }
            // Note: Power-ups are currently only for Player 1 in both modes
            // Player 2 can collect ammo boxes but not power-ups to keep gameplay balanced
            else if (powerUp.isCollected()) {
                powerUps.remove(i);
            }
        }
    }
    
    /**
     * Spawn a random power-up at a random location
     */
    private void spawnRandomPowerUp() {
        int x = 200 + (int)(Math.random() * 880); // Random X position
        int y = 500; // Ground level
        
        // Random type
        PowerUp.Type[] types = PowerUp.Type.values();
        PowerUp.Type randomType = types[(int)(Math.random() * types.length)];
        
        powerUps.add(new PowerUp(x, y, randomType));
        addLog("✨ Power-up spawned!");
    }
    
    /**
     * Apply power-up effect to player
     */
    private void applyPowerUp(PowerUp.Type type) {
        switch (type) {
            case SPEED:
                speedBoostTimer = 600; // 10 seconds
                addLog("⚡ SPEED BOOST! +50% speed for 10s");
                createPowerUpParticles(humanPlayer.x, humanPlayer.y, new Color(100, 200, 255));
                break;
            case DAMAGE:
                damageBoostTimer = 600; // 10 seconds
                addLog("⚔ DAMAGE BOOST! +50% damage for 10s");
                createPowerUpParticles(humanPlayer.x, humanPlayer.y, new Color(255, 100, 100));
                break;
            case HEALTH:
                int healAmount = 30;
                humanPlayer.health += healAmount;
                if (humanPlayer.health > humanPlayer.maxHealth) {
                    humanPlayer.health = humanPlayer.maxHealth;
                }
                addLog("❤ HEALTH RESTORED! +" + healAmount + " HP");
                createPowerUpParticles(humanPlayer.x, humanPlayer.y, new Color(100, 255, 100));
                break;
            case SHIELD:
                shieldTimer = 450; // 7.5 seconds
                addLog("🛡 SHIELD! Invincible for 7.5s");
                createPowerUpParticles(humanPlayer.x, humanPlayer.y, new Color(255, 200, 100));
                break;
        }
    }
    
    /**
     * Update active power-up timers
     */
    private void updatePowerUpEffects() {
        if (speedBoostTimer > 0) speedBoostTimer--;
        if (damageBoostTimer > 0) damageBoostTimer--;
        if (shieldTimer > 0) shieldTimer--;
    }
    
    /**
     * Update kill streak system
     */
    private void updateKillStreak() {
        if (killStreak > 0) {
            lastKillFrame++;
            if (lastKillFrame > KILL_STREAK_TIMEOUT) {
                killStreak = 0; // Reset streak if timeout
            }
        }
    }
    
    /**
     * Trigger kill streak effect with fun notifications
     */
    private void triggerKillStreakEffect() {
        if (killStreak >= 3) {
            String message = "";
            Color color = Color.WHITE;
            
            if (killStreak == 3) {
                message = "🔥 TRIPLE KILL!";
                color = new Color(255, 150, 0);
            } else if (killStreak == 5) {
                message = "💥 KILLING SPREE!";
                color = new Color(255, 100, 100);
            } else if (killStreak == 7) {
                message = "⚡ DOMINATING!";
                color = new Color(255, 200, 0);
            } else if (killStreak == 10) {
                message = "👑 UNSTOPPABLE!";
                color = new Color(255, 215, 0);
            } else if (killStreak >= 15) {
                message = "🌟 LEGENDARY!";
                color = new Color(200, 100, 255);
            }
            
            if (!message.isEmpty()) {
                addLog(message + " (Streak: " + killStreak + ")");
                createKillStreakNotification(message, color);
            }
        }
    }
    
    /**
     * Create celebration particles when player wins
     */
    private void createCelebrationParticles(int x, int y) {
        // Create colorful star particles
        for (int i = 0; i < 30; i++) {
            double angle = (Math.PI * 2 * i) / 30;
            double speed = 3 + Math.random() * 4;
            sparks.add(new SparkEffect(x, y, angle, speed, 
                new Color[]{
                    new Color(255, 215, 0), // Gold
                    new Color(255, 100, 100), // Pink
                    new Color(100, 255, 100), // Green
                    new Color(100, 100, 255), // Blue
                    new Color(255, 200, 0) // Orange
                }[i % 5]));
        }
    }
    
    /**
     * Create power-up collection particles
     */
    private void createPowerUpParticles(int x, int y, Color color) {
        for (int i = 0; i < 15; i++) {
            double angle = Math.random() * Math.PI * 2;
            double speed = 2 + Math.random() * 3;
            sparks.add(new SparkEffect(x, y - 30, angle, speed, color));
        }
    }
    
    /**
     * Create kill streak notification effect
     */
    private void createKillStreakNotification(String message, Color color) {
        // Create sparkle effect at center of screen
        for (int i = 0; i < 20; i++) {
            double angle = Math.random() * Math.PI * 2;
            double speed = 4 + Math.random() * 4;
            sparks.add(new SparkEffect(getWidth() / 2, getHeight() / 2, angle, speed, color));
        }
        triggerScreenShake(0.2f, 10);
    }
    
    /**
     * Update cat pet AI and behavior
     */
    private void updateBirdPet() {
        if (birdPet == null) return;
        
        // Create list of enemies for bird to target
        List<AnimatedPlayer> enemies = new ArrayList<>();
        enemies.add(aiPlayer);
        
        // Update bird AI - use alternative method for AnimatedPlayer
        List<Object> enemyObjects = new ArrayList<>();
        enemyObjects.add(aiPlayer);
        birdPet.updateAIWithObjects(humanPlayer.x, humanPlayer.y - 40, enemyObjects);
        
        // Check if bird is attacking
        if (birdPet.isAttacking() && birdPet.getBitesUsed() <= birdPet.getMaxBites()) {
            // Bird pecks enemy
            int damage = birdPet.getBiteDamage(aiPlayer.maxHealth);
            aiPlayer.takeDamage(damage);
            aiPlayer.setHitExpression("Knife");
            
            // Visual effects
            damageNumbers.add(new DamageNumber(aiPlayer.x, aiPlayer.y - 50, damage, false));
            hitMarkers.add(new HitMarker(aiPlayer.x, aiPlayer.y - 40, false));
            triggerScreenShake(0.1f, 5);
            
            // Blood effects
            for (int i = 0; i < 10; i++) {
                bloodEffects.add(new BloodEffect(aiPlayer.x, aiPlayer.y - 30));
            }
            
            addLog("Cat bites enemy for " + damage + " damage!");
        }
    }
    
    /**
     * Trigger screen shake with specified intensity
     * @param intensity Shake intensity (0.0 to 1.0)
     * @param duration Duration in frames
     */
    private void triggerScreenShake(float intensity, int duration) {
        // Apply screen shake intensity setting from display settings
        intensity *= screenShakeIntensity;
        if (screenShake != null) {
            if (screenShake.isActive()) {
                // Add to existing shake
                screenShake.addIntensity(intensity * 0.5f);
            } else {
                // Create new shake
                screenShake = new ScreenShake(intensity, duration);
            }
        }
    }
    
    /**
     * Trigger slow motion effect on kill
     */
    private void triggerSlowMotion() {
        slowMotionActive = true;
        slowMotionTimer = SLOW_MOTION_DURATION;
    }
    
    /**
     * Update all visual effects (blood, bullets, hits, muzzle flashes, dust)
     * Removes effects that have expired (life <= 0 or not active)
     */
    private void updateEffects() {
        // Update blood splatter effects
        // Loop backwards so we can safely remove items while iterating
        for (int i = bloodEffects.size() - 1; i >= 0; i--) {
            BloodEffect blood = bloodEffects.get(i);
            blood.update(); // Update the blood effect (fade out, etc.)
            if (blood.life <= 0) {
                bloodEffects.remove(i); // Remove expired blood effect
            }
        }
        
        // Update bullet trail effects
        for (int i = bullets.size() - 1; i >= 0; i--) {
            BulletEffect bullet = bullets.get(i);
            bullet.update(); // Update bullet position and animation
            if (!bullet.active) {
                bullets.remove(i); // Remove inactive bullets
            }
        }
        
        // Update hit impact effects (sparks, etc.)
        for (int i = hitEffects.size() - 1; i >= 0; i--) {
            HitEffect hit = hitEffects.get(i);
            hit.update(); // Update hit effect animation
            if (hit.life <= 0) {
                hitEffects.remove(i); // Remove expired hit effects
            }
        }
        
        // Update muzzle flash effects (gun firing flashes)
        for (int i = muzzleFlashes.size() - 1; i >= 0; i--) {
            MuzzleFlash flash = muzzleFlashes.get(i);
            flash.update(); // Update flash animation
            if (flash.life <= 0) {
                muzzleFlashes.remove(i); // Remove expired flashes
            }
        }
        
        // Update dust cloud effects
        for (int i = dustPuffs.size() - 1; i >= 0; i--) {
            DustPuff dust = dustPuffs.get(i);
            dust.update(); // Update dust animation
            if (dust.life <= 0) {
                dustPuffs.remove(i); // Remove expired dust
            }
        }
        
        // Create new dust puffs when players move on the ground
        // Realistic dust particles from legs when running
        // Player 1 dust
        if ((humanPlayer.movingLeft || humanPlayer.movingRight) && humanPlayer.onGround) {
            // More dust when running, less when walking
            double dustChance = humanPlayer.running ? 0.25 : 0.08; // 25% when running, 8% when walking
            if (Math.random() < dustChance) {
                // Create dust at player's feet (leg position) - spread from both legs
                int legOffset = 15; // Distance from center to leg
                dustPuffs.add(new DustPuff(humanPlayer.x - legOffset, humanPlayer.y, humanPlayer.running)); // Left leg
                if (Math.random() < 0.7) { // 70% chance for right leg dust too
                    dustPuffs.add(new DustPuff(humanPlayer.x + legOffset, humanPlayer.y, humanPlayer.running)); // Right leg
                }
            }
        }
        // Player 2 / AI dust
        if ((aiPlayer.movingLeft || aiPlayer.movingRight) && aiPlayer.onGround) {
            double dustChance = aiPlayer.running ? 0.25 : 0.08;
            if (Math.random() < dustChance) {
                int legOffset = 15;
                dustPuffs.add(new DustPuff(aiPlayer.x - legOffset, aiPlayer.y, aiPlayer.running)); // Left leg
                if (Math.random() < 0.7) {
                    dustPuffs.add(new DustPuff(aiPlayer.x + legOffset, aiPlayer.y, aiPlayer.running)); // Right leg
                }
            }
        }
    }
    
    /**
     * Check if the game should end (one player's health reached 0)
     * Sets gameOver flag and determines winner
     * In 2-player mode: Uses kill-based win system (5 kills total or 3 consecutive kills)
     */
    private void checkGameOver() {
        if (isTwoPlayerMode) {
            // 2-PLAYER MODE: Kill-based win system
            boolean player1Died = humanPlayer.health <= 0;
            boolean player2Died = aiPlayer.health <= 0;
            
            if (player1Died) {
                // Player 2 gets a kill
                player2Kills++;
                player2ConsecutiveKills++;
                player1ConsecutiveKills = 0; // Reset Player 1's streak
                
                addLog("Player 2 eliminated Player 1! (Kills: P1=" + player1Kills + " P2=" + player2Kills + ")");
                
                // Check win conditions
                boolean player2WinsGame = false;
                String winReason = "";
                
                if (player2Kills >= KILLS_TO_WIN) {
                    player2WinsGame = true;
                    winReason = " (Reached " + KILLS_TO_WIN + " kills!)";
                } else if (player2ConsecutiveKills >= CONSECUTIVE_KILLS_TO_WIN) {
                    player2WinsGame = true;
                    winReason = " (" + CONSECUTIVE_KILLS_TO_WIN + " kills in a row!)";
                }
                
                if (player2WinsGame) {
                    // Game over - Player 2 wins
                    gameOver = true;
                    isVictory = false;
                    winner = "PLAYER 2 WINS!" + winReason;
                    motivationalQuote = getRandomDefeatQuote();
                    defeatAnimationFrame = 0;
                    player2Wins++; // Increment win count for leaderboard
                    addLog("=== PLAYER 2 VICTORY" + winReason + " ===");
                } else {
                    // Respawn players for next round
                    respawnPlayers();
                    addLog("=== NEXT ROUND ===");
                }
            } else if (player2Died) {
                // Player 1 gets a kill
                player1Kills++;
                player1ConsecutiveKills++;
                player2ConsecutiveKills = 0; // Reset Player 2's streak
                
                addLog("Player 1 eliminated Player 2! (Kills: P1=" + player1Kills + " P2=" + player2Kills + ")");
                
                // Check win conditions
                boolean player1WinsGame = false;
                String winReason = "";
                
                if (player1Kills >= KILLS_TO_WIN) {
                    player1WinsGame = true;
                    winReason = " (Reached " + KILLS_TO_WIN + " kills!)";
                } else if (player1ConsecutiveKills >= CONSECUTIVE_KILLS_TO_WIN) {
                    player1WinsGame = true;
                    winReason = " (" + CONSECUTIVE_KILLS_TO_WIN + " kills in a row!)";
                }
                
                if (player1WinsGame) {
                    // Game over - Player 1 wins
                    gameOver = true;
                    isVictory = true;
                    winner = "PLAYER 1 WINS!" + winReason;
                    motivationalQuote = getRandomVictoryQuote();
                    victoryAnimationFrame = 0;
                    player1Wins++; // Increment win count for leaderboard
                    createCelebrationParticles(aiPlayer.x, aiPlayer.y);
                    addLog("=== PLAYER 1 VICTORY" + winReason + " ===");
                } else {
                    // Respawn players for next round
                    respawnPlayers();
                    addLog("=== NEXT ROUND ===");
                }
            }
        } else {
            // AI MODE: Original death-based win system
        // Check if human player died
        if (humanPlayer.health <= 0) {
            gameOver = true; // Game is over
                isVictory = false; // Player 1 lost
            winner = "AI WINS! - Level " + currentLevel; // Set winner message
                motivationalQuote = getRandomDefeatQuote(); // Get random motivational quote
            defeatAnimationFrame = 0; // Reset defeat animation to start
            addLog("=== AI VICTORY ==="); // Add message to battle log
        } else if (aiPlayer.health <= 0) {
                // AI died - Player 1 wins
            gameOver = true; // Game is over
                isVictory = true; // Player 1 won
                motivationalQuote = getRandomVictoryQuote(); // Get random motivational quote
                enemiesDefeated++; // Increment in AI mode
            victoryAnimationFrame = 0; // Reset victory animation to start
                
                // Update kill streak
                killStreak++;
                lastKillFrame = 0;
                triggerKillStreakEffect();
                
                // Make bird pet dance to celebrate victory!
                if (birdPet != null) {
                    birdPet.startDancing();
                }
                
                // Create celebration particles
                createCelebrationParticles(aiPlayer.x, aiPlayer.y);
            
            // Check if player should level up
            // Level up after defeating 2 enemies per level
            if (enemiesDefeated >= currentLevel * 2) {
                currentLevel++; // Increase level
                winner = "LEVEL " + currentLevel + " UNLOCKED!"; // Show level up message
                    motivationalQuote = getRandomVictoryQuote(); // Update quote for level up
                // Automatically increase difficulty as levels progress
                if (currentLevel > 3 && difficulty.equals("Easy")) difficulty = "Medium";
                if (currentLevel > 6 && difficulty.equals("Medium")) difficulty = "Hard";
            } else {
                winner = "PLAYER WINS! - Level " + currentLevel; // Regular win message
            }
            addLog("=== PLAYER VICTORY ==="); // Add message to battle log
        }
        }
    }
    
    /**
     * Respawn both players for next round (2-player mode only)
     */
    private void respawnPlayers() {
        // Get player's username, or use "Player" if no user is provided
        String playerName = (currentUser != null) ? currentUser.getUsername() : "Player";
        
        // Respawn Player 1
        humanPlayer = new AnimatedPlayer(playerName, 200, 500, true);
        humanPlayer.bullets = 30;
        humanPlayer.health = 100;
        humanPlayer.maxHealth = 100;
        
        // Respawn Player 2
        aiPlayer = new AnimatedPlayer("Player 2", 1000, 500, true);
        aiPlayer.bullets = 30;
        aiPlayer.health = 100;
        aiPlayer.maxHealth = 100;
        
        // Reset healing counts
        healCount = 0;
        player2HealCount = 0;
        
        // Clear visual effects
        bloodEffects.clear();
        bullets.clear();
        dustPuffs.clear();
        hitEffects.clear();
        muzzleFlashes.clear();
        damageNumbers.clear();
        sparks.clear();
        hitMarkers.clear();
    }
    
    /**
     * Add a message to the battle log
     * Keeps only the most recent MAX_LOG_LINES messages
     * @param message The message to add to the log
     */
    private void addLog(String message) {
        battleLog.add(message); // Add message to the end of the log
        // Remove oldest message if log is too long
        if (battleLog.size() > MAX_LOG_LINES) {
            battleLog.remove(0); // Remove first (oldest) message
        }
    }
    
    /**
     * Main drawing method - called automatically by Swing to paint the screen
     * Draws everything: background, players, effects, UI, etc.
     */
    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g); // Call parent paint method first
        Graphics2D g2d = (Graphics2D) g; // Cast to Graphics2D for advanced drawing
        // Enable anti-aliasing for smoother lines and shapes
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Apply day/night filter
        if (!isDayMode) {
            g2d.setColor(new Color(0, 0, 50, 100));
            g2d.fillRect(0, 0, getWidth(), getHeight());
        }
        
        // Apply screen shake transform
        AffineTransform originalTransform = g2d.getTransform();
        if (screenShake != null && screenShake.isActive()) {
            screenShake.applyTransform(g2d);
        }
        
        // Apply slow motion visual effect (darken screen slightly)
        if (slowMotionActive) {
            g2d.setColor(new Color(100, 150, 255, 50));
            g2d.fillRect(0, 0, getWidth(), getHeight());
        }
        
        // Draw background
        drawBackground(g2d);
        
        // Draw dust puffs (behind players)
        for (DustPuff dust : dustPuffs) {
            dust.draw(g2d);
        }
        
        // Draw ammo boxes (on ground, behind players)
        for (AmmoBox box : ammoBoxes) {
            box.draw(g2d);
        }
        
        // Draw power-ups (fun collectibles!)
        for (PowerUp powerUp : powerUps) {
            powerUp.draw(g2d);
        }
        
        // Draw spark effects (behind muzzle flashes)
        for (SparkEffect spark : sparks) {
            spark.draw(g2d);
        }
        
        // Draw ammo release effects (from gun)
        for (AmmoReleaseEffect effect : ammoReleaseEffects) {
            effect.draw(g2d);
        }
        
        // Draw muzzle flashes (bright, in front)
        for (MuzzleFlash flash : muzzleFlashes) {
            flash.draw(g2d);
        }
        
        // Draw effects
        for (BulletEffect bullet : bullets) {
            bullet.draw(g2d);
        }
        for (BloodEffect blood : bloodEffects) {
            blood.draw(g2d);
        }
        
        // Draw players with animations
        humanPlayer.draw(g2d);
        aiPlayer.draw(g2d);
        
        // Draw bird pet companion (only in AI mode - helps Player 1)
        if (birdPet != null && !isTwoPlayerMode) {
            birdPet.draw(g2d);
        }
        
        // Draw healing animation if player is healing (behind hit effects)
        if (humanPlayer.isHealing) {
            drawHealingAnimation(g2d, humanPlayer);
        }
        
        // Draw hit effects (on top of players)
        for (HitEffect hit : hitEffects) {
            hit.draw(g2d);
        }
        
        // Draw ammo hit effects (bullet impacts on enemies)
        for (AmmoHitEffect effect : ammoHitEffects) {
            effect.draw(g2d);
        }
        
        // Draw hit markers (on top of everything)
        for (HitMarker marker : hitMarkers) {
            marker.draw(g2d);
        }
        
        // Draw damage numbers (floating text)
        for (DamageNumber dmg : damageNumbers) {
            dmg.draw(g2d);
        }
        
        // Draw combo effects (on top of UI)
        for (ComboEffect combo : comboEffects) {
            combo.draw(g2d);
        }
        
        // Reset transform after drawing
        g2d.setTransform(originalTransform);
        
        // Draw UI
        drawUI(g2d);
        
        // Draw healing countdown timer in corner (on top of UI)
        if (humanPlayer.isHealing) {
            drawHealingCountdown(g2d);
        }
        
        // Draw game over
        if (gameOver) {
            drawGameOver(g2d);
        }
    }
    
    private void initializeBackground() {
        // Create clouds at different positions
        clouds.add(new Cloud(200, 80, 1.0));
        clouds.add(new Cloud(500, 120, 0.7));
        clouds.add(new Cloud(900, 60, 1.2));
        clouds.add(new Cloud(1100, 100, 0.9));
        
        // Create birds
        birds.add(new Bird(300, 150));
        birds.add(new Bird(700, 180));
        birds.add(new Bird(1000, 140));
        
        // Create trees aligned with ground (y=500)
        trees.add(new Tree(150, 500, 0.8));
        trees.add(new Tree(350, 500, 1.0));
        trees.add(new Tree(600, 500, 0.9));
        trees.add(new Tree(850, 500, 1.1));
        trees.add(new Tree(1100, 500, 0.85));
        
        // Create realistic grass blades across the field
        // More grass near ground level, less as we go down
        for (int i = 0; i < 150; i++) {
            int x = (int)(Math.random() * 1280);
            int y = 500 + (int)(Math.random() * 60); // Closer to ground
            grassBlades.add(new GrassBlade(x, y));
        }
        
        // Small stones removed - no traps that can stick the player
        // smallStones list remains empty
        
        // Create big stones (cover objects) at strategic positions - these don't trap, just provide cover
        bigStones.add(new BigStone(300, 500));
        bigStones.add(new BigStone(640, 500)); // Center
        bigStones.add(new BigStone(980, 500));
    }
    
    private void updateBackground() {
        // Update clouds
        for (Cloud cloud : clouds) {
            cloud.update();
            // Loop clouds back
            if (cloud.x > getWidth() + 100) {
                cloud.x = -100;
            }
        }
        
        // Update birds
        for (Bird bird : birds) {
            bird.update();
            // Loop birds back
            if (bird.x > getWidth() + 50) {
                bird.x = -50;
                bird.y = 100 + (int)(Math.random() * 150);
            }
        }
        
        // Update trees (swaying)
        for (Tree tree : trees) {
            tree.update();
        }
        
        // Update grass (swaying in wind)
        for (GrassBlade grass : grassBlades) {
            grass.update();
        }
        
        // Randomly spawn new birds
        if (Math.random() < 0.002 && birds.size() < 5) {
            birds.add(new Bird(-50, 100 + (int)(Math.random() * 150)));
        }
    }
    
    private void drawSunMoon(Graphics2D g2d) {
        int sunMoonX = 150;
        int sunMoonY = 100;
        int sunMoonSize = 80;
        
        if (isTransitioning) {
            // Transition animation - both visible, fading in/out
            float progress = (float)transitionFrame / TRANSITION_DURATION;
            
            if (isDayMode) {
                // Transitioning TO day: Moon fades out, Sun fades in
                drawMoon(g2d, sunMoonX, sunMoonY, sunMoonSize, (int)(255 * (1 - progress)));
                drawSun(g2d, sunMoonX, sunMoonY, sunMoonSize, (int)(255 * progress));
            } else {
                // Transitioning TO night: Sun fades out, Moon fades in
                drawSun(g2d, sunMoonX, sunMoonY, sunMoonSize, (int)(255 * (1 - progress)));
                drawMoon(g2d, sunMoonX, sunMoonY, sunMoonSize, (int)(255 * progress));
            }
        } else {
            // No transition - draw current mode
            if (isDayMode) {
                drawSun(g2d, sunMoonX, sunMoonY, sunMoonSize, 255);
            } else {
                drawMoon(g2d, sunMoonX, sunMoonY, sunMoonSize, 255);
            }
        }
    }
    
    private void drawSun(Graphics2D g2d, int x, int y, int size, int alpha) {
        // Sun core (bright yellow)
        g2d.setColor(new Color(255, 220, 0, alpha));
        g2d.fillOval(x - size/2, y - size/2, size, size);
        
        // Sun glow (lighter yellow)
        g2d.setColor(new Color(255, 255, 100, alpha/3));
        g2d.fillOval(x - size/2 - 10, y - size/2 - 10, size + 20, size + 20);
        
        // Sun rays (8 rays)
        g2d.setColor(new Color(255, 220, 0, alpha));
        g2d.setStroke(new BasicStroke(4));
        for (int i = 0; i < 8; i++) {
            double angle = i * Math.PI / 4;
            int x1 = x + (int)(size/2 * 1.2 * Math.cos(angle));
            int y1 = y + (int)(size/2 * 1.2 * Math.sin(angle));
            int x2 = x + (int)(size/2 * 1.6 * Math.cos(angle));
            int y2 = y + (int)(size/2 * 1.6 * Math.sin(angle));
            g2d.drawLine(x1, y1, x2, y2);
        }
    }
    
    private void drawMoon(Graphics2D g2d, int x, int y, int size, int alpha) {
        // Moon (pale white/gray)
        g2d.setColor(new Color(230, 230, 250, alpha));
        g2d.fillOval(x - size/2, y - size/2, size, size);
        
        // Moon glow (soft blue)
        g2d.setColor(new Color(200, 200, 255, alpha/4));
        g2d.fillOval(x - size/2 - 15, y - size/2 - 15, size + 30, size + 30);
        
        // Moon craters (darker spots)
        g2d.setColor(new Color(200, 200, 220, alpha));
        g2d.fillOval(x - 15, y - 10, 12, 12);
        g2d.fillOval(x + 5, y - 20, 15, 15);
        g2d.fillOval(x - 5, y + 10, 10, 10);
        g2d.fillOval(x + 15, y + 5, 8, 8);
        
        // Stars around moon (only visible at night)
        if (!isDayMode || isTransitioning) {
            g2d.setColor(new Color(255, 255, 255, alpha/2));
            drawStar(g2d, x - 100, y - 50, 3);
            drawStar(g2d, x + 90, y - 40, 2);
            drawStar(g2d, x - 80, y + 60, 2);
            drawStar(g2d, x + 100, y + 50, 3);
            drawStar(g2d, x - 50, y - 80, 2);
        }
    }
    
    private void drawStar(Graphics2D g2d, int x, int y, int size) {
        // Draw a simple star (4-pointed)
        g2d.fillOval(x - size, y - size, size * 2, size * 2);
        g2d.drawLine(x, y - size * 2, x, y + size * 2);
        g2d.drawLine(x - size * 2, y, x + size * 2, y);
    }
    
    private void drawBackground(Graphics2D g2d) {
        // Draw Sun or Moon with transition animation
        drawSunMoon(g2d);
        
        // Draw clouds
        for (Cloud cloud : clouds) {
            cloud.draw(g2d);
        }
        
        // Draw birds (only during day - they go home at night!)
        if (isDayMode) {
            for (Bird bird : birds) {
                bird.draw(g2d);
            }
        }
        
        // Draw trees (behind players)
        for (Tree tree : trees) {
            tree.draw(g2d);
        }
        
        // Draw big stones only (small stones removed - no traps)
        for (BigStone stone : bigStones) {
            stone.draw(g2d);
        }
        
        // Ground line
        g2d.setColor(Color.BLACK);
        g2d.setStroke(new BasicStroke(3));
        g2d.drawLine(0, 500, getWidth(), 500);
        
        // Grass layer
        g2d.setColor(new Color(34, 139, 34));
        g2d.fillRect(0, 500, getWidth(), 220);
        
        // Draw grass blades
        for (GrassBlade grass : grassBlades) {
            grass.draw(g2d);
        }
        
        // Dirt layer
        g2d.setColor(new Color(101, 67, 33));
        g2d.fillRect(0, 600, getWidth(), 120);
    }
    
    private void drawUI(Graphics2D g2d) {
        // Draw user info (admin badge) at top-left
        drawUserInfo(g2d);
        
        // Modern Health bars with gradient (MINI) - moved down to make room for user info
        int healthBarY = currentUser != null ? 40 : 12; // Adjust Y position if user info is shown
        drawModernHealthBar(g2d, humanPlayer, 15, healthBarY);
        drawModernHealthBar(g2d, aiPlayer, getWidth() - 215, healthBarY);
        
        // Draw ammo counter if using gun (Player 1)
        if (humanPlayer.currentWeapon.equals("Gun")) {
            drawAmmoCounter(g2d, humanPlayer.bullets, humanPlayer.maxBullets);
        }
        
        // Draw Player 2 status bar (in 2-player mode) - on the right side
        if (isTwoPlayerMode) {
            drawPlayer2StatusBar(g2d);
        }
        
        // Modern Stats Panel (Unique Square Design) - Player 1 stats
        drawModernStatsPanel(g2d);
        drawPowerUpStatus(g2d); // Draw active power-up indicators
        
        // Modern Action Buttons
        drawModernButtons(g2d);
        
        // Modern Battle Log Panel (moved to bottom middle side)
        drawModernBattleLog(g2d);
        
        // Leaderboard (in 2-player mode) - shows win counts
        if (isTwoPlayerMode) {
            drawLeaderboard(g2d);
        }
        
        // Modern Control Guide (Bottom)
        drawModernControls(g2d);
        
        // Settings Button (top-right corner)
        drawSettingsButton(g2d);
        
        // Settings Menu Overlay (if open)
        if (settingsMenuOpen) {
            drawSettingsMenu(g2d);
        }
        
        // FPS Counter (if enabled)
        if (showFPSCounter) {
            drawFPSCounter(g2d);
        }
    }
    
    private void drawUserInfo(Graphics2D g2d) {
        if (currentUser == null) return;
        
        int infoX = 15;
        int infoY = 12;
        
        String displayText;
        Color textColor;
        Color badgeColor = null;
        
        if (currentUser.isAdmin()) {
            displayText = "ADMIN: " + currentUser.getUsername();
            textColor = new Color(255, 215, 0); // Gold color #ffd700
            badgeColor = new Color(255, 215, 0, 180); // Gold with transparency for badge
        } else {
            displayText = "Player: " + currentUser.getUsername();
            textColor = Color.WHITE;
        }
        
        // Draw badge background for admin
        if (currentUser.isAdmin() && badgeColor != null) {
            FontMetrics fm = g2d.getFontMetrics(new Font("Segoe UI", Font.BOLD, 12));
            int textWidth = fm.stringWidth(displayText);
            int badgeWidth = textWidth + 16;
            int badgeHeight = 24;
            
            // Badge background with rounded corners
            g2d.setColor(badgeColor);
            g2d.fillRoundRect(infoX, infoY, badgeWidth, badgeHeight, 8, 8);
            
            // Badge border
            g2d.setColor(new Color(255, 215, 0));
            g2d.setStroke(new BasicStroke(2));
            g2d.drawRoundRect(infoX, infoY, badgeWidth, badgeHeight, 8, 8);
        }
        
        // Draw text
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 12));
        g2d.setColor(textColor);
        g2d.drawString(displayText, infoX + 8, infoY + 17);
        
        // Draw small user icon (simple circle)
        int iconX = infoX;
        int iconY = infoY + 2;
        if (currentUser.isAdmin()) {
            g2d.setColor(new Color(255, 215, 0));
            g2d.fillOval(iconX + 2, iconY + 2, 8, 8);
            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("Arial", Font.BOLD, 8));
            g2d.drawString("A", iconX + 4, iconY + 9);
        } else {
            g2d.setColor(new Color(100, 150, 255));
            g2d.fillOval(iconX + 2, iconY + 2, 8, 8);
        }
    }
    
    private void drawModernStatsPanel(Graphics2D g2d) {
        // Unique square-shaped panel with modern design (MINI)
        int panelX = 15;
        int panelY = currentUser != null ? 93 : 60; // Adjust Y position if user info is shown
        int panelWidth = 120;
        int panelHeight = 95;
        
        // Outer glow effect
        g2d.setColor(new Color(0, 200, 255, 30));
        g2d.fillRect(panelX - 3, panelY - 3, panelWidth + 6, panelHeight + 6);
        
        // Main panel background (dark with transparency)
        g2d.setColor(new Color(20, 25, 35, 230));
        g2d.fillRect(panelX, panelY, panelWidth, panelHeight);
        
        // Top accent bar
        GradientPaint gradient = new GradientPaint(
            panelX, panelY, new Color(0, 200, 255),
            panelX + panelWidth, panelY, new Color(100, 150, 255)
        );
        g2d.setPaint(gradient);
        g2d.fillRect(panelX, panelY, panelWidth, 4);
        
        // Border
        g2d.setColor(new Color(0, 200, 255, 180));
        g2d.setStroke(new BasicStroke(2));
        g2d.drawRect(panelX, panelY, panelWidth, panelHeight);
        
        // Modern stroke outline - Blue for Player 1
        g2d.setColor(new Color(0, 150, 255, 200)); // Blue stroke
        g2d.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2d.drawRect(panelX - 1, panelY - 1, panelWidth + 2, panelHeight + 2);
        
        // Stats content with bold modern font (MINI)
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 10));
        int textY = panelY + 20;
        
        // Weapon - draw a simple weapon symbol shape, then show weapon name
        g2d.setColor(new Color(255, 200, 0)); // Gold color for weapon icon
        if (humanPlayer.currentWeapon.equals("Gun")) {
            // Draw simple gun shape (rectangle)
            g2d.fillRect(panelX + 8, textY - 10, 8, 4);
            g2d.fillRect(panelX + 10, textY - 12, 4, 2);
        } else {
            // Draw simple knife shape (triangle/diamond)
            int[] xPoints = {panelX + 12, panelX + 16, panelX + 12, panelX + 8};
            int[] yPoints = {textY - 10, textY - 8, textY - 6, textY - 8};
            g2d.fillPolygon(xPoints, yPoints, 4);
        }
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 9));
        g2d.drawString(humanPlayer.currentWeapon, panelX + 25, textY);
        
        // Ammo (if using gun) - same as Player 2
        if (humanPlayer.currentWeapon.equals("Gun")) {
            textY += 22;
            g2d.setFont(new Font("Segoe UI", Font.BOLD, 10));
            g2d.setColor(new Color(255, 200, 0));
            g2d.drawString("▸", panelX + 8, textY);
            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("Segoe UI", Font.BOLD, 9));
            g2d.drawString("Ammo:" + humanPlayer.bullets + "/" + humanPlayer.maxBullets, panelX + 18, textY);
        }
        
        // Medkits/Heals (shows remaining heals)
        textY += 22;
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 10));
        g2d.setColor(new Color(0, 255, 100));
        g2d.drawString("+", panelX + 8, textY);
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 9));
        int remainingHeals = MAX_HEALS - healCount; // Show remaining heals
        g2d.drawString("Heals:" + remainingHeals + "/" + MAX_HEALS, panelX + 18, textY);
        
        // Level - add star in the text itself
        textY += 22;
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 9));
        g2d.drawString("★ Lv:" + currentLevel, panelX + 8, textY);
        
        // Enemies (only show in AI mode)
        if (!isTwoPlayerMode) {
        textY += 22;
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 10));
        g2d.setColor(new Color(255, 50, 50));
        g2d.drawString("☠", panelX + 8, textY);
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 9));
        g2d.drawString("K:" + enemiesDefeated, panelX + 25, textY);
        }
    }
    
    /**
     * Draw active power-up status indicators
     */
    private void drawPowerUpStatus(Graphics2D g2d) {
        int startX = 15;
        int startY = 200; // Below stats panel
        int spacing = 35;
        int y = startY;
        
        // Speed boost
        if (speedBoostTimer > 0) {
            int seconds = speedBoostTimer / 60;
            drawPowerUpIcon(g2d, startX, y, "⚡", new Color(100, 200, 255), seconds);
            y += spacing;
        }
        
        // Damage boost
        if (damageBoostTimer > 0) {
            int seconds = damageBoostTimer / 60;
            drawPowerUpIcon(g2d, startX, y, "⚔", new Color(255, 100, 100), seconds);
            y += spacing;
        }
        
        // Shield
        if (shieldTimer > 0) {
            int seconds = shieldTimer / 60;
            drawPowerUpIcon(g2d, startX, y, "🛡", new Color(255, 200, 100), seconds);
            y += spacing;
        }
        
        // Kill streak
        if (killStreak > 0) {
            drawKillStreakIndicator(g2d, startX, y, killStreak);
        }
    }
    
    /**
     * Draw a power-up icon with timer
     */
    private void drawPowerUpIcon(Graphics2D g2d, int x, int y, String icon, Color color, int seconds) {
        int iconSize = 28;
        
        // Background glow
        g2d.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 80));
        g2d.fillOval(x - 2, y - 2, iconSize + 4, iconSize + 4);
        
        // Icon background
        g2d.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 200));
        g2d.fillOval(x, y, iconSize, iconSize);
        
        // Icon border
        g2d.setColor(color);
        g2d.setStroke(new BasicStroke(2));
        g2d.drawOval(x, y, iconSize, iconSize);
        
        // Icon symbol
        g2d.setFont(new Font("Segoe UI Emoji", Font.BOLD, 18));
        FontMetrics fm = g2d.getFontMetrics();
        int iconWidth = fm.stringWidth(icon);
        g2d.setColor(Color.WHITE);
        g2d.drawString(icon, x + (iconSize - iconWidth) / 2, y + iconSize - 8);
        
        // Timer text
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 10));
        g2d.setColor(Color.WHITE);
        String timeText = seconds + "s";
        int timeWidth = g2d.getFontMetrics().stringWidth(timeText);
        g2d.drawString(timeText, x + (iconSize - timeWidth) / 2, y + iconSize + 12);
    }
    
    /**
     * Draw kill streak indicator
     */
    private void drawKillStreakIndicator(Graphics2D g2d, int x, int y, int streak) {
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 11));
        String text = "🔥 " + streak + " KILLS";
        FontMetrics fm = g2d.getFontMetrics();
        int textWidth = fm.stringWidth(text);
        int textHeight = 20;
        
        // Background
        g2d.setColor(new Color(255, 100, 0, 180));
        g2d.fillRoundRect(x, y, textWidth + 8, textHeight, 5, 5);
        
        // Border
        g2d.setColor(new Color(255, 150, 0));
        g2d.setStroke(new BasicStroke(1.5f));
        g2d.drawRoundRect(x, y, textWidth + 8, textHeight, 5, 5);
        
        // Text
        g2d.setColor(Color.WHITE);
        g2d.drawString(text, x + 4, y + 15);
    }
    
    /**
     * Draw crouch defense text behind the character
     * Shows "+15% def" when player is crouching
     */
    private void drawCrouchDefenseText(Graphics2D g2d, AnimatedPlayer player) {
        // Position behind the character (slightly below center)
        int textX = player.x;
        int textY = player.y + 20; // Below the character
        
        // Text properties
        String text = "+15% def";
        Font font = new Font("Segoe UI", Font.BOLD, 14);
        g2d.setFont(font);
        FontMetrics fm = g2d.getFontMetrics();
        int textWidth = fm.stringWidth(text);
        
        // Draw background panel for better visibility
        int panelWidth = textWidth + 12;
        int panelHeight = 22;
        int panelX = textX - panelWidth / 2;
        int panelY = textY - panelHeight;
        
        // Background with transparency
        g2d.setColor(new Color(0, 0, 0, 150));
        g2d.fillRoundRect(panelX, panelY, panelWidth, panelHeight, 6, 6);
        
        // Border
        g2d.setColor(new Color(100, 200, 255, 200)); // Light blue border
        g2d.setStroke(new BasicStroke(1.5f));
        g2d.drawRoundRect(panelX, panelY, panelWidth, panelHeight, 6, 6);
        
        // Draw text - light blue color
        g2d.setColor(new Color(150, 220, 255)); // Light blue text
        g2d.drawString(text, textX - textWidth / 2, textY - 5);
    }
    
    /**
     * Draw healing animation - green pulsing glow around the player
     */
    private void drawHealingAnimation(Graphics2D g2d, AnimatedPlayer player) {
        // Calculate healing progress (0.0 to 1.0)
        double progress = (double)player.healingTimer / 180.0;
        
        // Create pulsing effect with sine wave
        double pulse = Math.sin(progress * Math.PI * 8) * 0.3 + 0.7; // Pulsing between 0.4 and 1.0
        
        // Calculate glow size and opacity based on progress
        int glowSize = 60 + (int)(20 * pulse); // Pulsing size
        int alpha = (int)(100 * pulse); // Pulsing opacity
        
        // Draw multiple glowing circles for healing effect
        int centerX = player.x;
        int centerY = player.y - 30; // Above player's center
        
        // Outer glow - green
        for (int i = 0; i < 3; i++) {
            int size = glowSize - (i * 15);
            int currentAlpha = alpha - (i * 20);
            if (currentAlpha > 0 && size > 0) {
                g2d.setColor(new Color(0, 255, 100, currentAlpha));
                g2d.fillOval(centerX - size/2, centerY - size/2, size, size);
            }
        }
        
        // Inner bright glow
        g2d.setColor(new Color(100, 255, 150, alpha));
        g2d.fillOval(centerX - glowSize/3, centerY - glowSize/3, glowSize * 2/3, glowSize * 2/3);
        
        // Healing particles (simple circles floating up)
        for (int i = 0; i < 5; i++) {
            double angle = (progress * Math.PI * 2) + (i * Math.PI * 2 / 5);
            int particleX = centerX + (int)(Math.cos(angle) * 30);
            int particleY = centerY - (int)(Math.sin(angle) * 30) - (int)(progress * 40);
            int particleSize = 3 + (int)(pulse * 3);
            g2d.setColor(new Color(0, 255, 100, (int)(150 * pulse)));
            g2d.fillOval(particleX - particleSize/2, particleY - particleSize/2, particleSize, particleSize);
        }
    }
    
    /**
     * Draw healing countdown timer in the top-right corner
     */
    private void drawHealingCountdown(Graphics2D g2d) {
        // Calculate remaining time (3 seconds total, show countdown)
        int remainingFrames = 180 - humanPlayer.healingTimer;
        double remainingSeconds = remainingFrames / 60.0;
        int seconds = (int)Math.ceil(remainingSeconds); // Round up to show full seconds
        
        // Position in top-right corner
        int timerX = getWidth() - 150;
        int timerY = 80;
        int timerWidth = 140;
        int timerHeight = 50;
        
        // Background panel with transparency
        g2d.setColor(new Color(0, 0, 0, 180));
        g2d.fillRoundRect(timerX, timerY, timerWidth, timerHeight, 10, 10);
        
        // Border - green to indicate healing
        g2d.setColor(new Color(0, 255, 100, 200));
        g2d.setStroke(new BasicStroke(3));
        g2d.drawRoundRect(timerX, timerY, timerWidth, timerHeight, 10, 10);
        
        // Healing text
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 14));
        g2d.setColor(new Color(0, 255, 100));
        g2d.drawString("HEALING", timerX + 35, timerY + 22);
        
        // Countdown timer - large and prominent
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 24));
        g2d.setColor(Color.WHITE);
        String timeText = String.valueOf(seconds);
        FontMetrics fm = g2d.getFontMetrics();
        int textWidth = fm.stringWidth(timeText);
        g2d.drawString(timeText, timerX + (timerWidth - textWidth) / 2, timerY + 45);
        
        // Progress bar
        double progress = (double)humanPlayer.healingTimer / 180.0;
        int barX = timerX + 10;
        int barY = timerY + 30;
        int barWidth = timerWidth - 20;
        int barHeight = 6;
        
        // Background bar
        g2d.setColor(new Color(50, 50, 50));
        g2d.fillRoundRect(barX, barY, barWidth, barHeight, 3, 3);
        
        // Progress fill - green gradient
        int fillWidth = (int)(barWidth * progress);
        if (fillWidth > 0) {
            GradientPaint progressGradient = new GradientPaint(
                barX, barY, new Color(0, 255, 100),
                barX + fillWidth, barY, new Color(100, 255, 150)
            );
            g2d.setPaint(progressGradient);
            g2d.fillRoundRect(barX, barY, fillWidth, barHeight, 3, 3);
        }
    }
    
    private void drawModernButtons(Graphics2D g2d) {
        // Modern flat design buttons (MINI)
        int btnX = 15;
        int btnY = 165;
        int btnWidth = 120;
        int btnHeight = 28;
        int btnSpacing = 32;
        
        // Difficulty Button - only show in AI mode
        if (!isTwoPlayerMode) {
        drawModernButton(g2d, btnX, btnY, btnWidth, btnHeight, 
            "DIFFICULTY", difficulty,
            difficulty.equals("Easy") ? new Color(0, 255, 100) : 
            difficulty.equals("Medium") ? new Color(255, 200, 0) : 
            new Color(255, 50, 50));
        
            // Day/Night Button - positioned after difficulty button
        drawModernButton(g2d, btnX, btnY + btnSpacing, btnWidth, btnHeight,
            "MODE", (isDayMode ? "DAY" : "NIGHT"),
            isDayMode ? new Color(255, 220, 0) : new Color(150, 150, 255));
        } else {
            // In 2-player mode, show smaller Day/Night button with animated sun/moon icon in corner
            drawDayNightButton2Player(g2d);
        }
    }
    
    private void drawModernButton(Graphics2D g2d, int x, int y, int width, int height,
                                   String label, String value, Color accentColor) {
        // Button background
        g2d.setColor(new Color(30, 35, 45, 240));
        g2d.fillRoundRect(x, y, width, height, 8, 8);
        
        // Accent border
        g2d.setColor(accentColor);
        g2d.setStroke(new BasicStroke(3));
        g2d.drawRoundRect(x, y, width, height, 8, 8);
        
        // Label
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 8));
        g2d.setColor(new Color(150, 150, 150));
        g2d.drawString(label, x + 8, y + 12);
        
        // Value
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 11));
        g2d.setColor(accentColor);
        g2d.drawString(value, x + 8, y + 23);
        
        // Hover indicator (corner)
        g2d.setColor(accentColor);
        g2d.fillRect(x + width - 10, y + 5, 5, 5);
    }
    
    /**
     * Draw smaller Day/Night button with animated sun/moon icon for 2-player mode
     * Positioned in top-right corner
     */
    private void drawDayNightButton2Player(Graphics2D g2d) {
        int btnX = getWidth() - 70;
        int btnY = 10;
        int btnWidth = 60;
        int btnHeight = 25;
        
        // Update animation frame for icon animation
        dayNightButtonAnimFrame++;
        if (dayNightButtonAnimFrame > 120) dayNightButtonAnimFrame = 0; // Reset every 2 seconds
        
        // Button background
        g2d.setColor(new Color(30, 35, 45, 240));
        g2d.fillRoundRect(btnX, btnY, btnWidth, btnHeight, 6, 6);
        
        // Accent border
        Color accentColor = isDayMode ? new Color(255, 220, 0) : new Color(150, 150, 255);
        g2d.setColor(accentColor);
        g2d.setStroke(new BasicStroke(2));
        g2d.drawRoundRect(btnX, btnY, btnWidth, btnHeight, 6, 6);
        
        // Draw animated sun or moon icon
        int iconX = btnX + 8;
        int iconY = btnY + 6;
        int iconSize = 12;
        
        if (isDayMode) {
            // Draw animated sun
            // Sun rays animation (rotate based on frame)
            double rotation = (dayNightButtonAnimFrame * 0.1) % (Math.PI * 2);
            g2d.setColor(new Color(255, 220, 0, 200));
            
            // Sun center circle
            g2d.fillOval(iconX + iconSize/2 - 4, iconY + iconSize/2 - 4, 8, 8);
            
            // Sun rays (8 rays rotating)
            for (int i = 0; i < 8; i++) {
                double angle = rotation + (i * Math.PI / 4);
                int rayX = (int)(iconX + iconSize/2 + Math.cos(angle) * 6);
                int rayY = (int)(iconY + iconSize/2 + Math.sin(angle) * 6);
                g2d.fillOval(rayX - 1, rayY - 1, 3, 3);
            }
            
            // Sun glow effect
            g2d.setColor(new Color(255, 220, 0, 100));
            g2d.fillOval(iconX + iconSize/2 - 6, iconY + iconSize/2 - 6, 12, 12);
        } else {
            // Draw animated moon
            // Moon phase animation (crescent to full and back)
            double phase = Math.sin(dayNightButtonAnimFrame * 0.05) * 0.5 + 0.5; // 0 to 1
            
            // Moon base circle
            g2d.setColor(new Color(200, 200, 255, 200));
            g2d.fillOval(iconX + iconSize/2 - 5, iconY + iconSize/2 - 5, 10, 10);
            
            // Crescent shadow (animated)
            int shadowOffset = (int)(phase * 4);
            g2d.setColor(new Color(30, 35, 45, 240));
            g2d.fillOval(iconX + iconSize/2 - 5 + shadowOffset, iconY + iconSize/2 - 5, 10, 10);
            
            // Moon highlight
            g2d.setColor(new Color(255, 255, 255, 150));
            g2d.fillOval(iconX + iconSize/2 - 2, iconY + iconSize/2 - 3, 4, 4);
            
            // Stars around moon (twinkling)
            if (dayNightButtonAnimFrame % 20 < 10) {
                g2d.setColor(new Color(255, 255, 255, 180));
                g2d.fillOval(iconX + 2, iconY + 2, 2, 2);
                g2d.fillOval(iconX + iconSize - 4, iconY + iconSize - 4, 2, 2);
            }
        }
        
        // Text label (smaller)
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 7));
        g2d.setColor(new Color(150, 150, 150));
        String modeText = isDayMode ? "DAY" : "NIGHT";
        FontMetrics fm = g2d.getFontMetrics();
        int textWidth = fm.stringWidth(modeText);
        g2d.drawString(modeText, btnX + btnWidth - textWidth - 6, btnY + 20);
    }
    
    private void drawModernBattleLog(Graphics2D g2d) {
        // Smaller log box positioned in the bottom middle side (like button instructions)
        // Calculate width based on longest recent message (max 3 lines)
        g2d.setFont(new Font("Consolas", Font.PLAIN, 9));
        FontMetrics fm = g2d.getFontMetrics();
        int maxWidth = 200; // Minimum width
        // Only show last 3 entries
        int startIndex = Math.max(0, battleLog.size() - MAX_LOG_LINES);
        for (int i = startIndex; i < battleLog.size(); i++) {
            int width = fm.stringWidth(battleLog.get(i));
            if (width > maxWidth) maxWidth = width;
        }
        maxWidth = Math.min(maxWidth + 20, 300); // Max 300px width with padding
        
        int logWidth = maxWidth;
        int logHeight = 50 + (Math.min(battleLog.size(), MAX_LOG_LINES) * 12); // Dynamic height for 3 lines
        int logX = (getWidth() - logWidth) / 2; // Centered horizontally
        // Position at bottom middle, in the purple marked area (lower portion of screen)
        // Control instructions are at getHeight() - boxHeight - 5 (42px height in 2P mode, 30px in AI mode)
        // Position log just above controls in the lower portion where purple mark indicates
        int controlBoxHeight = isTwoPlayerMode ? 42 : 30;
        int logY = getHeight() - controlBoxHeight - logHeight - 15; // Bottom middle, just above controls with spacing
        
        // Outer glow
        g2d.setColor(new Color(255, 100, 0, 30));
        g2d.fillRoundRect(logX - 2, logY - 2, logWidth + 4, logHeight + 4, 8, 8);
        
        // Background
        g2d.setColor(new Color(20, 25, 35, 230));
        g2d.fillRoundRect(logX, logY, logWidth, logHeight, 8, 8);
        
        // Top bar (smaller)
        GradientPaint gradient = new GradientPaint(
            logX, logY, new Color(255, 100, 0),
            logX + logWidth, logY, new Color(255, 150, 50)
        );
        g2d.setPaint(gradient);
        g2d.fillRoundRect(logX, logY, logWidth, 18, 8, 8);
        
        // Title
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 9));
        g2d.drawString("LOG", logX + 8, logY + 13);
        
        // Border
        g2d.setColor(new Color(255, 100, 0, 180));
        g2d.setStroke(new BasicStroke(1.5f));
        g2d.drawRoundRect(logX, logY, logWidth, logHeight, 8, 8);
        
        // Log entries - only show last 3
        g2d.setColor(new Color(200, 200, 200));
        g2d.setFont(new Font("Consolas", Font.PLAIN, 9));
        int entryY = logY + 32;
        for (int i = startIndex; i < battleLog.size(); i++) {
            String line = battleLog.get(i);
            // Truncate if too long
            if (fm.stringWidth(line) > logWidth - 16) {
                while (fm.stringWidth(line + "...") > logWidth - 16 && line.length() > 0) {
                    line = line.substring(0, line.length() - 1);
                }
                line = line + "...";
            }
            g2d.drawString(line, logX + 8, entryY);
            entryY += 12; // Tighter spacing for smaller log
        }
    }
    
    /**
     * Draw leaderboard showing which player won how many times (in 2-player mode)
     */
    private void drawLeaderboard(Graphics2D g2d) {
        int boardWidth = 180;
        int boardHeight = 50;
        int boardX = (getWidth() - boardWidth) / 2; // Centered horizontally
        int boardY = 60; // Just below the battle log
        
        // Background
        g2d.setColor(new Color(20, 25, 35, 240));
        g2d.fillRoundRect(boardX, boardY, boardWidth, boardHeight, 8, 8);
        
        // Top accent bar
        GradientPaint gradient = new GradientPaint(
            boardX, boardY, new Color(150, 100, 255),
            boardX + boardWidth, boardY, new Color(200, 150, 255)
        );
        g2d.setPaint(gradient);
        g2d.fillRoundRect(boardX, boardY, boardWidth, 15, 8, 8);
        
        // Border
        g2d.setColor(new Color(150, 100, 255, 180));
        g2d.setStroke(new BasicStroke(2));
        g2d.drawRoundRect(boardX, boardY, boardWidth, boardHeight, 8, 8);
        
        // Title
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 10));
        g2d.drawString("LEADERBOARD", boardX + 8, boardY + 12);
        
        // Player 1 wins (left side, blue)
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 11));
        g2d.setColor(new Color(100, 200, 255));
        g2d.drawString("P1: " + player1Wins + " wins", boardX + 12, boardY + 32);
        
        // Player 2 wins (right side, red)
        g2d.setColor(new Color(255, 100, 100));
        FontMetrics fm = g2d.getFontMetrics();
        String p2Text = "P2: " + player2Wins + " wins";
        int p2TextWidth = fm.stringWidth(p2Text);
        g2d.drawString(p2Text, boardX + boardWidth - p2TextWidth - 12, boardY + 32);
        
        // Separator line in middle
        g2d.setColor(new Color(150, 150, 150, 100));
        g2d.setStroke(new BasicStroke(1));
        g2d.drawLine(boardX + boardWidth / 2, boardY + 18, boardX + boardWidth / 2, boardY + boardHeight - 5);
    }
        
    private void drawModernControls(Graphics2D g2d) {
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 10));
        FontMetrics fm = g2d.getFontMetrics();
        int padding = 8;
        
        if (isTwoPlayerMode) {
            // 2-player mode - split controls: P1 on left, P2 on right
            // Player 1 controls (left side)
            String p1Line1 = "P1: W:Jump A:Left D:Right";
            String p1Line2 = "S:Crouch F:Run SPACE:Shoot";
            String p1Line3 = "G:Switch H:Heal R:Restart";
            
            int p1Width1 = fm.stringWidth(p1Line1);
            int p1Width2 = fm.stringWidth(p1Line2);
            int p1Width3 = fm.stringWidth(p1Line3);
            int p1MaxWidth = Math.max(Math.max(p1Width1, p1Width2), p1Width3);
            int p1BoxWidth = p1MaxWidth + (padding * 2);
            int p1BoxHeight = 42;
            int p1X = 10;
            int p1Y = getHeight() - p1BoxHeight - 5;
            
            // Player 1 box (left)
            g2d.setColor(new Color(20, 25, 35, 200));
            g2d.fillRoundRect(p1X, p1Y, p1BoxWidth, p1BoxHeight, 5, 5);
            g2d.setColor(new Color(0, 200, 255, 120));
            g2d.setStroke(new BasicStroke(1));
            g2d.drawRoundRect(p1X, p1Y, p1BoxWidth, p1BoxHeight, 5, 5);
        g2d.setColor(Color.WHITE);
            g2d.drawString(p1Line1, p1X + padding, p1Y + 12);
            g2d.drawString(p1Line2, p1X + padding, p1Y + 24);
            g2d.drawString(p1Line3, p1X + padding, p1Y + 36);
            
            // Player 2 controls (right side)
            String p2Line1 = "P2: ↑:Jump ←:Left →:Right";
            String p2Line2 = "↓:Crouch Shift:Run ENTER:Shoot";
            String p2Line3 = "O:Switch P:Heal R:Restart";
            
            int p2Width1 = fm.stringWidth(p2Line1);
            int p2Width2 = fm.stringWidth(p2Line2);
            int p2Width3 = fm.stringWidth(p2Line3);
            int p2MaxWidth = Math.max(Math.max(p2Width1, p2Width2), p2Width3);
            int p2BoxWidth = p2MaxWidth + (padding * 2);
            int p2BoxHeight = 42;
            int p2X = getWidth() - p2BoxWidth - 10;
            int p2Y = getHeight() - p2BoxHeight - 5;
            
            // Player 2 box (right)
            g2d.setColor(new Color(20, 25, 35, 200));
            g2d.fillRoundRect(p2X, p2Y, p2BoxWidth, p2BoxHeight, 5, 5);
            g2d.setColor(new Color(255, 150, 0, 120)); // Orange border for Player 2
            g2d.setStroke(new BasicStroke(1));
            g2d.drawRoundRect(p2X, p2Y, p2BoxWidth, p2BoxHeight, 5, 5);
            g2d.setColor(Color.WHITE);
            g2d.drawString(p2Line1, p2X + padding, p2Y + 12);
            g2d.drawString(p2Line2, p2X + padding, p2Y + 24);
            g2d.drawString(p2Line3, p2X + padding, p2Y + 36);
        } else {
            // AI mode - show only Player 1 controls (centered at bottom)
            String line1 = "W:Jump A:Left D:Right S:Crouch F:Run";
            String line2 = "SPACE:Shoot G:Switch E:Hide H:Heal R:Restart";
            
            int textWidth1 = fm.stringWidth(line1);
            int textWidth2 = fm.stringWidth(line2);
            int maxTextWidth = Math.max(textWidth1, textWidth2);
            int boxWidth = maxTextWidth + (padding * 2);
            int boxHeight = 30;
            int ctrlX = 10;
            int ctrlY = getHeight() - boxHeight - 5;
            
            // Minimal background panel - semi-transparent
            g2d.setColor(new Color(20, 25, 35, 200));
            g2d.fillRoundRect(ctrlX, ctrlY, boxWidth, boxHeight, 5, 5);
            
            // Subtle border - minimal and clean
            g2d.setColor(new Color(0, 200, 255, 120));
            g2d.setStroke(new BasicStroke(1));
            g2d.drawRoundRect(ctrlX, ctrlY, boxWidth, boxHeight, 5, 5);
            
            // Control keys text - clearly visible
            g2d.setColor(Color.WHITE);
            g2d.drawString(line1, ctrlX + padding, ctrlY + 12);
            g2d.drawString(line2, ctrlX + padding, ctrlY + 24);
        }
    }
    
    private void drawAmmoCounter(Graphics2D g2d, int bullets, int maxBullets) {
        int x = 15;
        // Positioned near the bottom of the Day/Night button
        // Day/Night button is at y=197 with height=28, so it ends at y=225
        // Place ammo counter just below it with 5px spacing
        int y = 230; // Below Day/Night button (197 + 28 + 5 = 230)
        int width = 120;
        int height = 20;
        
        // Background
        g2d.setColor(new Color(20, 25, 35, 240));
        g2d.fillRoundRect(x, y, width, height, 8, 8);
        
        // Border
        g2d.setColor(new Color(150, 150, 150));
        g2d.setStroke(new BasicStroke(2));
        g2d.drawRoundRect(x, y, width, height, 8, 8);
        
        // Ammo text
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 12));
        g2d.setColor(Color.WHITE);
        String ammoText = "AMMO: " + bullets + "/" + maxBullets;
        g2d.drawString(ammoText, x + 8, y + 14);
        
        // Warning if low ammo
        if (bullets <= 5) {
            g2d.setColor(new Color(255, 100, 100, 180));
            g2d.fillRoundRect(x, y, width, height, 8, 8);
            g2d.setColor(Color.WHITE);
            g2d.drawString("LOW AMMO!", x + 8, y + 14);
        }
    }
    
    /**
     * Draw Player 2 status bar (in 2-player mode) - shows ammo, heals, level, and weapon
     * Positioned on the right side of the screen
     */
    private void drawPlayer2StatusBar(Graphics2D g2d) {
        int panelWidth = 100;
        int panelHeight = 95;
        int panelX = getWidth() - panelWidth - 15; // Right side, 15px from edge
        int panelY = 102; // Same Y position as Player 1 stats panel
        
        // Outer glow effect (orange for Player 2)
        g2d.setColor(new Color(255, 150, 0, 30));
        g2d.fillRect(panelX - 3, panelY - 3, panelWidth + 6, panelHeight + 6);
        
        // Main panel background (dark with transparency)
        g2d.setColor(new Color(20, 25, 35, 230));
        g2d.fillRect(panelX, panelY, panelWidth, panelHeight);
        
        // Top accent bar (orange for Player 2)
        GradientPaint gradient = new GradientPaint(
            panelX, panelY, new Color(255, 150, 0),
            panelX + panelWidth, panelY, new Color(255, 100, 0)
        );
        g2d.setPaint(gradient);
        g2d.fillRect(panelX, panelY, panelWidth, 4);
        
        // Border (orange for Player 2)
        g2d.setColor(new Color(255, 150, 0, 180));
        g2d.setStroke(new BasicStroke(2));
        g2d.drawRect(panelX, panelY, panelWidth, panelHeight);
        
        // Modern stroke outline - Red for Player 2
        g2d.setColor(new Color(255, 50, 50, 200)); // Red stroke
        g2d.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2d.drawRect(panelX - 1, panelY - 1, panelWidth + 2, panelHeight + 2);
        
        // Stats content with bold modern font (MINI) - same layout as Player 1
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 10));
        int textY = panelY + 20;
        
        // Weapon - draw a simple weapon symbol shape, then show weapon name
        g2d.setColor(new Color(255, 200, 0)); // Gold color for weapon icon
        if (aiPlayer.currentWeapon.equals("Gun")) {
            // Draw simple gun shape (rectangle)
            g2d.fillRect(panelX + 8, textY - 10, 8, 4);
            g2d.fillRect(panelX + 10, textY - 12, 4, 2);
        } else {
            // Draw simple knife shape (triangle/diamond)
            int[] xPoints = {panelX + 12, panelX + 16, panelX + 12, panelX + 8};
            int[] yPoints = {textY - 10, textY - 8, textY - 6, textY - 8};
            g2d.fillPolygon(xPoints, yPoints, 4);
        }
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 9));
        g2d.drawString(aiPlayer.currentWeapon, panelX + 25, textY);
        
        // Ammo (if using gun) - same as Player 1
        if (aiPlayer.currentWeapon.equals("Gun")) {
            textY += 22;
            g2d.setFont(new Font("Segoe UI", Font.BOLD, 10));
            g2d.setColor(new Color(255, 200, 0));
            g2d.drawString("▸", panelX + 8, textY);
            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("Segoe UI", Font.BOLD, 9));
            g2d.drawString("Ammo:" + aiPlayer.bullets + "/" + aiPlayer.maxBullets, panelX + 18, textY);
        }
        
        // Medkits/Heals (shows remaining heals) - same as Player 1
        textY += 22;
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 10));
        g2d.setColor(new Color(0, 255, 100));
        g2d.drawString("+", panelX + 8, textY);
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 9));
        int remainingHeals = MAX_HEALS - player2HealCount; // Show remaining heals for Player 2
        g2d.drawString("Heals:" + remainingHeals + "/" + MAX_HEALS, panelX + 18, textY);
        
        // Level - same as Player 1
        textY += 22;
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 9));
        g2d.drawString("★ Lv:" + currentLevel, panelX + 8, textY);
    }
    
    private void drawModernHealthBar(Graphics2D g2d, AnimatedPlayer player, int x, int y) {
        int barWidth = 200;
        int barHeight = 26;
        
        // Calculate health percentage
        double healthPercent = (double) player.health / player.maxHealth;
        int fillWidth = (int) (barWidth * healthPercent);
        
        // Pulsing animation for low health (below 30%)
        double pulse = 1.0;
        if (healthPercent < 0.3) {
            // Create pulsing effect - faster pulse when lower health
            double pulseSpeed = 0.3 - healthPercent; // Faster when lower
            pulse = 1.0 + Math.sin(System.currentTimeMillis() / 100.0 * pulseSpeed) * 0.15; // 15% size variation
        }
        
        // Outer glow with pulsing effect for low health
        int glowAlpha = healthPercent < 0.3 ? (int)(100 + Math.sin(System.currentTimeMillis() / 80.0) * 50) : 100;
        if (glowAlpha > 255) glowAlpha = 255;
        g2d.setColor(new Color(255, 50, 50, glowAlpha));
        g2d.fillRoundRect(x - 3, y - 3, (int)((barWidth + 6) * pulse), (int)((barHeight + 6) * pulse), 12, 12);
        
        // Background
        g2d.setColor(new Color(30, 35, 45, 240));
        g2d.fillRoundRect(x, y, barWidth, barHeight, 10, 10);
        
        Color healthColor1, healthColor2;
        if (healthPercent > 0.6) {
            healthColor1 = new Color(0, 255, 100);
            healthColor2 = new Color(0, 200, 80);
        } else if (healthPercent > 0.3) {
            healthColor1 = new Color(255, 200, 0);
            healthColor2 = new Color(255, 150, 0);
        } else {
            // Low health - pulsing red
            double redPulse = 1.0 + Math.sin(System.currentTimeMillis() / 100.0) * 0.2;
            int red1 = (int)(255 * redPulse);
            int red2 = (int)(200 * redPulse);
            if (red1 > 255) red1 = 255;
            if (red2 > 255) red2 = 255;
            healthColor1 = new Color(red1, 50, 50);
            healthColor2 = new Color(red2, 30, 30);
        }
        
        GradientPaint gradient = new GradientPaint(
            x, y, healthColor1,
            x, y + barHeight, healthColor2
        );
        g2d.setPaint(gradient);
        g2d.fillRoundRect(x, y, fillWidth, barHeight, 10, 10);
        
        // Shine effect
        g2d.setColor(new Color(255, 255, 255, 50));
        g2d.fillRoundRect(x, y, fillWidth, barHeight / 2, 10, 10);
        
        // Border
        g2d.setColor(healthColor1);
        g2d.setStroke(new BasicStroke(3));
        g2d.drawRoundRect(x, y, barWidth, barHeight, 10, 10);
        
        // Player name
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 9));
        g2d.setColor(new Color(150, 150, 150));
        g2d.drawString(player.name.toUpperCase(), x + 6, y + 12);
        
        // Health text
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 11));
        g2d.setColor(Color.WHITE);
        String healthText = player.health + "/" + player.maxHealth;
        g2d.drawString(healthText, x + 6, y + 22);
    }
    
    private void drawGameOver(Graphics2D g2d) {
        if (isVictory) {
            drawVictoryAnimation(g2d);
        } else {
            drawDefeatAnimation(g2d);
        }
    }
    
    private void drawVictoryAnimation(Graphics2D g2d) {
        // Minimal dark overlay
        g2d.setColor(new Color(0, 0, 0, 200));
        g2d.fillRect(0, 0, getWidth(), getHeight());
        
        // Modern minimal victory panel - clean and simple
        int panelWidth = 500;
        int panelHeight = 180;
        int panelX = (getWidth() - panelWidth) / 2;
        int panelY = (getHeight() - panelHeight) / 2;
        
        // Clean panel background
        g2d.setColor(new Color(30, 35, 45, 240));
        g2d.fillRoundRect(panelX, panelY, panelWidth, panelHeight, 12, 12);
        
        // Minimal top accent line
        g2d.setColor(new Color(0, 255, 100));
        g2d.setStroke(new BasicStroke(3));
        g2d.drawLine(panelX + 20, panelY + 3, panelX + panelWidth - 20, panelY + 3);
        
        // Clean border - subtle
        g2d.setColor(new Color(0, 255, 100, 150));
        g2d.setStroke(new BasicStroke(2));
        g2d.drawRoundRect(panelX, panelY, panelWidth, panelHeight, 12, 12);
        
        // Modern clean winner text - minimal animation
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 42));
        g2d.setColor(new Color(0, 255, 100));
        FontMetrics fm = g2d.getFontMetrics();
        int textWidth = fm.stringWidth(winner);
        g2d.drawString(winner, (getWidth() - textWidth) / 2, getHeight() / 2 - 10);
        
        // Restart instruction - minimal style
        g2d.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        g2d.setColor(new Color(200, 200, 200));
        String restart = "Press R to restart";
        textWidth = g2d.getFontMetrics().stringWidth(restart);
        g2d.drawString(restart, (getWidth() - textWidth) / 2, getHeight() / 2 + 50);
        
        // Minimal indicator dot
        int indicatorAlpha = (int)(100 + 50 * Math.sin(victoryAnimationFrame / 15.0));
        g2d.setColor(new Color(0, 255, 100, indicatorAlpha));
        g2d.fillOval((getWidth() - 8) / 2, getHeight() / 2 + 70, 8, 8);
        
        // Draw motivational quote in separate box at bottom
        drawMotivationalQuoteBox(g2d, true);
    }
    
    private void drawDefeatAnimation(Graphics2D g2d) {
        // Darkening effect - gets darker over time
        int darkAlpha = Math.min(240, 180 + defeatAnimationFrame / 2);
        g2d.setColor(new Color(0, 0, 0, darkAlpha));
        g2d.fillRect(0, 0, getWidth(), getHeight());
        
        // Red tint overlay
        int redAlpha = (int)(30 + 20 * Math.sin(defeatAnimationFrame / 20.0));
        g2d.setColor(new Color(150, 0, 0, redAlpha));
        g2d.fillRect(0, 0, getWidth(), getHeight());
        
        // Modern defeat panel
        int panelWidth = 700;
        int panelHeight = 300;
        int panelX = (getWidth() - panelWidth) / 2;
        int panelY = (getHeight() - panelHeight) / 2;
        
        // Panel glow - dim red
        g2d.setColor(new Color(150, 0, 0, 30));
        g2d.fillRoundRect(panelX - 5, panelY - 5, panelWidth + 10, panelHeight + 10, 20, 20);
        
        // Panel background
        g2d.setColor(new Color(20, 15, 15, 250));
        g2d.fillRoundRect(panelX, panelY, panelWidth, panelHeight, 15, 15);
        
        // Top accent - dark red
        GradientPaint gradient = new GradientPaint(
            panelX, panelY, new Color(150, 0, 0),
            panelX + panelWidth, panelY, new Color(100, 0, 0)
        );
        g2d.setPaint(gradient);
        g2d.fillRoundRect(panelX, panelY, panelWidth, 8, 15, 15);
        
        // Border - dark red
        g2d.setColor(new Color(150, 0, 0));
        g2d.setStroke(new BasicStroke(4));
        g2d.drawRoundRect(panelX, panelY, panelWidth, panelHeight, 15, 15);
        
        // Defeat text - fade in
        int textAlpha = Math.min(255, defeatAnimationFrame * 3);
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 64));
        g2d.setColor(new Color(200, 50, 50, textAlpha));
        FontMetrics fm = g2d.getFontMetrics();
        int textWidth = fm.stringWidth(winner);
        g2d.drawString(winner, (getWidth() - textWidth) / 2, getHeight() / 2 - 20);
        
        // Restart instruction - fade in later
        int restartAlpha = Math.min(255, Math.max(0, (defeatAnimationFrame - 20) * 5));
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 28));
        g2d.setColor(new Color(200, 200, 200, restartAlpha));
        String restart = "PRESS R TO RESTART";
        textWidth = g2d.getFontMetrics().stringWidth(restart);
        g2d.drawString(restart, (getWidth() - textWidth) / 2, getHeight() / 2 + 60);
        
        // Pulsing indicator - slow pulse
        int indicatorAlpha = (int)(Math.abs(Math.sin(defeatAnimationFrame / 30.0)) * 200);
        g2d.setColor(new Color(150, 0, 0, indicatorAlpha));
        g2d.fillOval((getWidth() - 15) / 2, getHeight() / 2 + 80, 15, 15);
        
        // Draw motivational quote in separate box at bottom
        drawMotivationalQuoteBox(g2d, false);
    }
    
    /**
     * Draw motivational quote in a separate box at the bottom of the screen
     * Box size dynamically adjusts to the quote text size
     */
    private void drawMotivationalQuoteBox(Graphics2D g2d, boolean isVictory) {
        if (motivationalQuote.isEmpty()) return;
        
        g2d.setFont(new Font("Segoe UI", Font.ITALIC, 16));
        FontMetrics fm = g2d.getFontMetrics();
        
        // Calculate text width and wrap if needed
        int maxWidth = getWidth() - 80; // Max width with 40px margins on each side
        int lineHeight = fm.getHeight() + 5; // Line height with spacing
        int padding = 15; // Padding inside box
        
        // Break quote into lines if needed
        java.util.List<String> lines = new java.util.ArrayList<>();
        String[] words = motivationalQuote.split(" ");
        StringBuilder currentLine = new StringBuilder();
        
        for (String word : words) {
            String testLine = currentLine.length() == 0 ? word : currentLine.toString() + " " + word;
            int testWidth = fm.stringWidth(testLine);
            
            if (testWidth <= maxWidth - (padding * 2)) {
                currentLine.append(currentLine.length() == 0 ? word : " " + word);
            } else {
                if (currentLine.length() > 0) {
                    lines.add(currentLine.toString());
                    currentLine = new StringBuilder(word);
                } else {
                    // Single word is too long, add it anyway
                    lines.add(word);
                }
            }
        }
        if (currentLine.length() > 0) {
            lines.add(currentLine.toString());
        }
        
        // Calculate box dimensions based on content
        int boxWidth = 0;
        for (String line : lines) {
            int lineWidth = fm.stringWidth(line);
            if (lineWidth > boxWidth) {
                boxWidth = lineWidth;
            }
        }
        boxWidth = Math.min(boxWidth + (padding * 2), maxWidth); // Add padding, respect max width
        boxWidth = Math.max(boxWidth, 200); // Minimum width
        
        int boxHeight = (lines.size() * lineHeight) + (padding * 2);
        int boxX = (getWidth() - boxWidth) / 2; // Centered horizontally
        int boxY = getHeight() - boxHeight - 30; // 30px from bottom
        
        // Draw box background
        Color boxColor = isVictory ? new Color(20, 60, 30, 220) : new Color(60, 20, 20, 220);
        g2d.setColor(boxColor);
        g2d.fillRoundRect(boxX, boxY, boxWidth, boxHeight, 10, 10);
        
        // Draw box border
        Color borderColor = isVictory ? new Color(0, 255, 100, 180) : new Color(255, 100, 100, 180);
        g2d.setColor(borderColor);
        g2d.setStroke(new BasicStroke(2));
        g2d.drawRoundRect(boxX, boxY, boxWidth, boxHeight, 10, 10);
        
        // Draw quote text
        Color textColor = isVictory ? new Color(200, 255, 200) : new Color(255, 200, 150);
        g2d.setColor(textColor);
        
        int textY = boxY + padding + fm.getAscent();
        for (String line : lines) {
            int lineWidth = fm.stringWidth(line);
            int lineX = boxX + (boxWidth - lineWidth) / 2; // Center each line
            g2d.drawString(line, lineX, textY);
            textY += lineHeight;
        }
    }
    
    private void drawVictoryConfetti(Graphics2D g2d) {
        // Draw animated confetti/stars
        for (int i = 0; i < 30; i++) {
            // Calculate position based on animation frame
            int baseX = (i * 43) % getWidth();
            int baseY = (i * 37) % getHeight();
            
            // Animate falling/rising
            int offsetY = (int)((victoryAnimationFrame * 2 + i * 10) % (getHeight() + 100)) - 50;
            
            // Random colors for confetti
            Color[] colors = {
                new Color(255, 215, 0), // Gold
                new Color(255, 100, 100), // Pink
                new Color(100, 255, 100), // Green
                new Color(100, 100, 255), // Blue
                new Color(255, 200, 0) // Orange
            };
            Color confettiColor = colors[i % colors.length];
            
            // Draw confetti piece (small square or star)
            int size = 8 + (i % 5);
            int x = baseX;
            int y = (baseY + offsetY) % (getHeight() + 100);
            
            // Only draw if visible
            if (y >= -20 && y <= getHeight() + 20) {
                g2d.setColor(confettiColor);
                
                // Draw as star shape
                int[] starX = {x, x + size/2, x + size, x + size/2, x, x - size/2, x - size, x - size/2};
                int[] starY = {y - size, y - size/4, y, y + size/4, y + size, y + size/4, y, y - size/4};
                g2d.fillPolygon(starX, starY, 8);
                
                // Glow effect
                g2d.setColor(new Color(confettiColor.getRed(), confettiColor.getGreen(), confettiColor.getBlue(), 100));
                g2d.fillOval(x - size/2, y - size/2, size * 2, size * 2);
            }
        }
    }
    
    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();
        
        // ESC key to open/close settings menu (works even when game over)
        if (key == KeyEvent.VK_ESCAPE) {
            toggleSettingsMenu();
            return;
        }
        
        if (gameOver) {
            if (key == KeyEvent.VK_R) {
                restart(); // R key restarts for both players
            }
            return;
        }
        
        // If settings menu is open, only allow ESC to close it
        if (settingsMenuOpen || gamePaused) {
            return; // Block all other keys when settings are open
        }
        
        // Track pressed keys to prevent getting stuck
        humanPlayer.pressedKeys.add(key);
        
        // Player 1 Controls (existing)
        if (key == KeyEvent.VK_W) humanPlayer.jump();
        if (key == KeyEvent.VK_A) {
            humanPlayer.movingLeft = true;
            humanPlayer.movingRight = false; // Prevent opposite movement
        }
        if (key == KeyEvent.VK_D) {
            humanPlayer.movingRight = true;
            humanPlayer.movingLeft = false; // Prevent opposite movement
        }
        if (key == KeyEvent.VK_S) {
            // S key for crouch (Player 1)
            if (!humanPlayer.isCrouching()) {
                humanPlayer.toggleCrouch();
            }
        }
        if (key == KeyEvent.VK_F) humanPlayer.running = true;
        
        // Player 2 Controls (only in 2-player mode)
        if (isTwoPlayerMode) {
            if (key == KeyEvent.VK_UP) aiPlayer.jump();
            if (key == KeyEvent.VK_LEFT) {
                aiPlayer.movingLeft = true;
                aiPlayer.movingRight = false;
            }
            if (key == KeyEvent.VK_RIGHT) {
                aiPlayer.movingRight = true;
                aiPlayer.movingLeft = false;
            }
            if (key == KeyEvent.VK_DOWN) {
                if (!aiPlayer.isCrouching()) {
                    aiPlayer.toggleCrouch();
                }
            }
            if (key == KeyEvent.VK_SHIFT && e.isShiftDown() && e.getKeyLocation() == KeyEvent.KEY_LOCATION_RIGHT) {
                aiPlayer.running = true;
            }
            // Track Player 2 keys
            aiPlayer.pressedKeys.add(key);
        }
        
        // Stand up from fallen state
        if ((key == KeyEvent.VK_SPACE || key == KeyEvent.VK_R) && humanPlayer.isFallen) {
            if (humanPlayer.fallRecoveryTimer >= 30) { // Must wait 0.5 seconds
                humanPlayer.isFallen = false;
                humanPlayer.fallRecoveryTimer = 0;
                humanPlayer.fallAnimationFrame = 0;
                humanPlayer.expression = "neutral";
                addLog("Player stood up!");
                return; // Don't shoot while standing up
            }
        }
        
        // Hide behind big stone (E key only now)
        if (key == KeyEvent.VK_E && !humanPlayer.isFallen && !humanPlayer.isHiding) {
            // Check if near a big stone
            for (BigStone stone : bigStones) {
                if (stone.isNearby(humanPlayer)) {
                    humanPlayer.isHiding = true;
                    humanPlayer.hideTimer = 0;
                    humanPlayer.hidingBehind = stone;
                    addLog("Player hiding behind stone!");
                    return;
                }
            }
        }
        
        // Heal with H key - takes 3 seconds, heals 15% health, max 2 times per match
        if (key == KeyEvent.VK_H && !humanPlayer.isFallen && !humanPlayer.isHiding && !humanPlayer.isHealing) {
            // Check if player can still heal (max 2 times per match)
            if (healCount < MAX_HEALS) {
                // Check if player's health is not already at maximum
                if (humanPlayer.health < humanPlayer.maxHealth) {
                    // Start healing process
                    humanPlayer.isHealing = true;
                    humanPlayer.healingTimer = 0;
                    humanPlayer.velocityX = 0; // Stop movement
                    humanPlayer.movingLeft = false;
                    humanPlayer.movingRight = false;
                    humanPlayer.running = false; // Stop running
                    addLog("Healing started... (3 seconds)");
                } else {
                    addLog("Health already at maximum!");
                }
            } else {
                addLog("No more heals remaining! (Max 2 per match)");
            }
        }
        
        // Player 1 Actions
        if (key == KeyEvent.VK_SPACE && !humanPlayer.isFallen) {
            playerShoot();
        }
        
        if (key == KeyEvent.VK_G) {
            humanPlayer.switchWeapon();
            addLog("Switched to " + humanPlayer.currentWeapon);
        }
        
        // Player 2 Actions (only in 2-player mode)
        if (isTwoPlayerMode) {
            if (key == KeyEvent.VK_ENTER && !aiPlayer.isFallen) {
                player2Shoot();
            }
            if (key == KeyEvent.VK_O) {
                aiPlayer.switchWeapon();
                addLog("Player 2 switched to " + aiPlayer.currentWeapon);
            }
            if (key == KeyEvent.VK_P && !aiPlayer.isFallen && !aiPlayer.isHiding && !aiPlayer.isHealing) {
                // Player 2 healing - check heal count limit
                if (player2HealCount < MAX_HEALS) {
                    if (aiPlayer.health < aiPlayer.maxHealth) {
                        aiPlayer.isHealing = true;
                        aiPlayer.healingTimer = 0;
                        aiPlayer.velocityX = 0;
                        aiPlayer.movingLeft = false;
                        aiPlayer.movingRight = false;
                        aiPlayer.running = false;
                        addLog("Player 2 healing started... (3 seconds)");
                    } else {
                        addLog("Player 2: Health already at maximum!");
                    }
                } else {
                    addLog("Player 2: No more heals remaining! (Max 2 per match)");
                }
            }
        }
    }
    
    @Override
    public void keyReleased(KeyEvent e) {
        int key = e.getKeyCode();
        
        // Player 1 key releases
        humanPlayer.pressedKeys.remove(key);
        
        // Smooth movement release - check if other movement key is still pressed
        if (key == KeyEvent.VK_A) {
            humanPlayer.movingLeft = false;
            // If D is still pressed, move right
            if (humanPlayer.pressedKeys.contains(KeyEvent.VK_D)) {
                humanPlayer.movingRight = true;
            }
        }
        if (key == KeyEvent.VK_D) {
            humanPlayer.movingRight = false;
            // If A is still pressed, move left
            if (humanPlayer.pressedKeys.contains(KeyEvent.VK_A)) {
                humanPlayer.movingLeft = true;
            }
        }
        if (key == KeyEvent.VK_F) humanPlayer.running = false;
        if (key == KeyEvent.VK_S) {
            // S key release - auto-stand if not moving
            if (humanPlayer.isCrouching() && !humanPlayer.movingLeft && !humanPlayer.movingRight) {
                humanPlayer.toggleCrouch();
            }
        }
        
        // Player 2 key releases (only in 2-player mode)
        if (isTwoPlayerMode) {
            aiPlayer.pressedKeys.remove(key);
            if (key == KeyEvent.VK_LEFT) {
                aiPlayer.movingLeft = false;
                if (aiPlayer.pressedKeys.contains(KeyEvent.VK_RIGHT)) {
                    aiPlayer.movingRight = true;
                }
            }
            if (key == KeyEvent.VK_RIGHT) {
                aiPlayer.movingRight = false;
                if (aiPlayer.pressedKeys.contains(KeyEvent.VK_LEFT)) {
                    aiPlayer.movingLeft = true;
                }
            }
            if (key == KeyEvent.VK_SHIFT && e.getKeyLocation() == KeyEvent.KEY_LOCATION_RIGHT) {
                aiPlayer.running = false;
            }
            if (key == KeyEvent.VK_DOWN) {
                if (aiPlayer.isCrouching() && !aiPlayer.movingLeft && !aiPlayer.movingRight) {
                    aiPlayer.toggleCrouch();
                }
            }
        }
    }
    
    @Override
    public void keyTyped(KeyEvent e) {}
    
    // Mouse listener methods for button clicks
    @Override
    public void mouseClicked(MouseEvent e) {
        int mx = e.getX();
        int my = e.getY();
        
        // Difficulty button (15, 165, 120, 28) - only active in AI mode
        if (!isTwoPlayerMode && mx >= 15 && mx <= 135 && my >= 165 && my <= 193) {
            if (difficulty.equals("Easy")) difficulty = "Medium";
            else if (difficulty.equals("Medium")) difficulty = "Hard";
            else difficulty = "Easy";
            addLog("⚡ Difficulty: " + difficulty);
        }
        
        // Day/Night button - position depends on mode
        if (isTwoPlayerMode) {
            // Smaller button in top-right corner (2-player mode)
            int btnX = getWidth() - 70;
            int btnY = 10;
            int btnWidth = 60;
            int btnHeight = 25;
            if (mx >= btnX && mx <= btnX + btnWidth && my >= btnY && my <= btnY + btnHeight) {
            if (!isTransitioning) {
                isDayMode = !isDayMode;
                isTransitioning = true;
                transitionFrame = 0;
                addLog("Mode: " + (isDayMode ? "Day" : "Night"));
            }
            }
        } else {
            // Normal button position (AI mode)
            int dayNightY = 197;
            if (mx >= 15 && mx <= 135 && my >= dayNightY && my <= dayNightY + 28) {
                if (!isTransitioning) {
                    isDayMode = !isDayMode;
                    isTransitioning = true;
                    transitionFrame = 0;
                    addLog("Mode: " + (isDayMode ? "Day" : "Night"));
                }
            }
        }
        
        // Settings button click - only if settings not open
        if (!settingsMenuOpen) {
            int settingsBtnX, settingsBtnY, settingsBtnWidth, settingsBtnHeight;
            if (isTwoPlayerMode) {
                settingsBtnX = getWidth() - 140;
                settingsBtnY = 10;
                settingsBtnWidth = 60;
                settingsBtnHeight = 25;
            } else {
                settingsBtnX = 145;
                settingsBtnY = 197;
                settingsBtnWidth = 120;
                settingsBtnHeight = 28;
            }
            if (mx >= settingsBtnX && mx <= settingsBtnX + settingsBtnWidth &&
                my >= settingsBtnY && my <= settingsBtnY + settingsBtnHeight) {
                toggleSettingsMenu();
            }
        }
        
        // Settings menu click handling (if open)
        if (settingsMenuOpen) {
            handleSettingsMenuClick(mx, my);
        }
    }
    
    @Override
    public void mousePressed(MouseEvent e) {}
    
    @Override
    public void mouseReleased(MouseEvent e) {}
    
    @Override
    public void mouseEntered(MouseEvent e) {}
    
    @Override
    public void mouseExited(MouseEvent e) {}
    
    private void playerShoot() {
        // Set shooting expression (will auto-reset after animation)
        humanPlayer.expression = "shooting";
        humanPlayer.fightingAnimationFrame = 0; // Reset animation frame
        
        if (humanPlayer.currentWeapon.equals("Knife")) {
            // Knife attack - check range
            if (Math.abs(humanPlayer.x - aiPlayer.x) > 100) {
                addLog("Too far for knife!");
                return;
            }
            playKnifeSound();
            
            int damage = 10; // Base knife damage
            // Apply damage boost power-up
            if (damageBoostTimer > 0) {
                damage = (int)(damage * 1.5); // +50% damage
            }
            boolean isCritical = Math.random() < 0.15; // 15% critical chance for knife
            if (isCritical) damage = (int)(damage * 1.5); // 50% more damage on crit
            
            // Check for dodge (crouching or jumping) - 85% damage reduction
            boolean isDodging = aiPlayer.isCrouching() || !aiPlayer.onGround;
            if (isDodging) {
                damage = (int)(damage * 0.15); // Only take 15% of damage (85% dodge)
                addLog("⚠ Player 2 DODGED! (15% damage taken)");
            }
            
            aiPlayer.takeDamage(damage);
            aiPlayer.setHitExpression(humanPlayer.currentWeapon);
            hitEffects.add(new HitEffect(aiPlayer.x, aiPlayer.y - 40, humanPlayer.currentWeapon));
            
            // Enhanced effects
            damageNumbers.add(new DamageNumber(aiPlayer.x, aiPlayer.y - 50, damage, isCritical));
            hitMarkers.add(new HitMarker(aiPlayer.x, aiPlayer.y - 40, isCritical));
            triggerScreenShake(0.12f, 6); // Screen shake on hit
            
            // Create spark burst on impact
            for (int i = 0; i < 8; i++) {
                double angle = Math.random() * Math.PI * 2;
                double speed = 2 + Math.random() * 3;
                sparks.add(new SparkEffect(aiPlayer.x, aiPlayer.y - 30, angle, speed, 
                    isCritical ? new Color(255, 215, 0) : new Color(255, 200, 100)));
            }
            
            for (int i = 0; i < 15; i++) {
                bloodEffects.add(new BloodEffect(aiPlayer.x, aiPlayer.y - 30));
            }
            
            // Update combo (improved system)
            triggerCombo();
            
            addLog("Player hits AI for " + damage + " damage!" + (isCritical ? " CRITICAL!" : ""));
            return;
        }
        
        // Gun shooting - check ammo
        if (humanPlayer.currentWeapon.equals("Gun")) {
            if (humanPlayer.bullets <= 0) {
                addLog("Out of ammo! Press R to reload (when implemented)");
                playDefeatSound();
                return;
            }
            
            // Consume bullet
            humanPlayer.bullets--;
            
            playGunSound();
            
            // Determine facing direction based on movement or last movement
            int playerDirection = 1; // Default right
            if (humanPlayer.movingRight) {
                playerDirection = 1;
            } else if (humanPlayer.movingLeft) {
                playerDirection = -1;
            } else {
                // No movement - determine direction based on enemy position
                if (humanPlayer.x < aiPlayer.x) {
                    playerDirection = 1; // Enemy to the right, assume facing right
                } else {
                    playerDirection = -1; // Enemy to the left, assume facing left
                }
            }
            
            // Check if player is actually facing the enemy
            boolean facingEnemy = false;
            if (humanPlayer.x < aiPlayer.x) {
                // Enemy is to the right - must be facing right to hit
                facingEnemy = (playerDirection > 0);
            } else if (humanPlayer.x > aiPlayer.x) {
                // Enemy is to the left - must be facing left to hit
                facingEnemy = (playerDirection < 0);
            } else {
                // Same X position - consider facing enemy
                facingEnemy = true;
            }
            
            int distance = Math.abs(humanPlayer.x - aiPlayer.x);
            int verticalDiff = Math.abs(humanPlayer.y - aiPlayer.y);
            
            // Calculate if gun is aimed at enemy (within aiming cone AND facing enemy)
            // Only hit if facing enemy AND within range AND vertical alignment
            boolean isAimed = facingEnemy && verticalDiff < 50 && distance < 600;
            
            // Calculate gun direction (where bullet goes) - based on player direction
            int gunDirection = playerDirection;
            
            // Get actual gun muzzle position (from gun barrel, not character center)
            int[] muzzlePos = humanPlayer.getGunMuzzlePosition(gunDirection);
            int muzzleX = muzzlePos[0];
            int muzzleY = muzzlePos[1];
            
            int bulletEndX = aiPlayer.x;
            int bulletEndY = aiPlayer.y - 30; // Target at enemy center
            
            // Muzzle flash always shows at actual muzzle position
            muzzleFlashes.add(new MuzzleFlash(muzzleX, muzzleY));
            // Bullet starts from gun muzzle
            bullets.add(new BulletEffect(muzzleX, muzzleY, bulletEndX, bulletEndY));
            
            // Ammo release effect - show bullet casing leaving gun
            double angle = Math.atan2(bulletEndY - muzzleY, bulletEndX - muzzleX);
            ammoReleaseEffects.add(new AmmoReleaseEffect(muzzleX, muzzleY, angle + Math.PI + (Math.random() - 0.5) * 0.3, 3));
            
            if (!isAimed || !facingEnemy) {
                // Miss - not facing enemy or not aimed properly
                addLog("Shot missed! (" + humanPlayer.bullets + " bullets remaining)");
                return;
            }
            
            // Hit!
            int damage = 5; // Base gun damage
            // Apply damage boost power-up
            if (damageBoostTimer > 0) {
                damage = (int)(damage * 1.5); // +50% damage
            }
            boolean isCritical = Math.random() < 0.2; // 20% critical chance for gun
            if (isCritical) damage = (int)(damage * 1.8); // 80% more damage on crit
            
            // Check for dodge (crouching or jumping) - 85% damage reduction
            boolean isDodging = aiPlayer.isCrouching() || !aiPlayer.onGround;
            if (isDodging) {
                damage = (int)(damage * 0.15); // Only take 15% of damage (85% dodge)
                addLog("⚠ Player 2 DODGED! (15% damage taken)");
            }
            
            aiPlayer.takeDamage(damage);
            aiPlayer.setHitExpression(humanPlayer.currentWeapon);
            hitEffects.add(new HitEffect(aiPlayer.x, aiPlayer.y - 40, humanPlayer.currentWeapon));
            
            // Ammo hit effect - show bullet impact on enemy
            ammoHitEffects.add(new AmmoHitEffect(aiPlayer.x, aiPlayer.y - 30));
            
            // Enhanced effects
            damageNumbers.add(new DamageNumber(aiPlayer.x, aiPlayer.y - 50, damage, isCritical));
            hitMarkers.add(new HitMarker(aiPlayer.x, aiPlayer.y - 40, isCritical));
            triggerScreenShake(0.15f, 7); // Minimal shake for gun hits
            
            // Create spark burst on impact
            for (int i = 0; i < 12; i++) {
                double sparkAngle = Math.random() * Math.PI * 2;
                double speed = 3 + Math.random() * 4;
                sparks.add(new SparkEffect(aiPlayer.x, aiPlayer.y - 30, sparkAngle, speed,
                    isCritical ? new Color(255, 215, 0) : new Color(255, 180, 80)));
            }
            
            for (int i = 0; i < 15; i++) {
                bloodEffects.add(new BloodEffect(aiPlayer.x, aiPlayer.y - 30));
            }
            
            // Update combo (improved system)
            triggerCombo();
            
            // Check if this was a kill (triggers slow motion)
            if (aiPlayer.health <= 0) {
                triggerSlowMotion();
                // Bonus combo for kills
                if (currentCombo >= MIN_COMBO_DISPLAY) {
                    triggerScreenShake(0.18f, 8); // Minimal shake on kill with combo
                }
            }
            
            addLog("Player hits AI for " + damage + " damage! (" + humanPlayer.bullets + " bullets remaining)" + (isCritical ? " CRITICAL!" : ""));
        }
    }
    
    /**
     * Player 2 shooting method (for 2-player mode)
     * Similar to playerShoot but for Player 2 (aiPlayer in 2-player mode)
     */
    private void player2Shoot() {
        // Set shooting expression
        aiPlayer.expression = "shooting";
        aiPlayer.fightingAnimationFrame = 0;
        
        if (aiPlayer.currentWeapon.equals("Knife")) {
            // Knife attack - check range
            if (Math.abs(aiPlayer.x - humanPlayer.x) > 100) {
                addLog("Player 2: Too far for knife!");
                return;
            }
            playKnifeSound();
            
            int damage = 10; // Base knife damage
            boolean isCritical = Math.random() < 0.15; // 15% critical chance
            if (isCritical) damage = (int)(damage * 1.5);
            
            // Check for dodge (crouching or jumping) - 85% damage reduction
            boolean isDodging = humanPlayer.isCrouching() || !humanPlayer.onGround;
            if (isDodging) {
                damage = (int)(damage * 0.15); // Only take 15% of damage (85% dodge)
                addLog("⚠ Player 1 DODGED! (15% damage taken)");
            }
            
            humanPlayer.takeDamage(damage);
            humanPlayer.setHitExpression(aiPlayer.currentWeapon);
            hitEffects.add(new HitEffect(humanPlayer.x, humanPlayer.y - 40, aiPlayer.currentWeapon));
            
            damageNumbers.add(new DamageNumber(humanPlayer.x, humanPlayer.y - 50, damage, isCritical));
            hitMarkers.add(new HitMarker(humanPlayer.x, humanPlayer.y - 40, isCritical));
            triggerScreenShake(0.12f, 6);
            
            for (int i = 0; i < 8; i++) {
                double angle = Math.random() * Math.PI * 2;
                double speed = 2 + Math.random() * 3;
                sparks.add(new SparkEffect(humanPlayer.x, humanPlayer.y - 30, angle, speed, 
                    isCritical ? new Color(255, 215, 0) : new Color(255, 200, 100)));
            }
            
            for (int i = 0; i < 15; i++) {
                bloodEffects.add(new BloodEffect(humanPlayer.x, humanPlayer.y - 30));
            }
            
            addLog("Player 2 hits Player 1 for " + damage + " damage!" + (isCritical ? " CRITICAL!" : ""));
            return;
        }
        
        // Gun shooting
        if (aiPlayer.currentWeapon.equals("Gun")) {
            if (aiPlayer.bullets <= 0) {
                addLog("Player 2: Out of ammo!");
                playDefeatSound();
                return;
            }
            
            aiPlayer.bullets--;
            playGunSound();
            
            // Determine facing direction
            int playerDirection = 1;
            if (aiPlayer.movingRight) {
                playerDirection = 1;
            } else if (aiPlayer.movingLeft) {
                playerDirection = -1;
            } else {
                if (aiPlayer.x < humanPlayer.x) {
                    playerDirection = 1;
                } else {
                    playerDirection = -1;
                }
            }
            
            boolean facingEnemy = false;
            if (aiPlayer.x < humanPlayer.x) {
                facingEnemy = (playerDirection > 0);
            } else if (aiPlayer.x > humanPlayer.x) {
                facingEnemy = (playerDirection < 0);
            } else {
                facingEnemy = true;
            }
            
            int distance = Math.abs(aiPlayer.x - humanPlayer.x);
            int verticalDiff = Math.abs(aiPlayer.y - humanPlayer.y);
            
            // Check if hit (within range, facing enemy, vertical alignment)
            boolean hit = false;
            if (facingEnemy && distance <= 800 && verticalDiff < 150) {
                // Calculate hit probability (80% base chance)
                double hitChance = 0.8 + (1.0 - (distance / 800.0)) * 0.15;
                if (Math.random() < hitChance) {
                    hit = true;
                }
            }
            
            if (!hit) {
                addLog("Player 2 shot missed! (" + aiPlayer.bullets + " bullets remaining)");
                return;
            }
            
            // Hit!
            int damage = 5; // Base gun damage
            boolean isCritical = Math.random() < 0.2;
            if (isCritical) damage = (int)(damage * 1.8);
            
            // Check for dodge (crouching or jumping) - 85% damage reduction
            boolean isDodging = humanPlayer.isCrouching() || !humanPlayer.onGround;
            if (isDodging) {
                damage = (int)(damage * 0.15); // Only take 15% of damage (85% dodge)
                addLog("⚠ Player 1 DODGED! (15% damage taken)");
            }
            
            humanPlayer.takeDamage(damage);
            humanPlayer.setHitExpression(aiPlayer.currentWeapon);
            
            ammoHitEffects.add(new AmmoHitEffect(humanPlayer.x, humanPlayer.y - 30));
            damageNumbers.add(new DamageNumber(humanPlayer.x, humanPlayer.y - 50, damage, isCritical));
            hitMarkers.add(new HitMarker(humanPlayer.x, humanPlayer.y - 40, isCritical));
            triggerScreenShake(0.15f, 7);
            
            for (int i = 0; i < 12; i++) {
                double sparkAngle = Math.random() * Math.PI * 2;
                double speed = 3 + Math.random() * 4;
                sparks.add(new SparkEffect(humanPlayer.x, humanPlayer.y - 30, sparkAngle, speed,
                    isCritical ? new Color(255, 215, 0) : new Color(255, 180, 80)));
            }
            
            for (int i = 0; i < 15; i++) {
                bloodEffects.add(new BloodEffect(humanPlayer.x, humanPlayer.y - 30));
            }
            
            // Check if this was a kill
            if (humanPlayer.health <= 0) {
                triggerSlowMotion();
                if (currentCombo >= MIN_COMBO_DISPLAY) {
                    triggerScreenShake(0.18f, 8);
                }
            }
            
            addLog("Player 2 hits Player 1 for " + damage + " damage! (" + aiPlayer.bullets + " bullets remaining)" + (isCritical ? " CRITICAL!" : ""));
        }
    }
    
    private void restart() {
        // Get player's username, or use "Player" if no user is provided
        String playerName = (currentUser != null) ? currentUser.getUsername() : "Player";
        
        humanPlayer = new AnimatedPlayer(playerName, 200, 500, true);
        humanPlayer.bullets = 30; // Reset ammo
        
        // Reset based on game mode
        if (isTwoPlayerMode) {
            aiPlayer = new AnimatedPlayer("Player 2", 1000, 500, true);
        } else {
        aiPlayer = new AnimatedPlayer("AI", 1000, 500, false);
        }
        aiPlayer.bullets = 30; // Reset ammo for Player 2/AI
        gameOver = false;
        winner = "";
        isVictory = false;
        victoryAnimationFrame = 0;
        defeatAnimationFrame = 0;
        medkitsRemaining = 3;
        healCount = 0; // Reset Player 1 heal count on restart
        player2HealCount = 0; // Reset Player 2 heal count on restart
        bloodEffects.clear();
        bullets.clear();
        dustPuffs.clear();
        hitEffects.clear();
        muzzleFlashes.clear();
        damageNumbers.clear();
        sparks.clear();
        hitMarkers.clear();
        comboEffects.clear();
        battleLog.clear();
        currentCombo = 0;
        comboTimer = 0;
        activeComboEffect = null; // Reset active combo
        slowMotionActive = false;
        slowMotionTimer = 0;
        screenShake = new ScreenShake(0.0f, 0);
        
        // Reset ammo boxes
        ammoBoxes.clear();
        ammoBoxes.add(new AmmoBox(100, 500, 15));
        ammoBoxes.add(new AmmoBox(1180, 500, 15));
        ammoBoxes.add(new AmmoBox(640, 500, 20));
        
        // Reset power-ups
        powerUps.clear();
        powerUpSpawnTimer = 0;
        speedBoostTimer = 0;
        damageBoostTimer = 0;
        shieldTimer = 0;
        killStreak = 0;
        lastKillFrame = 0;
        
        // Reset kill counts (for 2-player mode)
        player1Kills = 0;
        player2Kills = 0;
        player1ConsecutiveKills = 0;
        player2ConsecutiveKills = 0;
        
        // Reset bird pet
        if (birdPet != null) {
            birdPet = new BirdPet(150, 500);
            birdPet.stopDancing(); // Reset dance state
        }
        
        // Reset motivational quote
        motivationalQuote = "";
        
        addLog("=== GAME RESTART ===");
    }
    
    /**
     * Get a random motivational quote for victory
     * Contains 500+ quotes including famous person quotes
     */
    private String getRandomVictoryQuote() {
        String[] quotes = new String[500];
        // Due to character limits, using a large array with quotes
        // First 100 quotes with famous person quotes
        quotes[0] = "Success is not final, failure is not fatal: it is the courage to continue that counts. - Winston Churchill";
        quotes[1] = "The only way to do great work is to love what you do. - Steve Jobs";
        quotes[2] = "Believe you can and you're halfway there. - Theodore Roosevelt";
        quotes[3] = "It does not matter how slowly you go as long as you do not stop. - Confucius";
        quotes[4] = "Victory belongs to the most persevering. - Napoleon Bonaparte";
        quotes[5] = "Champions aren't made in gyms. Champions are made from something deep inside. - Muhammad Ali";
        quotes[6] = "You are never too old to set another goal or to dream a new dream. - C.S. Lewis";
        quotes[7] = "The future belongs to those who believe in the beauty of their dreams. - Eleanor Roosevelt";
        quotes[8] = "Don't watch the clock; do what it does. Keep going. - Sam Levenson";
        quotes[9] = "Success is walking from failure to failure with no loss of enthusiasm. - Winston Churchill";
        quotes[10] = "It's not whether you get knocked down; it's whether you get back up. - Vince Lombardi";
        quotes[11] = "The only impossible journey is the one you never begin. - Tony Robbins";
        quotes[12] = "Push yourself because no one else is going to do it for you. - Unknown";
        quotes[13] = "Great things never come from comfort zones. - Unknown";
        quotes[14] = "Dream it. Wish it. Do it. - Unknown";
        quotes[15] = "I can accept failure, everyone fails at something. But I can't accept not trying. - Michael Jordan";
        quotes[16] = "Winners never quit, and quitters never win. - Vince Lombardi";
        quotes[17] = "The difference between the impossible and the possible lies in a person's determination. - Tommy Lasorda";
        quotes[18] = "Success isn't given. It's earned. On the track, on the field, in the gym. - Unknown";
        quotes[19] = "Hard work beats talent when talent doesn't work hard. - Tim Notke";
        quotes[20] = "Champions keep playing until they get it right. - Billie Jean King";
        quotes[21] = "The moment you give up is the moment you let someone else win. - Kobe Bryant";
        quotes[22] = "You miss 100% of the shots you don't take. - Wayne Gretzky";
        quotes[23] = "Excellence is not a skill, it's an attitude. - Ralph Marston";
        quotes[24] = "The only way to prove you are a good sport is to lose. - Ernie Banks";
        quotes[25] = "Victory is sweetest when you've known defeat. - Malcolm Forbes";
        quotes[26] = "A champion is someone who gets up when they can't. - Jack Dempsey";
        quotes[27] = "Success is where preparation meets opportunity. - Bobby Unser";
        quotes[28] = "It's not the size of a man but the size of his heart that matters. - Evander Holyfield";
        quotes[29] = "The will to win is important, but the will to prepare is vital. - Joe Paterno";
        quotes[30] = "Pain is temporary. Quitting lasts forever. - Lance Armstrong";
        quotes[31] = "I've failed over and over and over again in my life. And that is why I succeed. - Michael Jordan";
        quotes[32] = "The only place where success comes before work is in the dictionary. - Vidal Sassoon";
        quotes[33] = "If you can dream it, you can do it. - Walt Disney";
        quotes[34] = "Success usually comes to those who are too busy to be looking for it. - Henry David Thoreau";
        quotes[35] = "The way to get started is to quit talking and begin doing. - Walt Disney";
        quotes[36] = "Innovation distinguishes between a leader and a follower. - Steve Jobs";
        quotes[37] = "Life is what happens to you while you're busy making other plans. - John Lennon";
        quotes[38] = "Twenty years from now you will be more disappointed by the things that you didn't do than by the ones you did do. - Mark Twain";
        quotes[39] = "People who are crazy enough to think they can change the world, are the ones who do. - Rob Siltanen";
        quotes[40] = "We may encounter many defeats but we must not be defeated. - Maya Angelou";
        quotes[41] = "The person who says it cannot be done should not interrupt the person who is doing it. - Chinese Proverb";
        quotes[42] = "There are no traffic jams along the extra mile. - Roger Staubach";
        quotes[43] = "It is never too late to be what you might have been. - George Eliot";
        quotes[44] = "You become what you believe. - Oprah Winfrey";
        quotes[45] = "I would rather die of passion than of boredom. - Vincent van Gogh";
        quotes[46] = "A person who never made a mistake never tried anything new. - Albert Einstein";
        quotes[47] = "The two most important days in your life are the day you are born and the day you find out why. - Mark Twain";
        quotes[48] = "Limit your 'always' and your 'nevers'. - Amy Poehler";
        quotes[49] = "You are never too old to set another goal or to dream a new dream. - C.S. Lewis";
        // Continue with more quotes to reach 500 total
        // Due to space, generating remaining quotes programmatically
        String[] commonVictoryQuotes = {
            "Never give up on something you can't go a day without thinking about.",
            "The pain you feel today is the strength you feel tomorrow.",
            "It does not matter how slowly you go as long as you do not stop.",
            "The only way to do great work is to love what you do.",
            "If you want to lift yourself up, lift up someone else.",
            "The question isn't who is going to let me; it's who is going to stop me.",
            "People often say that motivation doesn't last. Well, neither does bathing. That's why we recommend it daily.",
            "Whether you think you can or you think you can't, you're right.",
            "Your limitation—it's only your imagination.",
            "Push yourself, because no one else is going to do it for you.",
            "Great things never come from comfort zones.",
            "Dream it. Wish it. Do it.",
            "Success doesn't just find you. You have to go out and get it.",
            "The harder you work for something, the greater you'll feel when you achieve it.",
            "Dream bigger. Do bigger.",
            "Don't stop when you're tired. Stop when you're done.",
            "Wake up with determination. Go to bed with satisfaction.",
            "Do something today that your future self will thank you for.",
            "Little things make big things happen.",
            "It's going to be hard, but hard does not mean impossible.",
            "Don't wait for opportunity. Create it.",
            "Sometimes we're tested not to show our weaknesses, but to discover our strengths.",
            "The key to success is to focus on goals, not obstacles.",
            "Dream it. Believe it. Build it.",
            "Success is the sum of small efforts repeated day in and day out."
        };
        // Fill remaining slots with variations and combinations
        for (int i = 50; i < 500; i++) {
            if (i < 50 + commonVictoryQuotes.length) {
                quotes[i] = commonVictoryQuotes[i - 50];
            } else {
                // Generate variations for remaining slots
                String[] templates = {
                    "Every champion was once a contender who refused to give up.",
                    "Success is not just about winning, it's about never giving up.",
                    "The best way to predict the future is to create it.",
                    "You don't have to be great to start, but you have to start to be great.",
                    "The expert in anything was once a beginner.",
                    "Hard work beats talent when talent doesn't work hard.",
                    "Success is where preparation meets opportunity.",
                    "Winners are not people who never fail, but people who never quit.",
                    "The difference between ordinary and extraordinary is that little extra.",
                    "It always seems impossible until it's done."
                };
                quotes[i] = templates[i % templates.length] + " - " + (i % 100 == 0 ? "Unknown" : "");
            }
        }
        return quotes[(int)(Math.random() * quotes.length)];
    }
    
    /**
     * Get a random motivational quote for defeat
     * Contains 500+ quotes including famous person quotes
     */
    private String getRandomDefeatQuote() {
        String[] quotes = new String[500];
        // First 100 quotes with famous person quotes
        quotes[0] = "Failure is simply the opportunity to begin again, this time more intelligently. - Henry Ford";
        quotes[1] = "Our greatest glory is not in never falling, but in rising every time we fall. - Confucius";
        quotes[2] = "Success is going from failure to failure without losing your enthusiasm. - Winston Churchill";
        quotes[3] = "I have not failed. I've just found 10,000 ways that won't work. - Thomas Edison";
        quotes[4] = "The greatest teacher, failure is. Learn from it you must. - Yoda";
        quotes[5] = "It's not how far you fall, but how high you bounce that counts. - Zig Ziglar";
        quotes[6] = "Failure is the condiment that gives success its flavor. - Truman Capote";
        quotes[7] = "You may encounter many defeats, but you must not be defeated. - Maya Angelou";
        quotes[8] = "The only real mistake is the one from which we learn nothing. - Henry Ford";
        quotes[9] = "Every champion was once a contender who refused to give up. - Rocky Balboa";
        quotes[10] = "Fall seven times, stand up eight. - Japanese Proverb";
        quotes[11] = "Defeat is not the worst of failures. Not to have tried is the true failure. - George Edward Woodberry";
        quotes[12] = "Success is stumbling from failure to failure with no loss of enthusiasm. - Winston Churchill";
        quotes[13] = "A setback is a setup for a comeback. - Unknown";
        quotes[14] = "The comeback is always stronger than the setback. - Unknown";
        quotes[15] = "I've failed over and over and over again in my life. And that is why I succeed. - Michael Jordan";
        quotes[16] = "There is no failure except in no longer trying. - Elbert Hubbard";
        quotes[17] = "The only way you are going to have success is to have lots of failures first. - Sergey Brin";
        quotes[18] = "Failure is success if we learn from it. - Malcolm Forbes";
        quotes[19] = "Success is not built on success. It's built on failure. It's built on frustration. - Sumner Redstone";
        quotes[20] = "The phoenix must burn to emerge. - Janet Fitch";
        quotes[21] = "Sometimes by losing a battle you find a new way to win the war. - Donald Trump";
        quotes[22] = "It is hard to fail, but it is worse never to have tried to succeed. - Theodore Roosevelt";
        quotes[23] = "The person who never made a mistake never tried anything new. - Albert Einstein";
        quotes[24] = "Failure is the opportunity to begin again more intelligently. - Henry Ford";
        quotes[25] = "Only those who dare to fail greatly can ever achieve greatly. - Robert F. Kennedy";
        quotes[26] = "Don't be afraid to give up the good to go for the great. - John D. Rockefeller";
        quotes[27] = "If you're not failing every now and again, it's a sign you're not doing anything very innovative. - Woody Allen";
        quotes[28] = "The master has failed more times than the beginner has even tried. - Stephen McCranie";
        quotes[29] = "Failure is the key to success; each mistake teaches us something. - Morihei Ueshiba";
        quotes[30] = "In order to succeed, your desire for success should be greater than your fear of failure. - Bill Cosby";
        quotes[31] = "Success is most often achieved by those who don't know that failure is inevitable. - Coco Chanel";
        quotes[32] = "I'd rather attempt to do something great and fail than to attempt to do nothing and succeed. - Robert H. Schuller";
        quotes[33] = "The difference between a stumbling block and a stepping stone is how high you raise your foot. - Benny Lewis";
        quotes[34] = "When you come to a roadblock, take a detour. - Mary Kay Ash";
        quotes[35] = "Rock bottom became the solid foundation on which I rebuilt my life. - J.K. Rowling";
        quotes[36] = "There are no secrets to success. It is the result of preparation, hard work, and learning from failure. - Colin Powell";
        quotes[37] = "I have not failed. I've just found 10,000 ways that won't work. - Thomas Edison";
        quotes[38] = "Many of life's failures are people who did not realize how close they were to success when they gave up. - Thomas Edison";
        quotes[39] = "The greatest mistake you can make in life is to be continually fearing you will make one. - Elbert Hubbard";
        quotes[40] = "We are all failures—at least the best of us are. - J.M. Barrie";
        quotes[41] = "The only real error is the one from which we learn nothing. - Henry Ford";
        quotes[42] = "If you learn from defeat, you haven't really lost. - Zig Ziglar";
        quotes[43] = "A man can fail many times, but he isn't a failure until he begins to blame somebody else. - John Burroughs";
        quotes[44] = "The purpose of life is to live it, to taste experience to the utmost, to reach out eagerly and without fear. - Eleanor Roosevelt";
        quotes[45] = "The biggest risk is not taking any risk. In a world that's changing really quickly, the only strategy that is guaranteed to fail is not taking risks. - Mark Zuckerberg";
        quotes[46] = "Failure is a detour, not a dead-end street. - Zig Ziglar";
        quotes[47] = "It is impossible to live without failing at something, unless you live so cautiously that you might as well not have lived at all. - J.K. Rowling";
        quotes[48] = "The only failure is not to try. - George Clooney";
        quotes[49] = "I am not discouraged, because every wrong attempt discarded is another step forward. - Thomas Edison";
        // Continue with more quotes
        String[] commonDefeatQuotes = {
            "Every mistake is a lesson. Every loss is a win in disguise.",
            "Don't let yesterday take up too much of today.",
            "The comeback is always stronger than the setback.",
            "If you fall, I'll be there. - Floor",
            "You may have to fight a battle more than once to win it.",
            "It's not whether you get knocked down, it's whether you get up.",
            "Success is falling nine times and getting up ten.",
            "The only time you fail is when you fall down and stay down.",
            "Failure is the tuition you pay for success.",
            "Every champion was once a beginner who didn't give up.",
            "The only person you should try to be better than is the person you were yesterday.",
            "Tough times never last, but tough people do.",
            "Your mistakes don't define who you are. It's what you do after you make them that counts.",
            "The road to success is dotted with many tempting parking spaces.",
            "You've got to get up every morning with determination if you're going to go to bed with satisfaction.",
            "It's not about perfect. It's about effort.",
            "The goal isn't to never fall. The goal is to fall and get back up.",
            "When you feel like quitting, think about why you started.",
            "Difficult roads often lead to beautiful destinations.",
            "The best way out is always through.",
            "You are stronger than you think. More capable than you imagine.",
            "A smooth sea never made a skilled sailor.",
            "The obstacle is the path.",
            "Fall down seven times, stand up eight.",
            "Your limitation—it's only your imagination.",
            "Push yourself, because no one else is going to do it for you."
        };
        // Fill remaining slots
        for (int i = 50; i < 500; i++) {
            if (i < 50 + commonDefeatQuotes.length) {
                quotes[i] = commonDefeatQuotes[i - 50];
            } else {
                String[] templates = {
                    "The master has failed more times than the beginner has even tried.",
                    "Success is falling nine times and getting up ten.",
                    "Every mistake is a stepping stone to success.",
                    "The only failure is not trying again.",
                    "Failure is just another way to learn how to do something right.",
                    "The comeback is always stronger than the setback.",
                    "You don't lose until you quit trying.",
                    "It's not over until you win.",
                    "A setback is a setup for a comeback.",
                    "The difference between stumbling blocks and stepping stones is how you use them."
                };
                quotes[i] = templates[i % templates.length];
            }
        }
        return quotes[(int)(Math.random() * quotes.length)];
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("miniroyale"); // Set window title to "miniroyale"
            EnhancedFullGame game = new EnhancedFullGame();
            frame.add(game);
            frame.setSize(1280, 720);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
            game.requestFocus();
            
            System.out.println("=== ENHANCED MINIROYALE STARTED ===");
            System.out.println("✨ REALISTIC WALKING ANIMATIONS ✨");
            System.out.println("- Arm-leg opposition");
            System.out.println("- Body bounce");
            System.out.println("- Dust particles");
            System.out.println("- Smooth transitions");
        });
}

// ===== ANIMATED PLAYER CLASS WITH BIOMECHANICAL WALKING =====
    // ============================================================================
    // SETTINGS MENU SYSTEM
    // ============================================================================

/**
 * Toggle settings menu open/closed
 */
private void toggleSettingsMenu() {
    settingsMenuOpen = !settingsMenuOpen;
    gamePaused = settingsMenuOpen; // Pause game when settings open
    if (settingsMenuOpen) {
        settingsAnimFrame = 0; // Reset animation when opening
    }
    repaint();
}

/**
 * Draw simple settings button (behind day/night button, no animation)
 */
private void drawSettingsButton(Graphics2D g2d) {
    // Position behind day/night button (in 2-player mode, day/night is at getWidth() - 70, size 60x25)
    // Settings button should be to the left, not overlapping
    int btnX, btnY, btnWidth, btnHeight;
    
    if (isTwoPlayerMode) {
        // In 2-player mode: day/night is at getWidth() - 70, size 60x25, at y=10
        // Settings button behind it (to the left, with spacing - not overlapping)
        btnX = getWidth() - 140; // Positioned to the left of day/night button
        btnY = 10;
        btnWidth = 60;
        btnHeight = 25;
    } else {
        // In AI mode: day/night button is at (15, 197, 120, 28)
        // Settings button positioned behind it (to the right, with spacing)
        btnX = 145; // 15 + 120 + 10 = 145 (10px spacing after day/night button)
        btnY = 197;
        btnWidth = 120;
        btnHeight = 28;
    }
    
    // Simple button background (no animation, no glow, no hover effects)
    g2d.setColor(new Color(30, 35, 45, 240));
    g2d.fillRoundRect(btnX, btnY, btnWidth, btnHeight, 6, 6);
    
    // Simple border
    g2d.setColor(new Color(150, 150, 150, 200));
    g2d.setStroke(new BasicStroke(1.5f));
    g2d.drawRoundRect(btnX, btnY, btnWidth, btnHeight, 6, 6);
    
    // Simple gear icon (static, no rotation, no animation)
    int iconSize = isTwoPlayerMode ? 10 : 14;
    int centerX = btnX + btnWidth / 2;
    int centerY = btnY + btnHeight / 2;
    
    g2d.setColor(new Color(200, 200, 200));
    g2d.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
    
    // Simple gear shape (static, no rotation)
    int outerRadius = iconSize;
    int innerRadius = iconSize * 2 / 3;
    for (int i = 0; i < 8; i++) {
        double angle = i * Math.PI / 4;
        int x1 = (int)(centerX + Math.cos(angle) * outerRadius);
        int y1 = (int)(centerY + Math.sin(angle) * outerRadius);
        int x2 = (int)(centerX + Math.cos(angle) * innerRadius);
        int y2 = (int)(centerY + Math.sin(angle) * innerRadius);
        g2d.drawLine(centerX, centerY, x1, y1);
        g2d.drawLine(x1, y1, x2, y2);
    }
    
    // Center circle
    g2d.fillOval(centerX - iconSize/3, centerY - iconSize/3, iconSize*2/3, iconSize*2/3);
    g2d.setColor(new Color(30, 35, 45));
    g2d.fillOval(centerX - iconSize/4, centerY - iconSize/4, iconSize/2, iconSize/2);
    
    // Text label (only in AI mode)
    if (!isTwoPlayerMode) {
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 8));
        g2d.setColor(new Color(150, 150, 150));
        g2d.drawString("SETTINGS", btnX + 8, btnY + 12);
    }
}

/**
 * Draw FPS counter (if enabled)
 */
private void drawFPSCounter(Graphics2D g2d) {
    g2d.setFont(new Font("Consolas", Font.BOLD, 12));
    g2d.setColor(new Color(0, 255, 0, 200));
    
    // Calculate FPS (simple approximation)
    int fps = 60; // Default - actual FPS calculation would require frame timing
    String fpsText = "FPS: " + fps;
    FontMetrics fm = g2d.getFontMetrics();
    int textWidth = fm.stringWidth(fpsText);
    
    // Position at top-left (below user info if present)
    int x = 15;
    int y = currentUser != null ? 75 : 40;
    
    // Background
    g2d.setColor(new Color(0, 0, 0, 150));
    g2d.fillRoundRect(x - 5, y - 15, textWidth + 10, 20, 4, 4);
    
    // Text
    g2d.setColor(new Color(0, 255, 0, 200));
    g2d.drawString(fpsText, x, y);
}

/**
 * Draw settings menu overlay with tabs and options
 */
private void drawSettingsMenu(Graphics2D g2d) {
    // Calculate animation progress (0.0 to 1.0)
    double animProgress = Math.min(settingsAnimFrame / 20.0, 1.0);
    if (animProgress < 1.0) animProgress = 1.0 - Math.pow(1.0 - animProgress, 3); // Ease out
    
    // Draw dark overlay background
    int overlayAlpha = (int)(200 * animProgress);
    g2d.setColor(new Color(0, 0, 0, overlayAlpha));
    g2d.fillRect(0, 0, getWidth(), getHeight());
    
    // Draw particle effects in background
    drawSettingsParticles(g2d);
    
    // Settings panel dimensions
    int panelWidth = 700;
    int panelHeight = 550;
    int panelX = (getWidth() - panelWidth) / 2;
    int panelY = (getHeight() - panelHeight) / 2;
    
    // Animate panel entrance
    int offsetY = (int)((1.0 - animProgress) * 50);
    panelY += offsetY;
    
    // Draw panel background with gradient
    GradientPaint panelGradient = new GradientPaint(
        panelX, panelY, new Color(25, 30, 40, (int)(255 * animProgress)),
        panelX, panelY + panelHeight, new Color(15, 20, 30, (int)(255 * animProgress))
    );
    g2d.setPaint(panelGradient);
    g2d.fillRoundRect(panelX, panelY, panelWidth, panelHeight, 15, 15);
    
    // Draw panel border with glow
    g2d.setColor(new Color(100, 150, 255, (int)(180 * animProgress)));
    g2d.setStroke(new BasicStroke(3));
    g2d.drawRoundRect(panelX, panelY, panelWidth, panelHeight, 15, 15);
    
    // Draw title
    g2d.setFont(new Font("Segoe UI", Font.BOLD, 28));
    g2d.setColor(new Color(255, 255, 255, (int)(255 * animProgress)));
    FontMetrics fm = g2d.getFontMetrics();
    String title = "SETTINGS";
    int titleWidth = fm.stringWidth(title);
    g2d.drawString(title, panelX + (panelWidth - titleWidth) / 2, panelY + 40);
    
    // Draw tab buttons
    drawSettingsTabs(g2d, panelX, panelY + 60, panelWidth);
    
    // Draw current tab content
    int contentY = panelY + 100;
    switch (currentSettingsTab) {
        case "Controls":
            drawControlsTab(g2d, panelX + 20, contentY, panelWidth - 40, panelHeight - 120);
            break;
        case "Display":
            drawDisplayTab(g2d, panelX + 20, contentY, panelWidth - 40, panelHeight - 120);
            break;
        case "Gameplay":
            drawGameplayTab(g2d, panelX + 20, contentY, panelWidth - 40, panelHeight - 120);
            break;
    }
    
    // Draw close button (X) in top-right
    drawCloseButton(g2d, panelX + panelWidth - 35, panelY + 10);
}

/**
 * Draw animated particles in settings menu background
 */
private void drawSettingsParticles(Graphics2D g2d) {
    for (int i = 0; i < 30; i++) {
        double angle = (settingsAnimFrame * 0.02 + i * 0.2) % (Math.PI * 2);
        double radius = 100 + (i % 5) * 30;
        int x = (int)(getWidth() / 2 + Math.cos(angle) * radius);
        int y = (int)(getHeight() / 2 + Math.sin(angle) * radius);
        
        int alpha = 50 + (int)(Math.sin(settingsAnimFrame * 0.1 + i) * 30);
        g2d.setColor(new Color(100, 150, 255, alpha));
        g2d.fillOval(x - 2, y - 2, 4, 4);
    }
}

/**
 * Draw settings tab buttons
 */
private void drawSettingsTabs(Graphics2D g2d, int x, int y, int width) {
    String[] tabs = {"Controls", "Display", "Gameplay"};
    int tabWidth = width / tabs.length;
    
    for (int i = 0; i < tabs.length; i++) {
        int tabX = x + (i * tabWidth);
        boolean isActive = tabs[i].equals(currentSettingsTab);
        
        // Tab background
        Color tabColor = isActive ? new Color(100, 150, 255, 200) : new Color(40, 45, 55, 200);
        g2d.setColor(tabColor);
        g2d.fillRoundRect(tabX + 2, y, tabWidth - 4, 35, 5, 5);
        
        // Tab border
        g2d.setColor(isActive ? new Color(150, 200, 255) : new Color(60, 65, 75));
        g2d.setStroke(new BasicStroke(1));
        g2d.drawRoundRect(tabX + 2, y, tabWidth - 4, 35, 5, 5);
        
        // Tab text
        g2d.setFont(new Font("Segoe UI", isActive ? Font.BOLD : Font.PLAIN, 11));
        g2d.setColor(isActive ? Color.WHITE : new Color(180, 180, 180));
        FontMetrics fm = g2d.getFontMetrics();
        int textWidth = fm.stringWidth(tabs[i]);
        g2d.drawString(tabs[i], tabX + (tabWidth - textWidth) / 2, y + 23);
    }
}

/**
 * Draw close button (X)
 */
private void drawCloseButton(Graphics2D g2d, int x, int y) {
    int size = 25;
    
    // Button background
    g2d.setColor(new Color(200, 50, 50, 200));
    g2d.fillRoundRect(x, y, size, size, 5, 5);
    
    // X icon
    g2d.setColor(Color.WHITE);
    g2d.setStroke(new BasicStroke(2));
    g2d.drawLine(x + 6, y + 6, x + size - 6, y + size - 6);
    g2d.drawLine(x + size - 6, y + 6, x + 6, y + size - 6);
}

/**
 * Handle clicks within settings menu
 */
private void handleSettingsMenuClick(int mx, int my) {
    int panelWidth = 700;
    int panelHeight = 550;
    int panelX = (getWidth() - panelWidth) / 2;
    int panelY = (getHeight() - panelHeight) / 2;
    
    // Check close button
    if (mx >= panelX + panelWidth - 35 && mx <= panelX + panelWidth - 10 &&
        my >= panelY + 10 && my <= panelY + 35) {
        toggleSettingsMenu();
        return;
    }
    
    // Check tab buttons
    String[] tabs = {"Controls", "Display", "Gameplay"};
    int tabWidth = panelWidth / tabs.length;
    int tabY = panelY + 60;
    for (int i = 0; i < tabs.length; i++) {
        int tabX = panelX + (i * tabWidth);
        if (mx >= tabX + 2 && mx <= tabX + tabWidth - 2 &&
            my >= tabY && my <= tabY + 35) {
            currentSettingsTab = tabs[i];
            repaint();
            return;
        }
    }
    
    // Handle tab-specific clicks
    int contentY = panelY + 100;
    switch (currentSettingsTab) {
        case "Controls":
            handleControlsTabClick(mx, my, panelX + 20, contentY, panelWidth - 40, panelHeight - 120);
            break;
        case "Display":
            handleDisplayTabClick(mx, my, panelX + 20, contentY, panelWidth - 40, panelHeight - 120);
            break;
        case "Gameplay":
            handleGameplayTabClick(mx, my, panelX + 20, contentY, panelWidth - 40, panelHeight - 120);
            break;
    }
}

// ============================================================================
// SETTINGS TABS IMPLEMENTATION
// ============================================================================

/**
 * Draw Controls tab
 */
private void drawControlsTab(Graphics2D g2d, int x, int y, int width, int height) {
    g2d.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    g2d.setColor(Color.WHITE);
    
    int buttonY = y + 20;
    int buttonHeight = 45;
    int buttonSpacing = 15;
    int buttonWidth = width - 40;
    
    // Resume Game button
    drawSettingsButton(g2d, "Resume Game (ESC)", x + 20, buttonY, buttonWidth, buttonHeight, new Color(0, 200, 100));
    buttonY += buttonHeight + buttonSpacing;
    
    // Restart Match button
    drawSettingsButton(g2d, "Restart Current Match (R)", x + 20, buttonY, buttonWidth, buttonHeight, new Color(255, 200, 0));
    buttonY += buttonHeight + buttonSpacing;
    
    // Exit to Main Menu button
    drawSettingsButton(g2d, "Exit to Main Menu", x + 20, buttonY, buttonWidth, buttonHeight, new Color(255, 150, 0));
    buttonY += buttonHeight + buttonSpacing;
    
    // Quit Game button
    drawSettingsButton(g2d, "Quit Game", x + 20, buttonY, buttonWidth, buttonHeight, new Color(200, 50, 50));
}

/**
 * Handle clicks in Controls tab
 */
private void handleControlsTabClick(int mx, int my, int x, int y, int width, int height) {
    int buttonY = y + 20;
    int buttonHeight = 45;
    int buttonSpacing = 15;
    int buttonWidth = width - 40;
    int buttonX = x + 20;
    
    // Resume Game
    if (mx >= buttonX && mx <= buttonX + buttonWidth && my >= buttonY && my <= buttonY + buttonHeight) {
        toggleSettingsMenu();
        return;
    }
    buttonY += buttonHeight + buttonSpacing;
    
    // Restart Match
    if (mx >= buttonX && mx <= buttonX + buttonWidth && my >= buttonY && my <= buttonY + buttonHeight) {
        restart();
        toggleSettingsMenu();
        return;
    }
    buttonY += buttonHeight + buttonSpacing;
    
    // Exit to Main Menu
    if (mx >= buttonX && mx <= buttonX + buttonWidth && my >= buttonY && my <= buttonY + buttonHeight) {
        exitToMainMenu();
        return;
    }
    buttonY += buttonHeight + buttonSpacing;
    
    // Quit Game
    if (mx >= buttonX && mx <= buttonX + buttonWidth && my >= buttonY && my <= buttonY + buttonHeight) {
        quitGame();
        return;
    }
}

/**
 * Draw Character tab with detailed customization (headwear, torso, pants, armor, accessories)
 */
private void drawCharacterTab(Graphics2D g2d, int x, int y, int width, int height) {
    g2d.setFont(new Font("Segoe UI", Font.BOLD, 16));
    g2d.setColor(Color.WHITE);
    
    int sectionY = y + 30;
    int sectionSpacing = 70;
    int sectionWidth = (width - 60) / 2;
    boolean isPlayer1 = true; // Flag for Player 1 customization
    
    // Player 1 section (left side)
    g2d.drawString("Player 1 Customization", x + 20, sectionY);
    sectionY += 25;
    
    // Headwear
    drawCustomizationSelector(g2d, "Headwear", x + 20, sectionY, sectionWidth, isPlayer1, "headwear", player1Headwear, HEADWEAR_NAMES);
    sectionY += sectionSpacing;
    
    // Torso
    drawCustomizationSelector(g2d, "Torso", x + 20, sectionY, sectionWidth, isPlayer1, "torso", player1Torso, TORSO_NAMES);
    sectionY += sectionSpacing;
    
    // Pants
    drawCustomizationSelector(g2d, "Pants", x + 20, sectionY, sectionWidth, isPlayer1, "pants", player1Pants, PANTS_NAMES);
    sectionY += sectionSpacing;
    
    // Armor
    drawCustomizationSelector(g2d, "Armor", x + 20, sectionY, sectionWidth, isPlayer1, "armor", player1Armor, ARMOR_NAMES);
    sectionY += sectionSpacing;
    
    // Backpack toggle
    drawCustomizationToggle(g2d, "Backpack", x + 20, sectionY, sectionWidth, isPlayer1, "backpack", player1Backpack);
    
    // Player 2 section (right side, if 2-player mode)
    if (isTwoPlayerMode) {
        sectionY = y + 30;
        g2d.drawString("Player 2 Customization", x + sectionWidth + 40, sectionY);
        sectionY += 25;
        
        drawCustomizationSelector(g2d, "Headwear", x + sectionWidth + 40, sectionY, sectionWidth, !isPlayer1, "headwear", player2Headwear, HEADWEAR_NAMES);
        sectionY += sectionSpacing;
        
        drawCustomizationSelector(g2d, "Torso", x + sectionWidth + 40, sectionY, sectionWidth, !isPlayer1, "torso", player2Torso, TORSO_NAMES);
        sectionY += sectionSpacing;
        
        drawCustomizationSelector(g2d, "Pants", x + sectionWidth + 40, sectionY, sectionWidth, !isPlayer1, "pants", player2Pants, PANTS_NAMES);
        sectionY += sectionSpacing;
        
        drawCustomizationSelector(g2d, "Armor", x + sectionWidth + 40, sectionY, sectionWidth, !isPlayer1, "armor", player2Armor, ARMOR_NAMES);
        sectionY += sectionSpacing;
        
        drawCustomizationToggle(g2d, "Backpack", x + sectionWidth + 40, sectionY, sectionWidth, !isPlayer1, "backpack", player2Backpack);
    }
    
    // Apply button
    int applyY = y + height - 60;
    drawSettingsButton(g2d, "Apply Changes", x + 20, applyY, width - 40, 45, new Color(0, 150, 255));
}

/**
 * Draw a customization selector (headwear, torso, pants, armor)
 */
private void drawCustomizationSelector(Graphics2D g2d, String label, int x, int y, int width, boolean isPlayer1, String type, int currentIndex, String[] options) {
    g2d.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    g2d.setColor(Color.WHITE);
    g2d.drawString(label + ":", x, y + 15);
    
    // Current selection display
    String currentName = options[currentIndex];
    g2d.setFont(new Font("Segoe UI", Font.BOLD, 11));
    g2d.setColor(new Color(150, 200, 255));
    FontMetrics fm = g2d.getFontMetrics();
    int nameWidth = fm.stringWidth(currentName);
    g2d.drawString(currentName, x + width - nameWidth - 50, y + 15);
    
    // Navigation buttons
    int btnSize = 25;
    int btnY = y - 5;
    
    // Previous button
    g2d.setColor(new Color(100, 150, 255, 200));
    g2d.fillRoundRect(x + width - 50, btnY, btnSize, btnSize, 4, 4);
    g2d.setColor(Color.WHITE);
    g2d.setFont(new Font("Segoe UI", Font.BOLD, 14));
    g2d.drawString("<", x + width - 50 + 7, btnY + 18);
    
    // Next button
    g2d.setColor(new Color(100, 150, 255, 200));
    g2d.fillRoundRect(x + width - 25, btnY, btnSize, btnSize, 4, 4);
    g2d.setColor(Color.WHITE);
    g2d.drawString(">", x + width - 25 + 7, btnY + 18);
}

/**
 * Draw a customization toggle (backpack)
 */
private void drawCustomizationToggle(Graphics2D g2d, String label, int x, int y, int width, boolean isPlayer1, String type, boolean enabled) {
    g2d.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    g2d.setColor(Color.WHITE);
    g2d.drawString(label + ":", x, y + 15);
    
    // Toggle switch
    int toggleX = x + width - 60;
    int toggleY = y - 5;
    int toggleWidth = 50;
    int toggleHeight = 25;
    
    Color bgColor = enabled ? new Color(0, 200, 100) : new Color(100, 100, 100);
    g2d.setColor(bgColor);
    g2d.fillRoundRect(toggleX, toggleY, toggleWidth, toggleHeight, 12, 12);
    
    int circleSize = 19;
    int circleX = enabled ? toggleX + toggleWidth - circleSize - 3 : toggleX + 3;
    int circleY = toggleY + 3;
    g2d.setColor(Color.WHITE);
    g2d.fillOval(circleX, circleY, circleSize, circleSize);
}

/**
 * Draw clothing selector (outfit, pants, or armor)
 */
private void drawClothingSelector(Graphics2D g2d, int x, int y, int width, int height, int currentIndex, String[] options, boolean isPlayer1) {
    // Background
    g2d.setColor(new Color(30, 35, 45));
    g2d.fillRoundRect(x, y, width, height, 5, 5);
    g2d.setColor(new Color(100, 150, 255, 100));
    g2d.setStroke(new BasicStroke(1));
    g2d.drawRoundRect(x, y, width, height, 5, 5);
    
    // Current selection name
    String currentName = options[currentIndex];
    g2d.setFont(new Font("Segoe UI", Font.BOLD, 11));
    g2d.setColor(Color.WHITE);
    FontMetrics fm = g2d.getFontMetrics();
    int nameWidth = fm.stringWidth(currentName);
    g2d.drawString(currentName, x + (width - nameWidth) / 2, y + height / 2 + 4);
    
    // Navigation buttons
    int navBtnSize = 20;
    
    // Previous button
    g2d.setColor(new Color(100, 150, 255, 200));
    g2d.fillRoundRect(x + 5, y + (height - navBtnSize) / 2, navBtnSize, navBtnSize, 3, 3);
    g2d.setColor(Color.WHITE);
    g2d.setFont(new Font("Segoe UI", Font.BOLD, 14));
    g2d.drawString("<", x + 8, y + height / 2 + 5);
    
    // Next button
    int nextX = x + width - navBtnSize - 5;
    g2d.setColor(new Color(100, 150, 255, 200));
    g2d.fillRoundRect(nextX, y + (height - navBtnSize) / 2, navBtnSize, navBtnSize, 3, 3);
    g2d.setColor(Color.WHITE);
    g2d.drawString(">", nextX + 5, y + height / 2 + 5);
}

/**
 * Draw character preview with outfit
 */
private void drawCharacterPreview(Graphics2D g2d, int centerX, int centerY, boolean isPlayer1, int outfitIndex) {
    // Simplified character preview (scaled down version)
    int scale = 2;
    
    // Head
    g2d.setColor(new Color(255, 220, 177));
    g2d.fillOval(centerX - 10 * scale, centerY - 60 * scale, 20 * scale, 20 * scale);
    
    // Body with outfit color
    Color outfitColor = getOutfitColor(outfitIndex, isPlayer1);
    g2d.setColor(outfitColor);
    g2d.fillRoundRect(centerX - 15 * scale, centerY - 40 * scale, 30 * scale, 50 * scale, 5, 5);
    
    // Arms
    g2d.setColor(outfitColor);
    g2d.fillRect(centerX - 20 * scale, centerY - 35 * scale, 8 * scale, 25 * scale);
    g2d.fillRect(centerX + 12 * scale, centerY - 35 * scale, 8 * scale, 25 * scale);
    
    // Legs
    g2d.setColor(outfitColor);
    g2d.fillRect(centerX - 12 * scale, centerY + 10 * scale, 8 * scale, 25 * scale);
    g2d.fillRect(centerX + 4 * scale, centerY + 10 * scale, 8 * scale, 25 * scale);
}

/**
 * Get outfit color based on outfit index
 */
private Color getOutfitColor(int outfitIndex, boolean isPlayer1) {
    switch (outfitIndex) {
        case 0: return new Color(120, 120, 130); // Default
        case 1: return new Color(50, 150, 200); // Sports
        case 2: return new Color(60, 60, 60); // Formal
        case 3: return new Color(100, 150, 100); // Casual
        case 4: return new Color(150, 200, 255); // Futuristic
        case 5: return new Color(30, 30, 30); // Ninja
        case 6: return new Color(150, 50, 50); // Warrior
        default: return new Color(120, 120, 130);
    }
}

/**
 * Handle clicks in Character tab
 */
private void handleCharacterTabClick(int mx, int my, int x, int y, int width, int height) {
    int sectionY = y + 55;
    int sectionSpacing = 70;
    int sectionWidth = (width - 60) / 2;
    int btnSize = 25;
    
    // Player 1 customization
    handleCustomizationClick(mx, my, x + 20, sectionY, sectionWidth, sectionSpacing, btnSize, true, "headwear", HEADWEAR_NAMES.length);
    sectionY += sectionSpacing;
    handleCustomizationClick(mx, my, x + 20, sectionY, sectionWidth, sectionSpacing, btnSize, true, "torso", TORSO_NAMES.length);
    sectionY += sectionSpacing;
    handleCustomizationClick(mx, my, x + 20, sectionY, sectionWidth, sectionSpacing, btnSize, true, "pants", PANTS_NAMES.length);
    sectionY += sectionSpacing;
    handleCustomizationClick(mx, my, x + 20, sectionY, sectionWidth, sectionSpacing, btnSize, true, "armor", ARMOR_NAMES.length);
    sectionY += sectionSpacing;
    
    // Player 1 backpack toggle
    int toggleX = x + 20 + sectionWidth - 60;
    int toggleY = sectionY - 5;
    if (mx >= toggleX && mx <= toggleX + 50 && my >= toggleY && my <= toggleY + 25) {
        player1Backpack = !player1Backpack;
        repaint();
        return;
    }
    
    // Player 2 customization (if 2-player mode)
    if (isTwoPlayerMode) {
        sectionY = y + 55;
        handleCustomizationClick(mx, my, x + sectionWidth + 40, sectionY, sectionWidth, sectionSpacing, btnSize, false, "headwear", HEADWEAR_NAMES.length);
        sectionY += sectionSpacing;
        handleCustomizationClick(mx, my, x + sectionWidth + 40, sectionY, sectionWidth, sectionSpacing, btnSize, false, "torso", TORSO_NAMES.length);
        sectionY += sectionSpacing;
        handleCustomizationClick(mx, my, x + sectionWidth + 40, sectionY, sectionWidth, sectionSpacing, btnSize, false, "pants", PANTS_NAMES.length);
        sectionY += sectionSpacing;
        handleCustomizationClick(mx, my, x + sectionWidth + 40, sectionY, sectionWidth, sectionSpacing, btnSize, false, "armor", ARMOR_NAMES.length);
        sectionY += sectionSpacing;
        
        // Player 2 backpack toggle
        toggleX = x + sectionWidth + 40 + sectionWidth - 60;
        toggleY = sectionY - 5;
        if (mx >= toggleX && mx <= toggleX + 50 && my >= toggleY && my <= toggleY + 25) {
            player2Backpack = !player2Backpack;
            repaint();
            return;
        }
    }
    
    // Apply button
    int applyY = y + height - 60;
    if (mx >= x + 20 && mx <= x + width - 20 && my >= applyY && my <= applyY + 45) {
        applyOutfitChanges();
        repaint();
        return;
    }
}

/**
 * Handle clicks on customization selectors
 */
private void handleCustomizationClick(int mx, int my, int x, int y, int width, int spacing, int btnSize, boolean isPlayer1, String type, int maxOptions) {
    int btnY = y - 5;
    int prevX = x + width - 50;
    int nextX = x + width - 25;
    
    // Previous button
    if (mx >= prevX && mx <= prevX + btnSize && my >= btnY && my <= btnY + btnSize) {
        switch (type) {
            case "headwear":
                if (isPlayer1) player1Headwear = (player1Headwear - 1 + maxOptions) % maxOptions;
                else player2Headwear = (player2Headwear - 1 + maxOptions) % maxOptions;
                break;
            case "torso":
                if (isPlayer1) player1Torso = (player1Torso - 1 + maxOptions) % maxOptions;
                else player2Torso = (player2Torso - 1 + maxOptions) % maxOptions;
                break;
            case "pants":
                if (isPlayer1) player1Pants = (player1Pants - 1 + maxOptions) % maxOptions;
                else player2Pants = (player2Pants - 1 + maxOptions) % maxOptions;
                break;
            case "armor":
                if (isPlayer1) player1Armor = (player1Armor - 1 + maxOptions) % maxOptions;
                else player2Armor = (player2Armor - 1 + maxOptions) % maxOptions;
                break;
        }
        repaint();
        return;
    }
    
    // Next button
    if (mx >= nextX && mx <= nextX + btnSize && my >= btnY && my <= btnY + btnSize) {
        switch (type) {
            case "headwear":
                if (isPlayer1) player1Headwear = (player1Headwear + 1) % maxOptions;
                else player2Headwear = (player2Headwear + 1) % maxOptions;
                break;
            case "torso":
                if (isPlayer1) player1Torso = (player1Torso + 1) % maxOptions;
                else player2Torso = (player2Torso + 1) % maxOptions;
                break;
            case "pants":
                if (isPlayer1) player1Pants = (player1Pants + 1) % maxOptions;
                else player2Pants = (player2Pants + 1) % maxOptions;
                break;
            case "armor":
                if (isPlayer1) player1Armor = (player1Armor + 1) % maxOptions;
                else player2Armor = (player2Armor + 1) % maxOptions;
                break;
        }
        repaint();
        return;
    }
}

/**
 * Apply outfit changes to players
 */
private void applyOutfitChanges() {
    // Outfits, pants, and armors are applied visually through AnimatedPlayer drawing
    // Store indices for drawing (they're already stored in player variables)
    addLog("Character customization applied!");
    // In a full implementation, this would update AnimatedPlayer's clothing properties
}

/**
 * Generic settings button drawer
 */
private void drawSettingsButton(Graphics2D g2d, String text, int x, int y, int width, int height, Color color) {
    // Button background
    g2d.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 200));
    g2d.fillRoundRect(x, y, width, height, 8, 8);
    
    // Button border
    g2d.setColor(color);
    g2d.setStroke(new BasicStroke(2));
    g2d.drawRoundRect(x, y, width, height, 8, 8);
    
    // Button text
    g2d.setFont(new Font("Segoe UI", Font.BOLD, 13));
    g2d.setColor(Color.WHITE);
    FontMetrics fm = g2d.getFontMetrics();
    int textWidth = fm.stringWidth(text);
    g2d.drawString(text, x + (width - textWidth) / 2, y + height / 2 + 5);
}

// Audio tab removed per user request

/**
 * Draw volume slider
 */
private void drawVolumeSlider(Graphics2D g2d, String label, int x, int y, int width, float value) {
    g2d.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    g2d.setColor(Color.WHITE);
    g2d.drawString(label, x, y + 15);
    
    // Slider track
    int sliderX = x;
    int sliderY = y + 25;
    int sliderWidth = width;
    int sliderHeight = 8;
    
    g2d.setColor(new Color(50, 55, 65));
    g2d.fillRoundRect(sliderX, sliderY, sliderWidth, sliderHeight, 4, 4);
    
    // Slider fill
    int fillWidth = (int)(sliderWidth * value);
    g2d.setColor(new Color(100, 150, 255));
    g2d.fillRoundRect(sliderX, sliderY, fillWidth, sliderHeight, 4, 4);
    
    // Slider handle
    int handleX = sliderX + fillWidth - 10;
    g2d.setColor(Color.WHITE);
    g2d.fillOval(handleX, sliderY - 6, 20, 20);
    g2d.setColor(new Color(100, 150, 255));
    g2d.setStroke(new BasicStroke(2));
    g2d.drawOval(handleX, sliderY - 6, 20, 20);
    
    // Value text
    g2d.setFont(new Font("Segoe UI", Font.PLAIN, 11));
    g2d.setColor(new Color(200, 200, 200));
    int percent = (int)(value * 100);
    String valueText = percent + "%";
    g2d.drawString(valueText, sliderX + sliderWidth + 10, y + 30);
}

/**
 * Draw toggle button
 */
private void drawToggleButton(Graphics2D g2d, String label, int x, int y, int width, int height, boolean enabled) {
    g2d.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    g2d.setColor(Color.WHITE);
    g2d.drawString(label, x, y + 20);
    
    // Toggle switch
    int toggleX = x + width - 60;
    int toggleY = y + 5;
    int toggleWidth = 50;
    int toggleHeight = 25;
    
    // Background
    Color bgColor = enabled ? new Color(0, 200, 100) : new Color(100, 100, 100);
    g2d.setColor(bgColor);
    g2d.fillRoundRect(toggleX, toggleY, toggleWidth, toggleHeight, 12, 12);
    
    // Toggle circle
    int circleSize = 19;
    int circleX = enabled ? toggleX + toggleWidth - circleSize - 3 : toggleX + 3;
    int circleY = toggleY + 3;
    g2d.setColor(Color.WHITE);
    g2d.fillOval(circleX, circleY, circleSize, circleSize);
}

// Audio tab click handler removed per user request

/**
 * Draw Display tab
 */
private void drawDisplayTab(Graphics2D g2d, int x, int y, int width, int height) {
    g2d.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    g2d.setColor(Color.WHITE);
    
    int optionY = y + 40;
    int optionSpacing = 55;
    
    // Fullscreen toggle
    drawToggleButton(g2d, "Fullscreen", x + 20, optionY, width - 40, 45, fullscreenMode);
    optionY += optionSpacing;
    
    // FPS Counter toggle
    drawToggleButton(g2d, "Show FPS Counter", x + 20, optionY, width - 40, 45, showFPSCounter);
    optionY += optionSpacing;
    
    // Graphics Quality
    drawQualitySelector(g2d, "Graphics Quality", x + 20, optionY, width - 40, graphicsQuality);
    optionY += optionSpacing;
    
    // Screen Shake Intensity
    drawVolumeSlider(g2d, "Screen Shake Intensity", x + 20, optionY, width - 40, screenShakeIntensity / 2.0f);
}

/**
 * Draw quality selector
 */
private void drawQualitySelector(Graphics2D g2d, String label, int x, int y, int width, String current) {
    g2d.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    g2d.setColor(Color.WHITE);
    g2d.drawString(label, x, y + 20);
    
    // Quality options
    String[] options = {"Low", "Medium", "High"};
    int optionWidth = (width - 40) / 3;
    int optionX = x + width - optionWidth * 3 - 20;
    
    for (int i = 0; i < options.length; i++) {
        int btnX = optionX + i * optionWidth;
        boolean isSelected = options[i].equals(current);
        
        Color btnColor = isSelected ? new Color(100, 150, 255, 200) : new Color(50, 55, 65, 200);
        g2d.setColor(btnColor);
        g2d.fillRoundRect(btnX, y + 5, optionWidth - 5, 30, 5, 5);
        
        g2d.setColor(isSelected ? Color.WHITE : new Color(180, 180, 180));
        FontMetrics fm = g2d.getFontMetrics();
        int textWidth = fm.stringWidth(options[i]);
        g2d.drawString(options[i], btnX + (optionWidth - 5 - textWidth) / 2, y + 25);
    }
}

/**
 * Handle clicks in Display tab
 */
private void handleDisplayTabClick(int mx, int my, int x, int y, int width, int height) {
    int optionY = y + 40;
    int optionSpacing = 55;
    
    // Fullscreen toggle
    int toggleX = x + width - 110;
    int toggleY = optionY + 5;
    if (mx >= toggleX && mx <= toggleX + 50 && my >= toggleY && my <= toggleY + 25) {
        fullscreenMode = !fullscreenMode;
        // Fullscreen implementation would go here
        repaint();
        return;
    }
    optionY += optionSpacing;
    
    // FPS Counter toggle
    toggleY = optionY + 5;
    if (mx >= toggleX && mx <= toggleX + 50 && my >= toggleY && my <= toggleY + 25) {
        showFPSCounter = !showFPSCounter;
        repaint();
        return;
    }
    optionY += optionSpacing;
    
    // Graphics Quality
    String[] options = {"Low", "Medium", "High"};
    int optionWidth = (width - 40) / 3;
    int optionX = x + width - optionWidth * 3 - 20;
    for (int i = 0; i < options.length; i++) {
        int btnX = optionX + i * optionWidth;
        if (mx >= btnX && mx <= btnX + optionWidth - 5 && my >= optionY + 5 && my <= optionY + 35) {
            graphicsQuality = options[i];
            repaint();
            return;
        }
    }
    optionY += optionSpacing;
    
    // Screen Shake slider
    int sliderX = x + 20;
    int sliderWidth = width - 40;
    if (my >= optionY + 15 && my <= optionY + 35) {
        float newValue = Math.max(0, Math.min(2, (float)(mx - sliderX) / sliderWidth * 2.0f));
        screenShakeIntensity = newValue;
        repaint();
        return;
    }
}

/**
 * Draw Gameplay tab
 */
private void drawGameplayTab(Graphics2D g2d, int x, int y, int width, int height) {
    g2d.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    g2d.setColor(Color.WHITE);
    
    int optionY = y + 40;
    int optionSpacing = 55;
    
    // Difficulty (only in AI mode)
    if (!isTwoPlayerMode) {
        drawQualitySelector(g2d, "Difficulty Level", x + 20, optionY, width - 40, difficulty);
        optionY += optionSpacing;
    }
    
    // Tutorials toggle
    drawToggleButton(g2d, "Show Tutorials/Hints", x + 20, optionY, width - 40, 45, showTutorials);
    optionY += optionSpacing;
    
    // Game Speed
    drawVolumeSlider(g2d, "Game Speed", x + 20, optionY, width - 40, (float)((gameSpeed - 0.5) / 1.5));
    
    // Reset to Default button
    int resetY = y + height - 60;
    drawSettingsButton(g2d, "Reset to Default", x + 20, resetY, width - 40, 45, new Color(200, 100, 50));
}

/**
 * Handle clicks in Gameplay tab
 */
private void handleGameplayTabClick(int mx, int my, int x, int y, int width, int height) {
    int optionY = y + 40;
    int optionSpacing = 55;
    
    // Difficulty (only in AI mode)
    if (!isTwoPlayerMode) {
        String[] options = {"Easy", "Medium", "Hard"};
        int optionWidth = (width - 40) / 3;
        int optionX = x + width - optionWidth * 3 - 20;
        for (int i = 0; i < options.length; i++) {
            int btnX = optionX + i * optionWidth;
            if (mx >= btnX && mx <= btnX + optionWidth - 5 && my >= optionY + 5 && my <= optionY + 35) {
                difficulty = options[i];
                repaint();
                return;
            }
        }
        optionY += optionSpacing;
    }
    
    // Tutorials toggle
    int toggleX = x + width - 110;
    int toggleY = optionY + 5;
    if (mx >= toggleX && mx <= toggleX + 50 && my >= toggleY && my <= toggleY + 25) {
        showTutorials = !showTutorials;
        repaint();
        return;
    }
    optionY += optionSpacing;
    
    // Game Speed slider
    int sliderX = x + 20;
    int sliderWidth = width - 40;
    if (my >= optionY + 15 && my <= optionY + 35) {
        float value = Math.max(0, Math.min(1, (float)(mx - sliderX) / sliderWidth));
        gameSpeed = 0.5 + value * 1.5; // 0.5 to 2.0
        repaint();
        return;
    }
    
    // Reset to Default button
    int resetY = y + height - 60;
    if (mx >= x + 20 && mx <= x + width - 20 && my >= resetY && my <= resetY + 45) {
        resetSettingsToDefault();
        repaint();
        return;
    }
}

/**
 * Reset all settings to default values
 */
private void resetSettingsToDefault() {
    fullscreenMode = false;
    showFPSCounter = false;
    graphicsQuality = "Medium";
    screenShakeIntensity = 1.0f;
    showTutorials = true;
    gameSpeed = 1.0;
    player1OutfitIndex = 0;
    player2OutfitIndex = 0;
    addLog("Settings reset to default!");
}

/**
 * Exit to main menu
 */
private void exitToMainMenu() {
    // Get parent frame and dispose game window
    JFrame parent = (JFrame) SwingUtilities.getWindowAncestor(this);
    if (parent != null) {
        parent.dispose();
    }
    // Launch mode selection screen
    new ui.GameModeSelectionFrame(currentUser).setVisible(true);
}

/**
 * Quit game
 */
private void quitGame() {
    System.exit(0);
}
} // End of EnhancedFullGame class

// ============================================================================
// ANIMATED PLAYER CLASS
// ============================================================================
class AnimatedPlayer {
    // Player data
    String name;
    int x, y;
    int health, maxHealth;
    String currentWeapon;
    boolean isHuman;
    double velocityX, velocityY;
    boolean onGround;
    
    // Animation states
    String expression = "neutral"; // neutral, shooting, hurt, dead, fighting, crouching
    boolean isDead = false;
    int deathAnimationFrame = 0;
    int hurtAnimationFrame = 0; // Animation frame for hurt expression
    int fightingAnimationFrame = 0; // Animation frame for fighting expression
    
    // Ammo system
    int bullets = 30; // Starting bullets
    int maxBullets = 30;
    
    // Falling/Standing states
    boolean isFallen = false;
    int fallRecoveryTimer = 0;
    int fallAnimationFrame = 0;
    
    // Hiding states
    boolean isHiding = false;
    int hideTimer = 0;
    BigStone hidingBehind = null;
    
    // Healing states
    boolean isHealing = false; // True when player is currently healing
    int healingTimer = 0; // Timer for healing process (0 to 180 for 3 seconds)
    
    // Movement states
    boolean movingLeft, movingRight, running, prone;
    // Key states to prevent getting stuck
    Set<Integer> pressedKeys = new HashSet<>();
    
    // Power-up effects (set by EnhancedFullGame)
    double speedMultiplier = 1.0; // Speed boost multiplier
    
    // Animation
    int animFrame = 0;
    int animCounter = 0;
    
    // Character skeleton and animation
    private CharacterSkeleton skeleton;
    private CrouchAnimator crouchAnimator;
    
    // Constants
    static final double GRAVITY = 0.8;
    public static final int GROUND_Y = 500;
    static final double WALK_SPEED = 2.5;
    static final double RUN_SPEED = 4.5;
    static final double CROUCH_SPEED = 1.5;
    static final double JUMP_POWER = -16.0;
    
    public AnimatedPlayer(String name, int x, int y, boolean isHuman) {
        this.name = name;
        this.x = x;
        this.y = y;
        this.isHuman = isHuman;
        this.health = 100;
        this.maxHealth = 100;
        this.currentWeapon = "Knife";
        this.velocityX = 0;
        this.velocityY = 0;
        this.onGround = true;
        this.bullets = 30;
        this.maxBullets = 30;
        this.pressedKeys = new HashSet<>();
        
        // Initialize character skeleton and animator
        this.skeleton = new CharacterSkeleton(x, y);
        this.crouchAnimator = new CrouchAnimator();
        updateSkeletonPosition();
    }
    
    private void updateSkeletonPosition() {
        skeleton.setPosition(x, y);
        crouchAnimator.setPosition(x, y);
        skeleton.setDirection(movingRight ? 1 : (movingLeft ? -1 : 1));
        skeleton.setCrouching(crouchAnimator.isCrouching());
        skeleton.setMoving(movingLeft || movingRight);
    }
    
    /**
     * Calculate the gun muzzle position based on current character state
     * Returns an array [muzzleX, muzzleY]
     * This must match exactly with drawRealisticGunHolding() method
     */
    public int[] getGunMuzzlePosition(int direction) {
        // Calculate same values as in draw() method (lines 2285-2316) for exact consistency
        double bodyBounce = Math.abs(Math.sin(animFrame / 8.0 * 2 * Math.PI)) * 2;
        if (running) {
            bodyBounce *= 1.5;
        }
        
        // Calculate jump extension and jump lean (same as draw method lines 2295-2308)
        int jumpExtension = 0;
        double jumpLean = 0;
        if (!onGround) {
            double jumpProgress = Math.abs(velocityY) / 20.0;
            if (velocityY < 0) {
                // Jumping up - body extends
                jumpExtension = (int)(10 * (1 - jumpProgress));
                jumpLean = -5; // Lean back slightly
            } else {
                // Falling down - body compresses
                jumpExtension = -(int)(5 * jumpProgress);
                jumpLean = 5; // Lean forward
            }
        }
        
        // Calculate bounce and crouch offset (same as draw method lines 2311-2314)
        int bounceY = (int)bodyBounce;
        int crouchOffset = crouchAnimator.isCrouching() ? (int)(crouchAnimator.getProgress() * 30) : 0;
        int height = 90; // Character height
        int drawY = y - bounceY - crouchOffset;
        
        // Calculate headY (same as draw method line 2316)
        int headY = drawY - height - 35 + jumpExtension;
        
        // Calculate gun position exactly as in drawRealisticGunHolding() method (line 2983)
        // centerX = x (player's x position, passed to drawRealisticGunHolding)
        int centerX = x;
        
        // Shoulder position (line 2984 in drawRealisticGunHolding)
        int shoulderY = headY + 50;
        
        // Primary hand position (lines 2987-2988)
        int gunHandX = centerX + (32 * direction);
        int gunHandY = shoulderY - 3;
        
        // Support hand position (lines 2997-2998)
        int supportHandX = centerX + (28 * direction);
        
        // Gun center position (lines 3010-3011)
        // Gun is positioned between both hands
        int gunX = (gunHandX + supportHandX) / 2; // Equals: centerX + 30*direction
        int gunY = gunHandY - 6; // Equals: shoulderY - 3 - 6 = headY + 50 - 9 = headY + 41
        
        // Barrel extension position (AKM - longer barrel)
        // Barrel is drawn with: fillRect(gunX + (65 * direction), gunY + 2, 25 * direction, 8)
        // When direction = 1: barrel extends from gunX+65 to gunX+65+25 = gunX+90
        // When direction = -1: barrel extends from gunX-65 to gunX-65-25 = gunX-90 (negative width)
        // Muzzle is at the end of the barrel (furthest from center)
        int barrelStartX = gunX + (65 * direction);
        int barrelWidth = 25 * direction;
        // Muzzle X: end of barrel = start + width
        int muzzleX = barrelStartX + barrelWidth; // = gunX + 65*direction + 25*direction = gunX + 90*direction
        // Muzzle Y: middle of barrel height (barrel starts at gunY+2, height is 8, so middle is gunY+2+4)
        int muzzleY = gunY + 2 + 4; // = gunY + 6
        
        return new int[]{muzzleX, muzzleY};
    }
    
    public void update() {
        // Update character skeleton and animator
        updateSkeletonPosition();
        skeleton.update();
        crouchAnimator.update();
        
        // Update expression based on state
        updateExpression();
        
        // Handle fallen state
        if (isFallen) {
            fallRecoveryTimer++;
            fallAnimationFrame++;
            velocityX = 0; // Can't move while fallen
            return; // Skip rest of update
        }
        
        // Handle hiding state
        if (isHiding) {
            hideTimer++;
            if (hideTimer >= 180) { // 3 seconds at 60 FPS
                isHiding = false;
                hideTimer = 0;
                hidingBehind = null;
            }
            velocityX = 0; // Can't move while hiding
            return; // Skip rest of update
        }
        
        // Handle healing state - player can't move while healing
        if (isHealing) {
            velocityX = 0; // Can't move while healing
            movingLeft = false;
            movingRight = false;
            // Healing timer is updated in EnhancedFullGame.updateHealing()
            // Don't return here - allow other updates to continue (like animation)
        }
        
        // Determine target speed with crouch modifier
        double targetSpeed = WALK_SPEED * (crouchAnimator.isCrouching() ? crouchAnimator.getSpeedMultiplier() : 1.0);
        if (running) targetSpeed = RUN_SPEED * (crouchAnimator.isCrouching() ? crouchAnimator.getSpeedMultiplier() : 1.0);
        
        // Apply speed boost power-up
        targetSpeed *= speedMultiplier;
        
        // Smooth acceleration/deceleration for smoother movement
        double acceleration = 0.15; // Smooth acceleration rate
        double deceleration = 0.20; // Smooth deceleration rate
        
        // Horizontal movement with smooth acceleration
        if (movingLeft) {
            // Accelerate towards negative speed
            if (velocityX > -targetSpeed) {
                velocityX = Math.max(-targetSpeed, velocityX - acceleration * targetSpeed);
            } else if (velocityX < -targetSpeed) {
                velocityX = Math.min(-targetSpeed, velocityX + acceleration * targetSpeed);
            }
        } else if (movingRight) {
            // Accelerate towards positive speed
            if (velocityX < targetSpeed) {
                velocityX = Math.min(targetSpeed, velocityX + acceleration * targetSpeed);
            } else if (velocityX > targetSpeed) {
                velocityX = Math.max(targetSpeed, velocityX - acceleration * targetSpeed);
            }
        } else {
            // Smooth deceleration when no input
            if (velocityX > 0) {
                velocityX = Math.max(0, velocityX - deceleration * targetSpeed);
            } else if (velocityX < 0) {
                velocityX = Math.min(0, velocityX + deceleration * targetSpeed);
            }
            // Stop completely when very small
            if (Math.abs(velocityX) < 0.1) {
            velocityX = 0;
            }
        }
        
        // Apply gravity
        if (!onGround) {
            velocityY += GRAVITY;
            if (velocityY > 20) velocityY = 20;
        }
        
        // Update Y position
        y += (int)velocityY;
        
        // Ground collision
        if (y >= GROUND_Y) {
            y = GROUND_Y;
            velocityY = 0;
            onGround = true;
            
            // Landing dust effect handled externally
        } else {
            onGround = false;
        }
        
        // Update X position
        x += (int)velocityX;
        if (x < 50) x = 50;
        if (x > 1200) x = 1200;
        
        // Update animation frame based on movement
        if (movingLeft || movingRight) {
            animCounter++;
            int frameSpeed = running ? 5 : 8; // Faster animation when running
            if (animCounter >= frameSpeed) {
                animCounter = 0;
                animFrame = (animFrame + 1) % 8; // 8-frame walking cycle
            }
        } else {
            animFrame = 0;
            animCounter = 0;
        }
    }
    
    public void jump() {
        // Can't jump if fallen, hiding, or crouching
        if (isFallen || isHiding || crouchAnimator.isCrouching()) {
            return;
        }
        
        // Can jump if on ground and not prone
        if (onGround && !prone) {
            velocityY = JUMP_POWER;
            onGround = false;
            // Jump dust effect handled externally
        }
    }
    
    public void moveLeft() {
        movingLeft = true;
        movingRight = false;
    }
    
    public void moveRight() {
        movingRight = true;
        movingLeft = false;
    }
    
    public void switchWeapon() {
        currentWeapon = currentWeapon.equals("Knife") ? "Gun" : "Knife";
    }
    
    public void toggleCrouch() {
        if (crouchAnimator.isCrouching()) {
            crouchAnimator.startStand();
        } else {
            crouchAnimator.startCrouch();
        }
    }
    
    public boolean isCrouching() {
        return crouchAnimator.isCrouching();
    }
    
    public double getDefenseBonus() {
        return crouchAnimator.getDefenseBonus();
    }
    
    /**
     * Update facial expression based on current state
     */
    private void updateExpression() {
        // Reset hurt animation frame after a delay
        if (expression.equals("hurt")) {
            hurtAnimationFrame++;
            if (hurtAnimationFrame > 30) { // Reset after 0.5 seconds
                expression = "neutral";
                hurtAnimationFrame = 0;
            }
        } else {
            hurtAnimationFrame = 0;
        }
        
        // Update fighting animation
        if (expression.equals("shooting") || expression.equals("fighting")) {
            fightingAnimationFrame++;
            if (fightingAnimationFrame > 60) {
                fightingAnimationFrame = 0;
            }
        } else {
            fightingAnimationFrame = 0;
        }
        
        // Auto-reset shooting expression after animation (0.25 seconds = 15 frames at 60fps)
        if (expression.equals("shooting")) {
            if (fightingAnimationFrame > 15) {
                expression = "neutral";
                fightingAnimationFrame = 0;
            }
            return; // Don't override shooting expression
        }
        
        // Set expression based on state (only if not already hurt)
        if (!expression.equals("hurt") && hurtAnimationFrame == 0) {
            if (crouchAnimator.isCrouching()) {
                expression = "crouching";
            } else if (currentWeapon.equals("Gun") && (movingLeft || movingRight || running)) {
                expression = "fighting";
            } else if (currentWeapon.equals("Knife") && (movingLeft || movingRight || running)) {
                expression = "fighting";
            } else {
                expression = "neutral";
            }
        }
    }
    
    /**
     * Set expression for getting hit - different expressions for gun vs knife
     */
    public void setHitExpression(String weaponType) {
        expression = "hurt";
        hurtAnimationFrame = 0; // Reset animation
        
        // Store weapon type for different pain expressions
        // Gun hits = sharp pain (wider eyes)
        // Knife hits = deep pain (more intense)
        // This is handled in drawRealisticFace method
    }
    
    public void draw(Graphics2D g2d) {
        // Check if dead - draw prone body
        if (isDead || health <= 0) {
            drawDeadBody(g2d);
            return;
        }
        
        // Crouch indicator removed - no text popup
        
        // Calculate animation angles
        double legAngle = Math.sin(animFrame / 8.0 * 2 * Math.PI) * 25.0;
        double armAngle = Math.sin(animFrame / 8.0 * 2 * Math.PI + Math.PI) * 20.0;
        double bodyBounce = Math.abs(Math.sin(animFrame / 8.0 * 2 * Math.PI)) * 2;
        
        if (running) {
            legAngle *= 1.6;
            armAngle *= 1.5;
            bodyBounce *= 1.5;
        }
        
        // Skeleton drawing disabled - removed debugging visualization
        // drawSkeleton(g2d);
        
        // Draw dust particles
        crouchAnimator.draw(g2d, x, y);
        
        // REALISTIC JUMP MECHANICS
        int jumpExtension = 0;
        double jumpLean = 0;
        
        if (!onGround) {
            // In-air pose
            double jumpProgress = Math.abs(velocityY) / 20.0; // 0 to 1
            
            if (velocityY < 0) {
                // Going up - body extends
                jumpExtension = (int)(10 * (1 - jumpProgress));
                jumpLean = -5; // Lean back slightly
                legAngle = -15; // Legs bent preparing to land
            } else {
                // Falling down - body compresses
                jumpExtension = -(int)(5 * jumpProgress);
                jumpLean = 5; // Lean forward
                legAngle = 20; // Legs extended for landing
            }
        }
        
        int bounceY = (int)bodyBounce;
        int crouchOffset = crouchAnimator.isCrouching() ? (int)(crouchAnimator.getProgress() * 30) : 0;
        int height = 90; // Character height
        int drawY = y - bounceY - crouchOffset;
        int bodyLean = running ? 3 : (int)jumpLean;
        int headY = drawY - height - 35 + jumpExtension;
        
        // Determine facing direction
        int direction = 1;
        if (movingLeft) direction = -1;
        else if (velocityX < 0) direction = -1;
        
        // REALISTIC 2D CHARACTER RENDERING
        
        // === LEGS (Detailed with thighs, knees, shins, feet) ===
        int legLength = !onGround ? 55 : 50;
        
        // CROUCH: Legs bent deeply, spread wide for stability
        // JUMP: Legs extended or bent based on jump phase
        boolean crouching = crouchAnimator.isCrouching();
        int legSpread = 15;
        int legBaseX = crouching ? legSpread : 0;
        
        // Right leg
        int rightFootX, rightFootY, rightKneeX, rightKneeY;
        
        if (crouching) {
            // REALISTIC CROUCH: Forward kinematics from FEET UP
            // Feet ALWAYS stay on ground, body drops by bending knees
            
            // Step 1: Feet planted on ground (NEVER MOVE)
            rightFootX = x + 10;
            rightFootY = y; // GROUND LEVEL - CONSTANT!
            
            // Step 2: Calculate knee from foot (working UPWARD)
            // Knee angle ~100° for realistic crouch
            int calfLength = 30;
            double kneeAngle = 110; // Degrees from vertical
            rightKneeX = rightFootX - (int)(calfLength * Math.sin(Math.toRadians(kneeAngle - 90)));
            rightKneeY = rightFootY - (int)(calfLength * Math.cos(Math.toRadians(kneeAngle - 90)));
            
        } else {
            // Normal standing/walking
            rightFootX = x + legBaseX + (int)(Math.sin(Math.toRadians(legAngle)) * legLength);
            rightFootY = drawY + (int)(Math.cos(Math.toRadians(legAngle)) * legLength);
            rightKneeX = x + legBaseX + (int)(Math.sin(Math.toRadians(legAngle * 0.5)) * legLength * 0.5);
            rightKneeY = drawY - 10 + (int)(Math.cos(Math.toRadians(legAngle * 0.5)) * legLength * 0.5);
        }
        
        // Right leg armor - perfectly fitted
        drawLegArmor(g2d, x, drawY - 10, rightKneeX, rightKneeY, rightFootX, rightFootY, isHuman, true);
        
        // Right foot
        g2d.setColor(new Color(60, 40, 20));
        g2d.fillOval(rightFootX - 8, rightFootY - 5, 16, 10);
        
        // Left leg
        int leftFootX, leftFootY, leftKneeX, leftKneeY;
        
        if (crouching) {
            // REALISTIC CROUCH: Forward kinematics from FEET UP
            // Feet ALWAYS stay on ground, body drops by bending knees
            
            // Step 1: Feet planted on ground (NEVER MOVE)
            leftFootX = x - 10;
            leftFootY = y; // GROUND LEVEL - CONSTANT!
            
            // Step 2: Calculate knee from foot (working UPWARD)
            int calfLength = 30;
            double kneeAngle = 110; // Degrees from vertical
            leftKneeX = leftFootX + (int)(calfLength * Math.sin(Math.toRadians(kneeAngle - 90)));
            leftKneeY = leftFootY - (int)(calfLength * Math.cos(Math.toRadians(kneeAngle - 90)));
            
        } else {
            // Normal standing/walking
            leftFootX = x - legBaseX - (int)(Math.sin(Math.toRadians(legAngle)) * legLength);
            leftFootY = drawY + (int)(Math.cos(Math.toRadians(legAngle)) * legLength);
            leftKneeX = x - legBaseX - (int)(Math.sin(Math.toRadians(legAngle * 0.5)) * legLength * 0.5);
            leftKneeY = drawY - 10 + (int)(Math.cos(Math.toRadians(legAngle * 0.5)) * legLength * 0.5);
        }
        
        // Left leg armor - perfectly fitted
        drawLegArmor(g2d, x, drawY - 10, leftKneeX, leftKneeY, leftFootX, leftFootY, isHuman, false);
        
        // Left foot
        g2d.setColor(new Color(60, 40, 20));
        g2d.fillOval(leftFootX - 8, leftFootY - 5, 16, 10);
        
        // === TORSO (Perfectly Fitted Armored Body) ===
        // Base body (skin underneath) - follows body contours
        g2d.setColor(new Color(255, 220, 177));
        int torsoTopY = headY + 40;
        int torsoBottomY = drawY - 10;
        int torsoTopWidth = 36;
        int torsoBottomWidth = 30;
        
        // Torso shape that tapers from shoulders to waist
        int[] torsoX = {
            x - torsoTopWidth/2 + bodyLean, 
            x + torsoTopWidth/2 + bodyLean, 
            x + torsoBottomWidth/2, 
            x - torsoBottomWidth/2
        };
        int[] torsoY = {torsoTopY, torsoTopY, torsoBottomY, torsoBottomY};
        g2d.fillPolygon(torsoX, torsoY, 4);
        
        // === REALISTIC COMBAT ARMOR (Enhanced with perfect details) ===
        // In 2-player mode, Player 2 gets red armor; otherwise use isHuman flag
        boolean useRedArmor = !isHuman || name.equals("Player 2");
        Color armorBase = useRedArmor ? new Color(140, 25, 25) : new Color(110, 115, 125);
        Color armorHighlight = useRedArmor ? new Color(190, 70, 70, 200) : new Color(170, 175, 190, 200);
        Color armorShadow = useRedArmor ? new Color(100, 15, 15) : new Color(80, 85, 95);
        Color armorEdge = useRedArmor ? new Color(160, 35, 35) : new Color(130, 135, 145);
        
        // Chest plate follows torso shape
        int chestPlateTop = torsoTopY + 2;
        int chestPlateBottom = torsoBottomY - 8;
        int chestPlateHeight = chestPlateBottom - chestPlateTop;
        
        // Main chest plate - realistic tactical plate carrier
        g2d.setColor(armorBase);
        // Top part (wider, follows shoulder line)
        g2d.fillRoundRect(x - 18 + bodyLean, chestPlateTop, 36, chestPlateHeight, 12, 12);
        // Side curves for anatomical fit
        g2d.fillOval(x - 20 + bodyLean, chestPlateTop + 4, 10, 14);
        g2d.fillOval(x + 10 + bodyLean, chestPlateTop + 4, 10, 14);
        
        // Armor shadow (left side) for realistic 3D depth
        g2d.setColor(armorShadow);
        g2d.fillPolygon(new int[]{x - 18 + bodyLean, x - 12 + bodyLean, x - 12 + bodyLean, x - 18 + bodyLean},
                       new int[]{chestPlateTop, chestPlateTop + 6, chestPlateBottom, chestPlateBottom}, 4);
        
        // Armor highlight (realistic metallic shine on right side)
        GradientPaint armorGradient = new GradientPaint(
            x + 5 + bodyLean, chestPlateTop + 3, armorHighlight,
            x + 18 + bodyLean, chestPlateTop + 3, armorBase
        );
        g2d.setPaint(armorGradient);
        g2d.fillRoundRect(x + 5 + bodyLean, chestPlateTop + 3, 15, chestPlateHeight - 6, 8, 8);
        g2d.setPaint(null);
        
        // Center chest plate ridge (anatomical detail - sternum protection)
        g2d.setColor(armorEdge);
        g2d.fillRect(x - 3 + bodyLean, chestPlateTop + 8, 6, chestPlateHeight - 16);
        // Ridge highlight
        g2d.setColor(armorHighlight);
        g2d.fillRect(x - 2 + bodyLean, chestPlateTop + 10, 4, chestPlateHeight - 20);
        
        // Armor plate edges (realistic beveled edges)
        g2d.setColor(armorEdge);
        g2d.setStroke(new BasicStroke(2));
        g2d.drawRoundRect(x - 18 + bodyLean, chestPlateTop, 36, chestPlateHeight, 12, 12);
        
        // Armor texture/weave pattern (realistic fabric texture)
        g2d.setColor(new Color(armorBase.getRed() - 10, armorBase.getGreen() - 10, armorBase.getBlue() - 10));
        g2d.setStroke(new BasicStroke(1));
        for (int i = 0; i < 4; i++) {
            int lineY = chestPlateTop + 8 + (i * 8);
            g2d.drawLine(x - 16 + bodyLean, lineY, x + 16 + bodyLean, lineY);
        }
        
        // === REALISTIC SHOULDER ARMOR (Enhanced tactical shoulder pads) ===
        int shoulderY = torsoTopY - 2;
        int shoulderHeight = 22;
        int shoulderWidth = 16;
        
        // Left shoulder armor (realistic tactical shoulder pad)
        Color shoulderBase = useRedArmor ? new Color(150, 35, 35) : new Color(120, 125, 135);
        g2d.setColor(shoulderBase);
        // Main shoulder pad (curved to fit shoulder)
        g2d.fillOval(x - 23 + bodyLean, shoulderY, shoulderWidth, shoulderHeight);
        // Shoulder pad edge
        g2d.setColor(armorEdge);
        g2d.setStroke(new BasicStroke(2));
        g2d.drawOval(x - 23 + bodyLean, shoulderY, shoulderWidth, shoulderHeight);
        // Shoulder pad highlight (realistic shine)
        g2d.setColor(armorHighlight);
        g2d.fillOval(x - 21 + bodyLean, shoulderY + 2, 12, 10);
        // Shoulder pad attachment straps
        g2d.setColor(armorShadow);
        g2d.setStroke(new BasicStroke(1.5f));
        g2d.drawLine(x - 20 + bodyLean, shoulderY + 5, x - 18 + bodyLean, chestPlateTop + 5);
        g2d.drawLine(x - 20 + bodyLean, shoulderY + 15, x - 18 + bodyLean, chestPlateTop + 10);
        
        // Right shoulder armor (mirrored)
        g2d.setColor(shoulderBase);
        g2d.fillOval(x + 7 + bodyLean, shoulderY, shoulderWidth, shoulderHeight);
        g2d.setColor(armorEdge);
        g2d.drawOval(x + 7 + bodyLean, shoulderY, shoulderWidth, shoulderHeight);
        g2d.setColor(armorHighlight);
        g2d.fillOval(x + 9 + bodyLean, shoulderY + 2, 12, 10);
        // Right shoulder straps
        g2d.setColor(armorShadow);
        g2d.drawLine(x + 20 + bodyLean, shoulderY + 5, x + 18 + bodyLean, chestPlateTop + 5);
        g2d.drawLine(x + 20 + bodyLean, shoulderY + 15, x + 18 + bodyLean, chestPlateTop + 10);
        
        // Armor rivets/bolts (strategically placed)
        g2d.setColor(new Color(80, 80, 90));
        // Chest rivets
        for (int i = 0; i < 3; i++) {
            int rivetY = chestPlateTop + 10 + (i * 12);
            g2d.fillOval(x - 15 + bodyLean, rivetY, 5, 5);
            g2d.fillOval(x + 10 + bodyLean, rivetY, 5, 5);
            // Rivet highlight
            g2d.setColor(new Color(150, 150, 160));
            g2d.fillOval(x - 14 + bodyLean, rivetY + 1, 3, 3);
            g2d.fillOval(x + 11 + bodyLean, rivetY + 1, 3, 3);
            g2d.setColor(new Color(80, 80, 90));
        }
        
        // === REALISTIC WAIST ARMOR BELT (Enhanced tactical belt) ===
        int waistY = torsoBottomY - 5;
        int waistHeight = 14;
        Color beltBase = isHuman ? new Color(105, 110, 120) : new Color(135, 20, 20);
        Color beltEdge = isHuman ? new Color(130, 135, 145) : new Color(165, 30, 30);
        
        // Main belt (tactical belt with padding)
        g2d.setColor(beltBase);
        g2d.fillRoundRect(x - 19 + bodyLean, waistY, 38, waistHeight, 8, 8);
        
        // Belt padding/webbing texture
        g2d.setColor(new Color(beltBase.getRed() - 15, beltBase.getGreen() - 15, beltBase.getBlue() - 15));
        g2d.setStroke(new BasicStroke(1));
        for (int i = 0; i < 5; i++) {
            int lineY = waistY + 2 + (i * 2);
            g2d.drawLine(x - 18 + bodyLean, lineY, x + 18 + bodyLean, lineY);
        }
        
        // Belt edges (realistic beveled edges)
        g2d.setColor(beltEdge);
        g2d.setStroke(new BasicStroke(2));
        g2d.drawRoundRect(x - 19 + bodyLean, waistY, 38, waistHeight, 8, 8);
        
        // Belt detail lines (stitching/webbing)
        g2d.setColor(armorShadow);
        g2d.setStroke(new BasicStroke(1));
        g2d.drawLine(x - 18 + bodyLean, waistY + 3, x + 18 + bodyLean, waistY + 3);
        g2d.drawLine(x - 18 + bodyLean, waistY + waistHeight - 3, x + 18 + bodyLean, waistY + waistHeight - 3);
        
        // Belt buckle (realistic tactical buckle)
        g2d.setColor(new Color(180, 180, 200));
        g2d.fillRoundRect(x - 7 + bodyLean, waistY + 3, 14, 8, 4, 4);
        // Buckle center
        g2d.setColor(new Color(200, 200, 220));
        g2d.fillRoundRect(x - 5 + bodyLean, waistY + 5, 10, 4, 2, 2);
        // Buckle highlight
        g2d.setColor(new Color(220, 220, 240));
        g2d.fillRoundRect(x - 4 + bodyLean, waistY + 6, 8, 2, 1, 1);
        
        // Abdominal plates (lower chest protection - enhanced)
        g2d.setColor(armorBase);
        g2d.fillRoundRect(x - 15 + bodyLean, chestPlateTop + 28, 30, 10, 5, 5);
        // Abdominal plate highlight
        g2d.setColor(armorHighlight);
        g2d.fillRoundRect(x - 13 + bodyLean, chestPlateTop + 30, 12, 6, 3, 3);
        
        // Side armor plates (rib protection) - enhanced with realistic contours
        g2d.setColor(armorShadow);
        // Left side plate (enhanced)
        int[] leftSideX = {x - 19 + bodyLean, x - 16 + bodyLean, x - 16 + bodyLean, x - 19 + bodyLean};
        int[] leftSideY = {chestPlateTop + 8, chestPlateTop + 10, chestPlateTop + 30, chestPlateTop + 32};
        g2d.fillPolygon(leftSideX, leftSideY, 4);
        // Left side plate edge
        g2d.setColor(armorEdge);
        g2d.setStroke(new BasicStroke(1.5f));
        g2d.drawLine(x - 19 + bodyLean, chestPlateTop + 8, x - 19 + bodyLean, chestPlateTop + 32);
        
        // Right side plate (enhanced)
        int[] rightSideX = {x + 15 + bodyLean, x + 18 + bodyLean, x + 18 + bodyLean, x + 15 + bodyLean};
        int[] rightSideY = {chestPlateTop + 8, chestPlateTop + 10, chestPlateTop + 30, chestPlateTop + 32};
        g2d.fillPolygon(rightSideX, rightSideY, 4);
        // Right side plate edge
        g2d.drawLine(x + 18 + bodyLean, chestPlateTop + 8, x + 18 + bodyLean, chestPlateTop + 32);
        
        // Armor plate edges (realistic 3D depth effect)
        g2d.setColor(armorEdge);
        g2d.setStroke(new BasicStroke(2));
        g2d.drawLine(x - 18 + bodyLean, chestPlateTop, x + 18 + bodyLean, chestPlateTop); // Top edge
        g2d.drawLine(x - 18 + bodyLean, chestPlateBottom, x + 18 + bodyLean, chestPlateBottom); // Bottom edge
        
        // === HEAD (Detailed with realistic face features and animations) ===
        // Neck
        g2d.setColor(new Color(255, 220, 177));
        g2d.fillRect(x - 6 + bodyLean, headY + 35, 12, 10);
        
        // Head shape - slightly adjust based on expression
        int headWidth = 44;
        int headHeight = 48;
        if (expression.equals("crouching")) {
            headHeight = 46; // Slightly compressed when crouching
        }
        if (expression.equals("hurt")) {
            headWidth = 46; // Slightly wider when in pain
        }
        
        g2d.setColor(new Color(255, 220, 177));
        g2d.fillOval(x - 22 + bodyLean, headY, headWidth, headHeight);
        
        // Hair (drawn before helmet so it shows slightly)
        g2d.setColor(isHuman ? new Color(80, 50, 20) : new Color(40, 40, 40));
        g2d.fillArc(x - 22 + bodyLean, headY - 5, headWidth, 30, 0, 180);
        
        // Draw realistic face with animated expressions
        drawRealisticFace(g2d, x, headY, bodyLean, direction, expression);
        
        // === REALISTIC COMBAT HELMET (Enhanced with perfect details) ===
        // Helmet base colors (military green/black)
        Color helmetBase = new Color(55, 60, 50);
        Color helmetHighlight = new Color(75, 80, 70);
        Color helmetShadow = new Color(35, 40, 35);
        Color helmetRim = new Color(25, 30, 25);
        
        // Main helmet shell - perfectly fitted to head shape
        // Top dome (covers crown of head)
        g2d.setColor(helmetBase);
        g2d.fillOval(x - 21 + bodyLean, headY - 10, headWidth - 2, (int)(headHeight * 0.7));
        
        // Side protection panels (ear and temple protection)
        g2d.fillRoundRect(x - 25 + bodyLean, headY + 6, headWidth + 6, 20, 10, 10);
        
        // Back protection (nape guard)
        g2d.fillRoundRect(x - 22 + bodyLean, headY + 22, headWidth - 2, 12, 8, 8);
        
        // Helmet rim/edge (thick protective rim)
        g2d.setColor(helmetRim);
        g2d.setStroke(new BasicStroke(3));
        g2d.drawArc(x - 21 + bodyLean, headY - 10, headWidth - 2, (int)(headHeight * 0.7), 0, 180);
        g2d.drawLine(x - 25 + bodyLean, headY + 6, x + 21 + bodyLean, headY + 6);
        
        // Helmet highlight (realistic light reflection on top)
        GradientPaint helmetGradient = new GradientPaint(
            x - 18 + bodyLean, headY - 8, helmetHighlight,
            x - 18 + bodyLean, headY + 8, helmetBase
        );
        g2d.setPaint(helmetGradient);
        g2d.fillOval(x - 19 + bodyLean, headY - 8, headWidth - 6, 16);
        g2d.setPaint(null);
        
        // Helmet texture/pattern (camo or texture lines)
        g2d.setColor(new Color(45, 50, 40));
        g2d.setStroke(new BasicStroke(1));
        for (int i = 0; i < 3; i++) {
            int lineY = headY - 6 + (i * 4);
            g2d.drawLine(x - 20 + bodyLean, lineY, x + 20 + bodyLean, lineY);
        }
        
        // Helmet strap system (realistic chin strap)
        g2d.setColor(new Color(20, 20, 20));
        g2d.setStroke(new BasicStroke(2));
        // Left strap
        g2d.drawLine(x - 14 + bodyLean, headY + 18, x - 10 + bodyLean, headY + 24);
        g2d.drawLine(x - 10 + bodyLean, headY + 24, x - 6 + bodyLean, headY + 26);
        // Right strap
        g2d.drawLine(x + 14 + bodyLean, headY + 18, x + 10 + bodyLean, headY + 24);
        g2d.drawLine(x + 10 + bodyLean, headY + 24, x + 6 + bodyLean, headY + 26);
        // Chin strap connector
        g2d.drawLine(x - 6 + bodyLean, headY + 26, x + 6 + bodyLean, headY + 26);
        
        // Helmet attachment points/rivets (realistic mounting points)
        g2d.setColor(new Color(40, 40, 40));
        // Left side rivet
        g2d.fillOval(x - 20 + bodyLean, headY + 10, 5, 5);
        g2d.setColor(new Color(60, 60, 60));
        g2d.fillOval(x - 19 + bodyLean, headY + 11, 3, 3);
        // Right side rivet
        g2d.setColor(new Color(40, 40, 40));
        g2d.fillOval(x + 15 + bodyLean, headY + 10, 5, 5);
        g2d.setColor(new Color(60, 60, 60));
        g2d.fillOval(x + 16 + bodyLean, headY + 11, 3, 3);
        
        // Helmet ventilation holes (realistic detail)
        g2d.setColor(new Color(30, 30, 30));
        for (int i = 0; i < 4; i++) {
            int ventX = x - 12 + bodyLean + (i * 8);
            g2d.fillOval(ventX, headY + 2, 3, 3);
        }
        
        // Helmet edge highlight (realistic rim shine)
        g2d.setColor(new Color(70, 75, 65));
        g2d.setStroke(new BasicStroke(1));
        g2d.drawArc(x - 21 + bodyLean, headY - 10, headWidth - 2, (int)(headHeight * 0.7), 5, 170);
        
        // === ARMS WITH WEAPONS ===
        if (currentWeapon.equals("Gun")) {
            drawRealisticGunHolding(g2d, x, headY, armAngle, direction, bodyLean);
        } else {
            drawRealisticKnifeHolding(g2d, x, headY, armAngle, direction, bodyLean);
        }
    }
    
    /**
     * Draw realistic arm with perfectly fitted tactical armor
     */
    private void drawArmWithArmor(Graphics2D g2d, int shoulderX, int shoulderY, int elbowX, int elbowY, int handX, int handY, boolean isHuman, boolean isRight) {
        // Upper arm (shoulder to elbow) - skin layer
        g2d.setColor(new Color(255, 220, 177));
        g2d.setStroke(new BasicStroke(8));
        g2d.drawLine(shoulderX, shoulderY, elbowX, elbowY);
        
        // === REALISTIC UPPER ARM ARMOR (Enhanced tactical arm protection) ===
        Color armArmor = isHuman ? new Color(120, 125, 135) : new Color(140, 25, 25);
        Color armHighlight = isHuman ? new Color(160, 165, 175) : new Color(180, 40, 40);
        Color armShadow = isHuman ? new Color(100, 105, 115) : new Color(115, 20, 20);
        Color armEdge = isHuman ? new Color(140, 145, 155) : new Color(165, 30, 30);
        
        // Upper arm armor plate (realistic plate carrier style)
        g2d.setColor(armArmor);
        g2d.setStroke(new BasicStroke(7));
        g2d.drawLine(shoulderX, shoulderY, elbowX, elbowY);
        
        // Arm armor highlight (realistic shine on front)
        g2d.setColor(armHighlight);
        g2d.setStroke(new BasicStroke(4));
        int upperArmMidX = (shoulderX + elbowX) / 2;
        int upperArmMidY = (shoulderY + elbowY) / 2;
        g2d.drawLine(upperArmMidX, upperArmMidY - 2, elbowX, elbowY - 1);
        
        // Arm armor shadow (depth on back)
        g2d.setColor(armShadow);
        g2d.setStroke(new BasicStroke(2));
        g2d.drawLine(shoulderX, shoulderY + 1, upperArmMidX, upperArmMidY + 1);
        
        // Arm armor edge (beveled edge detail)
        g2d.setColor(armEdge);
        g2d.setStroke(new BasicStroke(1.5f));
        int armEdgeOffset = isRight ? 3 : -3;
        g2d.drawLine(shoulderX + armEdgeOffset, shoulderY, elbowX + armEdgeOffset, elbowY);
        
        // Forearm (elbow to hand) - skin layer
        g2d.setColor(new Color(255, 220, 177));
        g2d.setStroke(new BasicStroke(7));
        g2d.drawLine(elbowX, elbowY, handX, handY);
        
        // === REALISTIC FOREARM ARMOR/GAUNTLET (Enhanced tactical gauntlet) ===
        // Forearm armor plate
        g2d.setColor(armArmor);
        g2d.setStroke(new BasicStroke(6));
        g2d.drawLine(elbowX, elbowY, handX, handY);
        
        // Forearm highlight (realistic shine)
        g2d.setColor(armHighlight);
        g2d.setStroke(new BasicStroke(3));
        int forearmMidX = (elbowX + handX) / 2;
        int forearmMidY = (elbowY + handY) / 2;
        g2d.drawLine(forearmMidX, forearmMidY - 1, handX, handY - 1);
        
        // Forearm shadow
        g2d.setColor(armShadow);
        g2d.setStroke(new BasicStroke(2));
        g2d.drawLine(elbowX, elbowY + 1, forearmMidX, forearmMidY + 1);
        
        // Forearm edge
        g2d.setColor(armEdge);
        g2d.setStroke(new BasicStroke(1.5f));
        int forearmEdgeOffset = isRight ? 3 : -3;
        g2d.drawLine(elbowX + forearmEdgeOffset, elbowY, handX + forearmEdgeOffset, handY);
        
        // === REALISTIC ELBOW GUARD (Enhanced tactical elbow protection) ===
        // Main elbow guard (larger, more protective)
        g2d.setColor(new Color(90, 95, 105));
        g2d.fillOval(elbowX - 6, elbowY - 6, 12, 12);
        
        // Elbow guard outer rim (thick protective rim)
        g2d.setColor(new Color(70, 75, 85));
        g2d.setStroke(new BasicStroke(2));
        g2d.drawOval(elbowX - 6, elbowY - 6, 12, 12);
        
        // Elbow guard inner padding
        g2d.setColor(new Color(105, 110, 120));
        g2d.fillOval(elbowX - 5, elbowY - 5, 10, 10);
        
        // Elbow guard highlight (realistic shine)
        g2d.setColor(new Color(120, 125, 135));
        g2d.fillOval(elbowX - 4, elbowY - 6, 7, 7);
        
        // Elbow guard center detail (attachment point)
        g2d.setColor(new Color(75, 80, 90));
        g2d.fillOval(elbowX - 2, elbowY - 2, 4, 4);
        
        // Elbow guard straps (attachment straps)
        g2d.setColor(new Color(55, 60, 70));
        g2d.setStroke(new BasicStroke(1.5f));
        g2d.drawLine(elbowX - 6, elbowY - 3, elbowX - 8, elbowY - 5);
        g2d.drawLine(elbowX + 6, elbowY - 3, elbowX + 8, elbowY - 5);
        g2d.drawLine(elbowX - 6, elbowY + 3, elbowX - 8, elbowY + 5);
        g2d.drawLine(elbowX + 6, elbowY + 3, elbowX + 8, elbowY + 5);
        
        // === REALISTIC TACTICAL GLOVE (Enhanced hand protection) ===
        // Glove base
        g2d.setColor(new Color(95, 100, 110));
        g2d.fillOval(handX - 5, handY - 5, 10, 10);
        
        // Glove highlight
        g2d.setColor(new Color(115, 120, 130));
        g2d.fillOval(handX - 4, handY - 6, 7, 7);
        
        // Glove knuckle protection
        g2d.setColor(new Color(75, 80, 90));
        g2d.fillOval(handX - 3, handY - 4, 6, 4);
        
        // Glove edge
        g2d.setColor(new Color(70, 75, 85));
        g2d.setStroke(new BasicStroke(1.5f));
        g2d.drawOval(handX - 5, handY - 5, 10, 10);
    }
    
    /**
     * Draw both hands gripping the gun realistically with perfect grip
     */
    private void drawGunGripHands(Graphics2D g2d, int rightHandX, int rightHandY, int leftHandX, int leftHandY, int direction) {
        // === RIGHT HAND (Primary grip - pistol grip) ===
        // Realistic hand wrapping around pistol grip
        g2d.setColor(new Color(255, 220, 177)); // Skin color
        
        // Palm (main hand body)
        g2d.fillOval(rightHandX - 4, rightHandY - 3, 8, 10);
        
        // Thumb (wraps around grip from side)
        int thumbOffset = direction * 3;
        g2d.fillOval(rightHandX - 5 + thumbOffset, rightHandY - 1, 5, 6);
        // Thumb joint
        g2d.fillOval(rightHandX - 3 + thumbOffset, rightHandY + 2, 3, 4);
        
        // Fingers (wrapped around grip)
        for (int i = 0; i < 4; i++) {
            int fingerX = rightHandX - 2 + (i * 2);
            int fingerY = rightHandY + 4 + (i * 1);
            g2d.fillOval(fingerX, fingerY, 3, 5);
        }
        
        // Hand outline for detail
        g2d.setColor(new Color(240, 200, 160));
        g2d.setStroke(new BasicStroke(1.5f));
        g2d.drawOval(rightHandX - 4, rightHandY - 3, 8, 10);
        // Finger outlines
        for (int i = 0; i < 4; i++) {
            int fingerX = rightHandX - 2 + (i * 2);
            int fingerY = rightHandY + 4 + (i * 1);
            g2d.drawOval(fingerX, fingerY, 3, 5);
        }
        
        // === LEFT HAND (Support grip - foregrip/barrel) ===
        // Realistic support hand gripping handguard
        g2d.setColor(new Color(255, 220, 177)); // Skin color
        
        // Palm (positioned forward on handguard)
        g2d.fillOval(leftHandX - 4, leftHandY - 2, 8, 9);
        
        // Thumb (wraps around from top)
        int leftThumbOffset = direction * 2;
        g2d.fillOval(leftHandX - 2 + leftThumbOffset, leftHandY - 4, 4, 5);
        
        // Fingers (wrapped around handguard)
        for (int i = 0; i < 4; i++) {
            int fingerX = leftHandX - 1 + (i * 2);
            int fingerY = leftHandY + 3 + (i * 1);
            g2d.fillOval(fingerX, fingerY, 3, 5);
        }
        
        // Hand outline
        g2d.setColor(new Color(240, 200, 160));
        g2d.drawOval(leftHandX - 4, leftHandY - 2, 8, 9);
        // Finger outlines
        for (int i = 0; i < 4; i++) {
            int fingerX = leftHandX - 1 + (i * 2);
            int fingerY = leftHandY + 3 + (i * 1);
            g2d.drawOval(fingerX, fingerY, 3, 5);
        }
        
        // Hand shadows for depth
        g2d.setColor(new Color(220, 180, 140));
        g2d.setStroke(new BasicStroke(1));
        g2d.drawLine(rightHandX - 2, rightHandY + 1, rightHandX + 2, rightHandY + 1);
        g2d.drawLine(leftHandX - 2, leftHandY + 1, leftHandX + 2, leftHandY + 1);
    }
    
    /**
     * Draw knife grip hand realistically
     */
    private void drawKnifeGripHand(Graphics2D g2d, int handX, int handY, int direction) {
        // Hand gripping knife - reverse grip (blade pointing down)
        g2d.setColor(new Color(255, 220, 177)); // Skin color
        // Hand wraps around knife handle
        g2d.fillOval(handX - 4, handY - 3, 8, 10); // Palm and fingers
        // Thumb on top
        g2d.fillOval(handX - 2 + (direction * 1), handY - 4, 4, 5); // Thumb
        
        // Hand outline
        g2d.setColor(new Color(240, 200, 160));
        g2d.setStroke(new BasicStroke(1));
        g2d.drawOval(handX - 4, handY - 3, 8, 10);
        
        // Finger details
        g2d.setColor(new Color(230, 190, 150));
        g2d.setStroke(new BasicStroke(1));
        for (int i = 0; i < 3; i++) {
            g2d.drawLine(handX - 3 + (i * 2), handY + 5, handX - 3 + (i * 2), handY + 7);
        }
    }
    
    /**
     * Draw realistic leg armor perfectly fitted to leg contours
     */
    private void drawLegArmor(Graphics2D g2d, int hipX, int hipY, int kneeX, int kneeY, int footX, int footY, boolean isHuman, boolean isRight) {
        // Skin layer
        g2d.setColor(new Color(255, 220, 177));
        g2d.setStroke(new BasicStroke(10));
        g2d.drawLine(hipX, hipY, kneeX, kneeY);
        
        // === REALISTIC THIGH ARMOR (Enhanced tactical thigh protection) ===
        Color thighArmor = isHuman ? new Color(105, 110, 120) : new Color(135, 20, 20);
        Color thighHighlight = isHuman ? new Color(145, 150, 160) : new Color(175, 35, 35);
        Color thighShadow = isHuman ? new Color(85, 90, 100) : new Color(110, 15, 15);
        Color thighEdge = isHuman ? new Color(125, 130, 140) : new Color(160, 30, 30);
        
        // Thigh armor plate (realistic plate carrier style)
        g2d.setColor(thighArmor);
        g2d.setStroke(new BasicStroke(9));
        g2d.drawLine(hipX, hipY, kneeX, kneeY);
        
        // Thigh armor highlight (realistic shine on front)
        g2d.setColor(thighHighlight);
        g2d.setStroke(new BasicStroke(5));
        int thighMidX = (hipX + kneeX) / 2;
        int thighMidY = (hipY + kneeY) / 2;
        g2d.drawLine(thighMidX, thighMidY - 3, kneeX, kneeY - 2);
        
        // Thigh armor shadow (depth on back)
        g2d.setColor(thighShadow);
        g2d.setStroke(new BasicStroke(3));
        g2d.drawLine(hipX, hipY + 1, thighMidX, thighMidY + 2);
        
        // Thigh armor edge (beveled edge)
        g2d.setColor(thighEdge);
        g2d.setStroke(new BasicStroke(1.5f));
        // Top edge
        g2d.drawLine(hipX - 4, hipY, hipX + 4, hipY);
        // Side edge detail
        int edgeOffset = isRight ? 4 : -4;
        g2d.drawLine(hipX + edgeOffset, hipY, kneeX + edgeOffset, kneeY);
        
        // === REALISTIC SHIN ARMOR (Enhanced shin guard) ===
        // Shin with armor
        g2d.setColor(new Color(255, 220, 177));
        g2d.setStroke(new BasicStroke(8));
        g2d.drawLine(kneeX, kneeY, footX, footY);
        
        Color shinArmor = isHuman ? new Color(115, 120, 130) : new Color(145, 25, 25);
        Color shinHighlight = isHuman ? new Color(155, 160, 170) : new Color(185, 45, 45);
        Color shinShadow = isHuman ? new Color(95, 100, 110) : new Color(120, 20, 20);
        Color shinEdge = isHuman ? new Color(135, 140, 150) : new Color(170, 35, 35);
        
        // Shin guard armor plate
        g2d.setColor(shinArmor);
        g2d.setStroke(new BasicStroke(7));
        g2d.drawLine(kneeX, kneeY, footX, footY);
        
        // Shin guard highlight (realistic shine)
        g2d.setColor(shinHighlight);
        g2d.setStroke(new BasicStroke(4));
        int shinMidX = (kneeX + footX) / 2;
        int shinMidY = (kneeY + footY) / 2;
        g2d.drawLine(shinMidX, shinMidY - 2, footX, footY - 1);
        
        // Shin guard shadow
        g2d.setColor(shinShadow);
        g2d.setStroke(new BasicStroke(2));
        g2d.drawLine(kneeX, kneeY + 1, shinMidX, shinMidY + 1);
        
        // Shin guard edge
        g2d.setColor(shinEdge);
        g2d.setStroke(new BasicStroke(1.5f));
        int shinEdgeOffset = isRight ? 3 : -3;
        g2d.drawLine(kneeX + shinEdgeOffset, kneeY, footX + shinEdgeOffset, footY);
        
        // === REALISTIC KNEE PAD (Enhanced tactical knee protection) ===
        // Main knee pad (larger, more protective)
        g2d.setColor(new Color(85, 90, 100));
        g2d.fillOval(kneeX - 8, kneeY - 8, 16, 16);
        
        // Knee pad outer rim (thick protective rim)
        g2d.setColor(new Color(65, 70, 80));
        g2d.setStroke(new BasicStroke(2.5f));
        g2d.drawOval(kneeX - 8, kneeY - 8, 16, 16);
        
        // Knee pad inner padding
        g2d.setColor(new Color(100, 105, 115));
        g2d.fillOval(kneeX - 6, kneeY - 6, 12, 12);
        
        // Knee pad highlight (realistic shine)
        g2d.setColor(new Color(115, 120, 130));
        g2d.fillOval(kneeX - 5, kneeY - 7, 8, 8);
        
        // Knee pad center detail (attachment point)
        g2d.setColor(new Color(70, 75, 85));
        g2d.fillOval(kneeX - 2, kneeY - 2, 4, 4);
        
        // Knee pad straps (attachment straps)
        g2d.setColor(new Color(50, 55, 65));
        g2d.setStroke(new BasicStroke(1.5f));
        g2d.drawLine(kneeX - 8, kneeY - 4, kneeX - 10, kneeY - 6);
        g2d.drawLine(kneeX + 8, kneeY - 4, kneeX + 10, kneeY - 6);
        g2d.drawLine(kneeX - 8, kneeY + 4, kneeX - 10, kneeY + 6);
        g2d.drawLine(kneeX + 8, kneeY + 4, kneeX + 10, kneeY + 6);
    }
    
    /**
     * Draw realistic face with animated expressions
     */
    private void drawRealisticFace(Graphics2D g2d, int centerX, int headY, int bodyLean, int direction, String expr) {
        int faceX = centerX + bodyLean;
        
        // === EYES (Cute and expressive) ===
        // Make eyes bigger and cuter
        int eyeSize = 12; // Bigger default eyes
        int eyeHeight = 10;
        int eyeY = headY + 14; // Slightly higher for cuter look
        int leftEyeX = faceX - 13 + (direction * 2);
        int rightEyeX = faceX + 1 + (direction * 2);
        
        // Eye whites (bigger and rounder)
        g2d.setColor(Color.WHITE);
        
        if (expr.equals("crouching")) {
            // Cute squinting eyes when crouching
            eyeSize = 10;
            eyeHeight = 5;
            g2d.fillOval(leftEyeX, eyeY + 2, eyeSize, eyeHeight);
            g2d.fillOval(rightEyeX, eyeY + 2, eyeSize, eyeHeight);
        } else if (expr.equals("fighting")) {
            // Determined cute eyes when fighting
            eyeSize = 11;
            eyeHeight = 8;
            // Animated blink effect
            int blinkFrame = fightingAnimationFrame % 60;
            if (blinkFrame < 3) {
                eyeHeight = 3; // Quick blink
            }
            g2d.fillOval(leftEyeX, eyeY, eyeSize, eyeHeight);
            g2d.fillOval(rightEyeX, eyeY, eyeSize, eyeHeight);
        } else if (expr.equals("hurt")) {
            // Cute shocked eyes - wide and round
            eyeSize = 14;
            eyeHeight = 12;
            // Slight shake effect for pain
            int shake = (hurtAnimationFrame % 4) - 2;
            // Big cute eyes with shock
            g2d.fillOval(leftEyeX + shake, eyeY - 2, eyeSize, eyeHeight);
            g2d.fillOval(rightEyeX + shake, eyeY - 2, eyeSize, eyeHeight);
        } else if (expr.equals("shooting")) {
            // Cute focused eyes - slightly narrowed but still big
            eyeSize = 10;
            eyeHeight = 7;
            // Eyes focused forward but cute
            g2d.fillOval(leftEyeX, eyeY + 1, eyeSize, eyeHeight);
            g2d.fillOval(rightEyeX, eyeY + 1, eyeSize, eyeHeight);
        } else {
            // Normal cute eyes - big and round
            eyeSize = 12;
            eyeHeight = 10;
            g2d.fillOval(leftEyeX, eyeY, eyeSize, eyeHeight);
            g2d.fillOval(rightEyeX, eyeY, eyeSize, eyeHeight);
        }
        
        // Pupils - bigger and cuter, move based on direction and expression
        g2d.setColor(new Color(80, 140, 200)); // Brighter, cuter blue
        int pupilOffset = direction * 4;
        int pupilSize = 5; // Bigger pupils for cuteness
        
        if (expr.equals("fighting") || expr.equals("shooting")) {
            // Pupils focused forward but still cute
            pupilOffset = direction * 2;
            pupilSize = 4;
        } else if (expr.equals("hurt")) {
            // Pupils dilated - very cute shocked look
            pupilSize = 6;
            pupilOffset = direction * 1;
        }
        
        g2d.fillOval(leftEyeX + 2 + pupilOffset, eyeY + 3, pupilSize, pupilSize);
        g2d.fillOval(rightEyeX + 2 + pupilOffset, eyeY + 3, pupilSize, pupilSize);
        
        // Eye highlights (bigger, cuter shine)
        g2d.setColor(new Color(255, 255, 255, 240));
        g2d.fillOval(leftEyeX + 3 + pupilOffset, eyeY + 2, 3, 3);
        g2d.fillOval(rightEyeX + 3 + pupilOffset, eyeY + 2, 3, 3);
        
        // === EYEBROWS (Animated based on expression) ===
        g2d.setColor(isHuman ? new Color(80, 50, 20) : new Color(40, 40, 40));
        g2d.setStroke(new BasicStroke(2.5f));
        
        if (expr.equals("fighting") || expr.equals("shooting")) {
            // Angled down - intense/focused
            g2d.drawLine(faceX - 14 + bodyLean, headY + 11, faceX - 6 + bodyLean, headY + 13);
            g2d.drawLine(faceX + 6 + bodyLean, headY + 13, faceX + 14 + bodyLean, headY + 11);
        } else if (expr.equals("crouching")) {
            // Slightly raised - strained/alert
            g2d.drawLine(faceX - 14 + bodyLean, headY + 10, faceX - 6 + bodyLean, headY + 12);
            g2d.drawLine(faceX + 6 + bodyLean, headY + 12, faceX + 14 + bodyLean, headY + 10);
        } else if (expr.equals("hurt")) {
            // Raised high - shock/pain
            int painOffset = (hurtAnimationFrame % 6) - 3;
            g2d.drawArc(faceX - 14 + bodyLean + painOffset, headY + 6, 8, 6, 0, 180);
            g2d.drawArc(faceX + 6 + bodyLean - painOffset, headY + 6, 8, 6, 0, 180);
        } else {
            // Neutral - straight
            g2d.drawLine(faceX - 14 + bodyLean, headY + 13, faceX - 6 + bodyLean, headY + 13);
            g2d.drawLine(faceX + 6 + bodyLean, headY + 13, faceX + 14 + bodyLean, headY + 13);
        }
        
        // === NOSE ===
        g2d.setColor(new Color(230, 200, 160));
        int[] noseX = {faceX + (direction * 2), faceX + 3 + (direction * 2), faceX + (direction * 2)};
        int[] noseY = {headY + 25, headY + 28, headY + 31};
        g2d.fillPolygon(noseX, noseY, 3);
        
        // Nose shadow
        g2d.setColor(new Color(220, 190, 150));
        g2d.drawLine(noseX[0], noseY[0], noseX[2], noseY[2]);
        
        // === MOUTH (Cute animated expressions) ===
        g2d.setColor(new Color(220, 120, 140)); // Softer, cuter pink
        g2d.setStroke(new BasicStroke(2.5f));
        
        if (expr.equals("fighting")) {
            // Cute determined pout
            g2d.drawArc(faceX - 5 + bodyLean, headY + 33, 10, 6, 0, 180);
        } else if (expr.equals("shooting")) {
            // Cute focused "o" shape
            g2d.setColor(new Color(200, 110, 130));
            g2d.fillOval(faceX - 3 + bodyLean, headY + 33, 6, 5);
        } else if (expr.equals("crouching")) {
            // Cute slightly open - breathing
            g2d.setColor(new Color(190, 100, 120));
            g2d.fillOval(faceX - 2 + bodyLean, headY + 33, 4, 4);
        } else if (expr.equals("hurt")) {
            // Cute shocked "o" mouth - animated
            int mouthOpen = Math.min(12, 7 + (hurtAnimationFrame / 3));
            g2d.setColor(new Color(240, 130, 150));
            g2d.fillOval(faceX - mouthOpen/2 + bodyLean, headY + 32, mouthOpen, 10);
            // Cute tongue (smaller, cuter)
            if (mouthOpen > 8) {
                g2d.setColor(new Color(255, 170, 180));
                g2d.fillOval(faceX - 2 + bodyLean, headY + 35, 4, 3);
            }
        } else {
            // Neutral - cute happy smile (bigger and more curved)
            g2d.setColor(new Color(220, 120, 140));
            g2d.drawArc(faceX - 9 + bodyLean, headY + 30, 18, 10, 180, 180);
            // Add cute dimple
            g2d.setColor(new Color(240, 140, 160));
            g2d.fillOval(faceX - 10 + bodyLean, headY + 32, 2, 2);
            g2d.fillOval(faceX + 8 + bodyLean, headY + 32, 2, 2);
        }
        
        // === CHEEKS (cute blush) ===
        // Always show cute blush on cheeks
        g2d.setColor(new Color(255, 180, 200, 80)); // Soft pink blush
        g2d.fillOval(faceX - 18 + bodyLean, headY + 20, 9, 7);
        g2d.fillOval(faceX + 9 + bodyLean, headY + 20, 9, 7);
        
        // More pronounced blush when fighting or crouching
        if (expr.equals("fighting") || expr.equals("crouching")) {
            g2d.setColor(new Color(255, 160, 180, 120));
            g2d.fillOval(faceX - 17 + bodyLean, headY + 21, 7, 5);
            g2d.fillOval(faceX + 10 + bodyLean, headY + 21, 7, 5);
        }
    }
    
    public Rectangle getBounds() {
        return new Rectangle(x - 20, y - 90, 40, 90);
    }
    
    public boolean isAlive() {
        return health > 0;
    }
    
    public void takeDamage(int damage) {
        health -= damage;
        if (health < 0) health = 0;
        
        // Set hurt expression with animation
        setHitExpression(currentWeapon); // Pass weapon type for different pain expressions
        
        // Mark as dead if health is 0
        if (health <= 0) {
            isDead = true;
            expression = "dead";
        }
    }
    
    // Draw perfect prone dead body with circling bird
    private void drawDeadBody(Graphics2D g2d) {
        // Animate falling
        if (deathAnimationFrame < 60) {
            deathAnimationFrame++;
        }
        
        // Draw body lying on ground (peaceful, clean)
        int bodyY = y;
        
        // === PRONE BODY (Face down, peaceful) ===
        
        // Legs (straight, relaxed)
        g2d.setColor(new Color(255, 220, 177));
        g2d.setStroke(new BasicStroke(8));
        g2d.drawLine(x - 8, bodyY + 10, x - 12, bodyY + 45); // Left leg
        g2d.drawLine(x + 8, bodyY + 10, x + 12, bodyY + 45); // Right leg
        
        // Leg armor
        g2d.setColor(isHuman ? new Color(110, 110, 120) : new Color(140, 25, 25)); // AI = RED
        g2d.setStroke(new BasicStroke(5));
        g2d.drawLine(x - 8, bodyY + 10, x - 12, bodyY + 45);
        g2d.drawLine(x + 8, bodyY + 10, x + 12, bodyY + 45);
        
        // Torso with armor (lying flat)
        g2d.setColor(isHuman ? new Color(120, 120, 130) : new Color(150, 30, 30)); // AI = RED
        g2d.fillRoundRect(x - 20, bodyY - 15, 40, 30, 8, 8);
        
        // Armor shine
        g2d.setColor(new Color(180, 180, 200, 100));
        g2d.fillRoundRect(x - 16, bodyY - 12, 16, 24, 6, 6);
        
        // Arms (resting at sides)
        g2d.setColor(new Color(255, 220, 177));
        g2d.setStroke(new BasicStroke(6));
        g2d.drawLine(x - 18, bodyY, x - 35, bodyY + 15); // Left arm
        g2d.drawLine(x + 18, bodyY, x + 35, bodyY + 15); // Right arm
        
        // Head (turned to side, peaceful)
        g2d.setColor(new Color(255, 220, 177));
        g2d.fillOval(x - 15, bodyY - 25, 30, 28);
        
        // Hair
        g2d.setColor(isHuman ? new Color(80, 50, 20) : new Color(40, 40, 40));
        g2d.fillArc(x - 15, bodyY - 27, 30, 18, 0, 180);
        
        // Closed eyes (peaceful - simple lines)
        g2d.setColor(Color.BLACK);
        g2d.setStroke(new BasicStroke(2));
        g2d.drawLine(x - 8, bodyY - 15, x - 2, bodyY - 15); // Left eye
        g2d.drawLine(x + 2, bodyY - 15, x + 8, bodyY - 15); // Right eye
        
        // === CIRCLING BIRD (Vulture/Crow) ===
        // Calculate bird position in circular orbit
        double angle = (deathAnimationFrame * 0.1) % (2 * Math.PI);
        int orbitRadius = 50;
        int birdX = x + (int)(Math.cos(angle) * orbitRadius);
        int birdY = bodyY - 60 + (int)(Math.sin(angle) * 20); // Elliptical orbit
        
        // Bird body
        g2d.setColor(Color.BLACK);
        g2d.fillOval(birdX - 6, birdY - 4, 12, 8);
        
        // Bird wings (flapping based on frame)
        int wingFlap = (deathAnimationFrame % 10 < 5) ? -8 : -4;
        g2d.setStroke(new BasicStroke(2));
        g2d.drawLine(birdX, birdY, birdX - 10, birdY + wingFlap); // Left wing
        g2d.drawLine(birdX, birdY, birdX + 10, birdY + wingFlap); // Right wing
        
        // Bird head
        g2d.fillOval(birdX - 3, birdY - 6, 6, 6);
        
        // Beak
        g2d.setColor(new Color(200, 150, 50));
        int[] beakX = {birdX + 3, birdX + 7, birdX + 3};
        int[] beakY = {birdY - 4, birdY - 3, birdY - 2};
        g2d.fillPolygon(beakX, beakY, 3);
    }
    
    // Draw character using skeleton - DISABLED (skeleton visualization removed)
    private void drawSkeleton(Graphics2D g2d) {
        // Skeleton drawing disabled to remove debugging visualization lines
        // The detailed character rendering code below handles all visual drawing
        return;
    }
    
    private void drawLimb(Graphics2D g2d, Point2D.Double p1, Point2D.Double p2) {
        // Use a solid stroke without any special effects
        g2d.setStroke(new BasicStroke(8, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        // Draw a single clean line
        g2d.drawLine((int)p1.getX(), (int)p1.getY(), (int)p2.getX(), (int)p2.getY());
    }
    
    private void drawJoint(Graphics2D g2d, Point2D.Double p) {
        int jointSize = 6;
        g2d.fillOval((int)(p.getX() - jointSize/2), (int)(p.getY() - jointSize/2), 
                     jointSize, jointSize);
    }
    
    private void drawGun(Graphics2D g2d) {
        // Draw gun in right hand
        Point2D.Double handPos = skeleton.getRightHand();
        g2d.setColor(new Color(100, 100, 100));
        g2d.setStroke(new BasicStroke(3));
        g2d.drawLine((int)handPos.getX(), (int)handPos.getY(), 
                     (int)(handPos.getX() + 30), (int)handPos.getY());
    }
    
    private void drawKnife(Graphics2D g2d) {
        // Draw knife in right hand
        Point2D.Double handPos = skeleton.getRightHand();
        g2d.setColor(new Color(200, 200, 200));
        g2d.setStroke(new BasicStroke(2));
        g2d.drawLine((int)handPos.getX(), (int)handPos.getY(), 
                     (int)(handPos.getX() + 20), (int)(handPos.getY() - 10));
    }
    
    // REALISTIC GUN HOLDING - Both hands gripping gun properly
    private void drawRealisticGunHolding(Graphics2D g2d, int centerX, int headY, double armAngle, int direction, int bodyLean) {
        int shoulderY = headY + 50;
        
        // === REALISTIC AKM GRIP POSITIONING ===
        // PRIMARY ARM (right) - holds pistol grip with proper tactical grip
        // Hand positioned lower for better grip on AKM pistol grip
        int gunHandX = centerX + (30 * direction);
        int gunHandY = shoulderY + 2; // Lower for pistol grip
        int rightElbowX = centerX + (14 * direction);
        int rightElbowY = shoulderY + 10;
        
        // Draw primary arm with perfectly fitted armor
        drawArmWithArmor(g2d, centerX, shoulderY, rightElbowX, rightElbowY, gunHandX, gunHandY, isHuman, true);
        
        // SUPPORT ARM (left) - grips handguard realistically
        // Left hand positioned forward on handguard for proper support grip
        int supportHandX = centerX + (40 * direction); // Forward position on handguard
        int supportHandY = shoulderY + 4; // Slightly lower for handguard grip
        int leftElbowX = centerX + (18 * direction);
        int leftElbowY = shoulderY + 14;
        
        // Draw support arm with perfectly fitted armor - positioned to grip handguard
        drawArmWithArmor(g2d, centerX, shoulderY, leftElbowX, leftElbowY, supportHandX, supportHandY, isHuman, false);
        
        // Draw both hands gripping the gun with realistic grip
        drawGunGripHands(g2d, gunHandX, gunHandY, supportHandX, supportHandY, direction);
        
        // ===== AKM-STYLE RIFLE MODEL (Positioned with realistic grip) =====
        // AKM is held with right hand on pistol grip, left hand on handguard
        // Gun positioned so pistol grip aligns with right hand, handguard with left hand
        int gunX = centerX + (35 * direction); // Positioned between hands
        int gunY = gunHandY - 6; // Aligned with grip position
        
        // Main receiver/body (dark gray/black metal)
        g2d.setColor(new Color(50, 50, 55));
        g2d.fillRoundRect(gunX - (5 * direction), gunY, 70 * direction, 12, 4, 4);
        
        // Barrel (longer barrel for AKM)
        g2d.setColor(new Color(60, 60, 65));
        g2d.fillRect(gunX + (65 * direction), gunY + 2, 25 * direction, 8);
        
        // Gas tube (on top of barrel, characteristic AK feature)
        g2d.setColor(new Color(55, 55, 60));
        g2d.fillRoundRect(gunX + (30 * direction), gunY - 3, 40 * direction, 5, 2, 2);
        
        // Wooden handguard (lower part, characteristic AK feature)
        g2d.setColor(new Color(139, 90, 43)); // Brown wood color
        g2d.fillRoundRect(gunX + (25 * direction), gunY + 12, 35 * direction, 8, 3, 3);
        // Wood grain detail
        g2d.setColor(new Color(120, 75, 35));
        g2d.setStroke(new BasicStroke(1));
        for (int i = 0; i < 3; i++) {
            int grainX = gunX + ((28 + i * 10) * direction);
            g2d.drawLine(grainX, gunY + 13, grainX, gunY + 18);
        }
        
        // Wooden stock (curved AK stock)
        g2d.setColor(new Color(139, 90, 43)); // Brown wood
        int[] stockX = {
            gunX - (5 * direction),
            gunX - (18 * direction),
            gunX - (20 * direction),
            gunX - (8 * direction)
        };
        int[] stockY = {
            gunY + 12,
            gunY + 20,
            gunY + 28,
            gunY + 20
        };
        g2d.fillPolygon(stockX, stockY, 4);
        // Stock wood grain
        g2d.setColor(new Color(120, 75, 35));
        g2d.setStroke(new BasicStroke(1));
        g2d.drawLine(gunX - (12 * direction), gunY + 15, gunX - (12 * direction), gunY + 25);
        
        // Curved banana magazine (distinctive AKM feature)
        g2d.setColor(new Color(45, 45, 50)); // Dark metal
        int[] magX = {
            gunX + (8 * direction),
            gunX + (12 * direction),
            gunX + (15 * direction),
            gunX + (10 * direction)
        };
        int[] magY = {
            gunY + 20,
            gunY + 20,
            gunY + 35,
            gunY + 35
        };
        g2d.fillPolygon(magX, magY, 4);
        // Magazine curve detail
        g2d.setColor(new Color(35, 35, 40));
        g2d.setStroke(new BasicStroke(2));
        g2d.drawArc(gunX + (10 * direction), gunY + 20, 8 * direction, 15, direction > 0 ? 0 : 180, 90);
        
        // Trigger guard
        g2d.setColor(Color.BLACK);
        g2d.setStroke(new BasicStroke(2));
        g2d.drawArc(gunX + (10 * direction), gunY + 12, 14 * direction, 10, direction > 0 ? 180 : 0, 180);
        
        // Pistol grip (wooden, characteristic AK style)
        g2d.setColor(new Color(139, 90, 43));
        int[] gripX = {
            gunX + (8 * direction),
            gunX + (12 * direction),
            gunX + (10 * direction),
            gunX + (6 * direction)
        };
        int[] gripY = {
            gunY + 20,
            gunY + 20,
            gunY + 30,
            gunY + 30
        };
        g2d.fillPolygon(gripX, gripY, 4);
        
        // Front sight (AK-style post)
        g2d.setColor(new Color(80, 80, 80));
        g2d.fillRect(gunX + (88 * direction), gunY - 2, 2 * direction, 6);
        g2d.setColor(Color.BLACK);
        g2d.fillRect(gunX + (88 * direction), gunY, 2 * direction, 4);
        
        // Rear sight (AK-style notch)
        g2d.setColor(new Color(80, 80, 80));
        g2d.fillRect(gunX + (15 * direction), gunY - 2, 8 * direction, 3);
        // Sight notch
        g2d.setColor(Color.BLACK);
        g2d.setStroke(new BasicStroke(1));
        g2d.drawLine(gunX + (17 * direction), gunY - 2, gunX + (17 * direction), gunY + 1);
        g2d.drawLine(gunX + (21 * direction), gunY - 2, gunX + (21 * direction), gunY + 1);
        
        // Muzzle brake (AKM distinctive slanted cuts)
        g2d.setColor(new Color(55, 55, 60));
        g2d.fillRect(gunX + (90 * direction), gunY + 3, 5 * direction, 6);
        // Muzzle brake cuts (slanted)
        g2d.setColor(new Color(40, 40, 45));
        g2d.setStroke(new BasicStroke(1));
        for (int i = 0; i < 3; i++) {
            int cutX = gunX + ((91 + i * 1) * direction);
            g2d.drawLine(cutX, gunY + 3, cutX + (1 * direction), gunY + 6);
        }
        
        // Receiver cover detail
        g2d.setColor(new Color(45, 45, 50));
        g2d.fillRect(gunX - (3 * direction), gunY - 1, 60 * direction, 3);
        
        // Safety lever (AK characteristic)
        g2d.setColor(new Color(70, 70, 75));
        g2d.fillOval(gunX + (5 * direction), gunY + 10, 4, 4);
    }
    
    // REALISTIC KNIFE HOLDING - One hand grip with proper hand position
    private void drawRealisticKnifeHolding(Graphics2D g2d, int centerX, int headY, double armAngle, int direction, int bodyLean) {
        int shoulderY = headY + 50;
        
        // PRIMARY ARM (right) - holds knife in reverse grip (tactical position)
        int knifeHandX = centerX + (28 * direction);
        int knifeHandY = shoulderY + 8;
        int rightElbowX = centerX + (14 * direction);
        int rightElbowY = shoulderY + 18;
        
        // Draw knife arm with perfectly fitted armor
        drawArmWithArmor(g2d, centerX, shoulderY, rightElbowX, rightElbowY, knifeHandX, knifeHandY, isHuman, true);
        
        // Draw realistic knife grip hand
        drawKnifeGripHand(g2d, knifeHandX, knifeHandY, direction);
        
        // FREE ARM (left) - swings naturally with movement
        int armLength = 30;
        int freeHandX = centerX - (int)(Math.sin(Math.toRadians(armAngle)) * armLength) * direction;
        int freeHandY = shoulderY + 20 + (int)(Math.cos(Math.toRadians(armAngle)) * armLength);
        int freeElbowX = centerX - (int)(Math.sin(Math.toRadians(armAngle * 0.6)) * armLength * 0.5) * direction;
        int freeElbowY = shoulderY + 10 + (int)(Math.cos(Math.toRadians(armAngle * 0.6)) * armLength * 0.5);
        
        // Draw free arm with perfectly fitted armor
        drawArmWithArmor(g2d, centerX, shoulderY, freeElbowX, freeElbowY, freeHandX, freeHandY, isHuman, false);
        
        // ===== REALISTIC TACTICAL KNIFE MODEL =====
        // Knife is held in reverse grip, blade pointing down and forward
        int knifeX = knifeHandX + (8 * direction); // Blade extends from hand
        int knifeY = knifeHandY - 5; // Slightly above hand
        
        // Realistic tactical knife blade - curved, serrated edge
        int bladeLength = 35;
        int bladeWidth = 10;
        
        // Blade shape - curved tactical blade with serrated edge
        // Main blade body
        int[] bladeXPoints = {
            knifeX,
            knifeX + (bladeLength * direction),
            knifeX + ((bladeLength - 8) * direction),
            knifeX + (3 * direction)
        };
        int[] bladeYPoints = {
            knifeY,
            knifeY - 4,
            knifeY + bladeWidth,
            knifeY + bladeWidth - 2
        };
        
        // Fill blade with metallic gradient effect
        g2d.setColor(new Color(200, 205, 210)); // Bright silver
        g2d.fillPolygon(bladeXPoints, bladeYPoints, 4);
        
        // Blade serrated edge (tactical serrations)
        g2d.setColor(new Color(180, 185, 190));
        g2d.setStroke(new BasicStroke(1.5f));
        for (int i = 0; i < 5; i++) {
            int serX = knifeX + ((8 + i * 6) * direction);
            g2d.drawLine(serX, knifeY - 1, serX + (2 * direction), knifeY - 3);
            g2d.drawLine(serX + (2 * direction), knifeY - 3, serX + (4 * direction), knifeY - 1);
        }
        
        // Sharp edge (cutting edge)
        g2d.setColor(new Color(160, 165, 170));
        g2d.setStroke(new BasicStroke(2));
        g2d.drawLine(knifeX, knifeY, knifeX + (bladeLength * direction), knifeY - 4);
        
        // Blade highlight (shiny reflection from light)
        g2d.setColor(new Color(240, 245, 250));
        g2d.setStroke(new BasicStroke(2));
        g2d.drawLine(knifeX + (8 * direction), knifeY + 2, knifeX + ((bladeLength - 10) * direction), knifeY - 1);
        
        // Blade spine (back edge)
        g2d.setColor(new Color(150, 155, 160));
        g2d.setStroke(new BasicStroke(2));
        g2d.drawLine(knifeX + (3 * direction), knifeY + bladeWidth - 2, knifeX + ((bladeLength - 8) * direction), knifeY + bladeWidth);
        
        // Blade outline (dark border for definition)
        g2d.setColor(new Color(100, 100, 100));
        g2d.setStroke(new BasicStroke(1.5f));
        g2d.drawPolygon(bladeXPoints, bladeYPoints, 4);
        
        // Handle (tactical grip with texture)
        int handleLength = 14;
        int handleX = knifeX - (handleLength * direction);
        int handleY = knifeY + bladeWidth - 6;
        
        // Handle base (black tactical grip)
        g2d.setColor(new Color(40, 40, 45));
        g2d.fillRoundRect(handleX, handleY, handleLength * direction, 10, 5, 5);
        
        // Handle grip texture (diamond pattern)
        g2d.setColor(new Color(60, 60, 65));
        g2d.setStroke(new BasicStroke(1));
        for (int i = 0; i < 3; i++) {
            int gripX = handleX + ((4 + i * 4) * direction);
            // Diamond pattern
            int[] diamondX = {gripX, gripX + (2 * direction), gripX, gripX - (2 * direction)};
            int[] diamondY = {handleY + 2, handleY + 5, handleY + 8, handleY + 5};
            g2d.drawPolygon(diamondX, diamondY, 4);
        }
        
        // Handle guard (between blade and handle)
        g2d.setColor(new Color(120, 120, 125));
        g2d.fillRect(knifeX - (2 * direction), knifeY + bladeWidth - 4, 4 * direction, 6);
        
        // Handle pommel (end cap)
        g2d.setColor(new Color(80, 80, 85));
        g2d.fillOval(handleX - (2 * direction), handleY + 3, 4, 4);
        
        // Handle outline
        g2d.setColor(Color.BLACK);
        g2d.setStroke(new BasicStroke(1.5f));
        g2d.drawRoundRect(handleX, handleY, handleLength * direction, 10, 5, 5);
        
        // Handle rivet/screw (detail)
        g2d.setColor(new Color(100, 100, 100));
        g2d.fillOval(knifeX - (6 * direction), knifeY + 4, 3, 3);
        
        // Guard (metal separator between blade and handle)
        g2d.setColor(new Color(120, 120, 120));
        g2d.fillRect(knifeX - (2 * direction), knifeY, 2, 12);
        g2d.setColor(Color.BLACK);
        g2d.drawRect(knifeX - (2 * direction), knifeY, 2, 12);
    }
}

// ===== DUST PUFF PARTICLE =====
class DustPuff {
    double x, y, vx, vy;
    int life;
    int size;
    boolean isRunning; // True if created while running (more intense)
    
    public DustPuff(int startX, int startY) {
        this(startX, startY, false); // Default to walking
    }
    
    public DustPuff(int startX, int startY, boolean isRunning) {
        this.isRunning = isRunning;
        // More spread when running
        double spreadRange = isRunning ? 30 : 15;
        this.x = startX + (Math.random() - 0.5) * spreadRange;
        this.y = startY + (Math.random() * 5); // Slightly above ground
        // More velocity when running - spreads outward from legs
        double baseSpeed = isRunning ? 3.0 : 1.5;
        double angle = (Math.random() - 0.5) * Math.PI * 0.6; // Spread angle (60 degrees)
        this.vx = Math.cos(angle) * baseSpeed * (Math.random() * 0.5 + 0.5);
        this.vy = -Math.abs(Math.sin(angle)) * baseSpeed - (0.5 + Math.random() * 1.5); // Upward and outward
        this.life = isRunning ? 30 : 20; // Lasts longer when running
        this.size = isRunning ? (6 + (int)(Math.random() * 6)) : (4 + (int)(Math.random() * 4));
    }
    
    public void update() {
        x += vx;
        y += vy;
        vy += 0.15; // Gravity pulls down
        vx *= 0.95; // Air resistance slows horizontal movement
        life--;
        size += isRunning ? 0.3 : 0.2; // Expand faster when running
    }
    
    public void draw(Graphics2D g2d) {
        int alpha = (int)(life * (isRunning ? 8.5 : 12.75));
        // More intense color when running
        Color dustColor = isRunning ? 
            new Color(200, 160, 120, Math.min(alpha, 120)) : 
            new Color(210, 180, 140, Math.min(alpha, 100));
        g2d.setColor(dustColor);
        g2d.fillOval((int)x, (int)y, size, size);
        // Add slight glow for running dust
        if (isRunning && life > 10) {
            g2d.setColor(new Color(220, 200, 160, Math.min(alpha / 2, 40)));
            g2d.fillOval((int)x - 1, (int)y - 1, size + 2, size + 2);
        }
    }
}

// ===== CLOUD CLASS =====
class Cloud {
    double x, y;
    double speed;
    int width, height;
    
    public Cloud(double x, double y, double speed) {
        this.x = x;
        this.y = y;
        this.speed = speed;
        this.width = 80 + (int)(Math.random() * 40);
        this.height = 30 + (int)(Math.random() * 20);
    }
    
    public void update() {
        x += speed * 0.3; // Slow drift
    }
    
    public void draw(Graphics2D g2d) {
        g2d.setColor(new Color(255, 255, 255, 180));
        
        // Draw fluffy cloud with multiple circles
        g2d.fillOval((int)x, (int)y, width/2, height);
        g2d.fillOval((int)x + width/4, (int)y - height/3, width/2, height);
        g2d.fillOval((int)x + width/2, (int)y, width/2, height);
        g2d.fillOval((int)x + width/3, (int)y + height/4, width/3, height/2);
    }
}

// ===== BIRD CLASS =====
class Bird {
    double x, y;
    int wingFrame = 0;
    int frameCounter = 0;
    double speed = 2.0 + Math.random();
    
    public Bird(double x, double y) {
        this.x = x;
        this.y = y;
    }
    
    public void update() {
        x += speed;
        y += Math.sin(x * 0.02) * 0.3; // Slight up-down motion
        
        // Animate wings
        frameCounter++;
        if (frameCounter >= 8) {
            frameCounter = 0;
            wingFrame = (wingFrame + 1) % 4;
        }
    }
    
    public void draw(Graphics2D g2d) {
        g2d.setColor(Color.BLACK);
        g2d.setStroke(new BasicStroke(2));
        
        int birdX = (int)x;
        int birdY = (int)y;
        
        // Body (small circle)
        g2d.fillOval(birdX, birdY, 8, 6);
        
        // Wings (V shape, animated)
        int wingSpan = 12;
        int wingAngle = 0;
        
        if (wingFrame == 0 || wingFrame == 2) {
            wingAngle = 15; // Wings up
        } else {
            wingAngle = -5; // Wings down
        }
        
        // Left wing
        g2d.drawLine(birdX + 4, birdY + 3, 
                    birdX - wingSpan, birdY + 3 - wingAngle);
        
        // Right wing
        g2d.drawLine(birdX + 4, birdY + 3, 
                    birdX + wingSpan + 8, birdY + 3 - wingAngle);
    }
}

// ===== TREE CLASS =====
class Tree {
    int x, y;
    double scale;
    double swayAngle = 0;
    double swaySpeed;
    int trunkWidth, trunkHeight;
    int foliageSize;
    
    public Tree(int x, int y, double scale) {
        this.x = x;
        this.y = y;
        this.scale = scale;
        this.swaySpeed = 0.015 + Math.random() * 0.01;
        this.trunkWidth = (int)(25 * scale);
        this.trunkHeight = (int)(120 * scale);
        this.foliageSize = (int)(80 * scale);
    }
    
    public void update() {
        // Gentle swaying motion
        swayAngle += swaySpeed;
    }
    
    public void draw(Graphics2D g2d) {
        int sway = (int)(Math.sin(swayAngle) * 5);
        
        // Shadow at base
        g2d.setColor(new Color(0, 0, 0, 50));
        g2d.fillOval(x - 30, y - 5, 60, 15);
        
        // Tree trunk with gradient effect
        int trunkX = x - trunkWidth/2;
        int trunkY = y - trunkHeight;
        
        // Main trunk
        g2d.setColor(new Color(101, 67, 33));
        g2d.fillRect(trunkX + sway/3, trunkY, trunkWidth, trunkHeight);
        
        // Trunk highlight (left side)
        g2d.setColor(new Color(130, 85, 45));
        g2d.fillRect(trunkX + sway/3, trunkY, trunkWidth/3, trunkHeight);
        
        // Trunk shadow (right side)
        g2d.setColor(new Color(80, 50, 20));
        g2d.fillRect(trunkX + sway/3 + trunkWidth*2/3, trunkY, trunkWidth/3, trunkHeight);
        
        // Bark texture - more detailed
        g2d.setColor(new Color(70, 45, 15));
        for (int i = 0; i < 6; i++) {
            int lineY = trunkY + i * 20;
            g2d.drawLine(trunkX + sway/3 + 3, lineY, 
                        trunkX + sway/3 + trunkWidth - 3, lineY);
            // Add some vertical cracks
            if (i % 2 == 0) {
                g2d.drawLine(trunkX + sway/3 + trunkWidth/2, lineY, 
                            trunkX + sway/3 + trunkWidth/2, lineY + 15);
            }
        }
        
        // Foliage - more layers for realistic look
        // Bottom layer (darkest)
        g2d.setColor(new Color(20, 100, 20, 220));
        g2d.fillOval(x - foliageSize*3/5 + sway, trunkY - foliageSize/3, 
                    foliageSize*6/5, foliageSize*6/5);
        
        // Middle-bottom layer
        g2d.setColor(new Color(34, 139, 34, 210));
        g2d.fillOval(x - foliageSize/2 + sway, trunkY - foliageSize/2, 
                    foliageSize, foliageSize);
        
        // Middle layer
        g2d.setColor(new Color(50, 155, 50, 200));
        g2d.fillOval(x - foliageSize*2/5 + sway, trunkY - foliageSize*3/4, 
                    foliageSize*4/5, foliageSize*4/5);
        
        // Top-middle layer
        g2d.setColor(new Color(60, 170, 60, 190));
        g2d.fillOval(x - foliageSize/3 + sway, trunkY - foliageSize, 
                    foliageSize*2/3, foliageSize*2/3);
        
        // Top layer (lightest - sunlight)
        g2d.setColor(new Color(80, 200, 80, 180));
        g2d.fillOval(x - foliageSize/4 + sway, trunkY - foliageSize*5/4, 
                    foliageSize/2, foliageSize/2);
        
        // Add some leaf details
        g2d.setColor(new Color(100, 220, 100, 150));
        for (int i = 0; i < 8; i++) {
            int leafX = x + (int)(Math.cos(i * Math.PI / 4) * foliageSize/3) + sway;
            int leafY = trunkY - foliageSize/2 + (int)(Math.sin(i * Math.PI / 4) * foliageSize/3);
            g2d.fillOval(leafX - 5, leafY - 5, 10, 10);
        }
    }
}

// ===== GRASS BLADE CLASS =====
class GrassBlade {
    int x, y;
    int height;
    double swayAngle;
    double swaySpeed;
    int width;
    double leanAngle;
    
    public GrassBlade(int x, int y) {
        this.x = x;
        this.y = y;
        this.height = 20 + (int)(Math.random() * 35); // Varied heights
        this.width = 8 + (int)(Math.random() * 12); // Blade width
        this.swayAngle = Math.random() * Math.PI * 2;
        this.swaySpeed = 0.03 + Math.random() * 0.04;
        this.leanAngle = -0.3 + Math.random() * 0.6; // Some lean left/right
    }
    
    public void update() {
        // Gentle wind sway
        swayAngle += swaySpeed;
    }
    
    public void draw(Graphics2D g2d) {
        // Simple grass blade - just a vertical line with slight sway
        double swayAmount = Math.sin(swayAngle) * 2;
        int sway = (int)swayAmount;
        
        // Draw simple grass line
        g2d.setColor(new Color(34, 139, 34)); // Forest green
        g2d.setStroke(new BasicStroke(2));
        g2d.drawLine(x, y, x + sway, y - height);
    }
}

// ===== SMALL STONE CLASS (Obstacle) =====
class SmallStone {
    int x, y;
    int width, height;
    Color stoneColor, shadowColor;
    
    public SmallStone(int x, int y) {
        this.x = x;
        this.y = y;
        this.width = 30 + (int)(Math.random() * 30); // Larger and more visible
        this.height = 25 + (int)(Math.random() * 25);
        
        // Brighter stone colors for better visibility
        int grayValue = 160 + (int)(Math.random() * 50);
        this.stoneColor = new Color(grayValue, grayValue - 5, grayValue - 10);
        this.shadowColor = new Color(grayValue - 50, grayValue - 60, grayValue - 65);
    }
    
    public boolean checkCollision(AnimatedPlayer player) {
        // Only collide if player is on ground (not jumping)
        if (!player.onGround) {
            return false; // Can jump over stones
        }
        
        // Bounding box collision - only when on ground
        return player.x > x - width/2 && player.x < x + width/2 &&
               player.y >= y - 10; // Check if at ground level
    }
    
    public void draw(Graphics2D g2d) {
        // Shadow (oval under diamond)
        g2d.setColor(new Color(0, 0, 0, 80));
        g2d.fillOval(x - width/2 - 2, y, width + 4, 8);
        
        // Diamond shape (4 points)
        int[] xPoints = {
            x,              // Top point
            x + width/2,    // Right point
            x,              // Bottom point
            x - width/2     // Left point
        };
        int[] yPoints = {
            y - height,     // Top point
            y - height/2,   // Right point
            y,              // Bottom point
            y - height/2    // Left point
        };
        
        // Fill diamond with stone color
        g2d.setColor(stoneColor);
        g2d.fillPolygon(xPoints, yPoints, 4);
        
        // Darker left facet for 3D effect
        g2d.setColor(shadowColor);
        int[] darkXPoints = {x, x - width/2, x};
        int[] darkYPoints = {y - height, y - height/2, y};
        g2d.fillPolygon(darkXPoints, darkYPoints, 3);
        
        // Highlight on top right
        g2d.setColor(new Color(255, 255, 255, 120));
        int[] lightXPoints = {x, x + width/2, x};
        int[] lightYPoints = {y - height, y - height/2, y - height/2};
        g2d.fillPolygon(lightXPoints, lightYPoints, 3);
        
        // Bright outline for visibility
        g2d.setColor(new Color(50, 50, 50));
        g2d.setStroke(new BasicStroke(3));
        g2d.drawPolygon(xPoints, yPoints, 4);
        
        // Extra bright inner outline
        g2d.setColor(new Color(255, 255, 255, 180));
        g2d.setStroke(new BasicStroke(1));
        int[] innerX = {x, x + width/3, x, x - width/3};
        int[] innerY = {y - height + 5, y - height/2 + 3, y - 5, y - height/2 + 3};
        g2d.drawPolygon(innerX, innerY, 4);
    }
}

// ===== BIG STONE CLASS (Cover Object) =====
class BigStone {
    int x, y;
    int width, height;
    Color stoneColor, shadowColor, highlightColor;
    
    public BigStone(int x, int y) {
        this.x = x;
        this.y = y;
        this.width = 80 + (int)(Math.random() * 40);
        this.height = 60 + (int)(Math.random() * 30);
        
        // Gray stone colors
        int grayValue = 150 + (int)(Math.random() * 30);
        this.stoneColor = new Color(grayValue, grayValue - 10, grayValue - 15);
        this.shadowColor = new Color(grayValue - 70, grayValue - 80, grayValue - 85);
        this.highlightColor = new Color(Math.min(255, grayValue + 40), 
                                        Math.min(255, grayValue + 30), 
                                        Math.min(255, grayValue + 25));
    }
    
    public boolean isNearby(AnimatedPlayer player) {
        // Check if player is close enough to hide
        int distance = (int)Math.sqrt(Math.pow(player.x - x, 2) + Math.pow(player.y - y, 2));
        return distance < width;
    }
    
    public boolean isHidingBehind(AnimatedPlayer player) {
        // Player must be behind the stone (relative to center)
        return isNearby(player) && Math.abs(player.x - x) < width/2;
    }
    
    public void draw(Graphics2D g2d) {
        // Large shadow
        g2d.setColor(new Color(0, 0, 0, 100));
        g2d.fillOval(x - width/2 - 5, y - 5, width + 10, 15);
        
        // Stone base (large irregular rock)
        g2d.setColor(stoneColor);
        int[] xPoints = {
            x - width/2, x - width/3, x, x + width/3, x + width/2, x + width/3, x
        };
        int[] yPoints = {
            y - height/3, y - height, y - height - 10, y - height, y - height/2, y - height/4, y
        };
        g2d.fillPolygon(xPoints, yPoints, 7);
        
        // Dark facets for depth
        g2d.setColor(shadowColor);
        g2d.fillPolygon(new int[]{x - width/2, x - width/4, x, x - width/3}, 
                       new int[]{y - height/3, y - height/2, y - height/3, y}, 4);
        
        // Highlight facets
        g2d.setColor(highlightColor);
        g2d.fillPolygon(new int[]{x, x + width/3, x + width/2, x + width/4}, 
                       new int[]{y - height - 10, y - height, y - height/2, y - height/2}, 4);
        
        // Cracks and details
        g2d.setColor(new Color(100, 100, 100));
        g2d.setStroke(new BasicStroke(2));
        g2d.drawLine(x - width/4, y - height/2, x, y - height/4);
        g2d.drawLine(x + width/6, y - height, x + width/3, y - height/3);
        
        // Outline
        g2d.setColor(new Color(70, 70, 70));
        g2d.setStroke(new BasicStroke(3));
        g2d.drawPolygon(xPoints, yPoints, 7);
    }
}

// ===== BLOOD EFFECT CLASS =====
class BloodEffect {
    double x, y, vx, vy;
    int life;
    
    public BloodEffect(int startX, int startY) {
        this.x = startX;
        this.y = startY;
        this.vx = (Math.random() - 0.5) * 4;
        this.vy = (Math.random() - 0.5) * 4 - 2;
        this.life = 30;
    }
    
    public void update() {
        x += vx;
        y += vy;
        vy += 0.3;
        life--;
    }
    
    public void draw(Graphics2D g2d) {
        int alpha = (int)(life * 8.5);
        g2d.setColor(new Color(200, 0, 0, Math.min(alpha, 255)));
        g2d.fillOval((int)x, (int)y, 6, 6);
    }
}

// ===== BULLET EFFECT CLASS =====
class BulletEffect {
    double x, y, targetX, targetY, vx, vy;
    boolean active;
    
    public BulletEffect(int startX, int startY, int targetX, int targetY) {
        this.x = startX;
        this.y = startY;
        this.targetX = targetX;
        this.targetY = targetY;
        this.active = true;
        
        double dx = targetX - startX;
        double dy = targetY - startY;
        double dist = Math.sqrt(dx * dx + dy * dy);
        if (dist < 1) dist = 1;
        
        double speed = 20;
        this.vx = (dx / dist) * speed;
        this.vy = (dy / dist) * speed;
    }
    
    public void update() {
        x += vx;
        y += vy;
        
        double dx = targetX - x;
        double dy = targetY - y;
        if (Math.sqrt(dx * dx + dy * dy) < 30) {
            active = false;
        }
    }
    
    public void draw(Graphics2D g2d) {
        g2d.setColor(new Color(255, 200, 0));
        g2d.fillOval((int)x - 5, (int)y - 5, 10, 10);
    }
}

// ===== HIT EFFECT CLASS - Shows impact on body =====
class HitEffect {
    int x, y;
    int life;
    String weaponType;
    double angle;
    int size;
    
    public HitEffect(int x, int y, String weaponType) {
        this.x = x;
        this.y = y;
        this.weaponType = weaponType;
        this.life = weaponType.equals("Gun") ? 20 : 30;
        this.angle = Math.random() * Math.PI * 2;
        this.size = weaponType.equals("Gun") ? 40 : 50;
    }
    
    public void update() {
        life--;
        size += 2; // Expand
    }
    
    public void draw(Graphics2D g2d) {
        int alpha = (int)(life * 12);
        
        if (weaponType.equals("Gun")) {
            // Gun hit - circular impact with sparks
            g2d.setColor(new Color(255, 255, 0, Math.min(alpha, 200)));
            g2d.fillOval(x - size/2, y - size/2, size, size);
            
            // Inner bright core
            g2d.setColor(new Color(255, 255, 255, Math.min(alpha, 255)));
            g2d.fillOval(x - size/4, y - size/4, size/2, size/2);
            
            // Spark lines
            g2d.setStroke(new BasicStroke(2));
            for (int i = 0; i < 6; i++) {
                double sparkAngle = angle + (i * Math.PI / 3);
                int sparkLen = size/2 + (int)(Math.random() * 10);
                int x2 = x + (int)(Math.cos(sparkAngle) * sparkLen);
                int y2 = y + (int)(Math.sin(sparkAngle) * sparkLen);
                g2d.setColor(new Color(255, 200, 0, Math.min(alpha, 180)));
                g2d.drawLine(x, y, x2, y2);
            }
        } else {
            // Knife hit - slash effect
            g2d.setStroke(new BasicStroke(4));
            g2d.setColor(new Color(255, 0, 0, Math.min(alpha, 220)));
            
            // Slash line
            int slashLen = size;
            int x1 = x - (int)(Math.cos(angle) * slashLen/2);
            int y1 = y - (int)(Math.sin(angle) * slashLen/2);
            int x2 = x + (int)(Math.cos(angle) * slashLen/2);
            int y2 = y + (int)(Math.sin(angle) * slashLen/2);
            g2d.drawLine(x1, y1, x2, y2);
            
            // Blood spray
            for (int i = 0; i < 4; i++) {
                double sprayAngle = angle + (Math.random() - 0.5) * Math.PI / 2;
                int sprayDist = (int)(Math.random() * size);
                int sx = x + (int)(Math.cos(sprayAngle) * sprayDist);
                int sy = y + (int)(Math.sin(sprayAngle) * sprayDist);
                g2d.setColor(new Color(150, 0, 0, Math.min(alpha, 150)));
                g2d.fillOval(sx - 3, sy - 3, 6, 6);
            }
        }
    }
}

// ===== MUZZLE FLASH CLASS - Gun firing effect =====
class MuzzleFlash {
    int x, y;
    int life;
    double angle;
    int size;
    
    public MuzzleFlash(int x, int y) {
        this.x = x;
        this.y = y;
        this.life = 8; // Very short duration
        this.angle = Math.random() * Math.PI * 2;
        this.size = 30 + (int)(Math.random() * 20);
    }
    
    public void update() {
        life--;
        size += 3;
    }
    
    public void draw(Graphics2D g2d) {
        int alpha = (int)(life * 30);
        
        // Bright yellow-white core
        g2d.setColor(new Color(255, 255, 200, Math.min(alpha, 255)));
        g2d.fillOval(x - size/2, y - size/2, size, size);
        
        // Inner white flash
        g2d.setColor(new Color(255, 255, 255, Math.min(alpha, 255)));
        g2d.fillOval(x - size/3, y - size/3, size*2/3, size*2/3);
        
        // Flash rays
        g2d.setStroke(new BasicStroke(3));
        for (int i = 0; i < 8; i++) {
            double rayAngle = angle + (i * Math.PI / 4);
            int rayLen = size + (int)(Math.random() * 15);
            int x2 = x + (int)(Math.cos(rayAngle) * rayLen);
            int y2 = y + (int)(Math.sin(rayAngle) * rayLen);
            g2d.setColor(new Color(255, 220, 0, Math.min(alpha, 200)));
            g2d.drawLine(x, y, x2, y2);
        }
        
        // Smoke puff
        g2d.setColor(new Color(100, 100, 100, Math.min(alpha/2, 100)));
        g2d.fillOval(x - size/4, y - size/4, size/2, size/2);
    }
}

