package cli;

import auth.User;
import auth.UserManager;
import java.util.Scanner;
import java.util.Random;

/**
 * CLI Game - Terminal-based battle royale game
 * Text-based combat simulation
 */
public class CliGame {
    private User player;
    private Scanner scanner;
    private Random random;
    
    // Player stats
    private int health;
    private int maxHealth;
    private int ammo;
    private int maxAmmo;
    private String weapon;
    private int level;
    private int enemiesDefeated;
    private int healCount;
    private int maxHeals;
    
    // Enemy stats
    private int enemyHealth;
    private int enemyMaxHealth;
    private String enemyName;
    private int enemyNumber;
    
    public CliGame(User player) {
        this.player = player;
        this.scanner = new Scanner(System.in);
        this.random = new Random();
        
        // Initialize player stats
        this.health = 100;
        this.maxHealth = 100;
        this.ammo = 30;
        this.maxAmmo = 30;
        this.weapon = "Gun";
        this.level = 1;
        this.enemiesDefeated = 0;
        this.healCount = 0;
        this.maxHeals = 2;
        this.enemyNumber = 1;
    }
    
    /**
     * Start the game loop
     */
    public void start() {
        showGameIntro();
        
        boolean playing = true;
        while (playing && health > 0) {
            // Spawn new enemy
            spawnEnemy();
            
            // Combat loop
            boolean fighting = true;
            while (fighting && health > 0 && enemyHealth > 0) {
                showCombatStatus();
                showCombatMenu();
                
                String choice = scanner.nextLine().trim();
                
                switch (choice) {
                    case "1":
                        playerAttack();
                        break;
                    case "2":
                        playerHeal();
                        break;
                    case "3":
                        playerReload();
                        break;
                    case "4":
                        switchWeapon();
                        break;
                    case "5":
                        System.out.println("\n🏃 You fled from battle!");
                        fighting = false;
                        playing = false;
                        break;
                    default:
                        System.out.println("\n❌ Invalid action!");
                        continue;
                }
                
                // Enemy turn (if still alive)
                if (enemyHealth > 0 && fighting) {
                    enemyAttack();
                }
                
                // Check if enemy defeated
                if (enemyHealth <= 0) {
                    enemyDefeated();
                    fighting = false;
                    
                    // Ask if player wants to continue
                    if (health > 0) {
                        System.out.print("\n➤ Continue fighting? (y/n): ");
                        String cont = scanner.nextLine().trim().toLowerCase();
                        if (!cont.equals("y")) {
                            playing = false;
                        }
                    }
                }
            }
        }
        
        // Game over
        showGameOver();
    }
    
    /**
     * Show game introduction
     */
    private void showGameIntro() {
        System.out.println("\n" +
            "╔════════════════════════════════════════════════════════╗\n" +
            "║                  GAME START                            ║\n" +
            "╚════════════════════════════════════════════════════════╝\n");
        System.out.println("🎮 Player: " + player.getUsername());
        System.out.println("❤️  Health: " + health + "/" + maxHealth);
        System.out.println("🔫 Weapon: " + weapon);
        System.out.println("📊 Level: " + level);
        System.out.println("\n🎯 Objective: Defeat enemies and survive!");
        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
        
        try { Thread.sleep(1500); } catch (InterruptedException e) {}
    }
    
    /**
     * Spawn a new enemy
     */
    private void spawnEnemy() {
        String[] names = {"Shadow", "Reaper", "Viper", "Ghost", "Phantom", "Hunter", "Predator"};
        enemyName = names[random.nextInt(names.length)] + " #" + enemyNumber;
        enemyMaxHealth = 50 + (level * 20);
        enemyHealth = enemyMaxHealth;
        enemyNumber++;
        
        System.out.println("\n⚠️  NEW ENEMY APPEARED!");
        System.out.println("👤 " + enemyName + " (HP: " + enemyHealth + ")");
        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
        
        try { Thread.sleep(1000); } catch (InterruptedException e) {}
    }
    
    /**
     * Show combat status
     */
    private void showCombatStatus() {
        System.out.println("\n┌────────────────────────────────────────────────────────┐");
        System.out.println("│  👤 YOU               │  👹 " + enemyName);
        System.out.println("│  ❤️  Health: " + health + "/" + maxHealth + "     │  ❤️  Health: " + enemyHealth + "/" + enemyMaxHealth);
        System.out.println("│  🔫 " + weapon + " [" + ammo + "/" + maxAmmo + "]   │  🗡️  Melee Fighter");
        System.out.println("│  💊 Heals: " + (maxHeals - healCount) + "/" + maxHeals + "      │  📊 Level: " + level);
        System.out.println("└────────────────────────────────────────────────────────┘");
    }
    
    /**
     * Show combat menu
     */
    private void showCombatMenu() {
        System.out.println("\n⚔️  COMBAT ACTIONS:");
        System.out.println("  1. 🎯 Attack");
        System.out.println("  2. 💊 Heal (15% HP)");
        System.out.println("  3. 🔄 Reload");
        System.out.println("  4. 🔀 Switch Weapon");
        System.out.println("  5. 🏃 Flee");
        System.out.print("\n➤ Choose action (1-5): ");
    }
    
