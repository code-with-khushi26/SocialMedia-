package services;

import model.*;
import model.Notification.NotificationType;
import filehandler.FileHandler;
import java.util.*;
import java.util.stream.Collectors;

public class FriendService {
    private Map<String, User> users;
    private NotificationService notificationService;
    private FileHandler fileHandler;
    private static final String USERS_FILE = "data/users.txt";

    public FriendService(Map<String, User> users, NotificationService notificationService, FileHandler fileHandler) {
        this.users = users;
        this.notificationService = notificationService;
        this.fileHandler = fileHandler;
    }

    private void saveUsers() {
        try {
            List<String> lines = users.values().stream()
                    .map(User::toString)
                    .collect(Collectors.toList());
            fileHandler.writeFile(USERS_FILE, lines);
        } catch (Exception e) {
            System.err.println("Error saving users from FriendService: " + e.getMessage());
        }
    }

    public boolean sendFriendRequest(String senderUsername, String receiverUsername) {
        User sender = users.get(senderUsername);
        User receiver = users.get(receiverUsername);
        if (sender == null || receiver == null || sender.isFriend(receiverUsername) || sender.hasSentRequestTo(receiverUsername)) {
            return false;
        }
        sender.addSentRequest(receiverUsername);
        receiver.addPendingRequest(senderUsername);
        notificationService.createNotification(receiverUsername, senderUsername, NotificationType.FRIEND_REQUEST, senderUsername);

        saveUsers();
        System.out.println("Friend request sent and saved.");
        return true;
    }

    public boolean acceptFriendRequest(String accepterUsername, String requesterUsername) {
        User accepter = users.get(accepterUsername);
        User requester = users.get(requesterUsername);
        if (accepter == null || requester == null || !accepter.hasPendingRequestFrom(requesterUsername)) {
            return false;
        }
        accepter.removePendingRequest(requesterUsername);
        requester.removeSentRequest(accepterUsername);
        accepter.addFriend(requesterUsername);
        requester.addFriend(accepterUsername);
        notificationService.createNotification(requesterUsername, accepterUsername, NotificationType.FRIEND_ACCEPT, accepterUsername);

        saveUsers();
        System.out.println("Friend request accepted and saved.");
        return true;
    }

    public boolean rejectFriendRequest(String rejecterUsername, String requesterUsername) {
        User rejecter = users.get(rejecterUsername);
        User requester = users.get(requesterUsername);
        if (rejecter == null || requester == null || !rejecter.hasPendingRequestFrom(requesterUsername)) {
            return false;
        }
        rejecter.removePendingRequest(requesterUsername);
        requester.removeSentRequest(rejecterUsername);

        saveUsers();
        return true;
    }

    public boolean unfriend(String username, String friendUsername) {
        User user = users.get(username);
        User friend = users.get(friendUsername);
        if (user == null || friend == null || !user.isFriend(friendUsername)) {
            return false;
        }
        user.removeFriend(friendUsername);
        friend.removeFriend(username);

        saveUsers();
        return true;
    }

    public boolean cancelFriendRequest(String senderUsername, String receiverUsername) {
        User sender = users.get(senderUsername);
        User receiver = users.get(receiverUsername);
        if (sender == null || receiver == null || !sender.hasSentRequestTo(receiverUsername)) {
            return false;
        }
        sender.removeSentRequest(receiverUsername);
        receiver.removePendingRequest(senderUsername);

        saveUsers();
        return true;
    }

    public List<User> getFriendsList(String username) {
        User user = users.get(username);
        if (user == null) return new ArrayList<>();
        return user.getFriends().stream()
                .map(users::get)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    public List<User> getPendingRequests(String username) {
        User user = users.get(username);
        if (user == null) return new ArrayList<>();
        return user.getPendingRequests().stream()
                .map(users::get)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    public String getFriendshipStatus(String username1, String username2) {
        User user1 = users.get(username1);
        User user2 = users.get(username2);
        if (user1 == null || user2 == null) return "UNKNOWN";
        if (user1.isFriend(username2)) return "FRIENDS";
        if (user1.hasSentRequestTo(username2)) return "REQUEST_SENT";
        if (user1.hasPendingRequestFrom(username2)) return "REQUEST_PENDING";
        return "NOT_FRIENDS";
    }

    public void removeUserFromAllFriends(String username) {
        if (username == null || username.isEmpty()) {
            return;
        }

        for (User user : users.values()) {
            if (!user.getUsername().equals(username)) {
                user.removeFriend(username);
                user.removePendingRequest(username);
                user.removeSentRequest(username);
            }
        }

        saveUsers();
        System.out.println("User " + username + " removed from all friend connections.");
    }
}
