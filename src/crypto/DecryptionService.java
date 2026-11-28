package crypto;

import model.Message;
import model.User;

import javax.crypto.AEADBadTagException;
import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.OAEPParameterSpec;
import javax.crypto.spec.PSource;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.PrivateKey;
import java.security.spec.MGF1ParameterSpec;
import java.util.Base64;

/**
 * Performs hybrid decryption:
 * 1. Decrypts the AES session key using the receiver's RSA-2048 private key (OAEP SHA-256).
 * 2. Decrypts and authenticates the ciphertext using AES-256-GCM.
 */
public class DecryptionService {

    private static final String AES_TRANSFORMATION = "AES/GCM/NoPadding";
    private static final String RSA_TRANSFORMATION = "RSA/ECB/OAEPWithSHA-256AndMGF1Padding";
    private static final int GCM_TAG_LENGTH_BITS = 128;

    /**
     * Custom exception providing clear, user-friendly reasons for decryption failure.
     */
    public static class DecryptionException extends Exception {
        public DecryptionException(String message, Throwable cause) {
            super(message, cause);
        }

        public DecryptionException(String message) {
            super(message);
        }
    }

    /**
     * Decrypts a Message using the specified user's RSA private key.
     */
    public String decryptMessage(Message message, User keyOwner) throws DecryptionException {
        if (message == null) {
            throw new DecryptionException("No message selected for decryption.");
        }
        return decryptComponents(
                message.getEncryptedAesKeyBase64(),
                message.getIvBase64(),
                message.getCiphertextBase64(),
                keyOwner
        );
    }

    /**
     * Decrypts raw Base64-encoded hybrid components using the specified user's RSA private key.
     * Useful for verifying tampered ciphertexts or testing wrong-key decryption.
     */
    public String decryptComponents(
            String encryptedAesKeyB64,
            String ivB64,
            String ciphertextB64,
            User keyOwner) throws DecryptionException {

        if (keyOwner == null || keyOwner.getPrivateKey() == null) {
            throw new DecryptionException("Private key is not available for the selected user.");
        }

        PrivateKey privateKey = keyOwner.getPrivateKey();

        byte[] encryptedAesKey;
        byte[] iv;
        byte[] ciphertextWithTag;
        try {
            encryptedAesKey = Base64.getDecoder().decode(encryptedAesKeyB64.trim());
            iv = Base64.getDecoder().decode(ivB64.trim());
            ciphertextWithTag = Base64.getDecoder().decode(ciphertextB64.trim());
        } catch (IllegalArgumentException e) {
            throw new DecryptionException("Malformed Base64 data: ciphertext or key envelope has been corrupted.", e);
        }

        // 1. Decrypt the AES session key with RSA-OAEP-SHA256
        byte[] aesKeyBytes;
        try {
            Cipher rsaCipher = Cipher.getInstance(RSA_TRANSFORMATION);
            OAEPParameterSpec oaepSpec = new OAEPParameterSpec(
                    "SHA-256",
                    "MGF1",
                    MGF1ParameterSpec.SHA256,
                    PSource.PSpecified.DEFAULT
            );
            rsaCipher.init(Cipher.DECRYPT_MODE, privateKey, oaepSpec);
            aesKeyBytes = rsaCipher.doFinal(encryptedAesKey);
        } catch (BadPaddingException | IllegalBlockSizeException e) {
            throw new DecryptionException(
                    "RSA key unwrapping failed: Wrong private key used, or encrypted key envelope was modified.",
                    e
            );
        } catch (Exception e) {
            throw new DecryptionException("RSA decryption error: " + e.getMessage(), e);
        }

        // 2. Decrypt and authenticate the message using AES-256-GCM
        try {
            SecretKey aesKey = new SecretKeySpec(aesKeyBytes, "AES");
            Cipher aesCipher = Cipher.getInstance(AES_TRANSFORMATION);
            GCMParameterSpec gcmSpec = new GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv);
            aesCipher.init(Cipher.DECRYPT_MODE, aesKey, gcmSpec);
            byte[] plaintextBytes = aesCipher.doFinal(ciphertextWithTag);
            return new String(plaintextBytes, StandardCharsets.UTF_8);
        } catch (AEADBadTagException e) {
            throw new DecryptionException(
                    "AES-GCM authentication failed: Ciphertext or nonce has been tampered with or corrupted.",
                    e
            );
        } catch (Exception e) {
            throw new DecryptionException("AES-GCM decryption error: " + e.getMessage(), e);
        }
    }
}
