package services;

import model.*;
import filehandler.FileHandler;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class AuthService {
    private Map<String, User> users;
    private FileHandler fileHandler;
    private User currentUser;
    private static final String USERS_FILE = "data/users.txt";

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    public AuthService(FileHandler fileHandler) {
        this.fileHandler = fileHandler;
        this.users = new HashMap<>();
        this.currentUser = null;
        loadUsers();
    }

    private void loadUsers() {
        try {
            List<String> lines = fileHandler.readFile(USERS_FILE);
            users.clear();

            for (String line : lines) {
                if (line != null && !line.trim().isEmpty()) {
                    try {
                        User user = User.fromString(line);
                        users.put(user.getUsername(), user);
                    } catch (Exception e) {
                        System.err.println("Error parsing user: " + line);
                    }
                }
            }
            System.out.println("Loaded " + users.size() + " users.");
        } catch (Exception e) {
            System.out.println("No existing users found. Starting fresh.");
            users = new HashMap<>();
        }
    }

    private void saveUsers() {
        try {
            List<String> lines = users.values().stream()
                    .map(User::toString)
                    .collect(Collectors.toList());
            fileHandler.writeFile(USERS_FILE, lines);
        } catch (Exception e) {
            System.err.println("Error saving users: " + e.getMessage());
        }
    }

    public boolean register(String username, String password, String email) {
        if (username == null || username.trim().isEmpty()) {
            System.out.println("Error: Username cannot be empty.");
            return false;
        }

        username = username.trim();

        if (username.length() < 3) {
            System.out.println("Error: Username must be at least 3 characters long.");
            return false;
        }

        if (username.length() > 20) {
            System.out.println("Error: Username cannot exceed 20 characters.");
            return false;
        }

        if (!username.matches("^[a-zA-Z0-9_]+$")) {
            System.out.println("Error: Username can only contain letters, numbers, and underscores.");
            return false;
        }

        if (users.containsKey(username)) {
            System.out.println("Error: Username already exists.");
            return false;
        }

        if (password == null || password.length() < 6) {
            System.out.println("Error: Password must be at least 6 characters long.");
            return false;
        }

        if (password.length() > 50) {
            System.out.println("Error: Password cannot exceed 50 characters.");
            return false;
        }

        if (email == null || email.trim().isEmpty()) {
            System.out.println("Error: Email cannot be empty.");
            return false;
        }

        email = email.trim().toLowerCase();

        if (!EMAIL_PATTERN.matcher(email).matches()) {
            System.out.println("Error: Invalid email format.");
            return false;
        }

        for (User user : users.values()) {
            if (user.getEmail().equalsIgnoreCase(email)) {
                System.out.println("Error: Email already registered.");
                return false;
            }
        }

        User newUser = new User(username, password, email);
        users.put(username, newUser);
        saveUsers();

        System.out.println("Registration successful! Welcome, " + username + "!");
        return true;
    }

    public boolean login(String username, String password) {
        if (username == null || username.trim().isEmpty()) {
            System.out.println("Error: Username cannot be empty.");
            return false;
        }

        if (password == null || password.trim().isEmpty()) {
            System.out.println("Error: Password cannot be empty.");
            return false;
        }

        User user = users.get(username.trim());

        if (user == null) {
            System.out.println("Error: User not found.");
            return false;
        }

        if (!user.getPassword().equals(password)) {
            System.out.println("Error: Incorrect password.");
            return false;
        }

        currentUser = user;
        System.out.println("Login successful! Welcome back, " + username + "!");
        return true;
    }

    public void logout() {
        if (currentUser != null) {
            System.out.println("Goodbye, " + currentUser.getUsername() + "!");
            currentUser = null;
        } else {
            System.out.println("No user is currently logged in.");
        }
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public String getCurrentUsername() {
        return currentUser != null ? currentUser.getUsername() : null;
    }

    public boolean changePassword(String oldPassword, String newPassword) {
        if (currentUser == null) {
            System.out.println("Error: No user logged in.");
            return false;
        }

        if (!currentUser.getPassword().equals(oldPassword)) {
            System.out.println("Error: Incorrect old password.");
            return false;
        }

        if (newPassword == null || newPassword.length() < 6) {
            System.out.println("Error: New password must be at least 6 characters long.");
            return false;
        }

        if (newPassword.length() > 50) {
            System.out.println("Error: New password cannot exceed 50 characters.");
            return false;
        }

        if (oldPassword.equals(newPassword)) {
            System.out.println("Error: New password must be different from old password.");
            return false;
        }

        String username = currentUser.getUsername();
        String email = currentUser.getEmail();

        users.remove(username);

        User updatedUser = new User(username, newPassword, email);
        updatedUser.setName(currentUser.getName());
        updatedUser.setBio(currentUser.getBio());
        updatedUser.setLocation(currentUser.getLocation());
        updatedUser.setProfilePicture(currentUser.getProfilePicture());
        updatedUser.setDateOfBirth(currentUser.getDateOfBirth());

        for (String friend : currentUser.getFriends()) {
            updatedUser.addFriend(friend);
        }
        for (String request : currentUser.getPendingRequests()) {
            updatedUser.addPendingRequest(request);
        }
        for (String request : currentUser.getSentRequests()) {
            updatedUser.addSentRequest(request);
        }

        users.put(username, updatedUser);
        currentUser = updatedUser;
        saveUsers();

        System.out.println("Password changed successfully!");
        return true;
    }

    public boolean deleteAccount(String username) {
        if (username == null || username.isEmpty()) {
            return false;
        }

        User removedUser = users.remove(username);

        if (removedUser != null) {
            saveUsers();

            if (currentUser != null && currentUser.getUsername().equals(username)) {
                logout();
            }

            System.out.println("Account deleted successfully: " + username);
            return true;
        }

        return false;
    }

    public User getUserByUsername(String username) {
        return users.get(username);
    }

    public boolean usernameExists(String username) {
        return users.containsKey(username);
    }

    public boolean emailExists(String email) {
        if (email == null) return false;

        String normalizedEmail = email.trim().toLowerCase();
        return users.values().stream()
                .anyMatch(user -> user.getEmail().equalsIgnoreCase(normalizedEmail));
    }

    public Map<String, User> getAllUsers() {
        return new HashMap<>(users);
    }

    public int getUserCount() {
        return users.size();
    }

    public List<User> searchUsers(String query) {
        if (query == null || query.trim().isEmpty()) {
            return new ArrayList<>();
        }

        String searchQuery = query.toLowerCase();

        return users.values().stream()
                .filter(user ->
                        user.getUsername().toLowerCase().contains(searchQuery) ||
                                user.getName().toLowerCase().contains(searchQuery)
                )
                .collect(Collectors.toList());
    }

    public boolean isValidEmail(String email) {
        if (email == null) return false;
        return EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public boolean isValidUsername(String username) {
        if (username == null) return false;

        String trimmed = username.trim();
        return trimmed.length() >= 3 &&
                trimmed.length() <= 20 &&
                trimmed.matches("^[a-zA-Z0-9_]+$");
    }

    public void displayCurrentUserInfo() {
        if (currentUser == null) {
            System.out.println("No user logged in.");
            return;
        }

        System.out.println("\n===== Current User =====");
        System.out.println("Username: " + currentUser.getUsername());
        System.out.println("Name: " + currentUser.getName());
        System.out.println("Email: " + currentUser.getEmail());
        System.out.println("Friends: " + currentUser.getFriendsCount());
        System.out.println("========================\n");
    }

    public boolean resetPassword(String username, String newPassword) {
        User user = users.get(username);

        if (user == null) {
            System.out.println("Error: User not found.");
            return false;
        }

        if (newPassword == null || newPassword.length() < 6) {
            System.out.println("Error: Password must be at least 6 characters long.");
            return false;
        }

        users.remove(username);

        User updatedUser = new User(username, newPassword, user.getEmail());
        updatedUser.setName(user.getName());
        updatedUser.setBio(user.getBio());
        updatedUser.setLocation(user.getLocation());
        updatedUser.setProfilePicture(user.getProfilePicture());
        updatedUser.setDateOfBirth(user.getDateOfBirth());

        for (String friend : user.getFriends()) {
            updatedUser.addFriend(friend);
        }
        for (String request : user.getPendingRequests()) {
            updatedUser.addPendingRequest(request);
        }
        for (String request : user.getSentRequests()) {
            updatedUser.addSentRequest(request);
        }

        users.put(username, updatedUser);

        if (currentUser != null && currentUser.getUsername().equals(username)) {
            currentUser = updatedUser;
        }

        saveUsers();
        System.out.println("Password reset successfully for " + username);
        return true;
    }

    public void refreshCurrentUser() {
        if (currentUser != null) {
            String username = currentUser.getUsername();
            currentUser = users.get(username);
        }
    }
}
