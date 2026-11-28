# SecureSync
**Your Messages. Your Privacy. Your Security.**

SecureSync is a Java Swing desktop application demonstrating **Hybrid Cryptography** (**RSA-2048 OAEP** + **AES-256-GCM**) for a college-level Discrete Mathematics project on Number Theory, Prime Numbers, Euler's Totient Function, and Modular Arithmetic.

---

## Key Features
- **Welcome & Demo Login (`LoginFrame`)**: Select **User A** or **User B** (default demo passcode: `demo123`) with automatic in-memory **RSA-2048** key pair generation.
- **Send Encrypted Message (`SendMessagePanel`)**:
  - Encrypts plaintext using a fresh 256-bit **AES-GCM** session key and a unique 96-bit random nonce (`SecureRandom`).
  - Wraps the AES session key with the receiver's **RSA-2048** public key using **OAEP (SHA-256 + MGF1-SHA-256)**.
  - Includes **Encrypt Preview**, **Send Encrypted Message**, and **Copy Encrypted** actions.
- **Encrypted Inbox (`InboxPanel`)**:
  - Decrypts messages using only the active receiver's in-memory RSA-2048 private key.
  - Includes built-in **Test Wrong Private Key** and **Test Tampered Ciphertext** security demonstrations.
- **Session Message History (`HistoryPanel`)**: Tracks all sent and received messages in memory, distinguishing encrypted and decrypted states.
- **RSA & Discrete Math Info (`RSAInfoPanel`)**: Explains RSA, Prime Numbers, Modular Arithmetic, Euler's Totient Function, GCD, mathematical formulas, and a small numerical toy example (clearly separated from production cryptography).

---

## Project Structure
```text
SecureSync/
├── src/
│   ├── Main.java
│   ├── crypto/
│   │   ├── RSAKeyManager.java
│   │   ├── EncryptionService.java
│   │   └── DecryptionService.java
│   ├── model/
│   │   ├── User.java
│   │   └── Message.java
│   ├── ui/
│   │   ├── Theme.java
│   │   ├── LoginFrame.java
│   │   ├── DashboardFrame.java
│   │   ├── SendMessagePanel.java
│   │   ├── InboxPanel.java
│   │   ├── HistoryPanel.java
│   │   └── RSAInfoPanel.java
│   └── util/
│       └── MessageStore.java
├── test/
│   └── SecureSyncTests.java
├── README.md
└── run.bat
```

---

## Requirements
- **Java Development Kit (JDK) 17** or higher (`java` and `javac` on `PATH`)
- Windows (or any OS with Java 17 Swing support)
- No external libraries or paid APIs required.

---

## How to Compile & Run

### Option 1: One-Click on Windows
Double-click **`run.bat`** (or run `run.bat` in Command Prompt / PowerShell). It compiles all Java files into `out/` and launches SecureSync.

### Option 2: Manual Command Line
Open a terminal inside the `SecureSync` folder:

```bat
mkdir out
javac -d out src\Main.java src\model\*.java src\crypto\*.java src\util\*.java src\ui\*.java
java -cp out Main
```

### Running the Automated Tests
```bat
mkdir out_test
javac -d out_test src\model\*.java src\crypto\*.java src\util\*.java test\SecureSyncTests.java
java -cp out_test SecureSyncTests
```
