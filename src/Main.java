import crypto.DecryptionService;
import crypto.EncryptionService;
import crypto.RSAKeyManager;
import ui.LoginFrame;
import ui.Theme;
import util.MessageStore;

import javax.swing.SwingUtilities;

/**
 * Entry point for the SecureSync desktop application.
 */
public class Main {

    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        SwingUtilities.invokeLater(() -> {
            Theme.applyGlobalDefaults();

            MessageStore store = new MessageStore();
            RSAKeyManager keyManager = new RSAKeyManager();
            EncryptionService encryptionService = new EncryptionService();
            DecryptionService decryptionService = new DecryptionService();

            LoginFrame loginFrame = new LoginFrame(store, keyManager, encryptionService, decryptionService);
            loginFrame.setVisible(true);
        });
    }
}
