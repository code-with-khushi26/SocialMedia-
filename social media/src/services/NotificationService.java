package services;

import model.Notification;
import model.Notification.NotificationType;
import filehandler.FileHandler;
import java.util.*;
import java.util.stream.Collectors;

public class NotificationService {
    private List<Notification> notifications;
    private FileHandler fileHandler;
    private static final String NOTIFICATIONS_FILE = "data/notifications.txt";
    
    public NotificationService(FileHandler fileHandler) {
        this.fileHandler = fileHandler;
        this.notifications = new ArrayList<>();
        loadNotifications();
    }

    private void loadNotifications() {
        try {
            List<String> lines = fileHandler.readFile(NOTIFICATIONS_FILE);
            notifications.clear();
            
            for (String line : lines) {
                if (line != null && !line.trim().isEmpty()) {
                    try {
                        Notification notification = Notification.fromString(line);
                        notifications.add(notification);
                    } catch (Exception e) {
                        System.err.println("Error parsing notification: " + line);
                    }
                }
            }
            System.out.println("Loaded " + notifications.size() + " notifications.");
        } catch (Exception e) {
            System.out.println("No existing notifications found. Starting fresh.");
            notifications = new ArrayList<>();
        }
    }
    

    private void saveNotifications() {
        try {
            List<String> lines = notifications.stream()
                    .map(Notification::toString)
                    .collect(Collectors.toList());
            fileHandler.writeFile(NOTIFICATIONS_FILE, lines);
        } catch (Exception e) {
            System.err.println("Error saving notifications: " + e.getMessage());
        }
    }

    public Notification createNotification(String recipientUsername, String senderUsername, 
                                          NotificationType type, String relatedId) {
        Notification notification = new Notification(recipientUsername, senderUsername, type, relatedId);
        notifications.add(notification);
        saveNotifications();
        return notification;
    }
    

    public Notification createCustomNotification(String recipientUsername, String senderUsername, 
                                                NotificationType type, String customMessage, String relatedId) {
        Notification notification = new Notification(recipientUsername, senderUsername, type, customMessage, relatedId);
        notifications.add(notification);
        saveNotifications();
        return notification;
    }
    public List<Notification> getUserNotifications(String username) {
        return notifications.stream()
                .filter(notif -> notif.getRecipientUsername().equals(username))
                .sorted((n1, n2) -> n2.getTimestamp().compareTo(n1.getTimestamp()))
                .collect(Collectors.toList());
    }
    public List<Notification> getUnreadNotifications(String username) {
        return notifications.stream()
                .filter(notif -> notif.getRecipientUsername().equals(username))
                .filter(notif -> !notif.isRead())
                .sorted((n1, n2) -> n2.getTimestamp().compareTo(n1.getTimestamp()))
                .collect(Collectors.toList());
    }

    public int getUnreadCount(String username) {
        return (int) notifications.stream()
                .filter(notif -> notif.getRecipientUsername().equals(username))
                .filter(notif -> !notif.isRead())
                .count();
    }

    public boolean markAsRead(String notificationId) {
        Optional<Notification> notification = notifications.stream()
                .filter(notif -> notif.getNotificationId().equals(notificationId))
                .findFirst();
        
        if (notification.isPresent()) {
            notification.get().markAsRead();
            saveNotifications();
            return true;
        }
        return false;
    }
    

    public void markAllAsRead(String username) {
        boolean changed = false;
        for (Notification notification : notifications) {
            if (notification.getRecipientUsername().equals(username) && !notification.isRead()) {
                notification.markAsRead();
                changed = true;
            }
        }
        if (changed) {
            saveNotifications();
        }
    }

    public void markTypeAsRead(String username, NotificationType type) {
        boolean changed = false;
        for (Notification notification : notifications) {
            if (notification.getRecipientUsername().equals(username) && 
                notification.getType() == type && 
                !notification.isRead()) {
                notification.markAsRead();
                changed = true;
            }
        }
        if (changed) {
            saveNotifications();
        }
    }

