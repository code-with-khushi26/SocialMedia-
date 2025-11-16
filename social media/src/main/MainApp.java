package main;

import filehandler.FileHandler;
import model.*;
import services.*;
import java.util.*;

public class MainApp {
    private static Scanner scanner = new Scanner(System.in);
    private static FileHandler fileHandler;
    private static AuthService authService;
    private static PostService postService;
    private static CommentService commentService;
    private static NotificationService notificationService;
    private static FriendService friendService;
    private static ProfileService profileService;
    private static KeywordFilter keywordFilter;

    public static void main(String[] args) {
        initializeServices();
        showWelcomeScreen();

        while (true) {
            if (!authService.isLoggedIn()) {
                showLoginMenu();
            } else {
                showMainMenu();
            }
        }
    }

    private static void initializeServices() {
        System.out.println("Initializing Social Media Application...");
        fileHandler = new FileHandler();
        notificationService = new NotificationService(fileHandler);
        keywordFilter = new KeywordFilter(fileHandler);
        authService = new AuthService(fileHandler);
        postService = new PostService(fileHandler, keywordFilter,
                authService.getAllUsers(), notificationService);
        commentService = new CommentService(fileHandler, notificationService, keywordFilter);
        friendService = new FriendService(authService.getAllUsers(),
                notificationService, fileHandler);
        profileService = new ProfileService(authService.getAllUsers(),
                fileHandler, postService);
        System.out.println("Initialization complete!\n");
    }

    private static void showWelcomeScreen() {
        System.out.println("\n╔════════════════════════════════════════╗");
        System.out.println("║   WELCOME TO SOCIAL MEDIA PLATFORM     ║");
        System.out.println("║        Connect • Share • Engage        ║");
        System.out.println("╚════════════════════════════════════════╝\n");
    }

    private static void showLoginMenu() {
        System.out.println("\n===== Login Menu =====");
        System.out.println("1. Login");
        System.out.println("2. Register");
        System.out.println("3. Exit");
        System.out.print("Choose an option: ");

        String choice = scanner.nextLine().trim();

        switch (choice) {
            case "1": handleLogin(); break;
            case "2": handleRegister(); break;
            case "3": handleExit(); break;
            default: System.out.println("Invalid option. Please try again.");
        }
    }

    private static void handleLogin() {
        System.out.println("\n----- Login -----");
        System.out.print("Username: ");
        String username = scanner.nextLine().trim();
        System.out.print("Password: ");
        String password = scanner.nextLine().trim();

        if (authService.login(username, password)) {
            showNotificationSummary();
        }
    }

    private static void handleRegister() {
        System.out.println("\n----- Register New Account -----");
        System.out.print("Username (3-20 characters, alphanumeric & underscore): ");
        String username = scanner.nextLine().trim();
        System.out.print("Password (minimum 6 characters): ");
        String password = scanner.nextLine().trim();
        System.out.print("Email: ");
        String email = scanner.nextLine().trim();

        authService.register(username, password, email);
    }

    private static void showMainMenu() {
        System.out.println("\n╔════════════════════════════════════════╗");
        System.out.println("║          MAIN MENU                     ║");
        System.out.println("╚════════════════════════════════════════╝");
        System.out.println("1.  📰 View Feed");
        System.out.println("2.  ✍️  Create Post");
        System.out.println("3.  👤 My Profile");
        System.out.println("4.  👥 Friends");
        System.out.println("5.  🔔 Notifications (" + notificationService.getUnreadCount(authService.getCurrentUsername()) + ")");
        System.out.println("6.  🔍 Search");
        System.out.println("7.  📊 My Statistics");
        System.out.println("8.  ⚙️  Settings");
        System.out.println("9.  🚪 Logout");
        System.out.print("Choose an option: ");

        String choice = scanner.nextLine().trim();

        switch (choice) {
            case "1": viewFeed(); break;
            case "2": createPost(); break;
            case "3": viewMyProfile(); break;
            case "4": friendsMenu(); break;
            case "5": notificationsMenu(); break;
            case "6": searchMenu(); break;
            case "7": viewMyStatistics(); break;
            case "8": settingsMenu(); break;
            case "9": authService.logout(); break;
            default: System.out.println("Invalid option. Please try again.");
        }
    }

