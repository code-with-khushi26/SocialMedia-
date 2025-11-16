package services;

import model.Post;
import model.User;
import model.Notification.NotificationType;
import filehandler.FileHandler;
import java.util.*;
import java.util.stream.Collectors;

public class PostService {
    private List<Post> posts;
    private final Map<String, User> users;
    private final FileHandler fileHandler;
    private final KeywordFilter keywordFilter;
    private final NotificationService notificationService;
    private static final String POSTS_FILE = "data/posts.txt";

    public PostService(FileHandler fileHandler, KeywordFilter keywordFilter,
                       Map<String, User> users, NotificationService notificationService) {
        this.fileHandler = fileHandler;
        this.keywordFilter = keywordFilter;
        this.users = users;
        this.notificationService = notificationService;
        this.posts = new ArrayList<>();
        loadPosts();
    }

    private void loadPosts() {
        try {
            List<String> lines = fileHandler.readFile(POSTS_FILE);
            posts.clear();

            for (String line : lines) {
                if (line != null && !line.trim().isEmpty()) {
                    try {
                        Post post = Post.fromString(line, this.users);
                        if (post != null) {
                            posts.add(post);
                        }
                    } catch (Exception e) {
                        System.err.println("Error parsing post: " + line + " | " + e.getMessage());
                    }
                }
            }
            System.out.println("Loaded " + posts.size() + " posts.");
        } catch (Exception e) {
            System.out.println("No existing posts found. Starting fresh.");
            posts = new ArrayList<>();
        }
    }

    public void savePosts() {
        try {
            List<String> lines = posts.stream()
                    .map(Post::toString)
                    .collect(Collectors.toList());
            fileHandler.writeFile(POSTS_FILE, lines);
        } catch (Exception e) {
            System.err.println("Error saving posts: " + e.getMessage());
        }
    }


    public List<Post> getFeedForUser(String username) {
        User currentUser = users.get(username);
        if (currentUser == null) {
            return new ArrayList<>();
        }

        Set<String> friends = currentUser.getFriends();

        return posts.stream()
                .filter(post -> post.getAuthor().getUsername().equals(username) || friends.contains(post.getAuthor().getUsername()))
                .sorted(Comparator.comparing(Post::getTimestamp).reversed())
                .collect(Collectors.toList());
    }


    public Post createPost(User author, String content, String postType,
                           String mediaUrl, String visibility) {
        if (content == null || content.trim().isEmpty()) {
            System.out.println("Error: Post content cannot be empty.");
            return null;
        }

        if (keywordFilter.containsBannedWords(content)) {
            System.out.println("Error: Post contains inappropriate content.");
            return null;
        }

        Post post = new Post(author, content, postType, mediaUrl);
        post.setVisibility(visibility != null ? visibility : "PUBLIC");

        posts.add(post);
        savePosts();

        if (notificationService != null && !visibility.equals("PRIVATE")) {
            if (!author.getFriends().isEmpty()) {
                notificationService.notifyFriendsAboutNewPost(author.getUsername(), author.getFriends(), post.getPostId());
            }
        }

        System.out.println("Post created successfully!");
        return post;
    }

    public Post createPost(User author, String content) {
        return createPost(author, content, "TEXT", "", "PUBLIC");
    }


    public boolean deletePost(String postId, String username) {
        Optional<Post> postOpt = posts.stream()
                .filter(p -> p.getPostId().equals(postId))
                .findFirst();

        if (postOpt.isEmpty()) {
            System.out.println("Error: Post not found.");
            return false;
        }

        Post post = postOpt.get();

        if (!post.getAuthor().getUsername().equals(username)) {
            System.out.println("Error: You can only delete your own posts.");
            return false;
        }

        posts.remove(post);
        savePosts();
        System.out.println("Post deleted successfully!");
        return true;
    }


    public boolean likePost(String postId, String username) {
        Post post = getPostById(postId);

        if (post == null) {
            System.out.println("Error: Post not found.");
            return false;
        }

        if (post.isLikedBy(username)) {
            System.out.println("Error: You already liked this post.");
            return false;
        }

        post.addLike(username);
        savePosts();

        if (notificationService != null && !username.equals(post.getAuthor().getUsername())) {
            notificationService.createNotification(
                    post.getAuthor().getUsername(),
                    username,
                    NotificationType.LIKE_POST,
                    postId
            );
        }

        System.out.println("Post liked!");
        return true;
    }

    public boolean unlikePost(String postId, String username) {
        Post post = getPostById(postId);
        if (post == null || !post.isLikedBy(username)) {
            return false;
        }
        post.removeLike(username);
        savePosts();
        return true;
    }


