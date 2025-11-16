package services;

import model.User;
import model.Post;
import filehandler.FileHandler;
import java.util.*;
import java.util.stream.Collectors;
import java.text.SimpleDateFormat;
import java.text.ParseException;

public class ProfileService {
    private Map<String, User> users;
    private FileHandler fileHandler;
    private PostService postService;
    private static final String USERS_FILE = "data/users.txt";
    
    public ProfileService(Map<String, User> users, FileHandler fileHandler, PostService postService) {
        this.users = users;
        this.fileHandler = fileHandler;
        this.postService = postService;
    }
    
    

    public boolean updateName(String username, String newName) {
        User user = users.get(username);
        
        if (user == null) {
            System.out.println("Error: User not found.");
            return false;
        }
        
        if (newName == null || newName.trim().isEmpty()) {
            System.out.println("Error: Name cannot be empty.");
            return false;
        }
        
        user.setName(newName.trim());
        saveUsers();
        System.out.println("Name updated successfully!");
        return true;
    }

    public boolean updateBio(String username, String newBio) {
        User user = users.get(username);
        
        if (user == null) {
            System.out.println("Error: User not found.");
            return false;
        }
        
        if (newBio == null) {
            newBio = "";
        }
        
        if (newBio.length() > 500) {
            System.out.println("Error: Bio cannot exceed 500 characters.");
            return false;
        }
        
        user.setBio(newBio.trim());
        saveUsers();
        System.out.println("Bio updated successfully!");
        return true;
    }

    public boolean updateLocation(String username, String newLocation) {
        User user = users.get(username);
        
        if (user == null) {
            System.out.println("Error: User not found.");
            return false;
        }
        
        if (newLocation == null) {
            newLocation = "";
        }
        
        user.setLocation(newLocation.trim());
        saveUsers();
        System.out.println("Location updated successfully!");
        return true;
    }

    public boolean updateProfilePicture(String username, String picturePath) {
        User user = users.get(username);
        
        if (user == null) {
            System.out.println("Error: User not found.");
            return false;
        }
        
        if (picturePath == null || picturePath.trim().isEmpty()) {
            picturePath = "default.png";
        }
        
        user.setProfilePicture(picturePath.trim());
        saveUsers();
        System.out.println("Profile picture updated successfully!");
        return true;
    }
    

    public boolean updateDateOfBirth(String username, String dateOfBirth) {
        User user = users.get(username);
        
        if (user == null) {
            System.out.println("Error: User not found.");
            return false;
        }
        

        if (dateOfBirth != null && !dateOfBirth.trim().isEmpty()) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
            sdf.setLenient(false);
            try {
                Date dob = sdf.parse(dateOfBirth);

                if (dob.after(new Date())) {
                    System.out.println("Error: Date of birth cannot be in the future.");
                    return false;
                }

                Calendar minAge = Calendar.getInstance();
                minAge.add(Calendar.YEAR, -13);
                if (dob.after(minAge.getTime())) {
                    System.out.println("Error: You must be at least 13 years old.");
                    return false;
                }
                
            } catch (ParseException e) {
                System.out.println("Error: Invalid date format. Use dd/MM/yyyy (e.g., 15/03/1995).");
                return false;
            }
        }
        
