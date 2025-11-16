package gui;
import javax.swing.*;
import javax.swing.Timer;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import filehandler.FileHandler;
import model.*;
import services.*;

public class GuiApp extends JFrame {
    // Services
    private FileHandler fileHandler;
    private AuthService authService;
    private PostService postService;
    private CommentService commentService;
    private NotificationService notificationService;
    private FriendService friendService;
    private ProfileService profileService;
    private KeywordFilter keywordFilter;

    // UI Components
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private JPanel loginPanel;
    private JPanel registerPanel;
    private JPanel homePanel;
    private JPanel feedPanel;
    private JPanel profilePanel;
    private JPanel friendsPanel;
    private JPanel notificationsPanel;

    // Color Scheme
    private final Color PRIMARY_COLOR =new Color(20, 179, 184) ;
    private final Color PRIMARY_DARK = new Color(23, 189, 169);
    private final Color SECONDARY_COLOR = new Color(52, 61, 64);
    private final Color BACKGROUND_COLOR = new Color(255, 255, 255);
    private final Color PANEL_COLOR = new Color(255, 255, 255);
    private final Color TEXT_COLOR = new Color(33, 37, 41);


    class GradientPanel extends JPanel {
        private Color color1, color2;
        private boolean vertical;

        public GradientPanel(Color color1, Color color2, boolean vertical) {
            this.color1 = color1;
            this.color2 = color2;
            this.vertical = vertical;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_RENDERING,
                    RenderingHints.VALUE_RENDER_QUALITY);
            int w = getWidth(), h = getHeight();

