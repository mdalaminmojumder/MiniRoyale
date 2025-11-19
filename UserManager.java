package auth;

import auth.User; // Import User class from same package
import java.io.*; // For reading and writing files
import java.util.*; // For ArrayList and other collections
import java.util.regex.Pattern; // For pattern matching (email validation)

/**
 * UserManager - Handles all user-related operations
 * This class manages user accounts: loading, saving, validating, and authenticating
 */
public class UserManager {
    // Admin account credentials - these are hardcoded for the default admin account
    private static final String ADMIN_USERNAME = "shadin"; // Default admin username
    private static final String ADMIN_PASSWORD = "12345"; // Default admin password
    private static final String ADMIN_EMAIL = "admin@miniroyale.com"; // Default admin email
    
    // List to store all users in memory while the program is running
    private static List<User> users = new ArrayList<>();
    // Flag to track if UserManager has been initialized (prevents double-loading)
    private static boolean initialized = false;
    // Cache the path to users.txt file so we don't recalculate it every time
    private static String usersFilePath = null;
    
    // Pattern for validating email addresses - checks format like "user@domain.com"
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    
    /**
     * Figure out where the users.txt file should be located
     * Tries to put it in the project root (parent of src folder) if possible
     */
    private static String getUsersFilePath() {
        // If we already calculated the path, return it (don't recalculate)
        if (usersFilePath != null) {
            return usersFilePath;
        }
        
        // Get the current working directory (where the program is running from)
        File currentDir = new File(System.getProperty("user.dir"));
        String currentDirName = currentDir.getName(); // Get just the folder name
        File projectRoot = currentDir.getParentFile(); // Get the parent folder
        
        // If we're running from inside the "src" folder, use the parent folder (project root)
        if (currentDirName.equals("src") && projectRoot != null) {
            // Put users.txt in the project root folder
            usersFilePath = new File(projectRoot, "users.txt").getAbsolutePath();
        } else {
            // Otherwise, put users.txt in the current directory
            usersFilePath = new File(currentDir, "users.txt").getAbsolutePath();
        }
        
        return usersFilePath; // Return the full path to users.txt
    }
    
    /**
     * Public method to get the users file path
     * This is a wrapper that calls the private method
     */
    private static String getUsersFile() {
        return getUsersFilePath(); // Return the calculated file path
    }
    
    /**
     * Initialize the UserManager - must be called before using other methods
     * Loads all users from the file into memory
     */
    public static void initialize() {
        // If already initialized, don't do it again (prevents loading twice)
        if (initialized) return;
        
        loadUsers(); // Load all users from the file
        initialized = true; // Mark as initialized so we don't load again
    }
    
    /**
     * Load all user accounts from the users.txt file into memory
     * This reads the file line by line and creates User objects
     */
    public static void loadUsers() {
        users.clear(); // Clear any existing users in memory (start fresh)
        
        try {
            File file = new File(getUsersFile()); // Get the path to users.txt
            
            // If the file doesn't exist yet, create it with the admin account
            if (!file.exists()) {
                createUsersFileWithAdmin(); // Create file and add admin
                return; // Exit early since file was just created
            }
            
            // Open the file for reading
            BufferedReader reader = new BufferedReader(new FileReader(file));
            String line; // Variable to hold each line as we read it
            
            // Read the file line by line until we reach the end
            while ((line = reader.readLine()) != null) {
                line = line.trim(); // Remove extra spaces from the line
                // Skip empty lines and lines that start with # (comments)
                if (line.isEmpty() || line.startsWith("#")) {
                    continue; // Go to next line
                }
                
                // Convert the line from file format to a User object
                User user = User.fromFileFormat(line);
                // If the line was valid and a user was created, add it to our list
                if (user != null) {
                    users.add(user); // Add user to the in-memory list
                }
            }
            
            reader.close(); // Close the file when done reading
            
            // Make sure the admin account exists (in case it was deleted from file)
            ensureAdminExists();
            
        } catch (IOException e) {
            // If there was an error reading the file, print the error
            System.err.println("Error loading users: " + e.getMessage());
            // Create a new file with just the admin account as a backup
            createUsersFileWithAdmin();
        }
    }
    
