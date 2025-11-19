package cli;

import auth.User;
import auth.UserManager;
import java.util.Scanner;

/**
 * CLI Main - Terminal-based entry point for MiniRoyale
 * This version runs entirely in the command line without GUI
 */
public class CliMain {
    private static Scanner scanner = new Scanner(System.in);
    private static User currentUser = null;

    public static void main(String[] args) {
        // Initialize user management system
        UserManager.initialize();
        
        // Show welcome banner
        showWelcomeBanner();
        
        // Main menu loop
        boolean running = true;
        while (running) {
            showMainMenu();
            String choice = scanner.nextLine().trim();
            
            switch (choice) {
                case "1":
                    handleLogin();
                    break;
                case "2":
                    handleSignUp();
                    break;
                case "3":
                    handleGuestLogin();
                    break;
                case "4":
                    System.out.println("\n👋 Thanks for playing MiniRoyale! Goodbye!");
                    running = false;
                    break;
                default:
                    System.out.println("\n❌ Invalid choice. Please try again.");
            }
        }
        
        scanner.close();
    }
    
    /**
     * Display welcome banner with ASCII art
     */
    private static void showWelcomeBanner() {
        System.out.println("\n" +
            "╔════════════════════════════════════════════════════════╗\n" +
            "║                                                        ║\n" +
            "║            ███╗   ███╗██╗███╗   ██╗██╗                ║\n" +
            "║            ████╗ ████║██║████╗  ██║██║                ║\n" +
            "║            ██╔████╔██║██║██╔██╗ ██║██║                ║\n" +
            "║            ██║╚██╔╝██║██║██║╚██╗██║██║                ║\n" +
            "║            ██║ ╚═╝ ██║██║██║ ╚████║██║                ║\n" +
            "║            ╚═╝     ╚═╝╚═╝╚═╝  ╚═══╝╚═╝                ║\n" +
            "║                                                        ║\n" +
            "║              ROYALE - CLI Edition                      ║\n" +
            "║           Tactical Combat Arena                        ║\n" +
            "║                                                        ║\n" +
            "╚════════════════════════════════════════════════════════╝\n");
    }
    
    /**
     * Display main menu options
     */
    private static void showMainMenu() {
        System.out.println("\n" +
            "┌────────────────────────────────────────┐\n" +
            "│           MAIN MENU                    │\n" +
            "├────────────────────────────────────────┤\n" +
            "│  1. 🔑 Login                           │\n" +
            "│  2. 📝 Sign Up                         │\n" +
            "│  3. 👤 Guest Login                     │\n" +
            "│  4. 🚪 Exit                            │\n" +
            "└────────────────────────────────────────┘");
        System.out.print("\n➤ Enter your choice (1-4): ");
    }
    
    /**
     * Handle user login
     */
    private static void handleLogin() {
        System.out.println("\n" +
            "╔════════════════════════════════════════╗\n" +
            "║            LOGIN                       ║\n" +
            "╚════════════════════════════════════════╝");
        
        System.out.print("📧 Username or Email: ");
        String username = scanner.nextLine().trim();
        
        System.out.print("🔒 Password: ");
        String password = scanner.nextLine().trim();
        
        User user = UserManager.validateLogin(username, password);
        
        if (user != null) {
            currentUser = user;
            System.out.println("\n✅ Login successful! Welcome, " + user.getUsername() + "!");
            startGame();
        } else {
            System.out.println("\n❌ Invalid username or password. Please try again.");
        }
    }
    
    /**
     * Handle new user registration
     */
    private static void handleSignUp() {
        System.out.println("\n" +
            "╔════════════════════════════════════════╗\n" +
            "║          SIGN UP                       ║\n" +
            "╚════════════════════════════════════════╝");
        
        System.out.print("👤 Username: ");
        String username = scanner.nextLine().trim();
        
        System.out.print("📧 Email: ");
        String email = scanner.nextLine().trim();
        
        System.out.print("🔒 Password (8+ chars, uppercase, lowercase, @#$): ");
        String password = scanner.nextLine().trim();
        
        // Show password strength
        String strength = UserManager.getPasswordStrength(password);
        System.out.println("💪 Password Strength: " + strength.toUpperCase());
        
        System.out.print("🔒 Confirm Password: ");
        String confirmPassword = scanner.nextLine().trim();
        
        // Validate input
        if (!password.equals(confirmPassword)) {
            System.out.println("\n❌ Passwords do not match!");
            return;
        }
        
        if (!UserManager.validatePassword(password)) {
            System.out.println("\n❌ Password does not meet requirements!");
            System.out.println("   - Minimum 8 characters");
            System.out.println("   - At least one lowercase letter");
            System.out.println("   - At least one uppercase letter");
            System.out.println("   - At least one special character (@, #, or $)");
            return;
        }
        
        User newUser = UserManager.registerUser(username, email, password);
        
        if (newUser != null) {
            System.out.println("\n✅ Account created successfully! You can now login.");
        } else {
            System.out.println("\n❌ Registration failed. Username or email may already exist.");
        }
    }
    
    /**
     * Handle guest login
     */
    private static void handleGuestLogin() {
        String guestUsername = "Guest_" + System.currentTimeMillis();
        String guestEmail = guestUsername + "@guest.miniroyale";
        currentUser = new User(guestUsername, guestEmail, "", "USER");
        
        System.out.println("\n✅ Guest login successful! Welcome, " + guestUsername + "!");
        startGame();
    }
    
    /**
     * Start the CLI-based game
     */
    private static void startGame() {
        CliGame game = new CliGame(currentUser);
        game.start();
        currentUser = null; // Reset after game ends
    }
}

