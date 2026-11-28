import crypto.DecryptionService;
import crypto.EncryptionService;
import crypto.RSAKeyManager;
import model.Message;
import model.User;
import util.MessageStore;

import java.util.List;

/**
 * Automated verification suite covering all 7 SecureSync testing requirements.
 */
public class SecureSyncTests {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) throws Exception {
        System.out.println("=== SecureSync Automated Test Suite ===");

        MessageStore store = new MessageStore();
        RSAKeyManager keyManager = new RSAKeyManager();
        EncryptionService encService = new EncryptionService();
        DecryptionService decService = new DecryptionService();

        User userA = store.getUserA();
        User userB = store.getUserB();
        keyManager.generateKeysForUser(userA);
        keyManager.generateKeysForUser(userB);

        // Test 1: Successful message encryption
        String sampleText = "Hello User B, this is a secure message.";
        Message msg1 = encService.encryptMessage(userA, userB, sampleText);
        assertTrue("1. Successful message encryption",
                msg1 != null
                        && !msg1.getCiphertextBase64().isEmpty()
                        && !msg1.getEncryptedAesKeyBase64().isEmpty()
                        && !msg1.getIvBase64().isEmpty()
                        && !msg1.getCiphertextBase64().contains(sampleText));
        store.addMessage(msg1);

        // Test 2: Successful message decryption
        String decrypted1 = decService.decryptMessage(msg1, userB);
        msg1.markDecrypted(decrypted1);
        assertTrue("2. Successful message decryption",
                sampleText.equals(decrypted1) && msg1.getStatus() == Message.Status.DECRYPTED);

        // Test 3: Wrong private key rejection
        boolean wrongKeyRejected = false;
        try {
            decService.decryptMessage(msg1, userA);
        } catch (DecryptionService.DecryptionException expected) {
            wrongKeyRejected = true;
        }
        assertTrue("3. Wrong private key rejected", wrongKeyRejected);

        // Test 4: Empty message validation
        boolean emptyRejected = false;
        try {
            encService.encryptMessage(userA, userB, "   ");
        } catch (IllegalArgumentException expected) {
            emptyRejected = true;
        }
        assertTrue("4. Empty message validation", emptyRejected);

        // Test 5: Modified encrypted message (GCM tag verification)
        String origCipher = msg1.getCiphertextBase64();
        char[] chars = origCipher.toCharArray();
        chars[chars.length / 2] = (chars[chars.length / 2] == 'A') ? 'B' : 'A';
        String tamperedCipher = new String(chars);

        boolean tamperRejected = false;
        try {
            decService.decryptComponents(
                    msg1.getEncryptedAesKeyBase64(),
                    msg1.getIvBase64(),
                    tamperedCipher,
                    userB
            );
        } catch (DecryptionService.DecryptionException expected) {
            tamperRejected = true;
        }
        assertTrue("5. Modified encrypted message rejected", tamperRejected);

        // Test 6: Multiple messages between users (unique IVs & ciphertexts)
        Message msg2 = encService.encryptMessage(userA, userB, sampleText);
        store.addMessage(msg2);
        assertTrue("6. Multiple messages use unique nonces & ciphertexts",
                !msg1.getIvBase64().equals(msg2.getIvBase64())
                        && !msg1.getCiphertextBase64().equals(msg2.getCiphertextBase64())
                        && sampleText.equals(decService.decryptMessage(msg2, userB)));

        // Test 7: Switching between User A and User B (B replies to A)
        String replyText = "Hello User A! Reply from User B.";
        Message reply = encService.encryptMessage(userB, userA, replyText);
        store.addMessage(reply);
        List<Message> inboxA = store.getInboxForUser(userA);
        List<Message> inboxB = store.getInboxForUser(userB);
        String decryptedReply = decService.decryptMessage(reply, userA);

        assertTrue("7. Switching users & bidirectional messaging",
                inboxB.size() == 2
                        && inboxA.size() == 1
                        && replyText.equals(decryptedReply));

        System.out.println("=======================================");
        System.out.println("Passed: " + passed + " | Failed: " + failed);
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void assertTrue(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("[PASS] " + name);
        } else {
            failed++;
            System.err.println("[FAIL] " + name);
        }
    }
}