    public boolean sharePost(String postId, String username) {
        Post post = getPostById(postId);
        if (post == null) {
            return false;
        }
        post.addShare(username);
        savePosts();

        if (notificationService != null && !username.equals(post.getAuthor().getUsername())) {
            notificationService.createNotification(
                    post.getAuthor().getUsername(),
                    username,
                    NotificationType.SHARE,
                    postId
            );
        }
        return true;
    }

    public Post createSharedPost(String originalPostId, String sharerUsername) {
        Post originalPost = getPostById(originalPostId);
        if (originalPost == null) {
            return null;
        }

        User sharer = users.get(sharerUsername);
        if (sharer == null) {
            return null;
        }

        String sharedContent = "Shared from @" + originalPost.getAuthor().getUsername() + ":\n\n" + originalPost.getContent();

        Post sharedPost = new Post(sharer, sharedContent, originalPost.getPostType(), originalPost.getMediaUrl());
        sharedPost.setVisibility(originalPost.getVisibility());


        originalPost.addShare(sharerUsername);

        posts.add(sharedPost);
        savePosts();

        if (notificationService != null && !sharerUsername.equals(originalPost.getAuthor().getUsername())) {
            notificationService.createNotification(
                    originalPost.getAuthor().getUsername(),
                    sharerUsername,
                    NotificationType.SHARE,
                    originalPostId
            );
        }

        return sharedPost;
    }

    public void deleteAllPostsByUser(String username) {
        if (username == null || username.isEmpty()) {
            return;
        }

        posts.removeIf(post -> post.getAuthor().getUsername().equals(username));

        for (Post post : posts) {
            post.getLikes().remove(username);
            post.getShares().remove(username);
        }

        savePosts();
        System.out.println("All posts by " + username + " have been deleted.");
    }

    public Post getPostById(String postId) {
        return posts.stream()
                .filter(p -> p.getPostId().equals(postId))
                .findFirst()
                .orElse(null);
    }

    public List<Post> getVisiblePosts(String viewerUsername) {
        return posts.stream()
                .filter(post -> post.canBeViewedBy(viewerUsername))
                .sorted(Comparator.comparing(Post::getTimestamp).reversed())
                .collect(Collectors.toList());
    }

    public List<Post> getPostsByUser(String username) {
        return posts.stream()
                .filter(p -> p.getAuthor().getUsername().equals(username))
                .sorted(Comparator.comparing(Post::getTimestamp).reversed())
                .collect(Collectors.toList());
    }


    public void displayPost(Post post, String viewerUsername) {
        if (post == null) {
            System.out.println("Post not found.");
            return;
        }

        if (!post.canBeViewedBy(viewerUsername)) {
            System.out.println("You don't have permission to view this post.");
            return;
        }

        System.out.println("\n╔════════════════════════════════════════╗");
        System.out.println("  @" + post.getAuthor().getUsername() + " | " + post.getTimestamp());
        System.out.println("  Type: " + post.getPostType() + " | Visibility: " + post.getVisibility());

        if (!post.getLocation().isEmpty()) {
            System.out.println("  📍 " + post.getLocation());
        }

        System.out.println("╚════════════════════════════════════════╝");
        System.out.println();
        System.out.println(post.getContent());
        System.out.println();

        if (!post.getCaption().isEmpty()) {
            System.out.println("Caption: " + post.getCaption());
            System.out.println();
        }

        if (!post.getTags().isEmpty()) {
            System.out.println("Tags: " + String.join(" ", post.getTags()));
            System.out.println();
        }

        if (!post.getMediaUrl().isEmpty()) {
            System.out.println("Media: " + post.getMediaUrl());
            System.out.println();
        }

        System.out.println("─────────────────────────────────────────");
        System.out.println("❤️  " + post.getLikesCount() + " likes  |  " +
                "💬 " + post.getCommentCount() + " comments  |  " +
                "🔄 " + post.getSharesCount() + " shares");

        if (post.isLikedBy(viewerUsername)) {
            System.out.println("✓ You liked this post");
        }
        if (post.isSharedBy(viewerUsername)) {
            System.out.println("✓ You shared this post");
        }

        System.out.println("─────────────────────────────────────────\n");
    }

    public void displayPostsList(List<Post> postsList, String viewerUsername) {
        if (postsList.isEmpty()) {
            System.out.println("\nNo posts to display.\n");
            return;
        }

        System.out.println("\n===== Posts Feed =====\n");

        for (int i = 0; i < postsList.size(); i++) {
            Post post = postsList.get(i);
            System.out.println((i + 1) + ". @" + post.getAuthor().getUsername() + " - " + post.getTimestamp());
            System.out.println("   " + post.getPostPreview(80));
            System.out.println("   " + post.getEngagementSummary());
            if (post.isLikedBy(viewerUsername)) {
                System.out.println("   ✓ Liked");
            }
            System.out.println();
        }

        System.out.println("======================\n");
    }

    public List<Post> getAllPosts() {
        return new ArrayList<>(posts);
    }
}