    /**
     * Create a new users.txt file and add the default admin account to it
     * This is called when the file doesn't exist yet
     */
    private static void createUsersFileWithAdmin() {
        try {
            File file = new File(getUsersFile()); // Get the file path
            FileWriter writer = new FileWriter(file); // Create a file writer
            BufferedWriter bufferedWriter = new BufferedWriter(writer); // Wrap in buffered writer for efficiency
            
            // Create the admin user object with hardcoded credentials
            User admin = new User(ADMIN_USERNAME, ADMIN_EMAIL, ADMIN_PASSWORD, "ADMIN");
            // Write the admin's data to the file in the correct format
            bufferedWriter.write(admin.toFileFormat());
            bufferedWriter.newLine(); // Add a newline after the admin entry
            
            bufferedWriter.close(); // Close the file when done writing
            users.add(admin); // Also add admin to the in-memory list
            
        } catch (IOException e) {
            // If writing the file fails, print an error message
            System.err.println("Error creating users file: " + e.getMessage());
        }
    }
    
    /**
     * Check if the admin account exists in the users list, and add it if missing
     * This ensures the admin account is always available even if the file was edited
     */
    private static void ensureAdminExists() {
        boolean adminExists = false; // Start by assuming admin doesn't exist
        
        // Loop through all users to see if admin is already in the list
        for (User user : users) {
            // Check if this user has the admin username and is marked as admin
            if (ADMIN_USERNAME.equalsIgnoreCase(user.getUsername()) && user.isAdmin()) {
                adminExists = true; // Found the admin account
                break; // Stop searching once we find it
            }
        }
        
        // If admin wasn't found in the list, create and add it
        if (!adminExists) {
            User admin = new User(ADMIN_USERNAME, ADMIN_EMAIL, ADMIN_PASSWORD, "ADMIN");
            users.add(admin); // Add to in-memory list
            saveUserToFile(admin); // Also save to file
        }
    }
    
    /**
     * Check if login credentials are correct
     * @param usernameOrEmail The username or email the user entered
     * @param password The password the user entered
     * @return User object if login is valid, null if credentials are wrong
     */
    public static User validateLogin(String usernameOrEmail, String password) {
        // If either field is null, login fails immediately
        if (usernameOrEmail == null || password == null) {
            return null;
        }
        
        // Remove extra spaces from the input
        usernameOrEmail = usernameOrEmail.trim();
        password = password.trim();
        
        // Check if they're trying to login as admin first
        // Compare username (case-insensitive) and password (case-sensitive)
        if (ADMIN_USERNAME.equalsIgnoreCase(usernameOrEmail) && ADMIN_PASSWORD.equals(password)) {
            // Admin login successful - return admin user object
            return new User(ADMIN_USERNAME, ADMIN_EMAIL, ADMIN_PASSWORD, "ADMIN");
        }
        
        // Check all regular users in the database
        for (User user : users) {
            // Check if the input matches this user's username (case-insensitive)
            boolean usernameMatch = user.getUsername().equalsIgnoreCase(usernameOrEmail);
            // Check if the input matches this user's email (case-insensitive)
            boolean emailMatch = user.getEmail().equalsIgnoreCase(usernameOrEmail);
            
            // If username OR email matches, AND password matches, login is successful
            if ((usernameMatch || emailMatch) && user.getPassword().equals(password)) {
                return user; // Return the user object
            }
        }
        
        // If we get here, no matching user was found - login failed
        return null;
    }
    