    private static void viewFeed() {
        String username = authService.getCurrentUsername();
        List<Post> feed = postService.getFeedForUser(username);

        if (feed.isEmpty()) {
            System.out.println("\n📭 Your feed is empty. Add friends or create posts!");
            return;
        }

        System.out.println("\n╔════════════════════════════════════════╗");
        System.out.println("║          YOUR FEED                     ║");
        System.out.println("╚════════════════════════════════════════╝");

        for (int i = 0; i < feed.size(); i++) {
            Post post = feed.get(i);

            System.out.println("\n[" + (i + 1) + "] @" + post.getAuthor().getUsername() + " • " + post.getVisibility());
            System.out.println("    " + post.getPostPreview(100));
            System.out.println("    " + post.getEngagementSummary());
            if (post.isLikedBy(username)) {
                System.out.println("    ❤️ You liked this");
            }
        }

        System.out.println("\n─────────────────────────────────────────");
        System.out.print("Enter post number to view details (or 0 to go back): ");

        try {
            int postNum = Integer.parseInt(scanner.nextLine().trim());
            if (postNum > 0 && postNum <= feed.size()) {
                viewPostDetails(feed.get(postNum - 1));
            }
        } catch (Exception e) { /* Return to main menu */ }
    }

    private static void viewPostDetails(Post post) {
        String username = authService.getCurrentUsername();

        while (true) {
            postService.displayPost(post, username);
            commentService.displayCommentsForPost(post.getPostId());

            System.out.println("\n1. ❤️  Like/Unlike");
            System.out.println("2. 💬 Comment");
            System.out.println("3. 🔄 Share");

            if (post.getAuthor().getUsername().equals(username)) {
                System.out.println("4. 🗑️  Delete Post");
            }
            System.out.println("0. Back");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    if (post.isLikedBy(username)) {
                        postService.unlikePost(post.getPostId(), username);
                    } else {
                        postService.likePost(post.getPostId(), username);
                    }
                    post = postService.getPostById(post.getPostId());
                    break;
                case "2":
                    System.out.print("Enter your comment: ");
                    String comment = scanner.nextLine().trim();
                    commentService.addComment(post.getPostId(), username, comment, post);
                    postService.savePosts();
                    post = postService.getPostById(post.getPostId());
                    break;
                case "3":
                    postService.sharePost(post.getPostId(), username);
                    post = postService.getPostById(post.getPostId());
                    break;
                case "4":

                    if (post.getAuthor().getUsername().equals(username)) {
                        System.out.print("Are you sure you want to delete this post? (yes/no): ");
                        if (scanner.nextLine().trim().equalsIgnoreCase("yes")) {
                            postService.deletePost(post.getPostId(), username);
                            commentService.deleteCommentsForPost(post.getPostId());
                            return;
                        }
                    }
                    break;
                case "0": return;
                default: System.out.println("Invalid option.");
            }
        }
    }

    private static void createPost() {
        System.out.println("\n----- Create New Post -----");
        System.out.print("Enter post content: ");
        String content = scanner.nextLine().trim();

        if (content.isEmpty()) {
            System.out.println("Post content cannot be empty.");
            return;
        }

        System.out.print("Choose type (1.TEXT, 2.IMAGE, 3.VIDEO) [1]: ");
        String typeChoice = scanner.nextLine().trim();

        String postType = "TEXT";
        String mediaUrl = "";

        if (typeChoice.equals("2")) { postType = "IMAGE"; }
        else if (typeChoice.equals("3")) { postType = "VIDEO"; }

        if (!postType.equals("TEXT")) {
            System.out.print("Enter media URL: ");
            mediaUrl = scanner.nextLine().trim();
        }

        System.out.print("Choose visibility (1.PUBLIC, 2.FRIENDS, 3.PRIVATE) [1]: ");
        String visChoice = scanner.nextLine().trim();

        String visibility = "PUBLIC";
        if (visChoice.equals("2")) visibility = "FRIENDS";
        else if (visChoice.equals("3")) visibility = "PRIVATE";


        User author = authService.getCurrentUser();
        Post post = postService.createPost(author, content, postType, mediaUrl, visibility);

        if (post != null) {
            System.out.print("Add location? (optional): ");
            String location = scanner.nextLine().trim();
            if (!location.isEmpty()) {
                post.setLocation(location);
                postService.savePosts();
            }
        }
    }

    private static void viewMyProfile() {
        String username = authService.getCurrentUsername();

        while (true) {
            profileService.viewProfile(username, username);
            profileService.displayProfileCompletion(username);

            System.out.println("1. Edit Profile");
            System.out.println("2. View My Posts");
            System.out.println("3. View Statistics");
            System.out.println("0. Back");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1": editProfile(); break;
                case "2": viewMyPosts(); break;
                case "3": profileService.displayUserStatistics(username); break;
                case "0": return;
                default: System.out.println("Invalid option.");
            }
        }
    }

    private static void editProfile() {
        String username = authService.getCurrentUsername();

        while (true) {
            profileService.displayEditOptions();
            System.out.print("Choose an option: ");
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1": System.out.print("Enter new name: "); profileService.updateName(username, scanner.nextLine().trim()); break;
                case "2": System.out.print("Enter new bio: "); profileService.updateBio(username, scanner.nextLine().trim()); break;
                case "3": System.out.print("Enter location: "); profileService.updateLocation(username, scanner.nextLine().trim()); break;
                case "4": System.out.print("Enter profile picture URL: "); profileService.updateProfilePicture(username, scanner.nextLine().trim()); break;
                case "5": System.out.print("Enter date of birth (dd/MM/yyyy): "); profileService.updateDateOfBirth(username, scanner.nextLine().trim()); break;
                case "6": profileService.viewProfile(username, username); break;
                case "0": return;
                default: System.out.println("Invalid option.");
            }
        }
    }

    private static void viewMyPosts() {
        String username = authService.getCurrentUsername();
        List<Post> posts = postService.getPostsByUser(username);

        if (posts.isEmpty()) {
            System.out.println("\nYou haven't created any posts yet.");
            return;
        }

        postService.displayPostsList(posts, username);
    }

    private static void friendsMenu() {
        while (true) {
            System.out.println("\n===== Friends Menu =====");
            System.out.println("1. View Friends List");
            System.out.println("2. View Friend Requests");
            System.out.println("3. Search Users");
            System.out.println("4. Sent Requests");
            System.out.println("0. Back");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1": viewFriendsList(); break;
                case "2": viewFriendRequests(); break;
                case "3": searchUsers(); break;
                case "4": viewSentRequests(); break;
                case "0": return;
                default: System.out.println("Invalid option.");
            }
        }
    }

    private static void viewFriendsList() {
        String username = authService.getCurrentUsername();
        List<User> friends = friendService.getFriendsList(username);

        if (friends.isEmpty()) {
            System.out.println("\nYou don't have any friends yet. Search for users to connect!");
            return;
        }

        System.out.println("\n===== Your Friends (" + friends.size() + ") =====");
        for (int i = 0; i < friends.size(); i++) {
            User friend = friends.get(i);
            System.out.println((i + 1) + ". @" + friend.getUsername() + " - " + friend.getName());
            if (!friend.getBio().isEmpty()) {
                System.out.println("   " + friend.getBio().substring(0, Math.min(60, friend.getBio().length())));
            }
        }

        System.out.print("\nEnter number to view profile or 0 to go back: ");
        try {
            int num = Integer.parseInt(scanner.nextLine().trim());
            if (num > 0 && num <= friends.size()) {
                viewUserProfile(friends.get(num - 1).getUsername());
            }
        } catch (Exception e) { /* Return */ }
    }

    private static void viewFriendRequests() {
        String username = authService.getCurrentUsername();
        List<User> requests = friendService.getPendingRequests(username);

        if (requests.isEmpty()) {
            System.out.println("\nNo pending friend requests.");
            return;
        }

        System.out.println("\n===== Friend Requests (" + requests.size() + ") =====");
        for (int i = 0; i < requests.size(); i++) {
            User requester = requests.get(i);
            System.out.println((i + 1) + ". @" + requester.getUsername() + " - " + requester.getName());
        }

        System.out.print("\nEnter number to accept/reject or 0 to go back: ");
        try {
            int num = Integer.parseInt(scanner.nextLine().trim());
            if (num > 0 && num <= requests.size()) {
                handleFriendRequest(requests.get(num - 1).getUsername());
            }
        } catch (Exception e) { /* Return */ }
    }

    private static void handleFriendRequest(String requesterUsername) {
        System.out.println("\n1. Accept");
        System.out.println("2. Reject");
        System.out.print("Choose: ");

        String choice = scanner.nextLine().trim();
        String username = authService.getCurrentUsername();

        if (choice.equals("1")) {
            if (friendService.acceptFriendRequest(username, requesterUsername)) {
                System.out.println("Friend request accepted!");
                authService.refreshCurrentUser();
            }
        } else if (choice.equals("2")) {
            if (friendService.rejectFriendRequest(username, requesterUsername)) {
                System.out.println("Friend request rejected.");
                authService.refreshCurrentUser();
            }
        }
    }

    private static void viewSentRequests() {
        String username = authService.getCurrentUsername();
        User currentUser = authService.getCurrentUser();
        Set<String> sentRequests = currentUser.getSentRequests();

        if (sentRequests.isEmpty()) {
            System.out.println("\nNo sent friend requests.");
            return;
        }

        System.out.println("\n===== Sent Requests (" + sentRequests.size() + ") =====");
        List<String> requestList = new ArrayList<>(sentRequests);
        for (int i = 0; i < requestList.size(); i++) {
            System.out.println((i + 1) + ". @" + requestList.get(i));
        }

        System.out.print("\nEnter number to cancel request or 0 to go back: ");
        try {
            int num = Integer.parseInt(scanner.nextLine().trim());
            if (num > 0 && num <= requestList.size()) {
                if (friendService.cancelFriendRequest(username, requestList.get(num - 1))) {
                    System.out.println("Friend request cancelled.");
                    authService.refreshCurrentUser();
                }
            }
        } catch (Exception e) { /* Return */ }
    }

    private static void searchUsers() {
        System.out.print("\nEnter username to search: ");
        String query = scanner.nextLine().trim();

        List<User> results = authService.searchUsers(query);

        if (results.isEmpty()) {
            System.out.println("No users found.");
            return;
        }

        System.out.println("\n===== Search Results =====");
        for (int i = 0; i < results.size(); i++) {
            User user = results.get(i);
            if (!user.getUsername().equals(authService.getCurrentUsername())) {
                System.out.println((i + 1) + ". @" + user.getUsername() + " - " + user.getName());
            }
        }

        System.out.print("\nEnter number to view profile or 0 to go back: ");
        try {
            int num = Integer.parseInt(scanner.nextLine().trim());
            if (num > 0 && num <= results.size()) {
                viewUserProfile(results.get(num - 1).getUsername());
            }
        } catch (Exception e) { /* Return */ }
    }

    private static void viewUserProfile(String username) {
        String currentUsername = authService.getCurrentUsername();

        if (username.equals(currentUsername)) {
            viewMyProfile();
            return;
        }

        profileService.viewProfile(username, currentUsername);

        String status = friendService.getFriendshipStatus(currentUsername, username);

        System.out.println("\nFriendship Status: " + status);
        System.out.println("\n1. View Posts");

        if (status.equals("NOT_FRIENDS")) {
            System.out.println("2. Send Friend Request");
        } else if (status.equals("REQUEST_SENT")) {
            System.out.println("2. Cancel Friend Request");
        } else if (status.equals("FRIENDS")) {
            System.out.println("2. Unfriend");
        }

        System.out.println("0. Back");
        System.out.print("Choose an option: ");

        String choice = scanner.nextLine().trim();

        switch (choice) {
            case "1":
                List<Post> posts = postService.getPostsByUser(username);
                postService.displayPostsList(posts, currentUsername);
                break;
            case "2":
                if (status.equals("NOT_FRIENDS")) {
                    if (friendService.sendFriendRequest(currentUsername, username)) {
                        System.out.println("Friend request sent!");
                        authService.refreshCurrentUser();
                    }
                } else if (status.equals("REQUEST_SENT")) {
                    if (friendService.cancelFriendRequest(currentUsername, username)) {
                        System.out.println("Friend request cancelled.");
                        authService.refreshCurrentUser();
                    }
                } else if (status.equals("FRIENDS")) {
                    System.out.print("Are you sure you want to unfriend? (yes/no): ");
                    if (scanner.nextLine().trim().equalsIgnoreCase("yes")) {
                        if (friendService.unfriend(currentUsername, username)) {
                            System.out.println("Unfriended successfully.");
                            authService.refreshCurrentUser();
                        }
                    }
                }
                break;
        }
    }

    private static void showNotificationSummary() {
        int unreadCount = notificationService.getUnreadCount(authService.getCurrentUsername());
        if (unreadCount > 0) {
            System.out.println("\n🔔 You have " + unreadCount + " unread notification(s)!");
        }
    }

    private static void notificationsMenu() {
        String username = authService.getCurrentUsername();

        while (true) {
            List<Notification> notifications = notificationService.getUserNotifications(username);

            System.out.println("\n===== Notifications =====");
            if (notifications.isEmpty()) {
                System.out.println("No notifications.");
            } else {
                for (int i = 0; i < Math.min(10, notifications.size()); i++) {
                    Notification notif = notifications.get(i);
                    System.out.println((i + 1) + ". " + notif.getFormattedNotification());
                }
            }

            System.out.println("\n1. Mark All as Read");
            System.out.println("2. Clear All Notifications");
            System.out.println("0. Back");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    notificationService.markAllAsRead(username);
                    System.out.println("All notifications marked as read.");
                    break;
                case "2":
                    System.out.print("Are you sure? (yes/no): ");
                    if (scanner.nextLine().trim().equalsIgnoreCase("yes")) {
                        notificationService.deleteAllNotifications(username);
                        System.out.println("All notifications cleared.");
                    }
                    break;
                case "0": return;
                default: System.out.println("Invalid option.");
            }
        }
    }

    private static void searchMenu() { /* Unchanged */ }
    private static void searchPosts() { /* Unchanged */ }
    private static void searchByHashtag() { /* Unchanged */ }
    private static void viewMyStatistics() { /* Unchanged */ }
    private static void settingsMenu() { /* Unchanged */ }
    private static void changePassword() { /* Unchanged */ }
    private static void deleteAccount() { /* Unchanged */ }
    private static void viewSystemInfo() { /* Unchanged */ }

    private static void handleExit() {
        System.out.println("\nThank you for using our Social Media Platform!");
        System.out.println("Goodbye! 👋\n");
        scanner.close();
        System.exit(0);
    }
}

