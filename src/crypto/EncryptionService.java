package crypto;

import model.Message;
import model.User;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.OAEPParameterSpec;
import javax.crypto.spec.PSource;
import java.nio.charset.StandardCharsets;
import java.security.PublicKey;
import java.security.SecureRandom;
import java.security.spec.MGF1ParameterSpec;
import java.util.Base64;

/**
 * Performs hybrid encryption:
 * 1. Generates a fresh 256-bit AES session key and 96-bit random nonce (IV).
 * 2. Encrypts the message with AES-256-GCM (providing confidentiality + authentication tag).
 * 3. Encrypts the AES session key with the receiver's RSA-2048 public key using OAEP (SHA-256 + MGF1-SHA-256).
 */
public class EncryptionService {

    public static final int AES_KEY_SIZE_BITS = 256;
    public static final int GCM_IV_LENGTH_BYTES = 12;
    public static final int GCM_TAG_LENGTH_BITS = 128;

    private static final String AES_TRANSFORMATION = "AES/GCM/NoPadding";
    private static final String RSA_TRANSFORMATION = "RSA/ECB/OAEPWithSHA-256AndMGF1Padding";

    private final SecureRandom secureRandom;

    public EncryptionService() {
        this.secureRandom = new SecureRandom();
    }

    /**
     * Encrypts a plaintext message from sender to receiver using hybrid AES-256-GCM + RSA-2048-OAEP.
     */
    public Message encryptMessage(User sender, User receiver, String plaintext) throws Exception {
        if (sender == null || receiver == null) {
            throw new IllegalArgumentException("Sender and receiver must be selected.");
        }
        if (plaintext == null || plaintext.trim().isEmpty()) {
            throw new IllegalArgumentException("Message cannot be empty. Please enter text to encrypt.");
        }
        PublicKey receiverPublicKey = receiver.getPublicKey();
        if (receiverPublicKey == null) {
            throw new IllegalStateException("Receiver (" + receiver.getDisplayName() + ") does not have a generated RSA public key.");
        }

        // 1. Generate a one-time 256-bit AES session key
        KeyGenerator aesKeyGen = KeyGenerator.getInstance("AES");
        aesKeyGen.init(AES_KEY_SIZE_BITS, secureRandom);
        SecretKey aesKey = aesKeyGen.generateKey();

        // 2. Generate a unique 12-byte (96-bit) random nonce/IV for AES-GCM
        byte[] iv = new byte[GCM_IV_LENGTH_BYTES];
        secureRandom.nextBytes(iv);

        // 3. Encrypt plaintext using AES-256-GCM
        Cipher aesCipher = Cipher.getInstance(AES_TRANSFORMATION);
        GCMParameterSpec gcmSpec = new GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv);
        aesCipher.init(Cipher.ENCRYPT_MODE, aesKey, gcmSpec);
        byte[] plaintextBytes = plaintext.getBytes(StandardCharsets.UTF_8);
        byte[] ciphertextWithTag = aesCipher.doFinal(plaintextBytes);

        // 4. Encrypt the AES session key using receiver's RSA-2048 public key with OAEP SHA-256
        Cipher rsaCipher = Cipher.getInstance(RSA_TRANSFORMATION);
        OAEPParameterSpec oaepSpec = new OAEPParameterSpec(
                "SHA-256",
                "MGF1",
                MGF1ParameterSpec.SHA256,
                PSource.PSpecified.DEFAULT
        );
        rsaCipher.init(Cipher.ENCRYPT_MODE, receiverPublicKey, oaepSpec, secureRandom);
        byte[] encryptedAesKey = rsaCipher.doFinal(aesKey.getEncoded());

        // 5. Encode components as Base64 for safe transport and display
        String encryptedAesKeyB64 = Base64.getEncoder().encodeToString(encryptedAesKey);
        String ivB64 = Base64.getEncoder().encodeToString(iv);
        String ciphertextB64 = Base64.getEncoder().encodeToString(ciphertextWithTag);

        return new Message(
                sender.getId(),
                sender.getDisplayName(),
                receiver.getId(),
                receiver.getDisplayName(),
                encryptedAesKeyB64,
                ivB64,
                ciphertextB64
        );
    }
}
