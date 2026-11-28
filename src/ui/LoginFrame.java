package ui;

import crypto.DecryptionService;
import crypto.EncryptionService;
import crypto.RSAKeyManager;
import model.User;
import util.MessageStore;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Welcome & Demo Login screen for SecureSync.
 * Styled with the Cream (#F8F9FA), Forest Green (#2D6A4F), Sage Green (#95D5B2),
 * and Earth Brown (#774936) light theme.
 */
public class LoginFrame extends JFrame {

    private static final String DEMO_PASSCODE = "demo123";

    private final MessageStore store;
    private final RSAKeyManager keyManager;
    private final EncryptionService encryptionService;
    private final DecryptionService decryptionService;

    private User selectedUser;
    private Theme.RoundedPanel cardUserA;
    private Theme.RoundedPanel cardUserB;
    private JLabel keyStatusLabel;
    private JPasswordField passcodeField;

    public LoginFrame(
            MessageStore store,
            RSAKeyManager keyManager,
            EncryptionService encryptionService,
            DecryptionService decryptionService) {
        this.store = store;
        this.keyManager = keyManager;
        this.encryptionService = encryptionService;
        this.decryptionService = decryptionService;
        this.selectedUser = store.getUserA();

        setTitle("SecureSync — Welcome & Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(680, 610);
        setResizable(false);
        setLocationRelativeTo(null);

        ensureKeysGenerated();
        initUI();
        updateUserSelectionUI();
    }

    private void ensureKeysGenerated() {
        try {
            if (!store.getUserA().hasKeyPair()) {
                keyManager.generateKeysForUser(store.getUserA());
            }
            if (!store.getUserB().hasKeyPair()) {
                keyManager.generateKeysForUser(store.getUserB());
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Error initializing RSA-2048 keys: " + e.getMessage(),
                    "Initialization Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.CREAM);
        root.setBorder(new EmptyBorder(28, 36, 24, 36));

        // Branding Header
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);

        JLabel logo = new JLabel(new Theme.ShieldLogoIcon(64));
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = new JLabel("SecureSync");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(Theme.FOREST_GREEN);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel tagline = new JLabel("Your Messages. Your Privacy. Your Security.");
        tagline.setFont(Theme.FONT_SUBTITLE);
        tagline.setForeground(Theme.EARTH_BROWN);
        tagline.setAlignmentX(Component.CENTER_ALIGNMENT);

        header.add(logo);
        header.add(Box.createVerticalStrut(10));
        header.add(title);
        header.add(Box.createVerticalStrut(4));
        header.add(tagline);
        root.add(header, BorderLayout.NORTH);

        // Center Login Card
        Theme.RoundedPanel centerCard = new Theme.RoundedPanel(18, Color.WHITE, Theme.SAGE_GREEN);
        centerCard.setLayout(new BoxLayout(centerCard, BoxLayout.Y_AXIS));
        centerCard.setBorder(new EmptyBorder(22, 26, 22, 26));

        JLabel chooseLbl = new JLabel("Select Demo Account");
        chooseLbl.setFont(Theme.FONT_SECTION);
        chooseLbl.setForeground(Theme.FOREST_GREEN);
        chooseLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel userCardsRow = new JPanel(new GridLayout(1, 2, 14, 0));
        userCardsRow.setOpaque(false);
        userCardsRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        userCardsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));

        cardUserA = createUserCard(store.getUserA());
        cardUserB = createUserCard(store.getUserB());
        userCardsRow.add(cardUserA);
        userCardsRow.add(cardUserB);

        // Passcode row
        JLabel passLbl = new JLabel("Demo Passcode (default: demo123)");
        passLbl.setFont(Theme.FONT_SMALL);
        passLbl.setForeground(Theme.EARTH_BROWN);
        passLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        passcodeField = new JPasswordField(DEMO_PASSCODE);
        passcodeField.setFont(Theme.FONT_BODY);
        passcodeField.setBackground(Color.WHITE);
        passcodeField.setForeground(Theme.TEXT_PRIMARY);
        passcodeField.setCaretColor(Theme.FOREST_GREEN);
        Theme.applyFocusBorder(passcodeField, 8, 12);
        passcodeField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        passcodeField.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Key Status
        keyStatusLabel = new JLabel();
        keyStatusLabel.setFont(Theme.FONT_SMALL);
        keyStatusLabel.setForeground(Theme.FOREST_GREEN);
        keyStatusLabel.setIcon(Theme.icon(Theme.IconType.CHECK, 14, Theme.FOREST_GREEN));
        keyStatusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        updateKeyStatusLabel();

        // Action Buttons
        JPanel btnRow = new JPanel(new GridLayout(1, 2, 12, 0));
        btnRow.setOpaque(false);
        btnRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        Theme.RoundedButton regenBtn = Theme.secondaryButton(
                "Regenerate RSA-2048 Keys",
                Theme.icon(Theme.IconType.KEY, 15, Theme.FOREST_GREEN)
        );
        regenBtn.addActionListener(e -> {
            try {
                keyManager.generateKeysForUser(store.getUserA());
                keyManager.generateKeysForUser(store.getUserB());
                updateKeyStatusLabel();
                updateUserSelectionUI();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Key generation failed: " + ex.getMessage());
            }
        });

        Theme.RoundedButton loginBtn = Theme.primaryButton(
                "Sign In to Dashboard",
                Theme.icon(Theme.IconType.LOCK, 15, Color.WHITE)
        );
        loginBtn.addActionListener(e -> handleLogin());

        btnRow.add(regenBtn);
        btnRow.add(loginBtn);

        centerCard.add(chooseLbl);
        centerCard.add(Box.createVerticalStrut(10));
        centerCard.add(userCardsRow);
        centerCard.add(Box.createVerticalStrut(16));
        centerCard.add(passLbl);
        centerCard.add(Box.createVerticalStrut(6));
        centerCard.add(passcodeField);
        centerCard.add(Box.createVerticalStrut(12));
        centerCard.add(keyStatusLabel);
        centerCard.add(Box.createVerticalStrut(16));
        centerCard.add(btnRow);

        JPanel centerWrapper = new JPanel(new BorderLayout());
        centerWrapper.setOpaque(false);
        centerWrapper.setBorder(new EmptyBorder(18, 0, 12, 0));
        centerWrapper.add(centerCard, BorderLayout.CENTER);
        root.add(centerWrapper, BorderLayout.CENTER);

        // Footer
        JLabel footer = new JLabel("Discrete Mathematics Project  •  RSA-2048 OAEP (SHA-256) + AES-256-GCM", SwingConstants.CENTER);
        footer.setFont(Theme.FONT_SMALL);
        footer.setForeground(Theme.EARTH_BROWN);
        root.add(footer, BorderLayout.SOUTH);

        setContentPane(root);
        getRootPane().setDefaultButton(loginBtn);
    }

    private Theme.RoundedPanel createUserCard(User user) {
        Theme.RoundedPanel card = new Theme.RoundedPanel(12, Theme.CREAM, Theme.SAGE_GREEN);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(12, 14, 12, 14));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel nameLbl = new JLabel(user.getDisplayName());
        nameLbl.setFont(Theme.FONT_SECTION);
        nameLbl.setForeground(Theme.FOREST_GREEN);
        nameLbl.setIcon(Theme.icon(Theme.IconType.USER, 16, Theme.FOREST_GREEN));

        JLabel roleLbl = new JLabel(user.getRoleDescription());
        roleLbl.setFont(Theme.FONT_SMALL);
        roleLbl.setForeground(Theme.TEXT_PRIMARY);

        JLabel keyLbl = new JLabel("RSA-2048 Key Ready");
        keyLbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
        keyLbl.setForeground(Theme.EARTH_BROWN);

        card.add(nameLbl);
        card.add(Box.createVerticalStrut(4));
        card.add(roleLbl);
        card.add(Box.createVerticalStrut(8));
        card.add(keyLbl);

        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                selectedUser = user;
                updateUserSelectionUI();
            }
        });
        return card;
    }

    private void updateUserSelectionUI() {
        boolean isA = selectedUser == store.getUserA();
        cardUserA.setBackground(isA ? Theme.BG_CARD_ALT : Theme.CREAM);
        cardUserA.setBorderColor(isA ? Theme.EARTH_BROWN : Theme.SAGE_GREEN);
        cardUserA.setBorderThickness(isA ? 2 : 1);

        cardUserB.setBackground(!isA ? Theme.BG_CARD_ALT : Theme.CREAM);
        cardUserB.setBorderColor(!isA ? Theme.EARTH_BROWN : Theme.SAGE_GREEN);
        cardUserB.setBorderThickness(!isA ? 2 : 1);
    }

    private void updateKeyStatusLabel() {
        keyStatusLabel.setText(
                "RSA-2048 Key Pairs Active in Memory  |  User A FP: "
                        + store.getUserA().getPublicKeyFingerprint().substring(0, 11) + "..."
        );
    }

    private void handleLogin() {
        String entered = new String(passcodeField.getPassword()).trim();
        if (!DEMO_PASSCODE.equals(entered)) {
            JOptionPane.showMessageDialog(this,
                    "Invalid demo passcode. Please enter 'demo123'.",
                    "Authentication Failed",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        dispose();
        DashboardFrame dashboard = new DashboardFrame(
                store, keyManager, encryptionService, decryptionService, selectedUser);
        dashboard.setVisible(true);
    }
}
