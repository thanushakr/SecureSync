package ui;

import crypto.DecryptionService;
import crypto.EncryptionService;
import crypto.RSAKeyManager;
import model.Message;
import model.User;
import util.MessageStore;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

/**
 * Main SecureSync application dashboard with Forest Green (#2D6A4F) sidebar,
 * Cream (#F8F9FA) header & main area, Sage Green (#95D5B2) highlights,
 * and Earth Brown (#774936) supporting accents.
 */
public class DashboardFrame extends JFrame {

    private static final String CARD_SEND = "SEND";
    private static final String CARD_INBOX = "INBOX";
    private static final String CARD_HISTORY = "HISTORY";
    private static final String CARD_RSA_INFO = "RSA_INFO";

    private final MessageStore store;
    private final RSAKeyManager keyManager;
    private final EncryptionService encryptionService;
    private final DecryptionService decryptionService;

    private User activeUser;

    private CardLayout cardLayout;
    private JPanel contentPanel;

    private SendMessagePanel sendPanel;
    private InboxPanel inboxPanel;
    private HistoryPanel historyPanel;
    private RSAInfoPanel rsaInfoPanel;

    private Theme.RoundedButton navSendBtn;
    private Theme.RoundedButton navInboxBtn;
    private Theme.RoundedButton navHistoryBtn;
    private Theme.RoundedButton navRsaBtn;

    private JLabel topSectionLabel;
    private JLabel topUserBadge;
    private JLabel sidebarUserLabel;
    private JLabel sidebarKeyFpLabel;

    public DashboardFrame(
            MessageStore store,
            RSAKeyManager keyManager,
            EncryptionService encryptionService,
            DecryptionService decryptionService,
            User initialUser) {
        this.store = store;
        this.keyManager = keyManager;
        this.encryptionService = encryptionService;
        this.decryptionService = decryptionService;
        this.activeUser = initialUser;

        setTitle("SecureSync — Secure Messaging Using RSA-2048 & AES-256-GCM");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1180, 760);
        setMinimumSize(new Dimension(1000, 660));
        setLocationRelativeTo(null);