    /**
     * Player attacks enemy
     */
    private void playerAttack() {
        if (weapon.equals("Gun")) {
            if (ammo <= 0) {
                System.out.println("\n❌ Out of ammo! Reload first!");
                return;
            }
            
            int damage = 15 + random.nextInt(15); // 15-29 damage
            ammo--;
            enemyHealth -= damage;
            
            System.out.println("\n🔫 You shoot " + enemyName + "!");
            System.out.println("💥 Hit! " + damage + " damage dealt!");
            System.out.println("📉 Enemy health: " + Math.max(0, enemyHealth) + "/" + enemyMaxHealth);
            
        } else { // Knife
            int damage = 25 + random.nextInt(20); // 25-44 damage
            enemyHealth -= damage;
            
            System.out.println("\n🔪 You slash " + enemyName + "!");
            System.out.println("💥 Critical hit! " + damage + " damage dealt!");
            System.out.println("📉 Enemy health: " + Math.max(0, enemyHealth) + "/" + enemyMaxHealth);
        }
        
        try { Thread.sleep(800); } catch (InterruptedException e) {}
    }
    
    /**
     * Player heals
     */
    private void playerHeal() {
        if (healCount >= maxHeals) {
            System.out.println("\n❌ No heals remaining!");
            return;
        }
        
        if (health >= maxHealth) {
            System.out.println("\n❌ Already at full health!");
            return;
        }
        
        int healAmount = (int)(maxHealth * 0.15); // 15% heal
        health = Math.min(maxHealth, health + healAmount);
        healCount++;
        
        System.out.println("\n💊 Healing...");
        try { Thread.sleep(1000); } catch (InterruptedException e) {}
        System.out.println("✅ Restored " + healAmount + " HP!");
        System.out.println("❤️  Current health: " + health + "/" + maxHealth);
        System.out.println("💊 Heals remaining: " + (maxHeals - healCount));
        
        try { Thread.sleep(800); } catch (InterruptedException e) {}
    }
    
    /**
     * Player reloads weapon
     */
    private void playerReload() {
        if (!weapon.equals("Gun")) {
            System.out.println("\n❌ Knife doesn't need reloading!");
            return;
        }
        
        if (ammo >= maxAmmo) {
            System.out.println("\n❌ Magazine is full!");
            return;
        }
        
        System.out.println("\n🔄 Reloading...");
        try { Thread.sleep(1500); } catch (InterruptedException e) {}
        ammo = maxAmmo;
        System.out.println("✅ Reloaded! Ammo: " + ammo + "/" + maxAmmo);
    }
    
    /**
     * Switch weapon
     */
    private void switchWeapon() {
        weapon = weapon.equals("Gun") ? "Knife" : "Gun";
        System.out.println("\n🔀 Switched to " + weapon + "!");
        try { Thread.sleep(500); } catch (InterruptedException e) {}
    }
    
    /**
     * Enemy attacks player
     */
    private void enemyAttack() {
        int damage = 10 + random.nextInt(15); // 10-24 damage
        
        // 20% chance to miss
        if (random.nextInt(100) < 20) {
            System.out.println("\n🛡️  " + enemyName + " attacked but missed!");
        } else {
            health -= damage;
            System.out.println("\n⚔️  " + enemyName + " attacks you!");
            System.out.println("💢 You take " + damage + " damage!");
            System.out.println("❤️  Your health: " + Math.max(0, health) + "/" + maxHealth);
        }
        
        try { Thread.sleep(800); } catch (InterruptedException e) {}
    }
    
    /**
     * Handle enemy defeated
     */
    private void enemyDefeated() {
        enemiesDefeated++;
        
        System.out.println("\n" +
            "╔════════════════════════════════════════╗\n" +
            "║       ⭐ ENEMY DEFEATED! ⭐            ║\n" +
            "╚════════════════════════════════════════╝");
        System.out.println("💀 " + enemyName + " has been eliminated!");
        System.out.println("🏆 Enemies defeated: " + enemiesDefeated);
        
        // Level up every 3 enemies
        if (enemiesDefeated % 3 == 0) {
            level++;
            maxHealth += 20;
            health = maxHealth; // Full heal on level up
            System.out.println("\n🎉 LEVEL UP! Now level " + level);
            System.out.println("✨ Max health increased to " + maxHealth);
            System.out.println("❤️  Fully healed!");
        }
        
        // Update user stats (no specific methods, just track locally)
        // Stats tracked in game only for CLI version
        
        try { Thread.sleep(1500); } catch (InterruptedException e) {}
    }
    
    /**
     * Show game over screen
     */
    private void showGameOver() {
        if (health <= 0) {
            System.out.println("\n" +
                "╔════════════════════════════════════════════════════════╗\n" +
                "║               💀 GAME OVER 💀                          ║\n" +
                "╚════════════════════════════════════════════════════════╝");
            System.out.println("😢 You have been defeated!");
            player.incrementGames(); // Track that a game was played
        } else {
            System.out.println("\n" +
                "╔════════════════════════════════════════════════════════╗\n" +
                "║               🏆 VICTORY! 🏆                           ║\n" +
                "╚════════════════════════════════════════════════════════╝");
            System.out.println("🎉 You survived the battle!");
            player.incrementWins(); // Track win
            player.incrementGames(); // Track game played
        }
        
        System.out.println("\n📊 FINAL STATS:");
        System.out.println("  👤 Player: " + player.getUsername());
        System.out.println("  💀 Enemies Defeated: " + enemiesDefeated);
        System.out.println("  📊 Final Level: " + level);
        System.out.println("  ❤️  Final Health: " + Math.max(0, health) + "/" + maxHealth);
        System.out.println("  🏆 Career Wins: " + player.getTotalWins());
        System.out.println("  🎮 Games Played: " + player.getTotalGames());
        System.out.println("\n━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
        
        // Save user stats automatically handled by UserManager
        
        try { Thread.sleep(2000); } catch (InterruptedException e) {}
    }
}

