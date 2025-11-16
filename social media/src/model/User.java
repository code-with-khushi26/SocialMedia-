package model;
import java.util.*;

public class User {
    private String username;
    private String password;
    private String email;

    private String name;
    private String profilePicture;
    private String bio;
    private String location;
    private String dateOfBirth;

    private Set<String> friends;
    private Set<String> pendingRequests;
    private Set<String> sentRequests;
    

    public User(String username, String password, String email) {
        this.username = username;
        this.password = password;
        this.email = email;
        this.name = username;
        this.profilePicture = "default.png";
        this.bio = "";
        this.location = "";
        this.dateOfBirth = "";
        this.friends = new HashSet<>();
        this.pendingRequests = new HashSet<>();
        this.sentRequests = new HashSet<>();
    }
    public User(String username, String password, String email, String name, 
                String profilePicture, String bio, String location, String dateOfBirth,
                Set<String> friends, Set<String> pendingRequests, Set<String> sentRequests) {
        this.username = username;
        this.password = password;
        this.email = email;
        this.name = name;
        this.profilePicture = profilePicture;
        this.bio = bio;
        this.location = location;
        this.dateOfBirth = dateOfBirth;
        this.friends = friends != null ? friends : new HashSet<>();
        this.pendingRequests = pendingRequests != null ? pendingRequests : new HashSet<>();
        this.sentRequests = sentRequests != null ? sentRequests : new HashSet<>();
    }

    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getEmail() { return email; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getProfilePicture() { return profilePicture; }
    public void setProfilePicture(String profilePicture) { 
        this.profilePicture = profilePicture; 
    }
    
    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }
    
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    
    public String getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(String dateOfBirth) { this.dateOfBirth = dateOfBirth; }
    

    public Set<String> getFriends() { return new HashSet<>(friends); }
    public Set<String> getPendingRequests() { return new HashSet<>(pendingRequests); }
    public Set<String> getSentRequests() { return new HashSet<>(sentRequests); }
    
    public int getFriendsCount() { return friends.size(); }

    
    

    public void addFriend(String username) {
        friends.add(username);
    }
    
    public void removeFriend(String username) {
        friends.remove(username);
    }
    
    public boolean isFriend(String username) {
        return friends.contains(username);
    }
    

    public void addPendingRequest(String username) {
        pendingRequests.add(username);
    }
    
    public void removePendingRequest(String username) {
        pendingRequests.remove(username);
    }
    
    public boolean hasPendingRequestFrom(String username) {
        return pendingRequests.contains(username);
    }
    

    public void addSentRequest(String username) {
        sentRequests.add(username);
    }
    
    public void removeSentRequest(String username) {
        sentRequests.remove(username);
    }
    
    public boolean hasSentRequestTo(String username) {
        return sentRequests.contains(username);
    }
    

    public String getProfileSummary() {
        StringBuilder sb = new StringBuilder();
        sb.append("Username: ").append(username).append("\n");
        sb.append("Name: ").append(name).append("\n");
        sb.append("Email: ").append(email).append("\n");
        sb.append("Bio: ").append(bio.isEmpty() ? "No bio yet" : bio).append("\n");
        sb.append("Location: ").append(location.isEmpty() ? "Not specified" : location).append("\n");
        sb.append("Friends: ").append(friends.size()).append("\n");
        return sb.toString();
    }
    

    @Override
    public String toString() {
        return username + "|" + 
               password + "|" + 
               email + "|" + 
               name + "|" + 
               profilePicture + "|" + 
               bio.replace("|", "&#124;") + "|" +
               location + "|" + 
               dateOfBirth + "|" +
               String.join(";", friends) + "|" +
               String.join(";", pendingRequests) + "|" +
               String.join(";", sentRequests);
    }
    

    public static User fromString(String line) {
        String[] parts = line.split("\\|");
        
        String username = parts[0];
        String password = parts[1];
        String email = parts[2];
        String name = parts.length > 3 ? parts[3] : username;
        String profilePicture = parts.length > 4 ? parts[4] : "default.png";
        String bio = parts.length > 5 ? parts[5].replace("&#124;", "|") : "";
        String location = parts.length > 6 ? parts[6] : "";
        String dateOfBirth = parts.length > 7 ? parts[7] : "";
        
        Set<String> friends = new HashSet<>();
        if (parts.length > 8 && !parts[8].isEmpty()) {
            friends.addAll(Arrays.asList(parts[8].split(";")));
        }
        
        Set<String> pendingRequests = new HashSet<>();
        if (parts.length > 9 && !parts[9].isEmpty()) {
            pendingRequests.addAll(Arrays.asList(parts[9].split(";")));
        }
        
        Set<String> sentRequests = new HashSet<>();
        if (parts.length > 10 && !parts[10].isEmpty()) {
            sentRequests.addAll(Arrays.asList(parts[10].split(";")));
        }
        
        return new User(username, password, email, name, profilePicture, 
                       bio, location, dateOfBirth, friends, pendingRequests, sentRequests);
    }
}