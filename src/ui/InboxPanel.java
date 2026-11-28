package ui;

import crypto.DecryptionService;
import model.Message;
import model.User;
import util.MessageStore;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

/**
 * Panel for viewing received encrypted messages, decrypting them with the
 * active user's private key, and demonstrating wrong-key & tampering detection.
 */
public class InboxPanel extends JPanel {

    private final MessageStore store;
    private final DecryptionService decryptionService;
    private final Runnable onMessageUpdatedCallback;

    private User currentUser;
    private DefaultListModel<Message> listModel;
    private JList<Message> messageList;

    private JLabel headerUserLabel;
    private JLabel detailMetaLabel;
    private JLabel detailStatusBadge;
    private JTextArea encryptedPayloadArea;
    private JTextArea decryptedOutputArea;
    private JLabel securityNoticeLabel;

    private Theme.RoundedButton decryptBtn;
    private Theme.RoundedButton wrongKeyTestBtn;
    private Theme.RoundedButton tamperTestBtn;

    public InboxPanel(MessageStore store, DecryptionService decryptionService, Runnable onMessageUpdatedCallback) {
        this.store = store;
        this.decryptionService = decryptionService;
        this.onMessageUpdatedCallback = onMessageUpdatedCallback;

        setLayout(new BorderLayout(16, 16));
        setBackground(Theme.CREAM);
        setBorder(new EmptyBorder(20, 24, 20, 24));

        initUI();
    }

