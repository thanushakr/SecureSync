package ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Educational Discrete Mathematics & Cryptography module explaining RSA,
 * Number Theory foundations, mathematical formulas, a small numerical toy
 * example, and how it differs from SecureSync's production hybrid encryption.
 */
public class RSAInfoPanel extends JPanel {

    public RSAInfoPanel() {
        setLayout(new BorderLayout(16, 16));
        setBackground(Theme.CREAM);
        setBorder(new EmptyBorder(20, 24, 20, 24));

        initUI();
    }

    private void initUI() {
        // Header
        Theme.RoundedPanel headerCard = new Theme.RoundedPanel(14, Color.WHITE, Theme.SAGE_GREEN);
        headerCard.setLayout(new GridLayout(2, 1, 0, 4));
        headerCard.setBorder(new EmptyBorder(16, 20, 16, 20));

        JLabel title = new JLabel("RSA Cryptography & Discrete Mathematics");
        title.setFont(Theme.FONT_HEADER);
        title.setForeground(Theme.FOREST_GREEN);
        title.setIcon(Theme.icon(Theme.IconType.BOOK, 20, Theme.FOREST_GREEN));

        JLabel subtitle = new JLabel("Practical application of Number Theory, Prime Numbers, Euler's Totient, GCD, and Modular Arithmetic.");
        subtitle.setFont(Theme.FONT_SMALL);
        subtitle.setForeground(Theme.EARTH_BROWN);

        headerCard.add(title);
        headerCard.add(subtitle);
        add(headerCard, BorderLayout.NORTH);

        // Scrollable HTML/Styled Content
        JPanel contentStack = new JPanel();
        contentStack.setLayout(new BoxLayout(contentStack, BoxLayout.Y_AXIS));
        contentStack.setBackground(Theme.CREAM);
        contentStack.setBorder(new EmptyBorder(4, 0, 16, 8));

        contentStack.add(createSectionCard(
                "1. Core Concepts & Number Theory",
                """
                <html><body style='font-family:Segoe UI; font-size:12px; color:#212529; line-height:1.5;'>
                <b style='color:#2D6A4F;'>What is RSA?</b><br>
                RSA (Rivest–Shamir–Adleman, 1977) is an <i>asymmetric (public-key)</i> cryptosystem. Its security relies on the mathematical difficulty of factoring the product of two very large prime numbers.<br><br>
                <b style='color:#2D6A4F;'>Prime Numbers (p, q):</b> Integers greater than 1 whose only positive divisors are 1 and themselves. In production RSA-2048, <i>p</i> and <i>q</i> are each ~1024-bit random primes.<br><br>
                <b style='color:#2D6A4F;'>Modular Arithmetic (mod n):</b> Arithmetic on remainders. <i>a &equiv; b (mod n)</i> means <i>a</i> and <i>b</i> leave the same remainder when divided by <i>n</i>.<br><br>
                <b style='color:#2D6A4F;'>Euler's Totient Function &phi;(n):</b> Counts how many positive integers less than <i>n</i> are coprime to <i>n</i>. For two distinct primes <i>p</i> and <i>q</i>, <b style='color:#774936;'>&phi;(n) = (p &minus; 1)(q &minus; 1)</b>.<br><br>
                <b style='color:#2D6A4F;'>Greatest Common Divisor (GCD):</b> The largest integer dividing two numbers. The public exponent <i>e</i> must satisfy <b style='color:#774936;'>gcd(e, &phi;(n)) = 1</b> (coprime to &phi;(n)) so that a modular inverse <i>d</i> exists.<br><br>
                <b style='color:#2D6A4F;'>Public vs. Private Keys:</b><br>
                &bull; <b style='color:#774936;'>Public Key (e, n):</b> Shared openly so anyone can encrypt messages for you.<br>
                &bull; <b style='color:#774936;'>Private Key (d, n):</b> Kept strictly secret; only the owner can decrypt messages.
                </body></html>
                """
        ));

        contentStack.add(Box.createVerticalStrut(14));

        contentStack.add(createSectionCard(
                "2. Mathematical Formulas & Encryption / Decryption",
                """
                <html><body style='font-family:Segoe UI; font-size:12px; color:#212529; line-height:1.55;'>
                <b style='color:#2D6A4F;'>Key Generation:</b><br>
                &nbsp;&nbsp;&bull; Modulus: <span style='color:#2D6A4F; font-family:Consolas; font-size:13px;'><b>n = p &times; q</b></span><br>
                &nbsp;&nbsp;&bull; Euler's Totient: <span style='color:#2D6A4F; font-family:Consolas; font-size:13px;'><b>&phi;(n) = (p &minus; 1)(q &minus; 1)</b></span><br>
                &nbsp;&nbsp;&bull; Choose public exponent <i>e</i> such that <span style='color:#774936; font-family:Consolas;'><b>1 &lt; e &lt; &phi;(n)</b></span> and <span style='color:#774936; font-family:Consolas;'><b>gcd(e, &phi;(n)) = 1</b></span><br>
                &nbsp;&nbsp;&bull; Compute private exponent <i>d</i> such that <span style='color:#774936; font-family:Consolas;'><b>(d &times; e) mod &phi;(n) = 1</b></span><br><br>
                <b style='color:#2D6A4F;'>How Encryption Works:</b><br>
                Given plaintext integer <i>M</i> (where <i>0 &le; M &lt; n</i>), ciphertext <i>C</i> is computed using the receiver's Public Key <i>(e, n)</i>:<br>
                &nbsp;&nbsp;&bull; <span style='color:#2D6A4F; font-family:Consolas; font-size:14px;'><b>C = M<sup>e</sup> mod n</b></span><br><br>
                <b style='color:#2D6A4F;'>How Decryption Works:</b><br>
                The receiver recovers <i>M</i> using their Private Key <i>(d, n)</i>:<br>
                &nbsp;&nbsp;&bull; <span style='color:#2D6A4F; font-family:Consolas; font-size:14px;'><b>M = C<sup>d</sup> mod n</b></span>
                </body></html>
                """
        ));

        contentStack.add(Box.createVerticalStrut(14));

        contentStack.add(createSectionCard(
                "3. Small Numerical RSA Example (Educational Toy Example Only)",
                """
                <html><body style='font-family:Segoe UI; font-size:12px; color:#212529; line-height:1.5;'>
                <div style='background-color:#F8F9FA; border:1px solid #774936; padding:8px; margin-bottom:10px; color:#774936;'>
                <b>IMPORTANT DISTINCTION:</b> The tiny numbers below are for human learning only and are trivially breakable.
                Actual SecureSync messaging uses <b>2048-bit RSA-OAEP (SHA-256 + MGF1-SHA-256)</b> combined with <b>AES-256-GCM</b>.
                </div>
                1. Choose two small primes: <b style='color:#2D6A4F;'>p = 61</b> and <b style='color:#2D6A4F;'>q = 53</b><br>
                2. Compute modulus: <b style='color:#2D6A4F;'>n = 61 &times; 53 = 3233</b><br>
                3. Compute totient: <b style='color:#2D6A4F;'>&phi;(n) = (61 &minus; 1)(53 &minus; 1) = 60 &times; 52 = 3120</b><br>
                4. Choose public exponent: <b style='color:#774936;'>e = 17</b> (since gcd(17, 3120) = 1)<br>
                5. Compute private exponent: <b style='color:#774936;'>d = 2753</b> (since 17 &times; 2753 = 46801 = 15 &times; 3120 + 1 &equiv; 1 mod 3120)<br><br>
                &bull; <b style='color:#2D6A4F;'>Encrypt M = 65:</b> &nbsp; C = 65<sup>17</sup> mod 3233 = <b>2790</b><br>
                &bull; <b style='color:#2D6A4F;'>Decrypt C = 2790:</b> &nbsp; M = 2790<sup>2753</sup> mod 3233 = <b>65</b>
                </body></html>
                """
        ));

        contentStack.add(Box.createVerticalStrut(14));

        contentStack.add(createSectionCard(
                "4. SecureSync Production Hybrid Architecture",
                """
                <html><body style='font-family:Segoe UI; font-size:12px; color:#212529; line-height:1.5;'>
                Directly encrypting long messages with RSA is slow and size-limited. Instead, SecureSync uses <b style='color:#2D6A4F;'>Hybrid Encryption</b>:<br>
                &bull; <b style='color:#774936;'>Step 1 (Confidentiality + Integrity):</b> A random 256-bit AES session key and 96-bit nonce encrypt the message via <b>AES-256-GCM</b>, producing ciphertext + a 128-bit authentication tag.<br>
                &bull; <b style='color:#774936;'>Step 2 (Key Wrapping):</b> The 256-bit AES key is encrypted using the receiver's <b>RSA-2048 Public Key</b> with <b>OAEP (SHA-256 &amp; MGF1-SHA-256)</b> padding.<br>
                &bull; <b style='color:#774936;'>Step 3 (Verification):</b> Any wrong private key fails RSA unwrapping, and any 1-bit modification to the ciphertext fails the AES-GCM authentication tag!
                </body></html>
                """
        ));

        JScrollPane scroll = new JScrollPane(contentStack);
        scroll.setBackground(Theme.CREAM);
        scroll.getViewport().setBackground(Theme.CREAM);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(18);

        add(scroll, BorderLayout.CENTER);
    }

    private Theme.RoundedPanel createSectionCard(String heading, String htmlBody) {
        Theme.RoundedPanel card = new Theme.RoundedPanel(14, Color.WHITE, Theme.SAGE_GREEN);
        card.setLayout(new BorderLayout(0, 8));
        card.setBorder(new EmptyBorder(16, 20, 16, 20));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel title = new JLabel(heading);
        title.setFont(Theme.FONT_SECTION);
        title.setForeground(Theme.FOREST_GREEN);

        JLabel body = new JLabel(htmlBody);
        body.setFont(Theme.FONT_BODY);
        body.setForeground(Theme.TEXT_PRIMARY);

        card.add(title, BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);
        return card;
    }
}