            GradientPaint gp = vertical ?
                    new GradientPaint(0, 0, color1, 0, h, color2) :
                    new GradientPaint(0, 0, color1, w, 0, color2);
            g2d.setPaint(gp);
            g2d.fillRect(0, 0, w, h);
        }
    }

    public GuiApp() {
        initializeServices();
        setupMainFrame();
        createLoginPanel();
        createRegisterPanel();
        showLoginPanel();
    }

    private void initializeServices() {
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
    }


    private void reloadServicesAfterLogin() {

        postService = new PostService(fileHandler, keywordFilter,
                authService.getAllUsers(), notificationService);

        profileService = new ProfileService(authService.getAllUsers(),
                fileHandler, postService);

        friendService = new FriendService(authService.getAllUsers(),
                notificationService, fileHandler);
    }

    private void setupMainFrame() {
        setTitle("Social Media Platform");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        add(mainPanel);
    }

    private void createLoginPanel() {
        loginPanel = new JPanel(new BorderLayout());
        loginPanel.setBackground(BACKGROUND_COLOR);

        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(PRIMARY_COLOR);
        headerPanel.setPreferredSize(new Dimension(0, 80));
        JLabel titleLabel = new JLabel("Social Media Platform");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel);

        // Center panel with login form
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setBackground(BACKGROUND_COLOR);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240), 2),
                new EmptyBorder(40, 50, 40, 50)));

        GridBagConstraints formGbc = new GridBagConstraints();
        formGbc.gridwidth = GridBagConstraints.REMAINDER;
        formGbc.fill = GridBagConstraints.HORIZONTAL;
        formGbc.insets = new Insets(8, 0, 8, 0);

        JLabel loginLabel = new JLabel("Login to Your Account");
        loginLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        loginLabel.setForeground(new Color(30, 41, 59));
        formPanel.add(loginLabel, formGbc);

        JLabel subtitleLabel = new JLabel("Welcome back! Please enter your details.");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitleLabel.setForeground(new Color(100, 116, 139));
        formPanel.add(subtitleLabel, formGbc);

        formPanel.add(Box.createVerticalStrut(25), formGbc);

        JLabel usernameLabel = new JLabel("Username:");
        usernameLabel.setFont(new Font("Segoe UI", Font.ROMAN_BASELINE, 15));
        usernameLabel.setForeground(TEXT_COLOR);
        formPanel.add(usernameLabel, formGbc);

        final JTextField usernameField = new JTextField(20);
        usernameField.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        usernameField.setPreferredSize(new Dimension(280, 42));
        usernameField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225), 1),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        usernameField.setBackground(new Color(248, 250, 252));
        formPanel.add(usernameField, formGbc);

        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setFont(new Font("Segoe UI", Font.ROMAN_BASELINE, 15));
        passwordLabel.setForeground(TEXT_COLOR);
        formPanel.add(passwordLabel, formGbc);

        final JPasswordField passwordField = new JPasswordField(20);
        passwordField.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        passwordField.setPreferredSize(new Dimension(280, 42));
        passwordField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225), 1),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        passwordField.setBackground(new Color(248, 250, 252));
        formPanel.add(passwordField, formGbc);

        formPanel.add(Box.createVerticalStrut(10), formGbc);

        JButton loginButton = createStyledButton("Login", PRIMARY_COLOR);
        loginButton.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());

            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Username and password are required!",
                        "Validation Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (authService.login(username, password)) {

                passwordField.setText("");
                usernameField.setText("");
                reloadServicesAfterLogin();

                createHomePanel();
                showHomePanel();

                JOptionPane.showMessageDialog(this,
                        "Welcome back, " + username + "!",
                        "Login Successful",
                        JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Invalid username or password!",
                        "Login Error",
                        JOptionPane.ERROR_MESSAGE);
                passwordField.setText("");
            }
        });
        formPanel.add(loginButton, formGbc);

        formPanel.add(Box.createVerticalStrut(10), formGbc);

        JButton registerButton = createStyledButton("Create New Account", new Color(100, 100, 100));
        registerButton.addActionListener(e -> showRegisterPanel());
        formPanel.add(registerButton, formGbc);

        centerPanel.add(formPanel, gbc);

        loginPanel.add(headerPanel, BorderLayout.NORTH);
        loginPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(loginPanel, "login");
    }

    private void createRegisterPanel() {
        registerPanel = new JPanel(new BorderLayout());
        registerPanel.setBackground(BACKGROUND_COLOR);

        // Header
        GradientPanel headerPanel = new GradientPanel(
                new Color(92, 241, 246),
                new Color(52, 206, 193),
                false);
        headerPanel.setPreferredSize(new Dimension(0, 100));
        JLabel titleLabel = new JLabel("Create Your Account");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel);

        // Center panel with register form
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setBackground(BACKGROUND_COLOR);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(230, 230, 230), 1),
                new EmptyBorder(30, 40, 30, 40)));

        GridBagConstraints formGbc = new GridBagConstraints();
        formGbc.gridwidth = GridBagConstraints.REMAINDER;
        formGbc.fill = GridBagConstraints.HORIZONTAL;
        formGbc.insets = new Insets(5, 0, 5, 0);

        JLabel registerLabel = new JLabel("Sign Up");
        registerLabel.setFont(new Font("Arial", Font.BOLD, 20));
        formPanel.add(registerLabel, formGbc);

        formPanel.add(Box.createVerticalStrut(10), formGbc);

        JLabel usernameLabel = new JLabel("Username (3-20 characters):");
        formPanel.add(usernameLabel, formGbc);


        final JTextField usernameField = new JTextField(20);
        usernameField.setPreferredSize(new Dimension(250, 35));
        formPanel.add(usernameField, formGbc);

        JLabel emailLabel = new JLabel("Email:");
        formPanel.add(emailLabel, formGbc);

        final JTextField emailField = new JTextField(20);
        emailField.setPreferredSize(new Dimension(250, 35));
        formPanel.add(emailField, formGbc);

        JLabel passwordLabel = new JLabel("Password (min 6 characters):");
        formPanel.add(passwordLabel, formGbc);

        final JPasswordField passwordField = new JPasswordField(20);
        passwordField.setPreferredSize(new Dimension(250, 35));
        formPanel.add(passwordField, formGbc);

        formPanel.add(Box.createVerticalStrut(10), formGbc);

        JButton registerButton = createStyledButton("Register", PRIMARY_COLOR);
        registerButton.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String email = emailField.getText().trim();
            String password = new String(passwordField.getPassword());


            if (username.isEmpty() || email.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "All fields are required!",
                        "Validation Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Check if username already exists
            if (authService.usernameExists(username)) {
                JOptionPane.showMessageDialog(this,
                        "Username already exists! Please choose another.",
                        "Registration Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Check if email already exists
            if (authService.emailExists(email)) {
                JOptionPane.showMessageDialog(this,
                        "Email already registered! Please use another email.",
                        "Registration Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Validate username format
            if (!authService.isValidUsername(username)) {
                JOptionPane.showMessageDialog(this,
                        "Invalid username! Must be 3-20 characters, letters, numbers, and underscores only.",
                        "Validation Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Validate email format
            if (!authService.isValidEmail(email)) {
                JOptionPane.showMessageDialog(this,
                        "Invalid email format!",
                        "Validation Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Validate password length
            if (password.length() < 6) {
                JOptionPane.showMessageDialog(this,
                        "Password must be at least 6 characters long!",
                        "Validation Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (password.length() > 50) {
                JOptionPane.showMessageDialog(this,
                        "Password cannot exceed 50 characters!",
                        "Validation Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Now attempt registration
            if (authService.register(username, password, email)) {
                JOptionPane.showMessageDialog(this,
                        "Registration successful! Please login.",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);

                // Clear fields
                usernameField.setText("");
                emailField.setText("");
                passwordField.setText("");

                showLoginPanel();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Registration failed! Please try again.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        formPanel.add(registerButton, formGbc);

        JButton backButton = createStyledButton("Back to Login", new Color(100, 100, 100));
        backButton.addActionListener(e -> showLoginPanel());
        formPanel.add(backButton, formGbc);

        centerPanel.add(formPanel, gbc);

        registerPanel.add(headerPanel, BorderLayout.NORTH);
        registerPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(registerPanel, "register");
    }


    private void createHomePanel() {
        homePanel = new JPanel(new BorderLayout());
        homePanel.setBackground(BACKGROUND_COLOR);

        // Top Navigation Bar
        JPanel navBar = createNavigationBar();
        homePanel.add(navBar, BorderLayout.NORTH);

        // Main Content Area with CardLayout
        CardLayout contentLayout = new CardLayout();
        JPanel contentPanel = new JPanel(contentLayout);

        // Create different views
        feedPanel = createFeedPanel();
        profilePanel = createProfilePanel();
        friendsPanel = createFriendsPanel();
        notificationsPanel = createNotificationsPanel();

        contentPanel.add(feedPanel, "feed");
        contentPanel.add(profilePanel, "profile");
        contentPanel.add(friendsPanel, "friends");
        contentPanel.add(notificationsPanel, "notifications");

        homePanel.add(contentPanel, BorderLayout.CENTER);
        mainPanel.add(homePanel, "home");
    }

    private JPanel createNavigationBar() {
        JPanel navBar = new JPanel(new BorderLayout());
        navBar.setBackground(SECONDARY_COLOR);
        navBar.setPreferredSize(new Dimension(0, 60));
        navBar.setBorder(new EmptyBorder(10, 20, 10, 20));

        JLabel appName = new JLabel("Social Media");
        appName.setFont(new Font("Arial", Font.BOLD, 20));
        appName.setForeground(Color.WHITE);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setBackground(SECONDARY_COLOR);

        JButton feedBtn = createNavButton("Feed");
        JButton profileBtn = createNavButton("Profile");
        JButton friendsBtn = createNavButton("Friends");

        int unreadCount = notificationService.getUnreadCount(authService.getCurrentUsername());
        JButton notifBtn = createNavButton("Notifications (" + unreadCount + ")");
        JButton logoutBtn = createNavButton("Logout");

        feedBtn.addActionListener(e -> showFeedPanel());
        profileBtn.addActionListener(e -> showProfilePanel());
        friendsBtn.addActionListener(e -> showFriendsPanel());
        notifBtn.addActionListener(e -> showNotificationsPanel());
        logoutBtn.addActionListener(e -> {
            authService.logout();
            showLoginPanel();
        });

        buttonPanel.add(feedBtn);
        buttonPanel.add(profileBtn);
        buttonPanel.add(friendsBtn);
        buttonPanel.add(notifBtn);
        buttonPanel.add(logoutBtn);

        navBar.add(appName, BorderLayout.WEST);
        navBar.add(buttonPanel, BorderLayout.EAST);

        return navBar;
    }



    private JPanel createFeedPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(PANEL_COLOR);

        // Header with Create Post button
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel feedLabel = new JLabel("Your Feed");
        feedLabel.setFont(new Font("Arial", Font.BOLD, 24));

        JButton createPostBtn = createStyledButton("Create Post", PRIMARY_COLOR);
        createPostBtn.addActionListener(e -> showCreatePostDialog());

        headerPanel.add(feedLabel, BorderLayout.WEST);
        headerPanel.add(createPostBtn, BorderLayout.EAST);

        // Posts container
        JPanel postsContainer = new JPanel();
        postsContainer.setLayout(new BoxLayout(postsContainer, BoxLayout.Y_AXIS));
        postsContainer.setBackground(PANEL_COLOR);

        String username = authService.getCurrentUsername();
        List<Post> feed = postService.getFeedForUser(username);

        if (feed.isEmpty()) {
            JLabel emptyLabel = new JLabel("Your feed is empty. Add friends or create posts!");
            emptyLabel.setFont(new Font("Arial", Font.PLAIN, 16));
            emptyLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            postsContainer.add(Box.createVerticalStrut(50));
            postsContainer.add(emptyLabel);
        } else {
            for (Post post : feed) {
                postsContainer.add(createPostCard(post));
                postsContainer.add(Box.createVerticalStrut(10));
            }
        }

        JScrollPane scrollPane = new JScrollPane(postsContainer);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        panel.add(headerPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createPostCard(Post post) {
        // Create a custom panel class with hovered field
        class HoverablePanel extends JPanel {
            boolean hovered = false;

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (hovered) {
                    Graphics2D g2 = (Graphics2D) g;
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(new Color(66, 133, 244, 15));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                }
            }
        }

        HoverablePanel card = new HoverablePanel();
        card.setLayout(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
                new EmptyBorder(20, 25, 20, 25)));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 400));

        card.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                card.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(PRIMARY_COLOR, 2),
                        new EmptyBorder(19, 24, 19, 24)));
                card.hovered = true;
                card.repaint();
            }
            public void mouseExited(MouseEvent e) {
                card.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
                        new EmptyBorder(20, 25, 20, 25)));
                card.hovered = false;
                card.repaint();
            }
        });

        // Post header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Color.WHITE);

        JPanel leftHeaderPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftHeaderPanel.setBackground(Color.WHITE);

        JLabel profilePicLabel = createCircularProfilePic(post.getAuthor(), 40);
        leftHeaderPanel.add(profilePicLabel);

        JPanel authorInfoPanel = new JPanel(new GridLayout(2, 1, 0, 2));
        authorInfoPanel.setBackground(Color.WHITE);

        JLabel authorLabel = new JLabel("@" + post.getAuthor().getUsername());
        authorLabel.setFont(new Font("Segoe UI", Font.BOLD, 17));
        authorLabel.setForeground(new Color(30, 41, 59));

        JLabel nameLabel = new JLabel(post.getAuthor().getName());
        nameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        nameLabel.setForeground(new Color(100, 116, 139));

        authorInfoPanel.add(authorLabel);
        authorInfoPanel.add(nameLabel);

        leftHeaderPanel.add(authorInfoPanel);

        JLabel typeAndVisibilityLabel = new JLabel(post.getPostType() + " • " + post.getVisibility());
        typeAndVisibilityLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        typeAndVisibilityLabel.setForeground(new Color(100, 116, 139));

        headerPanel.add(leftHeaderPanel, BorderLayout.WEST);
        headerPanel.add(typeAndVisibilityLabel, BorderLayout.EAST);

        // Center panel for content and media
        JPanel centerPanel = new JPanel(new BorderLayout(0, 10));
        centerPanel.setBackground(Color.WHITE);

        // Post content
        JTextArea contentArea = new JTextArea(post.getPostPreview(200));
        contentArea.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        contentArea.setForeground(new Color(51, 65, 85));
        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);
        contentArea.setEditable(false);
        contentArea.setBackground(Color.WHITE);
        contentArea.setBorder(new EmptyBorder(12, 0, 12, 0));
        centerPanel.add(contentArea, BorderLayout.NORTH);

        // Media display
        if (!post.getMediaUrl().isEmpty()) {
            if ("IMAGE".equals(post.getPostType())) {
                try {
                    java.io.File imageFile = new java.io.File(post.getMediaUrl());
                    if (imageFile.exists()) {
                        ImageIcon imageIcon = new ImageIcon(post.getMediaUrl());
                        // Scale image to fit
                        Image scaledImage = imageIcon.getImage().getScaledInstance(500, 200, Image.SCALE_SMOOTH);
                        JLabel imageLabel = new JLabel(new ImageIcon(scaledImage));
                        imageLabel.setBorder(new LineBorder(new Color(226, 232, 240), 1));
                        centerPanel.add(imageLabel, BorderLayout.CENTER);
                    } else {

                        try {
                            java.net.URL url = new java.net.URL(post.getMediaUrl());
                            ImageIcon imageIcon = new ImageIcon(url);
                            Image scaledImage = imageIcon.getImage().getScaledInstance(500, 200, Image.SCALE_SMOOTH);
                            JLabel imageLabel = new JLabel(new ImageIcon(scaledImage));
                            imageLabel.setBorder(new LineBorder(new Color(226, 232, 240), 1));
                            centerPanel.add(imageLabel, BorderLayout.CENTER);
                        } catch (Exception e) {
                            JLabel errorLabel = new JLabel("📷 [Image not available]");
                            errorLabel.setFont(new Font("Segoe UI", Font.ITALIC, 13));
                            errorLabel.setForeground(Color.GRAY);
                            centerPanel.add(errorLabel, BorderLayout.CENTER);
                        }
                    }
                } catch (Exception e) {
                    JLabel errorLabel = new JLabel("📷 [Image not available]");
                    errorLabel.setFont(new Font("Segoe UI", Font.ITALIC, 13));
                    errorLabel.setForeground(Color.GRAY);
                    centerPanel.add(errorLabel, BorderLayout.CENTER);
                }
            } else if ("VIDEO".equals(post.getPostType())) {
                // Video placeholder with file info
                JPanel videoPanel = new JPanel(new BorderLayout());
                videoPanel.setBackground(new Color(240, 240, 240));
                videoPanel.setBorder(new LineBorder(new Color(226, 232, 240), 1));
                videoPanel.setPreferredSize(new Dimension(500, 150));

                JLabel videoIcon = new JLabel("🎬 VIDEO", JLabel.CENTER);
                videoIcon.setFont(new Font("Segoe UI", Font.BOLD, 24));
                videoIcon.setForeground(new Color(100, 116, 139));

                java.io.File videoFile = new java.io.File(post.getMediaUrl());
                String fileName = videoFile.getName();
                JLabel fileNameLabel = new JLabel(fileName, JLabel.CENTER);
                fileNameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                fileNameLabel.setForeground(Color.GRAY);

                JPanel videoContent = new JPanel(new GridLayout(2, 1));
                videoContent.setBackground(new Color(240, 240, 240));
                videoContent.add(videoIcon);
                videoContent.add(fileNameLabel);

                videoPanel.add(videoContent, BorderLayout.CENTER);
                centerPanel.add(videoPanel, BorderLayout.CENTER);
            }
        }

        // Engagement panel
        JPanel engagementPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        engagementPanel.setBackground(Color.WHITE);

        String currentUsername = authService.getCurrentUsername();

        // Create buttons with emojis and better styling
        JButton likeBtn = new JButton(
                post.isLikedBy(currentUsername) ?
                        "Like " + post.getLikesCount() :
                        " ViewLikes " + post.getLikesCount()
        );
        JButton viewLikesBtn = new JButton(" View Likes");
        JButton commentBtn = new JButton(" Comment " + post.getCommentCount());
        JButton shareBtn = new JButton(" Share " + post.getSharesCount());
        JButton viewBtn = new JButton(" View Details");

        // Style all engagement buttons
        styleEngagementButton(likeBtn);
        styleEngagementButton(viewLikesBtn);
        styleEngagementButton(commentBtn);
        styleEngagementButton(shareBtn);
        styleEngagementButton(viewBtn);

        // Add hover effects to engagement buttons

        // Like button with animation
        likeBtn.addActionListener(e -> {
            animateLike(likeBtn, post, currentUsername);
            if (post.isLikedBy(currentUsername)) {
                postService.unlikePost(post.getPostId(), currentUsername);
                likeBtn.setText("🤍 Like " + post.getLikesCount());
            } else {
                postService.likePost(post.getPostId(), currentUsername);
                likeBtn.setText("❤️ Like " + post.getLikesCount());
            }
            // Small delay before refresh for better UX
            Timer refreshTimer = new Timer(300, evt -> refreshFeed());
            refreshTimer.setRepeats(false);
            refreshTimer.start();
        });

        viewLikesBtn.addActionListener(e -> showLikersDialog(post));

        commentBtn.addActionListener(e -> showCommentDialog(post));

        shareBtn.addActionListener(e -> {
            if (post.isSharedBy(currentUsername)) {
                JOptionPane.showMessageDialog(this,
                        "You have already shared this post.",
                        "Already Shared",
                        JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            Post sharedPost = postService.createSharedPost(post.getPostId(), currentUsername);

            if (sharedPost != null) {
                JOptionPane.showMessageDialog(this,
                        "Post shared successfully! It will appear in your feed.",
                        "Share",
                        JOptionPane.INFORMATION_MESSAGE);
                refreshFeed();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Failed to share post.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        viewBtn.addActionListener(e -> showPostDetailsDialog(post));

        engagementPanel.add(likeBtn);
        engagementPanel.add(viewLikesBtn);
        engagementPanel.add(commentBtn);
        engagementPanel.add(shareBtn);
        engagementPanel.add(viewBtn);

        // Add delete button only if current user is the author
        if (post.getAuthor().getUsername().equals(currentUsername)) {
            JButton deleteBtn = new JButton("🗑️ Delete");
            styleEngagementButton(deleteBtn);
            deleteBtn.setForeground(new Color(220, 53, 69));
            addButtonHoverEffect(deleteBtn, new Color(255, 240, 240));

            deleteBtn.addActionListener(e -> {
                int confirm = JOptionPane.showConfirmDialog(this,
                        "Are you sure you want to delete this post?",
                        "Confirm Delete",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE);

                if (confirm == JOptionPane.YES_OPTION) {
                    if (postService.deletePost(post.getPostId(), currentUsername)) {
                        JOptionPane.showMessageDialog(this,
                                "Post deleted successfully!",
                                "Success",
                                JOptionPane.INFORMATION_MESSAGE);
                        refreshFeed();
                    } else {
                        JOptionPane.showMessageDialog(this,
                                "Failed to delete post.",
                                "Error",
                                JOptionPane.ERROR_MESSAGE);
                    }
                }
            });

            engagementPanel.add(deleteBtn);
        }

        card.add(headerPanel, BorderLayout.NORTH);
        card.add(centerPanel, BorderLayout.CENTER);
        card.add(engagementPanel, BorderLayout.SOUTH);

        return card;
    }

    // Helper method for like animation
    private void animateLike(JButton likeBtn, Post post, String currentUsername) {
        Timer timer = new Timer(50, null);
        final int[] scale = {100};
        final boolean isLiking = !post.isLikedBy(currentUsername);

        timer.addActionListener(e -> {
            if (isLiking) {
                scale[0] += 10;
                if (scale[0] >= 130) {
                    scale[0] = 130;
                    Timer shrinkTimer = new Timer(30, null);
                    shrinkTimer.addActionListener(e2 -> {
                        scale[0] -= 5;
                        if (scale[0] <= 100) {
                            scale[0] = 100;
                            shrinkTimer.stop();
                        }
                        likeBtn.setFont(new Font("Arial", Font.PLAIN, 12 + (scale[0] - 100) / 10));
                        likeBtn.revalidate();
                    });
                    shrinkTimer.start();
                    timer.stop();
                }
            }
            likeBtn.setFont(new Font("Arial", Font.PLAIN, 12 + (scale[0] - 100) / 10));
            likeBtn.revalidate();
        });
        timer.start();
    }

    // Helper method for button hover effects
    private void addButtonHoverEffect(JButton button, Color hoverColor) {
        Color originalBg = button.getBackground();

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(hoverColor);
                button.setBorderPainted(true);
                button.setBorder(BorderFactory.createLineBorder(PRIMARY_COLOR, 1));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(originalBg);
                button.setBorderPainted(false);
            }
        });
    }

    private JPanel createSkeletonPostCard() {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
                new EmptyBorder(20, 25, 20, 25)));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));

        // Animated shimmer effect
        Timer timer = new Timer(50, null);
        final int[] offset = {0};

        JPanel shimmerPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;

                // Create shimmer gradient
                GradientPaint gp = new GradientPaint(
                        offset[0], 0, new Color(240, 240, 240),
                        offset[0] + 100, 0, new Color(255, 255, 255)
                );
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };

        timer.addActionListener(e -> {
            offset[0] = (offset[0] + 5) % card.getWidth();
            shimmerPanel.repaint();
        });
        timer.start();

        card.add(shimmerPanel);
        return card;
    }

    private JScrollPane createSmoothScrollPane(JComponent component) {
        JScrollPane scrollPane = new JScrollPane(component);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        // Smooth scrolling
        scrollPane.getVerticalScrollBar().addAdjustmentListener(e -> {
            if (!e.getValueIsAdjusting()) {
                Timer timer = new Timer(10, null);
                final int[] current = {scrollPane.getVerticalScrollBar().getValue()};
                final int target = e.getValue();

                timer.addActionListener(event -> {
                    int diff = target - current[0];
                    if (Math.abs(diff) < 2) {
                        timer.stop();
                    } else {
                        current[0] += diff / 5;
                        scrollPane.getVerticalScrollBar().setValue(current[0]);
                    }
                });
                timer.start();
            }
        });

        return scrollPane;
    }

    private JButton createAnimatedNotificationButton(int count) {
        JButton notifBtn = createNavButton("🔔 Notifications");

        if (count > 0) {
            // Add pulsing badge
            Timer pulseTimer = new Timer(1000, null);
            final boolean[] growing = {true};
            final int[] size = {12};

            pulseTimer.addActionListener(e -> {
                if (growing[0]) {
                    size[0]++;
                    if (size[0] >= 16) growing[0] = false;
                } else {
                    size[0]--;
                    if (size[0] <= 12) growing[0] = true;
                }
                notifBtn.setText("🔔 Notifications (" + count + ")");
                notifBtn.repaint();
            });
            pulseTimer.start();
        }

        return notifBtn;
    }

    private void fadeInComponent(JComponent component) {
        final float[] alpha = {0.0f};
        Timer timer = new Timer(30, null);

        timer.addActionListener(e -> {
            alpha[0] += 0.05f;
            if (alpha[0] >= 1.0f) {
                alpha[0] = 1.0f;
                timer.stop();
            }
            component.setOpaque(false);
            component.repaint();
        });
        timer.start();
    }

    private JLabel createInteractiveProfilePic(User user, int size) {
        JLabel picLabel = createCircularProfilePic(user, size);
        final int originalSize = size;

        picLabel.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                // Zoom in effect
                Timer zoomTimer = new Timer(20, null);
                final int[] currentSize = {originalSize};

                zoomTimer.addActionListener(event -> {
                    currentSize[0] += 2;
                    if (currentSize[0] >= originalSize + 10) {
                        currentSize[0] = originalSize + 10;
                        zoomTimer.stop();
                    }
                    picLabel.setPreferredSize(new Dimension(currentSize[0], currentSize[0]));
                    picLabel.revalidate();
                });
                zoomTimer.start();
            }

            public void mouseExited(MouseEvent e) {
                // Zoom out effect
                picLabel.setPreferredSize(new Dimension(originalSize, originalSize));
                picLabel.revalidate();
            }
        });

        picLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return picLabel;
    }

    private void deleteProfile() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete your profile?\n" +
                        "This action cannot be undone!\n\n" +
                        "All your posts, comments, and data will be permanently deleted.",
                "Confirm Profile Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            // Ask for password confirmation
            JPasswordField passwordField = new JPasswordField();
            int passwordConfirm = JOptionPane.showConfirmDialog(this,
                    passwordField,
                    "Enter your password to confirm deletion:",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE);

            if (passwordConfirm == JOptionPane.OK_OPTION) {
                String password = new String(passwordField.getPassword());
                String username = authService.getCurrentUsername();

                // Verify password
                if (authService.login(username, password)) {
                    // Delete user's posts
                    postService.deleteAllPostsByUser(username);

                    // Remove from all friends' lists
                    friendService.removeUserFromAllFriends(username);

                    // Delete user account
                    if (authService.deleteAccount(username)) {
                        JOptionPane.showMessageDialog(this,
                                "Your profile has been deleted successfully.\nGoodbye!",
                                "Profile Deleted",
                                JOptionPane.INFORMATION_MESSAGE);

                        // Return to login screen
                        showLoginPanel();
                    } else {
                        JOptionPane.showMessageDialog(this,
                                "Failed to delete profile. Please try again.",
                                "Error",
                                JOptionPane.ERROR_MESSAGE);
                    }
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Incorrect password! Profile deletion cancelled.",
                            "Authentication Failed",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }


    private JLabel createCircularProfilePic(User user, int size) {
        JLabel picLabel = new JLabel();
        picLabel.setPreferredSize(new Dimension(size, size));

        try {
            ImageIcon icon = null;

            // Try to load the profile picture
            if (user.getProfilePicture() != null &&
                    !user.getProfilePicture().equals("default.png") &&
                    !user.getProfilePicture().trim().isEmpty()) {

                java.io.File imgFile = new java.io.File(user.getProfilePicture());
                if (imgFile.exists()) {
                    icon = new ImageIcon(user.getProfilePicture());

                    // Check if image loaded successfull
                    if (icon.getIconWidth() > 0) {

                        Image originalImg = icon.getImage();

                        java.awt.image.BufferedImage scaledBI = new java.awt.image.BufferedImage(
                                size, size, java.awt.image.BufferedImage.TYPE_INT_ARGB
                        );

                        // Get graphics to draw on the new scaled image
                        Graphics2D g2_scale = scaledBI.createGraphics();


                        g2_scale.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                                RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                        g2_scale.setRenderingHint(RenderingHints.KEY_RENDERING,
                                RenderingHints.VALUE_RENDER_QUALITY);
                        g2_scale.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                RenderingHints.VALUE_ANTIALIAS_ON);

                        // Draw the original image onto the new, smaller buffer
                        g2_scale.drawImage(originalImg, 0, 0, size, size, null);
                        g2_scale.dispose(); // Always dispose graphics contexts

                        // Now, create the circular image using our reliably scaled image
                        picLabel.setIcon(new ImageIcon(createCircularImage(scaledBI, size)));



                        return picLabel;
                    }
                }
            }

            // If no valid image, create default avatar with initials
            picLabel.setIcon(createDefaultAvatar(user, size));

        } catch (Exception e) {
            // If any error, show default avatar
            picLabel.setIcon(createDefaultAvatar(user, size));
        }

        return picLabel;
    }

    private Image createCircularImage(Image img, int size) {
        java.awt.image.BufferedImage circularImage = new java.awt.image.BufferedImage(
                size, size, java.awt.image.BufferedImage.TYPE_INT_ARGB);

        Graphics2D g2 = circularImage.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Create circular clip
        g2.setClip(new java.awt.geom.Ellipse2D.Float(0, 0, size, size));
        g2.drawImage(img, 0, 0, size, size, null);

        // Draw border
        g2.setClip(null);
        g2.setColor(new Color(226, 232, 240));
        g2.setStroke(new java.awt.BasicStroke(2));
        g2.drawOval(1, 1, size - 2, size - 2);

        g2.dispose();
        return circularImage;
    }

    private ImageIcon createDefaultAvatar(User user, int size) {
        java.awt.image.BufferedImage avatar = new java.awt.image.BufferedImage(
                size, size, java.awt.image.BufferedImage.TYPE_INT_ARGB);

        Graphics2D g2 = avatar.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Draw circle background with gradient
        GradientPaint gp = new GradientPaint(0, 0, PRIMARY_COLOR, size, size, PRIMARY_DARK);
        g2.setPaint(gp);
        g2.fillOval(0, 0, size, size);

        // Draw initials
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Arial", Font.BOLD, size / 2));

        String initials = getInitials(user);
        FontMetrics fm = g2.getFontMetrics();
        int x = (size - fm.stringWidth(initials)) / 2;
        int y = ((size - fm.getHeight()) / 2) + fm.getAscent();

        g2.drawString(initials, x, y);
        g2.dispose();

        return new ImageIcon(avatar);
    }

    private String getInitials(User user) {
        String name = user.getName();
        if (name == null || name.trim().isEmpty()) {
            return user.getUsername().substring(0, 1).toUpperCase();
        }

        String[] parts = name.trim().split("\\s+");
        if (parts.length >= 2) {
            return (parts[0].substring(0, 1) + parts[1].substring(0, 1)).toUpperCase();
        } else {
            return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
        }
    }

    private void showCreatePostDialog() {
        JDialog dialog = new JDialog(this, "Create New Post", true);
        dialog.setSize(550, 500);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JTextArea contentArea = new JTextArea(10, 40);
        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);
        contentArea.setFont(new Font("Arial", Font.PLAIN, 14));
        JScrollPane scrollPane = new JScrollPane(contentArea);

        JPanel optionsPanel = new JPanel(new GridLayout(5, 2, 10, 10));

        JLabel typeLabel = new JLabel("Post Type:");
        String[] types = {"TEXT", "IMAGE", "VIDEO"};
        JComboBox<String> typeCombo = new JComboBox<>(types);

        JLabel visibilityLabel = new JLabel("Visibility:");
        String[] visibilities = {"PUBLIC", "FRIENDS", "PRIVATE"};
        JComboBox<String> visibilityCombo = new JComboBox<>(visibilities);

        JLabel locationLabel = new JLabel("Location:");
        JTextField locationField = new JTextField();

        // Media URL field (initially hidden)
        JLabel mediaLabel = new JLabel("Media URL/Path:");
        JTextField mediaField = new JTextField();
        mediaLabel.setVisible(false);
        mediaField.setVisible(false);

        // Browse button for file selection
        JLabel browseLabel = new JLabel("");
        JButton browseButton = new JButton("Browse File");
        browseButton.setFont(new Font("Arial", Font.PLAIN, 12));
        browseButton.setVisible(false);

        browseButton.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            String postType = (String) typeCombo.getSelectedItem();

            // Set file filter based on post type
            if ("IMAGE".equals(postType)) {
                fileChooser.setFileFilter(new javax.swing.filechooser.FileFilter() {
                    public boolean accept(java.io.File f) {
                        if (f.isDirectory()) return true;
                        String name = f.getName().toLowerCase();
                        return name.endsWith(".jpg") || name.endsWith(".jpeg") ||
                                name.endsWith(".png") || name.endsWith(".gif") ||
                                name.endsWith(".bmp");
                    }
                    public String getDescription() {
                        return "Image Files (*.jpg, *.png, *.gif, *.bmp)";
                    }
                });
            } else if ("VIDEO".equals(postType)) {
                fileChooser.setFileFilter(new javax.swing.filechooser.FileFilter() {
                    public boolean accept(java.io.File f) {
                        if (f.isDirectory()) return true;
                        String name = f.getName().toLowerCase();
                        return name.endsWith(".mp4") || name.endsWith(".avi") ||
                                name.endsWith(".mov") || name.endsWith(".mkv") ||
                                name.endsWith(".wmv");
                    }
                    public String getDescription() {
                        return "Video Files (*.mp4, *.avi, *.mov, *.mkv)";
                    }
                });
            }

            int result = fileChooser.showOpenDialog(dialog);
            if (result == JFileChooser.APPROVE_OPTION) {
                java.io.File selectedFile = fileChooser.getSelectedFile();
                mediaField.setText(selectedFile.getAbsolutePath());
            }
        });

        // Add listener to show/hide media fields based on post type
        typeCombo.addActionListener(e -> {
            String selectedType = (String) typeCombo.getSelectedItem();
            boolean showMedia = "IMAGE".equals(selectedType) || "VIDEO".equals(selectedType);
            mediaLabel.setVisible(showMedia);
            mediaField.setVisible(showMedia);
            browseButton.setVisible(showMedia);

            if (showMedia) {
                if ("IMAGE".equals(selectedType)) {
                    mediaLabel.setText("Image URL/Path:");
                } else {
                    mediaLabel.setText("Video URL/Path:");
                }
            }

            dialog.revalidate();
            dialog.repaint();
        });

        optionsPanel.add(typeLabel);
        optionsPanel.add(typeCombo);
        optionsPanel.add(visibilityLabel);
        optionsPanel.add(visibilityCombo);
        optionsPanel.add(locationLabel);
        optionsPanel.add(locationField);
        optionsPanel.add(mediaLabel);
        optionsPanel.add(mediaField);
        optionsPanel.add(browseLabel);
        optionsPanel.add(browseButton);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton postBtn = createStyledButton("Post", PRIMARY_COLOR);
        JButton cancelBtn = createStyledButton("Cancel", Color.GRAY);

        postBtn.addActionListener(e -> {
            String content = contentArea.getText().trim();
            String type = (String) typeCombo.getSelectedItem();
            String mediaUrl = mediaField.getText().trim();

            // Validation
            if (content.isEmpty()) {
                JOptionPane.showMessageDialog(dialog,
                        "Please enter post content!",
                        "Validation Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Check if media URL is required and provided
            if (("IMAGE".equals(type) || "VIDEO".equals(type)) && mediaUrl.isEmpty()) {
                int choice = JOptionPane.showConfirmDialog(dialog,
                        "You selected " + type + " type but no media file is attached.\n" +
                                "Do you want to post without media (as TEXT)?",
                        "No Media Attached",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.QUESTION_MESSAGE);

                if (choice == JOptionPane.YES_OPTION) {
                    type = "TEXT";
                    mediaUrl = "";
                } else {
                    return;
                }
            }

            // Create the post
            User author = authService.getCurrentUser();
            String visibility = (String) visibilityCombo.getSelectedItem();

            Post post = postService.createPost(author, content, type, mediaUrl, visibility);
            if (post != null) {
                if (!locationField.getText().trim().isEmpty()) {
                    post.setLocation(locationField.getText().trim());
                    postService.savePosts();
                }

                JOptionPane.showMessageDialog(dialog,
                        "Post created successfully!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
                refreshFeed();
            } else {
                JOptionPane.showMessageDialog(dialog,
                        "Failed to create post. Please try again.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelBtn.addActionListener(e -> dialog.dispose());

        buttonPanel.add(postBtn);
        buttonPanel.add(cancelBtn);

        panel.add(new JLabel("What's on your mind?"), BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel southPanel = new JPanel(new BorderLayout(10, 10));
        southPanel.add(optionsPanel, BorderLayout.CENTER);
        southPanel.add(buttonPanel, BorderLayout.SOUTH);

        panel.add(southPanel, BorderLayout.SOUTH);

        dialog.add(panel);
        dialog.setVisible(true);
    }
    private void showCommentDialog(Post post) {
        JDialog dialog = new JDialog(this, "Add Comment", true);
        dialog.setSize(400, 200);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JTextArea commentArea = new JTextArea(5, 30);
        commentArea.setLineWrap(true);
        commentArea.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(commentArea);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton submitBtn = createStyledButton("Comment", PRIMARY_COLOR);
        JButton cancelBtn = createStyledButton("Cancel", Color.GRAY);

        submitBtn.addActionListener(e -> {
            String comment = commentArea.getText().trim();
            if (!comment.isEmpty()) {
                commentService.addComment(post.getPostId(),
                        authService.getCurrentUsername(), comment, post);
                postService.savePosts();
                dialog.dispose();
                refreshFeed();
            }
        });

        cancelBtn.addActionListener(e -> dialog.dispose());

        buttonPanel.add(submitBtn);
        buttonPanel.add(cancelBtn);

        panel.add(new JLabel("Write your comment:"), BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void showPostDetailsDialog(Post post) {
        JDialog dialog = new JDialog(this, "Post Details", true);
        dialog.setSize(700, 600);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Top panel with post content and media
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setBackground(Color.WHITE);

        JLabel authorLabel = new JLabel("Post by @" + post.getAuthor().getUsername() +
                " • " + post.getPostType());
        authorLabel.setFont(new Font("Arial", Font.BOLD, 16));
        topPanel.add(authorLabel, BorderLayout.NORTH);

        // Post content
        JTextArea postContent = new JTextArea(post.getContent());
        postContent.setEditable(false);
        postContent.setLineWrap(true);
        postContent.setWrapStyleWord(true);
        postContent.setFont(new Font("Arial", Font.PLAIN, 14));
        JScrollPane postScroll = new JScrollPane(postContent);
        postScroll.setPreferredSize(new Dimension(0, 100));

        JPanel contentAndMediaPanel = new JPanel(new BorderLayout(10, 10));
        contentAndMediaPanel.add(postScroll, BorderLayout.NORTH);

        // Display media if present
        if (!post.getMediaUrl().isEmpty()) {
            if ("IMAGE".equals(post.getPostType())) {
                try {
                    java.io.File imageFile = new java.io.File(post.getMediaUrl());
                    if (imageFile.exists()) {
                        ImageIcon imageIcon = new ImageIcon(post.getMediaUrl());
                        // Scale image to fit dialog
                        Image scaledImage = imageIcon.getImage().getScaledInstance(600, 250, Image.SCALE_SMOOTH);
                        JLabel imageLabel = new JLabel(new ImageIcon(scaledImage));
                        imageLabel.setBorder(new LineBorder(new Color(226, 232, 240), 2));
                        contentAndMediaPanel.add(imageLabel, BorderLayout.CENTER);
                    } else {
                        // Try as URL
                        try {
                            java.net.URL url = new java.net.URL(post.getMediaUrl());
                            ImageIcon imageIcon = new ImageIcon(url);
                            Image scaledImage = imageIcon.getImage().getScaledInstance(600, 250, Image.SCALE_SMOOTH);
                            JLabel imageLabel = new JLabel(new ImageIcon(scaledImage));
                            imageLabel.setBorder(new LineBorder(new Color(226, 232, 240), 2));
                            contentAndMediaPanel.add(imageLabel, BorderLayout.CENTER);
                        } catch (Exception e) {
                            JLabel errorLabel = new JLabel("📷 [Image not available at: " + post.getMediaUrl() + "]");
                            errorLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));
                            errorLabel.setForeground(Color.GRAY);
                            contentAndMediaPanel.add(errorLabel, BorderLayout.CENTER);
                        }
                    }
                } catch (Exception e) {
                    JLabel errorLabel = new JLabel("📷 [Image not available]");
                    errorLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));
                    errorLabel.setForeground(Color.GRAY);
                    contentAndMediaPanel.add(errorLabel, BorderLayout.CENTER);
                }
            } else if ("VIDEO".equals(post.getPostType())) {
                // Video placeholder with file info
                JPanel videoPanel = new JPanel(new BorderLayout());
                videoPanel.setBackground(new Color(240, 240, 240));
                videoPanel.setBorder(new LineBorder(new Color(226, 232, 240), 2));
                videoPanel.setPreferredSize(new Dimension(600, 200));

                JLabel videoIcon = new JLabel("🎬 VIDEO FILE", JLabel.CENTER);
                videoIcon.setFont(new Font("Segoe UI", Font.BOLD, 28));
                videoIcon.setForeground(new Color(100, 116, 139));

                java.io.File videoFile = new java.io.File(post.getMediaUrl());
                String fileName = videoFile.getName();
                JLabel fileNameLabel = new JLabel("File: " + fileName, JLabel.CENTER);
                fileNameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                fileNameLabel.setForeground(Color.GRAY);

                JLabel pathLabel = new JLabel("Path: " + post.getMediaUrl(), JLabel.CENTER);
                pathLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                pathLabel.setForeground(Color.LIGHT_GRAY);

                JPanel videoContent = new JPanel(new GridLayout(3, 1, 5, 5));
                videoContent.setBackground(new Color(240, 240, 240));
                videoContent.add(videoIcon);
                videoContent.add(fileNameLabel);
                videoContent.add(pathLabel);

                videoPanel.add(videoContent, BorderLayout.CENTER);
                contentAndMediaPanel.add(videoPanel, BorderLayout.CENTER);
            }
        }

        topPanel.add(contentAndMediaPanel, BorderLayout.CENTER);

        // Comments section
        JPanel commentsPanel = new JPanel();
        commentsPanel.setLayout(new BoxLayout(commentsPanel, BoxLayout.Y_AXIS));

        String currentUsername = authService.getCurrentUsername();
        List<Comment> comments = commentService.getCommentsForPost(post.getPostId());

        if (comments.isEmpty()) {
            commentsPanel.add(new JLabel("No comments yet."));
        } else {
            for (Comment comment : comments) {
                JPanel commentCard = new JPanel(new BorderLayout(5, 5));
                commentCard.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(new Color(230, 230, 230), 1),
                        new EmptyBorder(10, 10, 10, 10)));
                commentCard.setBackground(Color.WHITE);
                commentCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));

                JLabel commentLabel = new JLabel("<html><b>@" + comment.getUsername() +
                        "</b><br>" + comment.getContent() + "</html>");
                commentLabel.setFont(new Font("Arial", Font.PLAIN, 13));
                commentCard.add(commentLabel, BorderLayout.CENTER);

                if (comment.getUsername().equals(currentUsername) ||
                        post.getAuthor().getUsername().equals(currentUsername)) {

                    JButton deleteCommentBtn = new JButton("Delete");
                    deleteCommentBtn.setFont(new Font("Arial", Font.BOLD, 11));
                    deleteCommentBtn.setForeground(new Color(220, 53, 69));
                    deleteCommentBtn.setFocusPainted(false);
                    deleteCommentBtn.setBorderPainted(false);
                    deleteCommentBtn.setBackground(Color.WHITE);
                    deleteCommentBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
                    deleteCommentBtn.setPreferredSize(new Dimension(70, 30));

                    deleteCommentBtn.addActionListener(e -> {
                        int confirm = JOptionPane.showConfirmDialog(dialog,
                                "Are you sure you want to delete this comment?",
                                "Confirm Delete",
                                JOptionPane.YES_NO_OPTION,
                                JOptionPane.WARNING_MESSAGE);

                        if (confirm == JOptionPane.YES_OPTION) {
                            if (commentService.deleteComment(comment.getCommentId(), currentUsername, post)) {
                                postService.savePosts();
                                JOptionPane.showMessageDialog(dialog,
                                        "Comment deleted successfully!",
                                        "Success",
                                        JOptionPane.INFORMATION_MESSAGE);
                                dialog.dispose();
                                refreshFeed();
                                showPostDetailsDialog(post);
                            } else {
                                JOptionPane.showMessageDialog(dialog,
                                        "Failed to delete comment.",
                                        "Error",
                                        JOptionPane.ERROR_MESSAGE);
                            }
                        }
                    });

                    commentCard.add(deleteCommentBtn, BorderLayout.EAST);
                }

                commentsPanel.add(commentCard);
                commentsPanel.add(Box.createVerticalStrut(8));
            }
        }

        JScrollPane commentsScroll = new JScrollPane(commentsPanel);

        JLabel commentsLabel = new JLabel("Comments:");
        commentsLabel.setFont(new Font("Arial", Font.BOLD, 16));
        commentsLabel.setBorder(new EmptyBorder(10, 0, 10, 0));

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.add(commentsLabel, BorderLayout.NORTH);
        centerPanel.add(commentsScroll, BorderLayout.CENTER);

        JButton closeBtn = createStyledButton("Close", Color.GRAY);
        closeBtn.addActionListener(e -> dialog.dispose());

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(centerPanel, BorderLayout.CENTER);
        panel.add(closeBtn, BorderLayout.SOUTH);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void showLikersDialog(Post post) {
        JDialog dialog = new JDialog(this, "Liked By", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("People who liked this post (" + post.getLikesCount() + "):");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));

        JPanel likersPanel = new JPanel();
        likersPanel.setLayout(new BoxLayout(likersPanel, BoxLayout.Y_AXIS));
        likersPanel.setBackground(Color.WHITE);

        // Get the set of users who liked the post
        Set<String> likers = post.getLikes();

        if (likers.isEmpty()) {
            JLabel noLikesLabel = new JLabel("No likes yet.");
            noLikesLabel.setFont(new Font("Arial", Font.PLAIN, 14));
            noLikesLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            likersPanel.add(Box.createVerticalStrut(20));
            likersPanel.add(noLikesLabel);
        } else {
            for (String username : likers) {
                JPanel likerCard = new JPanel(new BorderLayout());
                likerCard.setBackground(Color.WHITE);
                likerCard.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(new Color(230, 230, 230), 1),
                        new EmptyBorder(10, 15, 10, 15)));
                likerCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));

                JLabel nameLabel = new JLabel("@" + username);
                nameLabel.setFont(new Font("Arial", Font.BOLD, 14));

                likerCard.add(nameLabel, BorderLayout.CENTER);

                likersPanel.add(likerCard);
                likersPanel.add(Box.createVerticalStrut(5));
            }
        }

        JScrollPane scrollPane = new JScrollPane(likersPanel);
        scrollPane.setBorder(null);

        JButton closeBtn = createStyledButton("Close", Color.GRAY);
        closeBtn.addActionListener(e -> dialog.dispose());

        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(closeBtn, BorderLayout.SOUTH);

        dialog.add(panel);
        dialog.setVisible(true);
    }
    private JPanel createProfilePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(PANEL_COLOR);

        JPanel profileCard = new JPanel(new GridBagLayout());
        profileCard.setBackground(Color.WHITE);
        profileCard.setBorder(new EmptyBorder(30, 30, 30, 30));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 0, 5, 0);

        User currentUser = authService.getCurrentUser();

        // Display profile picture - CENTER IT
        JLabel profilePicLabel = createCircularProfilePic(currentUser, 120);
        gbc.anchor = GridBagConstraints.CENTER;
        profileCard.add(profilePicLabel, gbc);
        gbc.anchor = GridBagConstraints.WEST; // Reset anchor
        profileCard.add(Box.createVerticalStrut(10), gbc);

        JLabel nameLabel = new JLabel("Name: " + currentUser.getName());
        nameLabel.setFont(new Font("Arial", Font.BOLD, 18));
        profileCard.add(nameLabel, gbc);

        JLabel usernameLabel = new JLabel("@" + currentUser.getUsername());
        usernameLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        usernameLabel.setForeground(Color.GRAY);
        profileCard.add(usernameLabel, gbc);

        profileCard.add(Box.createVerticalStrut(10), gbc);

        JLabel emailLabel = new JLabel("Email: " + currentUser.getEmail());
        profileCard.add(emailLabel, gbc);

        JLabel bioLabel = new JLabel("Bio: " + (currentUser.getBio().isEmpty() ? "No bio yet" : currentUser.getBio()));
        profileCard.add(bioLabel, gbc);

        JLabel locationLabel = new JLabel("Location: " + (currentUser.getLocation().isEmpty() ? "Not specified" : currentUser.getLocation()));
        profileCard.add(locationLabel, gbc);

        JLabel friendsLabel = new JLabel("Friends: " + currentUser.getFriendsCount());
        profileCard.add(friendsLabel, gbc);

        profileCard.add(Box.createVerticalStrut(20), gbc);

        JButton editBtn = createStyledButton("Edit Profile", PRIMARY_COLOR);
        editBtn.addActionListener(e -> showEditProfileDialog());
        profileCard.add(editBtn, gbc);

        JButton statsBtn = createStyledButton("View Statistics", new Color(100, 100, 100));
        statsBtn.addActionListener(e -> showStatisticsDialog());
        profileCard.add(statsBtn, gbc);

        JButton deleteBtn = createStyledButton("Delete Profile", new Color(220, 53, 69));
        deleteBtn.addActionListener(e -> deleteProfile());
        profileCard.add(deleteBtn, gbc);

        panel.add(profileCard, BorderLayout.NORTH);

        return panel;
    }
    private void showEditProfileDialog() {
        JDialog dialog = new JDialog(this, "Edit Profile", true);
        dialog.setSize(550, 750);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        panel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 0, 5, 0);

        User currentUser = authService.getCurrentUser();

        // Display current profile picture at the top
        final JLabel[] currentPicLabelHolder = new JLabel[1];
        currentPicLabelHolder[0] = createCircularProfilePic(currentUser, 100);

        JPanel picDisplayPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        picDisplayPanel.setBackground(Color.WHITE);
        picDisplayPanel.add(currentPicLabelHolder[0]);
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(picDisplayPanel, gbc);
        panel.add(Box.createVerticalStrut(15), gbc);
        gbc.anchor = GridBagConstraints.WEST;

        panel.add(new JLabel("Name:"), gbc);
        JTextField nameField = new JTextField(currentUser.getName(), 20);
        panel.add(nameField, gbc);

        panel.add(new JLabel("Bio:"), gbc);
        JTextArea bioArea = new JTextArea(currentUser.getBio(), 3, 20);
        bioArea.setLineWrap(true);
        panel.add(new JScrollPane(bioArea), gbc);

        panel.add(new JLabel("Location:"), gbc);
        JTextField locationField = new JTextField(currentUser.getLocation(), 20);
        panel.add(locationField, gbc);

        // Profile Picture Section with proper layout
        panel.add(new JLabel("Profile Picture:"), gbc);

        JPanel picPanel = new JPanel(new BorderLayout(5, 5));
        JTextField picField = new JTextField(currentUser.getProfilePicture());
        picField.setPreferredSize(new Dimension(200, 30));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));

        JButton browseBtn = new JButton("Browse");
        browseBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        browseBtn.setPreferredSize(new Dimension(90, 30));
        browseBtn.setFocusPainted(false);
        browseBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JButton removeBtn = new JButton("Remove");
        removeBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        removeBtn.setPreferredSize(new Dimension(90, 30));
        removeBtn.setFocusPainted(false);
        removeBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        removeBtn.setForeground(new Color(220, 53, 69));

        browseBtn.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setFileFilter(new javax.swing.filechooser.FileFilter() {
                public boolean accept(java.io.File f) {
                    if (f.isDirectory()) return true;
                    String name = f.getName().toLowerCase();
                    return name.endsWith(".jpg") || name.endsWith(".jpeg") ||
                            name.endsWith(".png") || name.endsWith(".gif");
                }
                public String getDescription() {
                    return "Image Files (*.jpg, *.png, *.gif)";
                }
            });

            int result = fileChooser.showOpenDialog(dialog);
            if (result == JFileChooser.APPROVE_OPTION) {
                picField.setText(fileChooser.getSelectedFile().getAbsolutePath());
            }
        });

        removeBtn.addActionListener(e -> {
            picField.setText("default.png");
            JOptionPane.showMessageDialog(dialog,
                    "Profile picture will be removed when you save changes.",
                    "Remove Picture",
                    JOptionPane.INFORMATION_MESSAGE);
        });

        buttonPanel.add(browseBtn);
        buttonPanel.add(removeBtn);

        picPanel.add(picField, BorderLayout.NORTH);
        picPanel.add(buttonPanel, BorderLayout.CENTER);

        panel.add(picPanel, gbc);

        JButton saveBtn = createStyledButton("Save Changes", PRIMARY_COLOR);
        saveBtn.addActionListener(e -> {
            String username = authService.getCurrentUsername();
            profileService.updateName(username, nameField.getText());
            profileService.updateBio(username, bioArea.getText());
            profileService.updateLocation(username, locationField.getText());

            String picPath = picField.getText().trim();
            if (picPath.equals("default.png") || picPath.isEmpty()) {
                // Remove profile picture
                profileService.updateProfilePicture(username, "default.png");
            } else {
                // Update with new picture
                profileService.updateProfilePicture(username, picPath);
            }

            authService.refreshCurrentUser();
            JOptionPane.showMessageDialog(dialog,
                    "Profile updated successfully!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);
            dialog.dispose();
            refreshProfile();
        });

        panel.add(Box.createVerticalStrut(10), gbc);
        panel.add(saveBtn, gbc);

        JButton cancelBtn = createStyledButton("Cancel", new Color(100, 100, 100));
        cancelBtn.addActionListener(e -> dialog.dispose());
        panel.add(cancelBtn, gbc);
        panel.add(Box.createVerticalStrut(20), gbc);
        dialog.add(panel);
        dialog.setVisible(true);
    }
    private void showStatisticsDialog() {
        Map<String, Object> stats = profileService.getUserStatistics(authService.getCurrentUsername());

        StringBuilder message = new StringBuilder();
        message.append("Profile Statistics:\n\n");
        message.append("Friends: ").append(stats.get("friends_count")).append("\n");
        message.append("Posts: ").append(stats.getOrDefault("posts_count", 0)).append("\n");
        message.append("Total Likes: ").append(stats.getOrDefault("total_likes", 0)).append("\n");
        message.append("Total Comments: ").append(stats.getOrDefault("total_comments", 0)).append("\n");

        JOptionPane.showMessageDialog(this, message.toString(), "Statistics", JOptionPane.INFORMATION_MESSAGE);
    }

    private JPanel createFriendsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(PANEL_COLOR);

        JTabbedPane tabbedPane = new JTabbedPane();

        // Friends List Tab
        JPanel friendsListPanel = new JPanel();
        friendsListPanel.setLayout(new BoxLayout(friendsListPanel, BoxLayout.Y_AXIS));
        friendsListPanel.setBackground(PANEL_COLOR);

        String username = authService.getCurrentUsername();
        List<User> friends = friendService.getFriendsList(username);

        if (friends.isEmpty()) {
            JLabel emptyLabel = new JLabel("No friends yet. Search for users to connect!");
            emptyLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            friendsListPanel.add(Box.createVerticalStrut(30));
            friendsListPanel.add(emptyLabel);
        } else {
            for (User friend : friends) {
                friendsListPanel.add(createFriendCard(friend));
                friendsListPanel.add(Box.createVerticalStrut(10));
            }
        }

        JScrollPane friendsScroll = new JScrollPane(friendsListPanel);
        friendsScroll.setBorder(null);

        // Friend Requests Tab
        JPanel requestsPanel = new JPanel();
        requestsPanel.setLayout(new BoxLayout(requestsPanel, BoxLayout.Y_AXIS));
        requestsPanel.setBackground(PANEL_COLOR);

        List<User> requests = friendService.getPendingRequests(username);

        if (requests.isEmpty()) {
            JLabel emptyLabel = new JLabel("No pending friend requests.");
            emptyLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            requestsPanel.add(Box.createVerticalStrut(30));
            requestsPanel.add(emptyLabel);
        } else {
            for (User requester : requests) {
                requestsPanel.add(createRequestCard(requester));
                requestsPanel.add(Box.createVerticalStrut(10));
            }
        }

        JScrollPane requestsScroll = new JScrollPane(requestsPanel);
        requestsScroll.setBorder(null);

        // Search Users Tab
        JPanel searchPanel = createSearchUsersPanel();

        tabbedPane.addTab("Friends (" + friends.size() + ")", friendsScroll);
        tabbedPane.addTab("Requests (" + requests.size() + ")", requestsScroll);
        tabbedPane.addTab("Search Users", searchPanel);

        panel.add(tabbedPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createFriendCard(User friend) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(230, 230, 230), 1),
                new EmptyBorder(15, 20, 15, 20)));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));

        JPanel infoPanel = new JPanel(new GridLayout(2, 1));
        infoPanel.setBackground(Color.WHITE);

        JLabel nameLabel = new JLabel("@" + friend.getUsername() + " - " + friend.getName());
        nameLabel.setFont(new Font("Arial", Font.BOLD, 14));

        JLabel bioLabel = new JLabel(friend.getBio().isEmpty() ? "No bio" :
                friend.getBio().substring(0, Math.min(60, friend.getBio().length())));
        bioLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        bioLabel.setForeground(Color.GRAY);

        infoPanel.add(nameLabel);
        infoPanel.add(bioLabel);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(Color.WHITE);

        JButton viewBtn = createStyledButton("View Profile", PRIMARY_COLOR);
        JButton unfriendBtn = createStyledButton("Unfriend", new Color(220, 53, 69));

        viewBtn.addActionListener(e -> showUserProfileDialog(friend));
        unfriendBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to unfriend " + friend.getUsername() + "?",
                    "Confirm Unfriend", JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                friendService.unfriend(authService.getCurrentUsername(), friend.getUsername());
                authService.refreshCurrentUser();
                refreshFriends();
            }
        });

        buttonPanel.add(viewBtn);
        buttonPanel.add(unfriendBtn);

        card.add(infoPanel, BorderLayout.CENTER);
        card.add(buttonPanel, BorderLayout.EAST);

        return card;
    }

    private JPanel createRequestCard(User requester) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(230, 230, 230), 1),
                new EmptyBorder(15, 20, 15, 20)));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));

        JLabel nameLabel = new JLabel("@" + requester.getUsername() + " - " + requester.getName());
        nameLabel.setFont(new Font("Arial", Font.BOLD, 14));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(Color.WHITE);

        JButton acceptBtn = createStyledButton("Accept", new Color(40, 167, 69));
        JButton rejectBtn = createStyledButton("Reject", new Color(220, 53, 69));

        acceptBtn.addActionListener(e -> {
            if (friendService.acceptFriendRequest(authService.getCurrentUsername(),
                    requester.getUsername())) {
                authService.refreshCurrentUser();
                JOptionPane.showMessageDialog(this, "Friend request accepted!");
                refreshFriends();
            }
        });

        rejectBtn.addActionListener(e -> {
            if (friendService.rejectFriendRequest(authService.getCurrentUsername(),
                    requester.getUsername())) {
                authService.refreshCurrentUser();
                refreshFriends();
            }
        });

        buttonPanel.add(acceptBtn);
        buttonPanel.add(rejectBtn);

        card.add(nameLabel, BorderLayout.CENTER);
        card.add(buttonPanel, BorderLayout.EAST);

        return card;
    }

    private JPanel createSearchUsersPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(PANEL_COLOR);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Search bar
        JPanel searchBar = new JPanel(new BorderLayout(10, 0));
        searchBar.setBackground(Color.WHITE);
        searchBar.setBorder(new EmptyBorder(10, 10, 10, 10));

        JTextField searchField = new JTextField();
        searchField.setFont(new Font("Arial", Font.PLAIN, 14));

        JButton searchBtn = createStyledButton("Search", PRIMARY_COLOR);

        searchBar.add(searchField, BorderLayout.CENTER);
        searchBar.add(searchBtn, BorderLayout.EAST);

        // Results panel
        JPanel resultsPanel = new JPanel();
        resultsPanel.setLayout(new BoxLayout(resultsPanel, BoxLayout.Y_AXIS));
        resultsPanel.setBackground(PANEL_COLOR);

        JScrollPane scrollPane = new JScrollPane(resultsPanel);
        scrollPane.setBorder(null);

        searchBtn.addActionListener(e -> {
            String query = searchField.getText().trim();
            if (!query.isEmpty()) {
                resultsPanel.removeAll();
                List<User> results = authService.searchUsers(query);

                if (results.isEmpty()) {
                    JLabel noResults = new JLabel("No users found.");
                    noResults.setAlignmentX(Component.CENTER_ALIGNMENT);
                    resultsPanel.add(Box.createVerticalStrut(30));
                    resultsPanel.add(noResults);
                } else {
                    for (User user : results) {
                        if (!user.getUsername().equals(authService.getCurrentUsername())) {
                            resultsPanel.add(createSearchResultCard(user));
                            resultsPanel.add(Box.createVerticalStrut(10));
                        }
                    }
                }

                resultsPanel.revalidate();
                resultsPanel.repaint();
            }
        });

        panel.add(searchBar, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createSearchResultCard(User user) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(230, 230, 230), 1),
                new EmptyBorder(15, 20, 15, 20)));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));

        JLabel nameLabel = new JLabel("@" + user.getUsername() + " - " + user.getName());
        nameLabel.setFont(new Font("Arial", Font.BOLD, 14));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(Color.WHITE);

        String currentUsername = authService.getCurrentUsername();
        String status = friendService.getFriendshipStatus(currentUsername, user.getUsername());

        JButton actionBtn;

        if (status.equals("FRIENDS")) {
            actionBtn = createStyledButton("Friends", new Color(100, 100, 100));
            actionBtn.setEnabled(false);
        } else if (status.equals("REQUEST_SENT")) {
            actionBtn = createStyledButton("Cancel Request", new Color(220, 53, 69));
            actionBtn.addActionListener(e -> {
                friendService.cancelFriendRequest(currentUsername, user.getUsername());
                authService.refreshCurrentUser();
                refreshFriends();
            });
        } else {
            actionBtn = createStyledButton("Add Friend", PRIMARY_COLOR);
            actionBtn.addActionListener(e -> {
                if (friendService.sendFriendRequest(currentUsername, user.getUsername())) {
                    authService.refreshCurrentUser();
                    JOptionPane.showMessageDialog(this, "Friend request sent!");
                    refreshFriends();
                }
            });
        }

        JButton viewBtn = createStyledButton("View Profile", new Color(100, 100, 100));
        viewBtn.addActionListener(e -> showUserProfileDialog(user));

        buttonPanel.add(viewBtn);
        buttonPanel.add(actionBtn);

        card.add(nameLabel, BorderLayout.CENTER);
        card.add(buttonPanel, BorderLayout.EAST);

        return card;
    }

    private void showUserProfileDialog(User user) {
        JDialog dialog = new JDialog(this, "@" + user.getUsername() + "'s Profile", true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel infoPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 0, 5, 0);

        JLabel nameLabel = new JLabel("Name: " + user.getName());
        nameLabel.setFont(new Font("Arial", Font.BOLD, 16));
        infoPanel.add(nameLabel, gbc);

        JLabel usernameLabel = new JLabel("@" + user.getUsername());
        usernameLabel.setForeground(Color.GRAY);
        infoPanel.add(usernameLabel, gbc);

        infoPanel.add(Box.createVerticalStrut(10), gbc);

        JLabel bioLabel = new JLabel("<html>Bio: " +
                (user.getBio().isEmpty() ? "No bio yet" : user.getBio()) + "</html>");
        infoPanel.add(bioLabel, gbc);

        JLabel locationLabel = new JLabel("Location: " +
                (user.getLocation().isEmpty() ? "Not specified" : user.getLocation()));
        infoPanel.add(locationLabel, gbc);

        JLabel friendsLabel = new JLabel("Friends: " + user.getFriendsCount());
        infoPanel.add(friendsLabel, gbc);

        // Posts section
        JPanel postsPanel = new JPanel();
        postsPanel.setLayout(new BoxLayout(postsPanel, BoxLayout.Y_AXIS));

        List<Post> userPosts = postService.getPostsByUser(user.getUsername());
        postsPanel.add(new JLabel("Recent Posts (" + userPosts.size() + "):"));

        if (userPosts.isEmpty()) {
            postsPanel.add(new JLabel("No posts yet."));
        } else {
            for (int i = 0; i < Math.min(3, userPosts.size()); i++) {
                Post post = userPosts.get(i);
                JLabel postLabel = new JLabel("• " + post.getPostPreview(50));
                postLabel.setFont(new Font("Arial", Font.PLAIN, 12));
                postsPanel.add(postLabel);
            }
        }

        JButton closeBtn = createStyledButton("Close", Color.GRAY);
        closeBtn.addActionListener(e -> dialog.dispose());

        panel.add(infoPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(postsPanel), BorderLayout.CENTER);
        panel.add(closeBtn, BorderLayout.SOUTH);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private JPanel createNotificationsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(PANEL_COLOR);

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel notifLabel = new JLabel("Notifications");
        notifLabel.setFont(new Font("Arial", Font.BOLD, 24));

        JButton markAllReadBtn = createStyledButton("Mark All as Read", PRIMARY_COLOR);
        markAllReadBtn.addActionListener(e -> {
            notificationService.markAllAsRead(authService.getCurrentUsername());
            refreshNotifications();
        });

        headerPanel.add(notifLabel, BorderLayout.WEST);
        headerPanel.add(markAllReadBtn, BorderLayout.EAST);

        // Notifications list
        JPanel notificationsContainer = new JPanel();
        notificationsContainer.setLayout(new BoxLayout(notificationsContainer, BoxLayout.Y_AXIS));
        notificationsContainer.setBackground(PANEL_COLOR);

        String username = authService.getCurrentUsername();
        List<Notification> notifications = notificationService.getUserNotifications(username);

        if (notifications.isEmpty()) {
            JLabel emptyLabel = new JLabel("No notifications.");
            emptyLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            notificationsContainer.add(Box.createVerticalStrut(30));
            notificationsContainer.add(emptyLabel);
        } else {
            for (Notification notif : notifications) {
                notificationsContainer.add(createNotificationCard(notif));
                notificationsContainer.add(Box.createVerticalStrut(5));
            }
        }

        JScrollPane scrollPane = new JScrollPane(notificationsContainer);
        scrollPane.setBorder(null);

        panel.add(headerPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createNotificationCard(Notification notif) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(notif.isRead() ? Color.WHITE : new Color(240, 248, 255));
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(230, 230, 230), 1),
                new EmptyBorder(12, 15, 12, 15)));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));

        JLabel messageLabel = new JLabel(notif.getFormattedNotification());
        messageLabel.setFont(new Font("Arial", Font.PLAIN, 13));

        card.add(messageLabel, BorderLayout.CENTER);

        return card;
    }

    // Navigation methods
    private void showLoginPanel() {
        cardLayout.show(mainPanel, "login");
    }

    private void showRegisterPanel() {
        cardLayout.show(mainPanel, "register");
    }

    private void showHomePanel() {
        cardLayout.show(mainPanel, "home");
        refreshFeed();
    }

    private void showFeedPanel() {
        refreshFeed();
    }

    private void showProfilePanel() {
        refreshProfile();
    }

    private void showFriendsPanel() {
        refreshFriends();
    }

    private void showNotificationsPanel() {
        refreshNotifications();
    }

    // Refresh methods
    private void refreshFeed() {
        if (homePanel != null) {
            homePanel.remove(1); // Remove old content

            CardLayout contentLayout = new CardLayout();
            JPanel contentPanel = new JPanel(contentLayout);

            feedPanel = createFeedPanel();
            profilePanel = createProfilePanel();
            friendsPanel = createFriendsPanel();
            notificationsPanel = createNotificationsPanel();

            contentPanel.add(feedPanel, "feed");
            contentPanel.add(profilePanel, "profile");
            contentPanel.add(friendsPanel, "friends");
            contentPanel.add(notificationsPanel, "notifications");

            homePanel.add(contentPanel, BorderLayout.CENTER);
            contentLayout.show(contentPanel, "feed");

            homePanel.revalidate();
            homePanel.repaint();
        }
    }

    private void refreshProfile() {
        if (homePanel != null) {
            homePanel.remove(1);

            CardLayout contentLayout = new CardLayout();
            JPanel contentPanel = new JPanel(contentLayout);

            feedPanel = createFeedPanel();
            profilePanel = createProfilePanel();
            friendsPanel = createFriendsPanel();
            notificationsPanel = createNotificationsPanel();

            contentPanel.add(feedPanel, "feed");
            contentPanel.add(profilePanel, "profile");
            contentPanel.add(friendsPanel, "friends");
            contentPanel.add(notificationsPanel, "notifications");

            homePanel.add(contentPanel, BorderLayout.CENTER);
            contentLayout.show(contentPanel, "profile");

            homePanel.revalidate();
            homePanel.repaint();
        }
    }

    private void refreshFriends() {
        if (homePanel != null) {
            homePanel.remove(1);

            CardLayout contentLayout = new CardLayout();
            JPanel contentPanel = new JPanel(contentLayout);

            feedPanel = createFeedPanel();
            profilePanel = createProfilePanel();
            friendsPanel = createFriendsPanel();
            notificationsPanel = createNotificationsPanel();

            contentPanel.add(feedPanel, "feed");
            contentPanel.add(profilePanel, "profile");
            contentPanel.add(friendsPanel, "friends");
            contentPanel.add(notificationsPanel, "notifications");

            homePanel.add(contentPanel, BorderLayout.CENTER);
            contentLayout.show(contentPanel, "friends");

            homePanel.revalidate();
            homePanel.repaint();
        }
    }

    private void refreshNotifications() {
        if (homePanel != null) {
            homePanel.remove(1);

            CardLayout contentLayout = new CardLayout();
            JPanel contentPanel = new JPanel(contentLayout);

            feedPanel = createFeedPanel();
            profilePanel = createProfilePanel();
            friendsPanel = createFriendsPanel();
            notificationsPanel = createNotificationsPanel();

            contentPanel.add(feedPanel, "feed");
            contentPanel.add(profilePanel, "profile");
            contentPanel.add(friendsPanel, "friends");
            contentPanel.add(notificationsPanel, "notifications");

            homePanel.add(contentPanel, BorderLayout.CENTER);
            contentLayout.show(contentPanel, "notifications");

            // Update notification count in nav bar
            homePanel.remove(0);
            homePanel.add(createNavigationBar(), BorderLayout.NORTH, 0);

            homePanel.revalidate();
            homePanel.repaint();
        }
    }

    private JPanel createLoadingSpinner() {
        JPanel panel = new JPanel() {
            private int angle = 0;

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                int centerX = getWidth() / 2;
                int centerY = getHeight() / 2;
                int radius = 30;

                g2.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(PRIMARY_COLOR);
                g2.drawArc(centerX - radius, centerY - radius,
                        radius * 2, radius * 2, angle, 270);
            }
        };

        Timer timer = new Timer(20, e -> {
            panel.repaint();
        });
        timer.start();

        return panel;
    }

    // UI Helper methods
    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text) {
            private float alpha = 1.0f;
            private Timer timer;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                Color c1 = bgColor, c2 = bgColor.darker();
                if (getModel().isPressed()) {
                    c2 = bgColor.darker().darker();
                    c1 = c1.darker();
                } else if (getModel().isRollover()) {
                    c1 = bgColor.brighter();
                    c2 = bgColor;
                }

                // Add subtle shadow
                g2.setColor(new Color(0, 0, 0, 30));
                g2.fillRoundRect(2, 2, getWidth()-2, getHeight()-2, 10, 10);

                GradientPaint gp = new GradientPaint(0, 0, c1, 0, getHeight(), c2);
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth()-2, getHeight()-2, 10, 10);
                g2.dispose();

                super.paintComponent(g);
            }
        };

        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setPreferredSize(new Dimension(140, 42));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Add scale animation on hover
        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                button.setPreferredSize(new Dimension(145, 44));
                button.revalidate();
            }
            public void mouseExited(MouseEvent e) {
                button.setPreferredSize(new Dimension(140, 42));
                button.revalidate();
            }
        });

        return button;
    }


    private JButton createNavButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(SECONDARY_COLOR);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.PLAIN, 13));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                button.setBackground(PRIMARY_COLOR);
            }
            public void mouseExited(MouseEvent e) {
                button.setBackground(SECONDARY_COLOR);
            }
        });

        return button;
    }

    private void styleEngagementButton(JButton button) {
        button.setFont(new Font("Arial", Font.PLAIN, 12));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setBackground(PANEL_COLOR);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }

            GuiApp gui = new GuiApp();
            gui.setVisible(true);
        });
    }
}