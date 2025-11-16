package model;

import java.util.*;

public class Post {
    private final String postId;
    private final User author;
    private String content;
    private final String timestamp;


    private String postType;
    private String mediaUrl;
    private String caption;
    private Set<String> tags;
    private String location;
    private String visibility;


    private final Set<String> likes;
    private final Set<String> shares;
    private int commentCount;

    public Post(User author, String content) {
        this.postId = UUID.randomUUID().toString();
        this.author = author;
        this.content = content;
        this.timestamp = String.valueOf(System.currentTimeMillis());
        this.postType = "TEXT";
        this.mediaUrl = "";
        this.caption = "";
        this.tags = new HashSet<>();
        this.location = "";
        this.visibility = "PUBLIC";
        this.likes = new HashSet<>();
        this.shares = new HashSet<>();
        this.commentCount = 0;
    }


    public Post(User author, String content, String postType, String mediaUrl) {
        this(author, content);
        this.postType = postType;
        this.mediaUrl = mediaUrl;
    }


    public Post(String postId, User author, String content, String timestamp,
                String postType, String mediaUrl, String caption, Set<String> tags,
                String location, String visibility, Set<String> likes,
                Set<String> shares, int commentCount) {
        this.postId = postId;
        this.author = author;
        this.content = content;
        this.timestamp = timestamp;
        this.postType = postType;
        this.mediaUrl = mediaUrl;
        this.caption = caption;
        this.tags = tags != null ? tags : new HashSet<>();
        this.location = location;
        this.visibility = visibility;
        this.likes = likes != null ? likes : new HashSet<>();
        this.shares = shares != null ? shares : new HashSet<>();
        this.commentCount = commentCount;
    }


    public User getAuthor() { return author; }


    public String getPostId() { return postId; }
    public String getContent() { return content; }
    public String getTimestamp() { return timestamp; }

    public String getPostType() { return postType; }
    public void setPostType(String postType) { this.postType = postType; }

    public String getMediaUrl() { return mediaUrl; }
    public void setMediaUrl(String mediaUrl) { this.mediaUrl = mediaUrl; }

    public String getCaption() { return caption; }
    public void setCaption(String caption) { this.caption = caption; }

    public Set<String> getTags() { return new HashSet<>(tags); }
    public void addTag(String tag) {
        if (!tag.startsWith("#")) {
            tag = "#" + tag;
        }
        tags.add(tag.toLowerCase());
    }
    public void setTags(Set<String> tags) { this.tags = tags; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getVisibility() { return visibility; }
    public void setVisibility(String visibility) { this.visibility = visibility; }


    public Set<String> getLikes() { return new HashSet<>(likes); }
    public int getLikesCount() { return likes.size(); }
    public boolean addLike(String username) { return likes.add(username); }
    public boolean removeLike(String username) { return likes.remove(username); }
    public boolean isLikedBy(String username) { return likes.contains(username); }


    public Set<String> getShares() { return new HashSet<>(shares); }
    public int getSharesCount() { return shares.size(); }
    public boolean addShare(String username) { return shares.add(username); }
    public boolean isSharedBy(String username) { return shares.contains(username); }


    public int getCommentCount() { return commentCount; }
    public void setCommentCount(int count) { this.commentCount = count; }
    public void incrementCommentCount() { this.commentCount++; }
    public void decrementCommentCount() {
        if (this.commentCount > 0) this.commentCount--;
    }

    public boolean canBeViewedBy(String viewerUsername) {
        switch (visibility) {
            case "PUBLIC":
                return true;
            case "FRIENDS":
                return this.author.isFriend(viewerUsername) ||
                        this.author.getUsername().equals(viewerUsername);
            case "PRIVATE":
                return this.author.getUsername().equals(viewerUsername);
            default:
                return true;
        }
    }

    public String getEngagementSummary() {
        return likes.size() + " likes • " +
                shares.size() + " shares • " +
                commentCount + " comments";
    }

    public String getPostPreview(int maxLength) {
        if (content.length() <= maxLength) {
            return content;
        }
        return content.substring(0, maxLength) + "...";
    }

    @Override
    public String toString() {
        return postId + "|" +
                author.getUsername() + "|" +
                content.replace("|", "&#124;").replace("\n", "\\n") + "|" +
                timestamp + "|" +
                postType + "|" +
                mediaUrl + "|" +
                caption.replace("|", "&#124;") + "|" +
                String.join(";", tags) + "|" +
                location + "|" +
                visibility + "|" +
                String.join(";", likes) + "|" +
                String.join(";", shares) + "|" +
                commentCount;
    }

    public static Post fromString(String line, Map<String, User> allUsers) {
        String[] parts = line.split("\\|");

        String postId = parts[0];
        String username = parts[1];

        User author = allUsers.get(username);
        if (author == null) {
            System.err.println("Could not find author '" + username + "' for post ID " + postId + ". Skipping post.");
            return null;
        }

        String content = parts[2].replace("&#124;", "|").replace("\\n", "\n");
        String timestamp = parts[3];
        String postType = parts.length > 4 ? parts[4] : "TEXT";
        String mediaUrl = parts.length > 5 ? parts[5] : "";
        String caption = parts.length > 6 ? parts[6].replace("&#124;", "|") : "";

        Set<String> tags = new HashSet<>();
        if (parts.length > 7 && !parts[7].isEmpty()) {
            tags.addAll(Arrays.asList(parts[7].split(";")));
        }

        String location = parts.length > 8 ? parts[8] : "";
        String visibility = parts.length > 9 ? parts[9] : "PUBLIC";

        Set<String> likes = new HashSet<>();
        if (parts.length > 10 && !parts[10].isEmpty()) {
            likes.addAll(Arrays.asList(parts[10].split(";")));
        }

        Set<String> shares = new HashSet<>();
        if (parts.length > 11 && !parts[11].isEmpty()) {
            shares.addAll(Arrays.asList(parts[11].split(";")));
        }

        int commentCount = 0;
        if (parts.length > 12) {
            try {
                commentCount = Integer.parseInt(parts[12]);
            } catch (NumberFormatException e) {
                commentCount = 0;
            }
        }

        return new Post(postId, author, content, timestamp, postType, mediaUrl,
                caption, tags, location, visibility, likes, shares, commentCount);
    }
}