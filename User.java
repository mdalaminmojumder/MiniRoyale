package miniroyale;

/**
 * User model for authentication
 */
public class User {
    private String username;
    private String password;
    private int wins;
    private int losses;
    private int level;
    private int experience;
    
    public User(String username, String password) {
        this.username = username;
        this.password = password;
        this.wins = 0;
        this.losses = 0;
        this.level = 1;
        this.experience = 0;
    }
    
    public User(String username, String password, int wins, int losses, int level, int exp) {
        this.username = username;
        this.password = password;
        this.wins = wins;
        this.losses = losses;
        this.level = level;
        this.experience = exp;
    }
    
    // Getters
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public int getWins() { return wins; }
    public int getLosses() { return losses; }
    public int getLevel() { return level; }
    public int getExperience() { return experience; }
    
    // Game actions
    public void addWin() {
        wins++;
        addExperience(100);
    }
    
    public void addLoss() {
        losses++;
        addExperience(25);
    }
    
    public void addExperience(int exp) {
        experience += exp;
        // Level up every 500 XP
        while (experience >= 500) {
            experience -= 500;
            level++;
        }
    }
    
    public double getWinRate() {
        int total = wins + losses;
        return total == 0 ? 0 : (double) wins / total * 100;
    }
    
    // Serialization format: username,password,wins,losses,level,exp
    public String toFileString() {
        return username + "," + password + "," + wins + "," + losses + "," + level + "," + experience;
    }
    
    public static User fromFileString(String line) {
        String[] parts = line.split(",");
        if (parts.length == 6) {
            return new User(
                parts[0],
                parts[1],
                Integer.parseInt(parts[2]),
                Integer.parseInt(parts[3]),
                Integer.parseInt(parts[4]),
                Integer.parseInt(parts[5])
            );
        }
        return null;
    }
}
