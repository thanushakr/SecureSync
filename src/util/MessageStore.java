package util;

import model.Message;
import model.User;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * In-memory session store for users and exchanged messages.
 * All data is kept strictly in RAM for the duration of the demo session.
 */
public class MessageStore {

    private final List<User> users = new ArrayList<>();
    private final List<Message> messages = new ArrayList<>();

    public MessageStore() {
        users.add(new User("USER_A", "User A", "Alice (Sender / Receiver)"));
        users.add(new User("USER_B", "User B", "Bob (Sender / Receiver)"));
    }

    public List<User> getUsers() {
        return Collections.unmodifiableList(users);
    }

    public User getUserA() {
        return users.get(0);
    }

    public User getUserB() {
        return users.get(1);
    }

    public User getOtherUser(User currentUser) {
        if (currentUser == null) return getUserB();
        return currentUser.getId().equals("USER_A") ? getUserB() : getUserA();
    }

    public User getUserById(String id) {
        for (User u : users) {
            if (u.getId().equals(id)) {
                return u;
            }
        }
        return null;
    }

    public void addMessage(Message message) {
        if (message != null) {
            messages.add(0, message); // newest first
        }
    }

    /**
     * Returns all messages addressed to the specified user.
     */
    public List<Message> getInboxForUser(User user) {
        List<Message> inbox = new ArrayList<>();
        if (user == null) return inbox;
        for (Message m : messages) {
            if (m.getReceiverId().equals(user.getId())) {
                inbox.add(m);
            }
        }
        return inbox;
    }

    /**
     * Returns all messages sent by the specified user.
     */
    public List<Message> getSentByUser(User user) {
        List<Message> sent = new ArrayList<>();
        if (user == null) return sent;
        for (Message m : messages) {
            if (m.getSenderId().equals(user.getId())) {
                sent.add(m);
            }
        }
        return sent;
    }

    /**
     * Returns all messages in the session (newest first).
     */
    public List<Message> getAllMessages() {
        return Collections.unmodifiableList(messages);
    }
}