    private void initUI() {
        // Header
        Theme.RoundedPanel headerCard = new Theme.RoundedPanel(14, Color.WHITE, Theme.SAGE_GREEN);
        headerCard.setLayout(new BorderLayout(12, 8));
        headerCard.setBorder(new EmptyBorder(16, 20, 16, 20));

        JPanel titleBox = new JPanel(new GridLayout(2, 1, 0, 4));
        titleBox.setOpaque(false);
        JLabel title = new JLabel("Encrypted Inbox");
        title.setFont(Theme.FONT_HEADER);
        title.setForeground(Theme.FOREST_GREEN);
        JLabel subtitle = new JLabel("Decrypt messages addressed to you using your in-memory RSA-2048 private key.");
        subtitle.setFont(Theme.FONT_SMALL);
        subtitle.setForeground(Theme.EARTH_BROWN);
        titleBox.add(title);
        titleBox.add(subtitle);

        JPanel rightHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        rightHeader.setOpaque(false);
        headerUserLabel = new JLabel("Inbox for: User B");
        headerUserLabel.setFont(Theme.FONT_BODY_BOLD);
        headerUserLabel.setForeground(Theme.FOREST_GREEN);
        headerUserLabel.setIcon(Theme.icon(Theme.IconType.INBOX, 16, Theme.FOREST_GREEN));

        Theme.RoundedButton refreshBtn = Theme.secondaryButton("Refresh", null);
        refreshBtn.setFont(Theme.FONT_SMALL);
        refreshBtn.setBorder(new EmptyBorder(6, 12, 6, 12));
        refreshBtn.addActionListener(e -> refreshMessages());

        rightHeader.add(headerUserLabel);
        rightHeader.add(refreshBtn);

        headerCard.add(titleBox, BorderLayout.CENTER);
        headerCard.add(rightHeader, BorderLayout.EAST);
        add(headerCard, BorderLayout.NORTH);

        // Split Pane: Left list, Right inspector
        JPanel splitContainer = new JPanel(new GridBagLayout());
        splitContainer.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0;

        // Left: Message List Card
        Theme.RoundedPanel listCard = new Theme.RoundedPanel(14, Color.WHITE, Theme.SAGE_GREEN);
        listCard.setLayout(new BorderLayout(0, 10));
        listCard.setBorder(new EmptyBorder(16, 16, 16, 16));

        JLabel listTitle = new JLabel("Received Messages");
        listTitle.setFont(Theme.FONT_SECTION);
        listTitle.setForeground(Theme.FOREST_GREEN);
        listCard.add(listTitle, BorderLayout.NORTH);

        listModel = new DefaultListModel<>();
        messageList = new JList<>(listModel);
        messageList.setBackground(Color.WHITE);
        messageList.setForeground(Theme.TEXT_PRIMARY);
        messageList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        messageList.setCellRenderer(new MessageCellRenderer());
        messageList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                displaySelectedMessage();
            }
        });

        JScrollPane listScroll = Theme.createStyledScrollPane(messageList);
        listCard.add(listScroll, BorderLayout.CENTER);

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.36;
        gbc.insets = new Insets(0, 0, 0, 14);
        splitContainer.add(listCard, gbc);

        // Right: Inspector Card
        Theme.RoundedPanel detailCard = new Theme.RoundedPanel(14, Color.WHITE, Theme.SAGE_GREEN);
        detailCard.setLayout(new BorderLayout(0, 12));
        detailCard.setBorder(new EmptyBorder(18, 20, 18, 20));

        JPanel metaBar = new JPanel(new BorderLayout(10, 0));
        metaBar.setOpaque(false);
        detailMetaLabel = new JLabel("Select a message from the inbox to inspect or decrypt.");
        detailMetaLabel.setFont(Theme.FONT_BODY_BOLD);
        detailMetaLabel.setForeground(Theme.FOREST_GREEN);

        detailStatusBadge = new JLabel("");
        detailStatusBadge.setFont(Theme.FONT_BODY_BOLD);
        metaBar.add(detailMetaLabel, BorderLayout.WEST);
        metaBar.add(detailStatusBadge, BorderLayout.EAST);
        detailCard.add(metaBar, BorderLayout.NORTH);

        JPanel centerAreas = new JPanel();
        centerAreas.setLayout(new BoxLayout(centerAreas, BoxLayout.Y_AXIS));
        centerAreas.setOpaque(false);

        JLabel encLbl = new JLabel("Encrypted Payload (RSA-OAEP Key | GCM IV | AES-GCM Ciphertext):");
        encLbl.setFont(Theme.FONT_SMALL);
        encLbl.setForeground(Theme.EARTH_BROWN);
        encLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        encryptedPayloadArea = Theme.createStyledTextArea(false, Theme.FONT_MONO);
        JScrollPane encScroll = Theme.createStyledScrollPane(encryptedPayloadArea);
        encScroll.setPreferredSize(new Dimension(400, 130));
        encScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));
        encScroll.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel decLbl = new JLabel("Decrypted Plaintext Message:");
        decLbl.setFont(Theme.FONT_SMALL);
        decLbl.setForeground(Theme.EARTH_BROWN);
        decLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        decryptedOutputArea = Theme.createStyledTextArea(false, Theme.FONT_BODY);
        decryptedOutputArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JScrollPane decScroll = Theme.createStyledScrollPane(decryptedOutputArea);
        decScroll.setPreferredSize(new Dimension(400, 140));
        decScroll.setAlignmentX(Component.LEFT_ALIGNMENT);

        centerAreas.add(encLbl);
        centerAreas.add(Box.createVerticalStrut(6));
        centerAreas.add(encScroll);
        centerAreas.add(Box.createVerticalStrut(14));
        centerAreas.add(decLbl);
        centerAreas.add(Box.createVerticalStrut(6));
        centerAreas.add(decScroll);

        detailCard.add(centerAreas, BorderLayout.CENTER);

        // Bottom Controls & Security Notice
        JPanel bottomBox = new JPanel(new BorderLayout(0, 10));
        bottomBox.setOpaque(false);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnRow.setOpaque(false);

        decryptBtn = Theme.primaryButton("Decrypt Message", Theme.icon(Theme.IconType.KEY, 15, Color.WHITE));
        decryptBtn.addActionListener(e -> handleDecrypt());

        wrongKeyTestBtn = Theme.dangerButton("Test Wrong Private Key", Theme.icon(Theme.IconType.ALERT, 15, Color.WHITE));
        wrongKeyTestBtn.setToolTipText("Demonstrate that the other user's private key cannot decrypt this message.");
        wrongKeyTestBtn.addActionListener(e -> handleWrongKeyTest());

        tamperTestBtn = Theme.secondaryButton("Test Tampered Ciphertext", Theme.icon(Theme.IconType.SHIELD, 15, Theme.FOREST_GREEN));
        tamperTestBtn.setToolTipText("Simulate modifying 1 byte of ciphertext to demonstrate AES-GCM authentication failure.");
        tamperTestBtn.addActionListener(e -> handleTamperTest());

        btnRow.add(decryptBtn);
        btnRow.add(wrongKeyTestBtn);
        btnRow.add(tamperTestBtn);

        securityNoticeLabel = new JLabel(" ");
        securityNoticeLabel.setFont(Theme.FONT_SMALL);
        securityNoticeLabel.setForeground(Theme.EARTH_BROWN);

        bottomBox.add(btnRow, BorderLayout.NORTH);
        bottomBox.add(securityNoticeLabel, BorderLayout.SOUTH);
        detailCard.add(bottomBox, BorderLayout.SOUTH);

        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 0.64;
        gbc.insets = new Insets(0, 0, 0, 0);
        splitContainer.add(detailCard, gbc);

        add(splitContainer, BorderLayout.CENTER);
        updateButtonStates(false);
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
        headerUserLabel.setText("Inbox for: " + user.getDisplayName());
        refreshMessages();
    }

    public void refreshMessages() {
        if (currentUser == null) return;
        Message previouslySelected = messageList.getSelectedValue();
        listModel.clear();
        List<Message> inbox = store.getInboxForUser(currentUser);
        for (Message m : inbox) {
            listModel.addElement(m);
        }

        if (previouslySelected != null && inbox.contains(previouslySelected)) {
            messageList.setSelectedValue(previouslySelected, true);
        } else if (!inbox.isEmpty()) {
            messageList.setSelectedIndex(0);
        } else {
            clearDetails();
        }
    }

    private void displaySelectedMessage() {
        Message msg = messageList.getSelectedValue();
        if (msg == null) {
            clearDetails();
            return;
        }
        detailMetaLabel.setText("From: " + msg.getSenderName() + "   |   ID: #" + msg.getId() + "   |   " + msg.getFormattedTimestamp());
        updateStatusBadge(msg.getStatus());
        encryptedPayloadArea.setText(msg.getFormattedEncryptedPacket());

        if (msg.getStatus() == Message.Status.DECRYPTED && msg.getDecryptedPlaintext() != null) {
            decryptedOutputArea.setText(msg.getDecryptedPlaintext());
            decryptedOutputArea.setForeground(Theme.TEXT_PRIMARY);
            setNotice("Decrypted and authenticated using " + currentUser.getDisplayName() + "'s RSA-2048 private key.", Theme.FOREST_GREEN);
        } else {
            decryptedOutputArea.setText("[Encrypted — Click 'Decrypt Message' to unlock with " + currentUser.getDisplayName() + "'s Private Key]");
            decryptedOutputArea.setForeground(Theme.TEXT_MUTED);
            setNotice("Ciphertext verified in inbox. Ready for decryption.", Theme.EARTH_BROWN);
        }
        updateButtonStates(true);
    }

    private void handleDecrypt() {
        Message msg = messageList.getSelectedValue();
        if (msg == null) return;

        try {
            String plaintext = decryptionService.decryptMessage(msg, currentUser);
            msg.markDecrypted(plaintext);
            decryptedOutputArea.setText(plaintext);
            decryptedOutputArea.setForeground(Theme.TEXT_PRIMARY);
            updateStatusBadge(msg.getStatus());
            messageList.repaint();
            setNotice("Decryption Successful! AES-GCM authentication tag verified.", Theme.FOREST_GREEN);

            if (onMessageUpdatedCallback != null) {
                onMessageUpdatedCallback.run();
            }

            JOptionPane.showMessageDialog(this,
                    "Message #" + msg.getId() + " decrypted successfully!\n\n"
                            + "Sender: " + msg.getSenderName() + "\n"
                            + "Original Message:\n\"" + plaintext + "\"",
                    "Decryption Successful",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (DecryptionService.DecryptionException ex) {
            msg.markDecryptionFailed();
            updateStatusBadge(msg.getStatus());
            messageList.repaint();
            setNotice("Decryption Failed: " + ex.getMessage(), Theme.DANGER);
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Decryption Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleWrongKeyTest() {
        Message msg = messageList.getSelectedValue();
        if (msg == null) return;

        User wrongUser = store.getOtherUser(currentUser);
        try {
            decryptionService.decryptMessage(msg, wrongUser);
            JOptionPane.showMessageDialog(this, "Unexpected success!", "Test Result", JOptionPane.WARNING_MESSAGE);
        } catch (DecryptionService.DecryptionException ex) {
            setNotice("Wrong-Key Security Test Passed: " + wrongUser.getDisplayName() + "'s private key was rejected.", Theme.EARTH_BROWN);
            JOptionPane.showMessageDialog(this,
                    "Wrong-Key Test Result (Expected Security Failure):\n\n"
                            + "Attempted to decrypt " + currentUser.getDisplayName() + "'s message using "
                            + wrongUser.getDisplayName() + "'s RSA Private Key.\n\n"
                            + "Error: " + ex.getMessage(),
                    "Wrong Private Key Rejected",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleTamperTest() {
        Message msg = messageList.getSelectedValue();
        if (msg == null) return;

        String origCipher = msg.getCiphertextBase64();
        char[] chars = origCipher.toCharArray();
        int idx = Math.max(0, chars.length / 2);
        chars[idx] = (chars[idx] == 'A') ? 'B' : 'A';
        String tamperedCipher = new String(chars);

        try {
            decryptionService.decryptComponents(
                    msg.getEncryptedAesKeyBase64(),
                    msg.getIvBase64(),
                    tamperedCipher,
                    currentUser
            );
            JOptionPane.showMessageDialog(this, "Unexpected success!", "Test Result", JOptionPane.WARNING_MESSAGE);
        } catch (DecryptionService.DecryptionException ex) {
            setNotice("Tamper Detection Test Passed: Modified ciphertext was rejected by AES-GCM.", Theme.EARTH_BROWN);
            JOptionPane.showMessageDialog(this,
                    "Tamper Detection Test Result (Expected Security Failure):\n\n"
                            + "Simulated 1-character modification in the encrypted message payload.\n\n"
                            + "Error: " + ex.getMessage(),
                    "Ciphertext Tampering Detected",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateStatusBadge(Message.Status status) {
        detailStatusBadge.setText("Status: " + status.getLabel());
        switch (status) {
            case DECRYPTED -> detailStatusBadge.setForeground(Theme.FOREST_GREEN);
            case DECRYPTION_FAILED -> detailStatusBadge.setForeground(Theme.DANGER);
            default -> detailStatusBadge.setForeground(Theme.EARTH_BROWN);
        }
    }

    private void clearDetails() {
        detailMetaLabel.setText("No message selected.");
        detailStatusBadge.setText("");
        encryptedPayloadArea.setText("");
        decryptedOutputArea.setText("");
        setNotice("Inbox is empty for " + (currentUser != null ? currentUser.getDisplayName() : "this user") + ".", Theme.TEXT_MUTED);
        updateButtonStates(false);
    }

    private void updateButtonStates(boolean enabled) {
        decryptBtn.setEnabled(enabled);
        wrongKeyTestBtn.setEnabled(enabled);
        tamperTestBtn.setEnabled(enabled);
    }

    private void setNotice(String text, Color color) {
        securityNoticeLabel.setText(text);
        securityNoticeLabel.setForeground(color);
    }

    private static class MessageCellRenderer extends JPanel implements ListCellRenderer<Message> {
        private final JLabel topLabel = new JLabel();
        private final JLabel subLabel = new JLabel();
        private final JLabel statusLabel = new JLabel();

        MessageCellRenderer() {
            setLayout(new BorderLayout(6, 4));
            topLabel.setFont(Theme.FONT_BODY_BOLD);
            subLabel.setFont(Theme.FONT_SMALL);
            statusLabel.setFont(Theme.FONT_BODY_BOLD);

            JPanel left = new JPanel(new GridLayout(2, 1, 0, 2));
            left.setOpaque(false);
            left.add(topLabel);
            left.add(subLabel);

            add(left, BorderLayout.CENTER);
            add(statusLabel, BorderLayout.EAST);
        }

        @Override
        public Component getListCellRendererComponent(
                JList<? extends Message> list, Message value, int index, boolean isSelected, boolean cellHasFocus) {
            topLabel.setText("From " + value.getSenderName() + " (#" + value.getId() + ")");
            subLabel.setText(value.getFormattedTimestamp());
            statusLabel.setText(value.getStatus().getLabel());

            if (isSelected) {
                setBackground(Theme.BG_CARD_ALT);
                setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 4, 1, 0, Theme.EARTH_BROWN),
                        new EmptyBorder(10, 10, 10, 12)
                ));
            } else {
                setBackground(Color.WHITE);
                setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.CREAM),
                        new EmptyBorder(10, 14, 10, 12)
                ));
            }

            topLabel.setForeground(Theme.FOREST_GREEN);
            subLabel.setForeground(Theme.TEXT_MUTED);

            switch (value.getStatus()) {
                case DECRYPTED -> statusLabel.setForeground(Theme.FOREST_GREEN);
                case DECRYPTION_FAILED -> statusLabel.setForeground(Theme.DANGER);
                default -> statusLabel.setForeground(Theme.EARTH_BROWN);
            }
            setOpaque(true);
            return this;
        }
    }
}
