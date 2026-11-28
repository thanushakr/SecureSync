package model;

import java.security.KeyPair;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.MessageDigest;
import java.util.Base64;

/**
 * Represents a SecureSync user (e.g., User A or User B).
 * Holds the user's identity and in-memory RSA-2048 key pair.
 * Private keys are never exposed outside cryptographic operations.
 */
public class User {
    private final String id;
    private final String displayName;
    private final String roleDescription;
    private KeyPair keyPair;

    public User(String id, String displayName, String roleDescription) {
        this.id = id;
        this.displayName = displayName;
        this.roleDescription = roleDescription;
    }

    public String getId() {
        return id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getRoleDescription() {
        return roleDescription;
    }

    public void setKeyPair(KeyPair keyPair) {
        this.keyPair = keyPair;
    }

    public boolean hasKeyPair() {
        return keyPair != null && keyPair.getPublic() != null && keyPair.getPrivate() != null;
    }

    public PublicKey getPublicKey() {
        return keyPair != null ? keyPair.getPublic() : null;
    }

    /**
     * Package/service-level access to the private key for decryption only.
     * Never display or export this value in the UI.
     */
    public PrivateKey getPrivateKey() {
        return keyPair != null ? keyPair.getPrivate() : null;
    }

    /**
     * Returns the Base64-encoded X.509 representation of the public key.
     */
    public String getPublicKeyBase64() {
        if (keyPair == null || keyPair.getPublic() == null) {
            return "Not generated";
        }
        return Base64.getEncoder().encodeToString(keyPair.getPublic().getEncoded());
    }

    /**
     * Returns a short SHA-256 fingerprint of the public key for easy verification.
     */
    public String getPublicKeyFingerprint() {
        if (keyPair == null || keyPair.getPublic() == null) {
            return "N/A";
        }
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(keyPair.getPublic().getEncoded());
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 8; i++) {
                if (i > 0) sb.append(":");
                sb.append(String.format("%02X", hash[i]));
            }
            return sb.toString();
        } catch (Exception e) {
            return "Unavailable";
        }
    }

    @Override
    public String toString() {
        return displayName;
    }
}