    public boolean deleteNotification(String notificationId) {
        boolean removed = notifications.removeIf(notif -> notif.getNotificationId().equals(notificationId));
        if (removed) {
            saveNotifications();
        }
        return removed;
    }

    public void deleteAllNotifications(String username) {
        boolean changed = notifications.removeIf(notif -> notif.getRecipientUsername().equals(username));
        if (changed) {
            saveNotifications();
        }
    }



public void cleanupOldNotifications() {
    Calendar calendar = Calendar.getInstance();
    calendar.add(Calendar.DAY_OF_MONTH, -30);
    long thirtyDaysAgo = calendar.getTimeInMillis();
    
    boolean changed = notifications.removeIf(notif -> {
        try {
            long notifTime = Long.parseLong(notif.getTimestamp());
            return notif.isRead() && notifTime < thirtyDaysAgo;
        } catch (Exception e) {
            return false;
        }
    });
    
    if (changed) {
        saveNotifications();
        System.out.println("Cleaned up old notifications.");
    }
}

    public List<Notification> getNotificationsByType(String username, NotificationType type) {
        return notifications.stream()
                .filter(notif -> notif.getRecipientUsername().equals(username))
                .filter(notif -> notif.getType() == type)
                .sorted((n1, n2) -> n2.getTimestamp().compareTo(n1.getTimestamp()))
                .collect(Collectors.toList());
    }

    public Notification getNotificationById(String notificationId) {
        return notifications.stream()
                .filter(notif -> notif.getNotificationId().equals(notificationId))
                .findFirst()
                .orElse(null);
    }

    public boolean hasUnreadNotifications(String username) {
        return notifications.stream()
                .anyMatch(notif -> notif.getRecipientUsername().equals(username) && !notif.isRead());
    }

    public List<Notification> getRecentNotifications(String username, int limit) {
        return notifications.stream()
                .filter(notif -> notif.getRecipientUsername().equals(username))
                .sorted((n1, n2) -> n2.getTimestamp().compareTo(n1.getTimestamp()))
                .limit(limit)
                .collect(Collectors.toList());
    }

    public void notifyFriendsAboutNewPost(String posterUsername, Set<String> friends, String postId) {
        for (String friendUsername : friends) {
            createNotification(friendUsername, posterUsername, NotificationType.NEW_POST, postId);
        }
        System.out.println("Notified " + friends.size() + " friends about new post.");
    }

    public Map<String, Integer> getNotificationSummary(String username) {
        Map<String, Integer> summary = new HashMap<>();
        
        List<Notification> userNotifications = getUserNotifications(username);
        
        summary.put("total", userNotifications.size());
        summary.put("unread", (int) userNotifications.stream().filter(n -> !n.isRead()).count());
        summary.put("friend_requests", (int) userNotifications.stream()
                .filter(n -> n.getType() == NotificationType.FRIEND_REQUEST && !n.isRead())
                .count());
        summary.put("comments", (int) userNotifications.stream()
                .filter(n -> n.getType() == NotificationType.COMMENT && !n.isRead())
                .count());
        summary.put("likes", (int) userNotifications.stream()
                .filter(n -> (n.getType() == NotificationType.LIKE_POST || 
                             n.getType() == NotificationType.LIKE_COMMENT) && !n.isRead())
                .count());
        
        return summary;
    }

    public void displayNotificationSummary(String username) {
        Map<String, Integer> summary = getNotificationSummary(username);
        
        System.out.println("\n===== Notification Summary =====");
        System.out.println("Total Notifications: " + summary.get("total"));
        System.out.println("Unread: " + summary.get("unread"));
        System.out.println("Friend Requests: " + summary.get("friend_requests"));
        System.out.println("Comments: " + summary.get("comments"));
        System.out.println("Likes: " + summary.get("likes"));
        System.out.println("================================\n");
    }
}