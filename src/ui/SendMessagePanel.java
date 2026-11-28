package ui;

import crypto.EncryptionService;
import model.Message;
import model.User;
import util.MessageStore;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.datatransfer.StringSelection;

/**
 * Panel for composing, encrypting (AES-256-GCM + RSA-2048-OAEP),
 * previewing, copying, and sending messages.
 */
public class SendMessagePanel extends JPanel {

    private final MessageStore store;
    private final EncryptionService encryptionService;
    private final Runnable onMessageSentCallback;

    private User currentUser;
    private JComboBox<User> receiverCombo;
    private JLabel senderBadgeLabel;
    private JLabel receiverKeyInfoLabel;
    private JTextArea plaintextArea;

    private JTextArea encryptedKeyArea;
    private JTextArea ivArea;
    private JTextArea ciphertextArea;
    private JLabel statusBanner;

    private Message lastEncryptedPreview;
    private String lastPreviewPlaintext;
    private String lastPreviewReceiverId;

    public SendMessagePanel(MessageStore store, EncryptionService encryptionService, Runnable onMessageSentCallback) {
        this.store = store;
        this.encryptionService = encryptionService;
        this.onMessageSentCallback = onMessageSentCallback;

        setLayout(new BorderLayout(16, 16));
        setBackground(Theme.CREAM);
        setBorder(new EmptyBorder(20, 24, 20, 24));

        initUI();
    }