    /**
     * Create a new user account
     * @param username The desired username
     * @param email The user's email address
     * @param password The user's password
     * @return User object if registration succeeded, null if it failed
     */
    public static User registerUser(String username, String email, String password) {
        // Check that all required fields were provided (not null)
        if (username == null || email == null || password == null) {
            return null; // Can't register without all fields
        }
        
        // Remove extra spaces from all inputs
        username = username.trim();
        email = email.trim();
        password = password.trim();
        
        // Check if username follows the rules (length, characters, etc.)
        if (!validateUsername(username)) {
            return null; // Username is invalid
        }
        
        // Check if email is in the correct format
        if (!validateEmail(email)) {
            return null; // Email format is invalid
        }
        
        // Check if password is long enough
        if (!validatePassword(password)) {
            return null; // Password is too short
        }
        
        // Make sure this username isn't already taken
        if (usernameExists(username)) {
            return null; // Username already exists
        }
        
        // Make sure this email isn't already registered
        if (emailExists(email)) {
            return null; // Email already registered
        }
        
        // All checks passed - create the new user account
        User newUser = new User(username, email, password, "USER"); // Create user as regular USER type
        users.add(newUser); // Add to in-memory list
        saveUserToFile(newUser); // Save to file so it persists
        
        return newUser; // Return the new user object
    }
    
    /**
     * Check if a username is already taken by someone else
     * @param username The username to check
     * @return true if username exists, false if it's available
     */
    public static boolean usernameExists(String username) {
        if (username == null) return false; // Null username doesn't exist
        
        // Convert to lowercase for case-insensitive comparison
        username = username.trim().toLowerCase();
        
        // Check if it's the reserved admin username
        if (ADMIN_USERNAME.equalsIgnoreCase(username)) {
            return true; // Admin username is always taken
        }
        
        // Check all users in the database
        for (User user : users) {
            // Compare usernames (both converted to lowercase)
            if (user.getUsername().toLowerCase().equals(username)) {
                return true; // Found a match - username is taken
            }
        }
        
        return false; // No match found - username is available
    }
    
    /**
     * Check if an email is already registered by someone else
     * @param email The email to check
     * @return true if email exists, false if it's available
     */
    public static boolean emailExists(String email) {
        if (email == null) return false; // Null email doesn't exist
        
        // Convert to lowercase for case-insensitive comparison
        email = email.trim().toLowerCase();
        
        // Check if it's the reserved admin email
        if (ADMIN_EMAIL.equalsIgnoreCase(email)) {
            return true; // Admin email is always taken
        }
        
        // Check all users in the database
        for (User user : users) {
            // Compare emails (both converted to lowercase)
            if (user.getEmail().toLowerCase().equals(email)) {
                return true; // Found a match - email is already registered
            }
        }
        
        return false; // No match found - email is available
    }
    
    /**
     * Check if an email address is in the correct format
     * @param email The email to validate
     * @return true if email format is valid, false if invalid
     */
    public static boolean validateEmail(String email) {
        // Check that email is not null or empty
        if (email == null || email.trim().isEmpty()) {
            return false; // Empty email is invalid
        }
        
        email = email.trim(); // Remove spaces
        
        // Basic format checks - must have @ symbol
        if (!email.contains("@")) {
            return false; // No @ means it's not an email
        }
        
        // Must have a dot (for domain like .com)
        if (!email.contains(".")) {
            return false; // No dot means invalid format
        }
        
        // Use regex pattern to check the full email format
        // Pattern checks: letters/numbers/symbols @ letters/numbers . letters/numbers
        return EMAIL_PATTERN.matcher(email).matches();
    }
    
    /**
     * Check if a password meets the minimum requirements
     * Password must be at least 8 characters and contain:
     * - At least one lowercase letter (a-z)
     * - At least one uppercase letter (A-Z)
     * - At least one special character from @#$
     * @param password The password to validate
     * @return true if password meets all requirements, false otherwise
     */
    public static boolean validatePassword(String password) {
        // Password must exist
        if (password == null || password.isEmpty()) {
            return false; // Null or empty password is invalid
        }
        
        // Password must be at least 8 characters long
        if (password.length() < 8) {
            return false; // Too short
        }
        
        // Check for at least one lowercase letter
        boolean hasLowercase = false;
        // Check for at least one uppercase letter
        boolean hasUppercase = false;
        // Check for at least one special character from @#$
        boolean hasSpecial = false;
        
        // Loop through each character in the password
        for (char c : password.toCharArray()) {
            if (Character.isLowerCase(c)) {
                hasLowercase = true; // Found a lowercase letter
            } else if (Character.isUpperCase(c)) {
                hasUppercase = true; // Found an uppercase letter
            } else if (c == '@' || c == '#' || c == '$') {
                hasSpecial = true; // Found a special character
            }
        }
        
        // All three requirements must be met
        return hasLowercase && hasUppercase && hasSpecial;
    }
    
