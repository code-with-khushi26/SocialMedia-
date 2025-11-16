package services;

import model.Comment;
import model.Post;
import model.Notification.NotificationType;
import filehandler.FileHandler;
import java.util.*;
import java.util.stream.Collectors;

public class CommentService {
    private List<Comment> comments;
    private final FileHandler fileHandler;
    private final NotificationService notificationService;
    private final KeywordFilter keywordFilter;
    private static final String COMMENTS_FILE = "data/comments.txt";

    public CommentService(FileHandler fileHandler, NotificationService notificationService,
                          KeywordFilter keywordFilter) {
        this.fileHandler = fileHandler;
        this.notificationService = notificationService;
        this.keywordFilter = keywordFilter;
        this.comments = new ArrayList<>();
        loadComments();
    }

    private void loadComments() {
        try {
            List<String> lines = fileHandler.readFile(COMMENTS_FILE);
            comments.clear();

            for (String line : lines) {
                if (line != null && !line.trim().isEmpty()) {
                    try {
                        Comment comment = Comment.fromString(line);
                        comments.add(comment);
                    } catch (Exception e) {
                        System.err.println("Error parsing comment: " + line);
                    }
                }
            }
            System.out.println("Loaded " + comments.size() + " comments.");
        } catch (Exception e) {
            System.out.println("No existing comments found. Starting fresh.");
            comments = new ArrayList<>();
        }
    }

    private void saveComments() {
        try {
            List<String> lines = comments.stream()
                    .map(Comment::toString)
                    .collect(Collectors.toList());
            fileHandler.writeFile(COMMENTS_FILE, lines);
        } catch (Exception e) {
            System.err.println("Error saving comments: " + e.getMessage());
        }
    }

    public Comment addComment(String postId, String username, String content, Post post) {
        if (content == null || content.trim().isEmpty()) {
            System.out.println("Error: Comment content cannot be empty.");
            return null;
        }

        if (keywordFilter != null && keywordFilter.containsBannedWords(content)) {
            System.out.println("Error: Comment contains inappropriate content.");
            return null;
        }

        Comment comment = new Comment(postId, username, content);
        comments.add(comment);

        post.incrementCommentCount();
        saveComments();

        if (!username.equals(post.getAuthor().getUsername())) {
            notificationService.createNotification(
                    post.getAuthor().getUsername(),
                    username,
                    NotificationType.COMMENT,
                    postId
            );
        }

        System.out.println("Comment added successfully!");
        return comment;
    }


    public boolean deleteComment(String commentId, String username, Post post) {
        Optional<Comment> commentOpt = comments.stream()
                .filter(c -> c.getCommentId().equals(commentId))
                .findFirst();

        if (commentOpt.isEmpty()) {
            System.out.println("Error: Comment not found.");
            return false;
        }

        Comment comment = commentOpt.get();

        if (!comment.getUsername().equals(username) && !post.getAuthor().getUsername().equals(username)) {
            System.out.println("Error: You don't have permission to delete this comment.");
            return false;
        }

        comments.remove(comment);
        post.decrementCommentCount();
        saveComments();

        System.out.println("Comment deleted successfully!");
        return true;
    }

    public List<Comment> getCommentsForPost(String postId) {
        return comments.stream()
                .filter(c -> c.getPostId().equals(postId))
                .sorted(Comparator.comparing(Comment::getTimestamp))
                .collect(Collectors.toList());
    }

    public void displayCommentsForPost(String postId) {
        List<Comment> postComments = getCommentsForPost(postId);

        if (postComments.isEmpty()) {
            System.out.println("\nNo comments yet. Be the first to comment!");
            return;
        }

        System.out.println("\n===== Comments (" + postComments.size() + ") =====");
        for (int i = 0; i < postComments.size(); i++) {
            Comment comment = postComments.get(i);
            System.out.println((i + 1) + ". @" + comment.getUsername() + ": " + comment.getContent());
            System.out.println("   ❤️ " + comment.getLikesCount() + " likes | " + comment.getTimestamp());
            System.out.println();
        }
        System.out.println("===================================\n");
    }

    public void deleteCommentsForPost(String postId) {
        comments.removeIf(comment -> comment.getPostId().equals(postId));
        saveComments();
    }

}