        user.setDateOfBirth(dateOfBirth == null ? "" : dateOfBirth.trim());
        saveUsers();
        System.out.println("Date of birth updated successfully!");
        return true;
    }

    public User getProfile(String username) {
        return users.get(username);
    }

    public void viewProfile(String username, String viewerUsername) {
        User user = users.get(username);
        
        if (user == null) {
            System.out.println("Error: User not found.");
            return;
        }
        
        boolean isOwnProfile = username.equals(viewerUsername);
        
        System.out.println("\n╔════════════════════════════════════════╗");
        System.out.println("║          USER PROFILE                  ║");
        System.out.println("╚════════════════════════════════════════╝");
        System.out.println();
        System.out.println("👤 Username: @" + user.getUsername());
        System.out.println("📝 Name: " + user.getName());
        System.out.println("📧 Email: " + (isOwnProfile ? user.getEmail() : "[Hidden]"));
        System.out.println("📷 Profile Picture: " + user.getProfilePicture());
        System.out.println();
        System.out.println("Bio:");
        System.out.println(user.getBio().isEmpty() ? "  No bio yet." : "  " + user.getBio());
        System.out.println();
        System.out.println("📍 Location: " + (user.getLocation().isEmpty() ? "Not specified" : user.getLocation()));
        
        if (isOwnProfile && !user.getDateOfBirth().isEmpty()) {
            System.out.println("🎂 Date of Birth: " + user.getDateOfBirth());
        }
        
        System.out.println();
        System.out.println("👥 Friends: " + user.getFriendsCount());
        
        if (postService != null) {
            int postCount = postService.getPostsByUser(username).size();
            System.out.println("📝 Posts: " + postCount);
        }
        
        System.out.println("\n════════════════════════════════════════\n");
    }

    public String getProfileSummary(String username) {
        User user = users.get(username);
        
        if (user == null) {
            return "User not found.";
        }
        
        return String.format("@%s (%s) | %d friends | %s",
                user.getUsername(),
                user.getName(),
                user.getFriendsCount(),
                user.getBio().isEmpty() ? "No bio" : user.getBio().substring(0, Math.min(50, user.getBio().length())) + "...");
    }
    

    public void displayEditOptions() {
        System.out.println("\n===== Edit Profile =====");
        System.out.println("1. Update Name");
        System.out.println("2. Update Bio");
        System.out.println("3. Update Location");
        System.out.println("4. Update Profile Picture");
        System.out.println("5. Update Date of Birth");
        System.out.println("6. View Current Profile");
        System.out.println("0. Back");
        System.out.println("========================");
    }

    public Map<String, Object> getUserStatistics(String username) {
        User user = users.get(username);
        Map<String, Object> stats = new HashMap<>();
        
        if (user == null) {
            return stats;
        }
        
        stats.put("username", user.getUsername());
        stats.put("name", user.getName());
        stats.put("friends_count", user.getFriendsCount());
        stats.put("pending_requests", user.getPendingRequests().size());
        stats.put("sent_requests", user.getSentRequests().size());
        
        if (postService != null) {
            List<Post> userPosts = postService.getPostsByUser(username);
            int totalLikes = userPosts.stream()
                    .mapToInt(Post::getLikesCount)
                    .sum();
            int totalComments = userPosts.stream()
                    .mapToInt(Post::getCommentCount)
                    .sum();
            int totalShares = userPosts.stream()
                    .mapToInt(Post::getSharesCount)
                    .sum();
            
            stats.put("posts_count", userPosts.size());
            stats.put("total_likes", totalLikes);
            stats.put("total_comments", totalComments);
            stats.put("total_shares", totalShares);
            stats.put("average_likes_per_post", userPosts.isEmpty() ? 0 : totalLikes / userPosts.size());
        }
        
        return stats;
    }
    public void displayUserStatistics(String username) {
        Map<String, Object> stats = getUserStatistics(username);
        
        if (stats.isEmpty()) {
            System.out.println("Error: User not found.");
            return;
        }
        
        System.out.println("\n╔════════════════════════════════════════╗");
        System.out.println("║        USER STATISTICS                 ║");
        System.out.println("╚════════════════════════════════════════╝");
        System.out.println();
        System.out.println("📊 Profile Stats:");
        System.out.println("   • Friends: " + stats.get("friends_count"));
        System.out.println("   • Pending Friend Requests: " + stats.get("pending_requests"));
        System.out.println("   • Sent Friend Requests: " + stats.get("sent_requests"));
        
        if (stats.containsKey("posts_count")) {
            System.out.println();
            System.out.println("📝 Content Stats:");
            System.out.println("   • Total Posts: " + stats.get("posts_count"));
            System.out.println("   • Total Likes Received: " + stats.get("total_likes"));
            System.out.println("   • Total Comments Received: " + stats.get("total_comments"));
            System.out.println("   • Total Shares: " + stats.get("total_shares"));
            System.out.println("   • Average Likes per Post: " + stats.get("average_likes_per_post"));
        }
        
        System.out.println("\n════════════════════════════════════════\n");
    }

    public boolean isProfileComplete(String username) {
        User user = users.get(username);
        
        if (user == null) {
            return false;
        }
        
        return !user.getName().equals(user.getUsername()) &&
               !user.getBio().isEmpty() &&
               !user.getLocation().isEmpty() &&
               !user.getDateOfBirth().isEmpty() &&
               !user.getProfilePicture().equals("default.png");
    }
    

    public int getProfileCompletionPercentage(String username) {
        User user = users.get(username);
        
        if (user == null) {
            return 0;
        }
        
        int completed = 0;
        int total = 5;
        
        if (!user.getName().equals(user.getUsername())) completed++;
        if (!user.getBio().isEmpty()) completed++;
        if (!user.getLocation().isEmpty()) completed++;
        if (!user.getDateOfBirth().isEmpty()) completed++;
        if (!user.getProfilePicture().equals("default.png")) completed++;
        
        return (completed * 100) / total;
    }

    public void displayProfileCompletion(String username) {
        int percentage = getProfileCompletionPercentage(username);
        
        System.out.println("\n📊 Profile Completion: " + percentage + "%");
        
        if (percentage < 100) {
            System.out.println("Complete your profile to connect better with friends!");
            User user = users.get(username);
            if (user != null) {
                System.out.println("\nMissing:");
                if (user.getName().equals(user.getUsername())) 
                    System.out.println("  • Full Name");
                if (user.getBio().isEmpty()) 
                    System.out.println("  • Bio");
                if (user.getLocation().isEmpty()) 
                    System.out.println("  • Location");
                if (user.getDateOfBirth().isEmpty()) 
                    System.out.println("  • Date of Birth");
                if (user.getProfilePicture().equals("default.png")) 
                    System.out.println("  • Profile Picture");
            }
        } else {
            System.out.println("✅ Your profile is complete!");
        }
        System.out.println();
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

    public List<User> getAllUsers() {
        return new ArrayList<>(users.values());
    }

    public List<User> getTopUsersByFriends(int limit) {
        return users.values().stream()
                .sorted((u1, u2) -> Integer.compare(u2.getFriendsCount(), u1.getFriendsCount()))
                .limit(limit)
                .collect(Collectors.toList());
    }
}