    private void initUI() {
        // Top Header Card
        Theme.RoundedPanel headerCard = new Theme.RoundedPanel(14, Color.WHITE, Theme.SAGE_GREEN);
        headerCard.setLayout(new BorderLayout(12, 8));
        headerCard.setBorder(new EmptyBorder(16, 20, 16, 20));

        JPanel titleBox = new JPanel(new GridLayout(2, 1, 0, 4));
        titleBox.setOpaque(false);
        JLabel title = new JLabel("Compose & Encrypt Message");
        title.setFont(Theme.FONT_HEADER);
        title.setForeground(Theme.FOREST_GREEN);
        JLabel subtitle = new JLabel("Messages are encrypted with a fresh AES-256-GCM key, then wrapped with the receiver's RSA-2048 public key.");
        subtitle.setFont(Theme.FONT_SMALL);
        subtitle.setForeground(Theme.EARTH_BROWN);
        titleBox.add(title);
        titleBox.add(subtitle);

        senderBadgeLabel = new JLabel("Sender: User A");
        senderBadgeLabel.setFont(Theme.FONT_BODY_BOLD);
        senderBadgeLabel.setForeground(Theme.FOREST_GREEN);
        senderBadgeLabel.setIcon(Theme.icon(Theme.IconType.USER, 16, Theme.FOREST_GREEN));

        headerCard.add(titleBox, BorderLayout.CENTER);
        headerCard.add(senderBadgeLabel, BorderLayout.EAST);
        add(headerCard, BorderLayout.NORTH);

        // Main Split Content
        JPanel mainGrid = new JPanel(new GridLayout(1, 2, 18, 0));
        mainGrid.setOpaque(false);

        // Left: Compose Card
        Theme.RoundedPanel composeCard = new Theme.RoundedPanel(14, Color.WHITE, Theme.SAGE_GREEN);
        composeCard.setLayout(new BorderLayout(0, 12));
        composeCard.setBorder(new EmptyBorder(18, 20, 18, 20));

        JPanel receiverPanel = new JPanel(new GridBagLayout());
        receiverPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 0, 4, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel recLabel = new JLabel("Select Receiver:");
        recLabel.setFont(Theme.FONT_BODY_BOLD);
        recLabel.setForeground(Theme.FOREST_GREEN);
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        receiverPanel.add(recLabel, gbc);

        receiverCombo = new JComboBox<>();
        receiverCombo.setFont(Theme.FONT_BODY);
        receiverCombo.setBackground(Color.WHITE);
        receiverCombo.setForeground(Theme.TEXT_PRIMARY);
        Theme.applyFocusBorder(receiverCombo, 2, 6);
        receiverCombo.addActionListener(e -> updateReceiverKeyInfo());
        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 1.0;
        receiverPanel.add(receiverCombo, gbc);

        receiverKeyInfoLabel = new JLabel("Public Key Fingerprint: --");
        receiverKeyInfoLabel.setFont(Theme.FONT_SMALL);
        receiverKeyInfoLabel.setForeground(Theme.EARTH_BROWN);
        receiverKeyInfoLabel.setIcon(Theme.icon(Theme.IconType.KEY, 14, Theme.EARTH_BROWN));
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 2;
        receiverPanel.add(receiverKeyInfoLabel, gbc);

        composeCard.add(receiverPanel, BorderLayout.NORTH);

        JPanel inputContainer = new JPanel(new BorderLayout(0, 8));
        inputContainer.setOpaque(false);

        JPanel msgHeader = new JPanel(new BorderLayout());
        msgHeader.setOpaque(false);
        JLabel msgLabel = new JLabel("Plaintext Message:");
        msgLabel.setFont(Theme.FONT_BODY_BOLD);
        msgLabel.setForeground(Theme.FOREST_GREEN);

        Theme.RoundedButton demoBtn = Theme.secondaryButton("Insert Demo Text", null);
        demoBtn.setFont(Theme.FONT_SMALL);
        demoBtn.setBorder(new EmptyBorder(5, 10, 5, 10));
        demoBtn.addActionListener(e -> {
            User target = (User) receiverCombo.getSelectedItem();
            String targetName = target != null ? target.getDisplayName() : "User B";
            plaintextArea.setText("Hello " + targetName + ", this is a secure message.");
        });

        msgHeader.add(msgLabel, BorderLayout.WEST);
        msgHeader.add(demoBtn, BorderLayout.EAST);

        plaintextArea = Theme.createStyledTextArea(true, Theme.FONT_BODY);
        JScrollPane inputScroll = Theme.createStyledScrollPane(plaintextArea);
        inputScroll.setPreferredSize(new Dimension(300, 220));

        inputContainer.add(msgHeader, BorderLayout.NORTH);
        inputContainer.add(inputScroll, BorderLayout.CENTER);
        composeCard.add(inputContainer, BorderLayout.CENTER);

        // Action Buttons
        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actionBar.setOpaque(false);

        Theme.RoundedButton encryptBtn = Theme.secondaryButton(
                "Encrypt Preview",
                Theme.icon(Theme.IconType.LOCK, 15, Theme.FOREST_GREEN)
        );
        encryptBtn.addActionListener(e -> handleEncryptPreview());

        Theme.RoundedButton sendBtn = Theme.primaryButton(
                "Send Encrypted Message",
                Theme.icon(Theme.IconType.SEND, 15, Color.WHITE)
        );
        sendBtn.addActionListener(e -> handleSendMessage());

        Theme.RoundedButton clearBtn = Theme.secondaryButton("Clear", null);
        clearBtn.addActionListener(e -> clearForm());

        actionBar.add(encryptBtn);
        actionBar.add(sendBtn);
        actionBar.add(clearBtn);
        composeCard.add(actionBar, BorderLayout.SOUTH);

        // Right: Encrypted Output Card
        Theme.RoundedPanel outputCard = new Theme.RoundedPanel(14, Color.WHITE, Theme.SAGE_GREEN);
        outputCard.setLayout(new BorderLayout(0, 12));
        outputCard.setBorder(new EmptyBorder(18, 20, 18, 20));

        JPanel outHeader = new JPanel(new BorderLayout());
        outHeader.setOpaque(false);
        JLabel outTitle = new JLabel("Encrypted Output (Hybrid Envelope)");
        outTitle.setFont(Theme.FONT_SECTION);
        outTitle.setForeground(Theme.FOREST_GREEN);
        outTitle.setIcon(Theme.icon(Theme.IconType.SHIELD, 16, Theme.FOREST_GREEN));

        Theme.RoundedButton copyBtn = Theme.secondaryButton(
                "Copy Encrypted",
                Theme.icon(Theme.IconType.COPY, 14, Theme.FOREST_GREEN)
        );
        copyBtn.setFont(Theme.FONT_SMALL);
        copyBtn.setBorder(new EmptyBorder(6, 12, 6, 12));
        copyBtn.addActionListener(e -> handleCopyEncrypted());

        outHeader.add(outTitle, BorderLayout.WEST);
        outHeader.add(copyBtn, BorderLayout.EAST);
        outputCard.add(outHeader, BorderLayout.NORTH);

        JPanel fieldsPanel = new JPanel();
        fieldsPanel.setLayout(new BoxLayout(fieldsPanel, BoxLayout.Y_AXIS));
        fieldsPanel.setOpaque(false);

        encryptedKeyArea = Theme.createStyledTextArea(false, Theme.FONT_MONO);
        ivArea = Theme.createStyledTextArea(false, Theme.FONT_MONO);
        ciphertextArea = Theme.createStyledTextArea(false, Theme.FONT_MONO);

        fieldsPanel.add(createLabeledOutput("1. RSA-2048-OAEP Encrypted AES Session Key (Base64):", encryptedKeyArea, 78));
        fieldsPanel.add(Box.createVerticalStrut(10));
        fieldsPanel.add(createLabeledOutput("2. AES-GCM 96-bit Random Nonce / IV (Base64):", ivArea, 44));
        fieldsPanel.add(Box.createVerticalStrut(10));
        fieldsPanel.add(createLabeledOutput("3. AES-256-GCM Ciphertext + 128-bit Auth Tag (Base64):", ciphertextArea, 120));

        outputCard.add(fieldsPanel, BorderLayout.CENTER);

        statusBanner = new JLabel("Ready to encrypt and send.");
        statusBanner.setFont(Theme.FONT_SMALL);
        statusBanner.setForeground(Theme.EARTH_BROWN);
        statusBanner.setBorder(new EmptyBorder(4, 2, 0, 2));
        outputCard.add(statusBanner, BorderLayout.SOUTH);

        mainGrid.add(composeCard);
        mainGrid.add(outputCard);
        add(mainGrid, BorderLayout.CENTER);
    }

