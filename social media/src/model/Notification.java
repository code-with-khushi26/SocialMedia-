package model;

import java.util.*;

public class Notification {
    

    public enum NotificationType {
        FRIEND_REQUEST("sent you a friend request"),
        FRIEND_ACCEPT("accepted your friend request"),
        NEW_POST("posted something new"),
        COMMENT("commented on your post"),
        LIKE_POST("liked your post"),
        LIKE_COMMENT("liked your comment"),
        SHARE("shared your post"),
        MENTION("mentioned you in a post");
        
        private final String message;
        
        NotificationType(String message) {
            this.message = message;
        }
        
        public String getMessage() {
            return message;
        }
    }
    
    private String notificationId;
    private String recipientUsername;
    private String senderUsername;
    private NotificationType type;
    private String message;
    private String timestamp;
    private boolean isRead;
    private String relatedId;
    

    public Notification(String recipientUsername, String senderUsername, 
                       NotificationType type, String relatedId) {
        this.notificationId = UUID.randomUUID().toString();
        this.recipientUsername = recipientUsername;
        this.senderUsername = senderUsername;
        this.type = type;
        this.message = senderUsername + " " + type.getMessage();
        this.timestamp = String.valueOf(System.currentTimeMillis());
        this.isRead = false;
        this.relatedId = relatedId != null ? relatedId : "";
    }
    public Notification(String recipientUsername, String senderUsername, 
                       NotificationType type, String customMessage, String relatedId) {
        this.notificationId = UUID.randomUUID().toString();
        this.recipientUsername = recipientUsername;
        this.senderUsername = senderUsername;
        this.type = type;
        this.message = customMessage;
        this.timestamp = String.valueOf(System.currentTimeMillis());
        this.isRead = false;
        this.relatedId = relatedId != null ? relatedId : "";
    }

    public Notification(String notificationId, String recipientUsername, 
                       String senderUsername, NotificationType type, String message,
                       String timestamp, boolean isRead, String relatedId) {
        this.notificationId = notificationId;
        this.recipientUsername = recipientUsername;
        this.senderUsername = senderUsername;
        this.type = type;
        this.message = message;
        this.timestamp = timestamp;
        this.isRead = isRead;
        this.relatedId = relatedId;
    }
    

    public String getNotificationId() { return notificationId; }
    public String getRecipientUsername() { return recipientUsername; }
    public String getSenderUsername() { return senderUsername; }
    public NotificationType getType() { return type; }
    public String getMessage() { return message; }
    public String getTimestamp() { return timestamp; }
    public boolean isRead() { return isRead; }
    public String getRelatedId() { return relatedId; }
    

    public void markAsRead() { 
        this.isRead = true; 
    }
    
    public void markAsUnread() {
        this.isRead = false;
    }
    

    public String getDisplayMessage() {
        String readStatus = isRead ? "" : "[NEW] ";
        return readStatus + message;
    }
    
    public String getTimeAgo() {

        try {
            Date notifDate = new Date(Long.parseLong(timestamp));
            Date now = new Date();
            long diffInMillis = now.getTime() - notifDate.getTime();
            long diffInMinutes = diffInMillis / (60 * 1000);
            
            if (diffInMinutes < 1) {
                return "Just now";
            } else if (diffInMinutes < 60) {
                return diffInMinutes + " min ago";
            } else if (diffInMinutes < 1440) {
                return (diffInMinutes / 60) + " hours ago";
            } else {
                return (diffInMinutes / 1440) + " days ago";
            }
        } catch (Exception e) {
            return "Recently";
        }
    }

    public String getIcon() {
        switch (type) {
            case FRIEND_REQUEST:
            case FRIEND_ACCEPT:
                return "👥";
            case NEW_POST:
                return "📝";
            case COMMENT:
                return "💬";
            case LIKE_POST:
            case LIKE_COMMENT:
                return "❤️";
            case SHARE:
                return "🔄";
            case MENTION:
                return "📢";
            default:
                return "🔔";
        }
    }
    
    public String getFormattedNotification() {
        return String.format("%s %s - %s %s",
                getIcon(),
                getDisplayMessage(),
                getTimeAgo(),
                isRead ? "" : "●");
    }
    @Override
    public String toString() {
        return notificationId + "|" + 
               recipientUsername + "|" + 
               senderUsername + "|" + 
               type.name() + "|" +
               message.replace("|", "&#124;") + "|" +
               timestamp + "|" +
               isRead + "|" +
               relatedId;
    }

    public static Notification fromString(String line) {
        String[] parts = line.split("\\|");
        
        String notificationId = parts[0];
        String recipientUsername = parts[1];
        String senderUsername = parts[2];
        NotificationType type = NotificationType.valueOf(parts[3]);
        String message = parts[4].replace("&#124;", "|");
        String timestamp = parts[5];
        boolean isRead = Boolean.parseBoolean(parts[6]);
        String relatedId = parts.length > 7 ? parts[7] : "";
        
        return new Notification(notificationId, recipientUsername, senderUsername,
                               type, message, timestamp, isRead, relatedId);
    }
}