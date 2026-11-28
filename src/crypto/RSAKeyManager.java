package crypto;

import model.User;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

/**
 * Manages RSA-2048 key pair generation for SecureSync users.
 * Keys are kept strictly in memory for the duration of the demo session.
 */
public class RSAKeyManager {

    public static final int RSA_KEY_SIZE = 2048;
    private final SecureRandom secureRandom;

    public RSAKeyManager() {
        this.secureRandom = new SecureRandom();
    }

    /**
     * Generates a fresh 2048-bit RSA key pair using SecureRandom.
     */
    public KeyPair generateRSAKeyPair() throws NoSuchAlgorithmException {
        KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");
        keyGen.initialize(RSA_KEY_SIZE, secureRandom);
        return keyGen.generateKeyPair();
    }

    /**
     * Generates and assigns a new RSA-2048 key pair to the given user.
     */
    public void generateKeysForUser(User user) throws NoSuchAlgorithmException {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null.");
        }
        user.setKeyPair(generateRSAKeyPair());
    }
}