    /**
     * Check password strength and return a strength level
     * @param password The password to check
     * @return "small", "easy", "medium", or "hard" based on password strength
     */
    public static String getPasswordStrength(String password) {
        // If password is null or empty, it's "small" (weakest)
        if (password == null || password.isEmpty()) {
            return "small";
        }
        
        int length = password.length();
        boolean hasLowercase = false;
        boolean hasUppercase = false;
        boolean hasSpecial = false;
        boolean hasNumber = false;
        
        // Check what types of characters are in the password
        for (char c : password.toCharArray()) {
            if (Character.isLowerCase(c)) {
                hasLowercase = true;
            } else if (Character.isUpperCase(c)) {
                hasUppercase = true;
            } else if (c == '@' || c == '#' || c == '$') {
                hasSpecial = true;
            } else if (Character.isDigit(c)) {
                hasNumber = true;
            }
        }
        
        // Calculate strength score
        int score = 0;
        
        // Length contributes to score
        if (length >= 8) score += 1; // Minimum length met
        if (length >= 12) score += 1; // Good length
        if (length >= 16) score += 1; // Very long
        
        // Character variety contributes to score
        if (hasLowercase) score += 1;
        if (hasUppercase) score += 1;
        if (hasSpecial) score += 1;
        if (hasNumber) score += 1;
        
        // Determine strength level based on score
        if (score <= 2) {
            return "small"; // Weak password
        } else if (score <= 4) {
            return "easy"; // Easy/medium-weak password
        } else if (score <= 6) {
            return "medium"; // Medium strength password
        } else {
            return "hard"; // Strong password
        }
    }
    
    /**
     * Check if a username meets the requirements
     * @param username The username to validate
     * @return true if username is valid, false if invalid
     */
    public static boolean validateUsername(String username) {
        // Check that username is not null or empty
        if (username == null || username.trim().isEmpty()) {
            return false; // Empty username is invalid
        }
        
        username = username.trim(); // Remove spaces
        
        // Check length - must be between 3 and 20 characters
        if (username.length() < 3 || username.length() > 20) {
            return false; // Too short or too long
        }
        
        // Check that username only contains letters and numbers (no spaces or special chars)
        // The pattern ^[A-Za-z0-9]+$ means: start to end, only letters and numbers
        if (!username.matches("^[A-Za-z0-9]+$")) {
            return false; // Contains invalid characters
        }
        
        // Username cannot be the same as admin username
        if (ADMIN_USERNAME.equalsIgnoreCase(username)) {
            return false; // Admin username is reserved
        }
        
        return true; // All checks passed - username is valid
    }
    
    /**
     * Save a user account to the users.txt file
     * This appends the user to the end of the file (doesn't overwrite existing users)
     * @param user The user object to save to the file
     */
    public static void saveUserToFile(User user) {
        try {
            File file = new File(getUsersFile()); // Get the file path
            // Open file in append mode (true) - adds to end instead of overwriting
            FileWriter writer = new FileWriter(file, true);
            BufferedWriter bufferedWriter = new BufferedWriter(writer);
            
            // Write the user's data in file format (username|email|password|userType)
            bufferedWriter.write(user.toFileFormat());
            bufferedWriter.newLine(); // Add a newline so next user goes on new line
            
            bufferedWriter.close(); // Close the file when done
            
        } catch (IOException e) {
            // If writing fails, print an error message
            System.err.println("Error saving user to file: " + e.getMessage());
        }
    }
    
    /**
     * Get a copy of all users in the system
     * Returns a copy (not the original list) so the original can't be modified
     * @return A list of all User objects
     */
    public static List<User> getAllUsers() {
        // Return a new ArrayList copy so the original list can't be accidentally modified
        return new ArrayList<>(users);
    }
}


