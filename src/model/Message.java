package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * Represents an encrypted message exchanged between two users.
 * Stores the hybrid encryption components (RSA-encrypted AES key,
 * AES-GCM nonce/IV, and authenticated ciphertext) along with session state.
 */
public class Message {

    public enum Status {
        ENCRYPTED("Encrypted"),
        DECRYPTED("Decrypted"),
        DECRYPTION_FAILED("Decryption Failed");

        private final String label;

        Status(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }
    }

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final String id;
    private final String senderId;
    private final String senderName;
    private final String receiverId;
    private final String receiverName;
    private final String encryptedAesKeyBase64;
    private final String ivBase64;
    private final String ciphertextBase64;
    private final LocalDateTime timestamp;

    private Status status;
    private String decryptedPlaintext;

    public Message(
            String senderId,
            String senderName,
            String receiverId,
            String receiverName,
            String encryptedAesKeyBase64,
            String ivBase64,
            String ciphertextBase64) {
        this.id = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        this.senderId = senderId;
        this.senderName = senderName;
        this.receiverId = receiverId;
        this.receiverName = receiverName;
        this.encryptedAesKeyBase64 = encryptedAesKeyBase64;
        this.ivBase64 = ivBase64;
        this.ciphertextBase64 = ciphertextBase64;
        this.timestamp = LocalDateTime.now();
        this.status = Status.ENCRYPTED;
        this.decryptedPlaintext = null;
    }

    public String getId() {
        return id;
    }

    public String getSenderId() {
        return senderId;
    }

    public String getSenderName() {
        return senderName;
    }

    public String getReceiverId() {
        return receiverId;
    }

    public String getReceiverName() {
        return receiverName;
    }

    public String getEncryptedAesKeyBase64() {
        return encryptedAesKeyBase64;
    }

    public String getIvBase64() {
        return ivBase64;
    }

    public String getCiphertextBase64() {
        return ciphertextBase64;
    }

    /**
     * Returns the full transport packet string combining the RSA-wrapped key,
     * GCM IV, and authenticated ciphertext.
     */
    public String getFormattedEncryptedPacket() {
        return "SECURESYNC-V1|" + encryptedAesKeyBase64 + "|" + ivBase64 + "|" + ciphertextBase64;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getFormattedTimestamp() {
        return timestamp.format(TIME_FORMAT);
    }

    public Status getStatus() {
        return status;
    }

    public void markDecrypted(String plaintext) {
        this.status = Status.DECRYPTED;
        this.decryptedPlaintext = plaintext;
    }

    public void markDecryptionFailed() {
        if (this.status != Status.DECRYPTED) {
            this.status = Status.DECRYPTION_FAILED;
        }
    }

    public String getDecryptedPlaintext() {
        return decryptedPlaintext;
    }
}