    private JPanel createLabeledOutput(String labelText, JTextArea area, int height) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        JLabel label = new JLabel(labelText);
        label.setFont(Theme.FONT_SMALL);
        label.setForeground(Theme.EARTH_BROWN);
        JScrollPane scroll = Theme.createStyledScrollPane(area);
        scroll.setPreferredSize(new Dimension(280, height));
        scroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, height + 20));
        p.add(label, BorderLayout.NORTH);
        p.add(scroll, BorderLayout.CENTER);
        return p;
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
        senderBadgeLabel.setText("Active Sender: " + user.getDisplayName());

        DefaultComboBoxModel<User> model = new DefaultComboBoxModel<>();
        for (User u : store.getUsers()) {
            model.addElement(u);
        }
        receiverCombo.setModel(model);
        receiverCombo.setSelectedItem(store.getOtherUser(user));
        updateReceiverKeyInfo();
        clearForm();
    }

    private void updateReceiverKeyInfo() {
        User receiver = (User) receiverCombo.getSelectedItem();
        if (receiver != null) {
            receiverKeyInfoLabel.setText(
                    "Using " + receiver.getDisplayName() + "'s RSA-2048 Public Key  |  Fingerprint: "
                            + receiver.getPublicKeyFingerprint()
            );
        }
    }

    private Message encryptCurrentInput() {
        String plaintext = plaintextArea.getText();
        User receiver = (User) receiverCombo.getSelectedItem();
        if (plaintext == null || plaintext.trim().isEmpty()) {
            showStatus("Validation Error: Message cannot be empty.", Theme.DANGER);
            JOptionPane.showMessageDialog(this,
                    "Please enter a message before encrypting or sending.",
                    "Empty Message",
                    JOptionPane.WARNING_MESSAGE);
            return null;
        }
        try {
            Message msg = encryptionService.encryptMessage(currentUser, receiver, plaintext);
            encryptedKeyArea.setText(msg.getEncryptedAesKeyBase64());
            ivArea.setText(msg.getIvBase64());
            ciphertextArea.setText(msg.getCiphertextBase64());
            lastEncryptedPreview = msg;
            lastPreviewPlaintext = plaintext;
            lastPreviewReceiverId = receiver.getId();
            return msg;
        } catch (Exception ex) {
            showStatus("Encryption failed: " + ex.getMessage(), Theme.DANGER);
            JOptionPane.showMessageDialog(this,
                    "Encryption error: " + ex.getMessage(),
                    "Encryption Failed",
                    JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }

    private void handleEncryptPreview() {
        Message msg = encryptCurrentInput();
        if (msg != null) {
            showStatus("Encrypted with AES-256-GCM + RSA-2048-OAEP. Click 'Send Encrypted Message' to deliver.", Theme.FOREST_GREEN);
        }
    }

    private void handleSendMessage() {
        String currentText = plaintextArea.getText();
        User receiver = (User) receiverCombo.getSelectedItem();

        Message toSend;
        if (lastEncryptedPreview != null
                && currentText.equals(lastPreviewPlaintext)
                && receiver != null
                && receiver.getId().equals(lastPreviewReceiverId)) {
            toSend = lastEncryptedPreview;
        } else {
            toSend = encryptCurrentInput();
        }

        if (toSend == null) {
            return;
        }

        store.addMessage(toSend);
        lastEncryptedPreview = null;
        lastPreviewPlaintext = null;
        lastPreviewReceiverId = null;

        showStatus("Message #" + toSend.getId() + " encrypted and delivered to " + receiver.getDisplayName() + "'s inbox!", Theme.FOREST_GREEN);
        if (onMessageSentCallback != null) {
            onMessageSentCallback.run();
        }
    }

    private void handleCopyEncrypted() {
        String packet;
        if (lastEncryptedPreview != null) {
            packet = lastEncryptedPreview.getFormattedEncryptedPacket();
        } else if (!ciphertextArea.getText().trim().isEmpty()) {
            packet = "SECURESYNC-V1|"
                    + encryptedKeyArea.getText().trim() + "|"
                    + ivArea.getText().trim() + "|"
                    + ciphertextArea.getText().trim();
        } else {
            showStatus("Nothing to copy yet. Encrypt a message first.", Theme.EARTH_BROWN);
            return;
        }
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(packet), null);
        showStatus("Encrypted packet copied to clipboard.", Theme.FOREST_GREEN);
    }

    private void clearForm() {
        plaintextArea.setText("");
        encryptedKeyArea.setText("");
        ivArea.setText("");
        ciphertextArea.setText("");
        lastEncryptedPreview = null;
        lastPreviewPlaintext = null;
        lastPreviewReceiverId = null;
        showStatus("Ready to encrypt and send.", Theme.EARTH_BROWN);
    }

    private void showStatus(String text, Color color) {
        statusBanner.setText(text);
        statusBanner.setForeground(color);
    }
}
