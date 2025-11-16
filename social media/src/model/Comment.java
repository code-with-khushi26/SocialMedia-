package model;

import java.util.*;

public class Comment {
    private String commentId;
    private String postId;
    private String username;
    private String content;
    private String timestamp;
    private Set<String> likes;
    

    public Comment(String postId, String username, String content) {
        this.commentId = UUID.randomUUID().toString();
        this.postId = postId;
        this.username = username;
        this.content = content;
        this.timestamp = String.valueOf(System.currentTimeMillis());
        this.likes = new HashSet<>();
    }

    public Comment(String commentId, String postId, String username, 
                   String content, String timestamp, Set<String> likes) {
        this.commentId = commentId;
        this.postId = postId;
        this.username = username;
        this.content = content;
        this.timestamp = timestamp;
        this.likes = likes != null ? likes : new HashSet<>();
    }
    

    public String getCommentId() { return commentId; }
    public String getPostId() { return postId; }
    public String getUsername() { return username; }
    public String getContent() { return content; }
    public String getTimestamp() { return timestamp; }
    

    public Set<String> getLikes() { return new HashSet<>(likes); }
    public int getLikesCount() { return likes.size(); }
    
    public boolean addLike(String username) {
        return likes.add(username);
    }
    
    public boolean removeLike(String username) {
        return likes.remove(username);
    }
    
    public boolean isLikedBy(String username) {
        return likes.contains(username);
    }
    

    public String getCommentDisplay() {
        return username + ": " + content + " (" + getLikesCount() + " likes)";
    }
    

    @Override
    public String toString() {
        return commentId + "|" + 
               postId + "|" + 
               username + "|" + 
               content.replace("|", "&#124;").replace("\n", "\\n") + "|" +
               timestamp + "|" +
               String.join(";", likes);
    }
    

    public static Comment fromString(String line) {
        String[] parts = line.split("\\|");
        
        String commentId = parts[0];
        String postId = parts[1];
        String username = parts[2];
        String content = parts[3].replace("&#124;", "|").replace("\\n", "\n");
        String timestamp = parts[4];
        
        Set<String> likes = new HashSet<>();
        if (parts.length > 5 && !parts[5].isEmpty()) {
            likes.addAll(Arrays.asList(parts[5].split(";")));
        }
        
        return new Comment(commentId, postId, username, content, timestamp, likes);
    }
}