        initUI();
        setActiveUser(initialUser);
        navigateTo(CARD_SEND, "Send Encrypted Message", navSendBtn);
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.CREAM);

        // ==================== LEFT SIDEBAR (FOREST GREEN) ====================
        JPanel sidebar = new JPanel(new BorderLayout(0, 16));
        sidebar.setBackground(Theme.FOREST_GREEN);
        sidebar.setPreferredSize(new Dimension(260, 0));
        sidebar.setBorder(new EmptyBorder(22, 16, 20, 16));

        // Brand Header
        JPanel brandPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        brandPanel.setOpaque(false);
        JLabel logoLbl = new JLabel(new Theme.ShieldLogoIcon(40));
        JPanel brandText = new JPanel(new GridLayout(2, 1));
        brandText.setOpaque(false);
        JLabel appTitle = new JLabel("SecureSync");
        appTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        appTitle.setForeground(Color.WHITE);
        JLabel appSub = new JLabel("RSA-2048 + AES-GCM");
        appSub.setFont(Theme.FONT_SMALL);
        appSub.setForeground(Theme.SAGE_GREEN);
        brandText.add(appTitle);
        brandText.add(appSub);
        brandPanel.add(logoLbl);
        brandPanel.add(brandText);

        sidebar.add(brandPanel, BorderLayout.NORTH);

        // Navigation Stack
        JPanel navStack = new JPanel();
        navStack.setLayout(new BoxLayout(navStack, BoxLayout.Y_AXIS));
        navStack.setOpaque(false);
        navStack.setBorder(new EmptyBorder(18, 0, 0, 0));

        navSendBtn = createNavButton("Send Message", Theme.icon(Theme.IconType.SEND, 16, Color.WHITE));
        navInboxBtn = createNavButton("Inbox", Theme.icon(Theme.IconType.INBOX, 16, Color.WHITE));
        navHistoryBtn = createNavButton("Message History", Theme.icon(Theme.IconType.HISTORY, 16, Color.WHITE));
        navRsaBtn = createNavButton("RSA & Math Info", Theme.icon(Theme.IconType.BOOK, 16, Color.WHITE));

        navSendBtn.addActionListener(e -> navigateTo(CARD_SEND, "Send Encrypted Message", navSendBtn));
        navInboxBtn.addActionListener(e -> {
            inboxPanel.refreshMessages();
            navigateTo(CARD_INBOX, "Encrypted Inbox", navInboxBtn);
        });
        navHistoryBtn.addActionListener(e -> {
            historyPanel.refreshHistory();
            navigateTo(CARD_HISTORY, "Session Message History", navHistoryBtn);
        });
        navRsaBtn.addActionListener(e -> navigateTo(CARD_RSA_INFO, "RSA Cryptography & Discrete Math", navRsaBtn));

        navStack.add(navSendBtn);
        navStack.add(Box.createVerticalStrut(8));
        navStack.add(navInboxBtn);
        navStack.add(Box.createVerticalStrut(8));
        navStack.add(navHistoryBtn);
        navStack.add(Box.createVerticalStrut(8));
        navStack.add(navRsaBtn);

        sidebar.add(navStack, BorderLayout.CENTER);

        // Active User Card at bottom of sidebar
        Theme.RoundedPanel userCard = new Theme.RoundedPanel(14, Theme.CREAM, Theme.SAGE_GREEN);
        userCard.setLayout(new BoxLayout(userCard, BoxLayout.Y_AXIS));
        userCard.setBorder(new EmptyBorder(14, 14, 14, 14));

        sidebarUserLabel = new JLabel("Active: User A");
        sidebarUserLabel.setFont(Theme.FONT_BODY_BOLD);
        sidebarUserLabel.setForeground(Theme.FOREST_GREEN);
        sidebarUserLabel.setIcon(Theme.icon(Theme.IconType.USER, 16, Theme.FOREST_GREEN));
        sidebarUserLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebarKeyFpLabel = new JLabel("Key FP: --");
        sidebarKeyFpLabel.setFont(new Font("Consolas", Font.PLAIN, 11));
        sidebarKeyFpLabel.setForeground(Theme.EARTH_BROWN);
        sidebarKeyFpLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        Theme.RoundedButton switchUserBtn = Theme.primaryButton(
                "Switch User",
                Theme.icon(Theme.IconType.SWITCH, 14, Color.WHITE)
        );
        switchUserBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        switchUserBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        switchUserBtn.addActionListener(e -> switchActiveUser());

        Theme.RoundedButton logoutBtn = Theme.secondaryButton("Login Screen", null);
        logoutBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        logoutBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        logoutBtn.setFont(Theme.FONT_SMALL);
        logoutBtn.addActionListener(e -> returnToLogin());

        userCard.add(sidebarUserLabel);
        userCard.add(Box.createVerticalStrut(4));
        userCard.add(sidebarKeyFpLabel);
        userCard.add(Box.createVerticalStrut(12));
        userCard.add(switchUserBtn);
        userCard.add(Box.createVerticalStrut(8));
        userCard.add(logoutBtn);

        sidebar.add(userCard, BorderLayout.SOUTH);
        root.add(sidebar, BorderLayout.WEST);

        // ==================== MAIN RIGHT AREA (CREAM) ====================
        JPanel rightArea = new JPanel(new BorderLayout());
        rightArea.setBackground(Theme.CREAM);

        // Top Header Bar (CREAM)
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Theme.CREAM);
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.SAGE_GREEN),
                new EmptyBorder(14, 24, 14, 24)
        ));

        topSectionLabel = new JLabel("Send Encrypted Message");
        topSectionLabel.setFont(Theme.FONT_HEADER);
        topSectionLabel.setForeground(Theme.FOREST_GREEN);

        JPanel topControls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        topControls.setOpaque(false);

        topUserBadge = new JLabel("Logged in as: User A");
        topUserBadge.setFont(Theme.FONT_BODY_BOLD);
        topUserBadge.setForeground(Theme.EARTH_BROWN);

        Theme.RoundedButton viewKeyBtn = Theme.secondaryButton(
                "My Public Key",
                Theme.icon(Theme.IconType.KEY, 14, Theme.FOREST_GREEN)
        );
        viewKeyBtn.setFont(Theme.FONT_SMALL);
        viewKeyBtn.setBorder(new EmptyBorder(7, 12, 7, 12));
        viewKeyBtn.addActionListener(e -> showPublicKeyDialog());

        Theme.RoundedButton regenKeysBtn = Theme.secondaryButton("Regenerate Keys", null);
        regenKeysBtn.setFont(Theme.FONT_SMALL);
        regenKeysBtn.setBorder(new EmptyBorder(7, 12, 7, 12));
        regenKeysBtn.addActionListener(e -> regenerateAllKeys());

        topControls.add(topUserBadge);
        topControls.add(viewKeyBtn);
        topControls.add(regenKeysBtn);

        topBar.add(topSectionLabel, BorderLayout.WEST);
        topBar.add(topControls, BorderLayout.EAST);
        rightArea.add(topBar, BorderLayout.NORTH);

        // Center CardLayout
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(Theme.CREAM);

        sendPanel = new SendMessagePanel(store, encryptionService, this::onStoreUpdated);
        inboxPanel = new InboxPanel(store, decryptionService, this::onStoreUpdated);
        historyPanel = new HistoryPanel(store);
        rsaInfoPanel = new RSAInfoPanel();

        contentPanel.add(sendPanel, CARD_SEND);
        contentPanel.add(inboxPanel, CARD_INBOX);
        contentPanel.add(historyPanel, CARD_HISTORY);
        contentPanel.add(rsaInfoPanel, CARD_RSA_INFO);

        rightArea.add(contentPanel, BorderLayout.CENTER);
        root.add(rightArea, BorderLayout.CENTER);

        setContentPane(root);
    }

    private Theme.RoundedButton createNavButton(String text, Icon icon) {
        Theme.RoundedButton btn = new Theme.RoundedButton(
                text, icon,
                Theme.FOREST_GREEN,
                new Color(55, 126, 95),
                null,
                Color.WHITE,
                Color.WHITE
        );
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btn.setPreferredSize(new Dimension(224, 44));
        return btn;
    }

    private void navigateTo(String cardName, String sectionTitle, Theme.RoundedButton activeBtn) {
        cardLayout.show(contentPanel, cardName);
        topSectionLabel.setText(sectionTitle);

        applyNavStyle(navSendBtn, Theme.IconType.SEND, navSendBtn == activeBtn);
        applyNavStyle(navInboxBtn, Theme.IconType.INBOX, navInboxBtn == activeBtn);
        applyNavStyle(navHistoryBtn, Theme.IconType.HISTORY, navHistoryBtn == activeBtn);
        applyNavStyle(navRsaBtn, Theme.IconType.BOOK, navRsaBtn == activeBtn);
    }

    private void applyNavStyle(Theme.RoundedButton btn, Theme.IconType iconType, boolean selected) {
        if (selected) {
            btn.setColors(Theme.SAGE_GREEN, Theme.SAGE_GREEN, null, Theme.FOREST_GREEN, Theme.FOREST_GREEN);
            btn.setIcon(Theme.icon(iconType, 16, Theme.FOREST_GREEN));
        } else {
            btn.setColors(Theme.FOREST_GREEN, new Color(55, 126, 95), null, Color.WHITE, Color.WHITE);
            btn.setIcon(Theme.icon(iconType, 16, Color.WHITE));
        }
    }

    private void setActiveUser(User user) {
        this.activeUser = user;
        sidebarUserLabel.setText("Active: " + user.getDisplayName());
        sidebarKeyFpLabel.setText("FP: " + user.getPublicKeyFingerprint());
        topUserBadge.setText("Logged in as: " + user.getDisplayName() + "  |");

        sendPanel.setCurrentUser(user);
        inboxPanel.setCurrentUser(user);
        historyPanel.refreshHistory();
        updateInboxBadge();
    }

    private void switchActiveUser() {
        User nextUser = store.getOtherUser(activeUser);
        setActiveUser(nextUser);
        JOptionPane.showMessageDialog(this,
                "Switched active session to " + nextUser.getDisplayName() + ".\n"
                        + "Only " + nextUser.getDisplayName() + "'s in-memory private key is now active for decryption.",
                "User Switched",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void onStoreUpdated() {
        updateInboxBadge();
        historyPanel.refreshHistory();
    }

    private void updateInboxBadge() {
        List<Message> inbox = store.getInboxForUser(activeUser);
        long unreadCount = inbox.stream()
                .filter(m -> m.getStatus() == Message.Status.ENCRYPTED)
                .count();
        if (unreadCount > 0) {
            navInboxBtn.setText("Inbox (" + unreadCount + " new)");
        } else {
            navInboxBtn.setText("Inbox (" + inbox.size() + ")");
        }
    }

    private void showPublicKeyDialog() {
        JTextArea keyArea = Theme.createStyledTextArea(false, Theme.FONT_MONO);
        keyArea.setText(
                "User: " + activeUser.getDisplayName() + "\n"
                        + "Algorithm: RSA-2048 (X.509 Public Key)\n"
                        + "SHA-256 Fingerprint: " + activeUser.getPublicKeyFingerprint() + "\n\n"
                        + "Public Key (Base64):\n" + activeUser.getPublicKeyBase64() + "\n\n"
                        + "[Security Note: Private key is stored strictly in memory and is never displayed or exported.]"
        );
        JScrollPane scroll = Theme.createStyledScrollPane(keyArea);
        scroll.setPreferredSize(new Dimension(540, 260));
        JOptionPane.showMessageDialog(this, scroll, activeUser.getDisplayName() + " — RSA-2048 Public Key", JOptionPane.INFORMATION_MESSAGE);
    }

    private void regenerateAllKeys() {
        try {
            keyManager.generateKeysForUser(store.getUserA());
            keyManager.generateKeysForUser(store.getUserB());
            setActiveUser(activeUser);
            JOptionPane.showMessageDialog(this,
                    "Fresh RSA-2048 key pairs generated in memory for User A and User B.\n"
                            + "Note: Messages encrypted with previous keys can no longer be decrypted.",
                    "Keys Regenerated",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Failed to generate keys: " + ex.getMessage(),
                    "Key Generation Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void returnToLogin() {
        dispose();
        new LoginFrame(store, keyManager, encryptionService, decryptionService).setVisible(true);
    }
}
