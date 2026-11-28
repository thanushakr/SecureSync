package ui;

import model.Message;
import util.MessageStore;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.util.List;

/**
 * Displays the complete in-memory session history of sent and received messages,
 * clearly distinguishing encrypted and decrypted states.
 */
public class HistoryPanel extends JPanel {

    private final MessageStore store;
    private final HistoryTableModel tableModel;
    private JTable table;
    private JTextArea inspectorArea;

    public HistoryPanel(MessageStore store) {
        this.store = store;
        this.tableModel = new HistoryTableModel();

        setLayout(new BorderLayout(16, 16));
        setBackground(Theme.CREAM);
        setBorder(new EmptyBorder(20, 24, 20, 24));

        initUI();
    }

    private void initUI() {
        // Header
        Theme.RoundedPanel headerCard = new Theme.RoundedPanel(14, Color.WHITE, Theme.SAGE_GREEN);
        headerCard.setLayout(new BorderLayout(12, 8));
        headerCard.setBorder(new EmptyBorder(16, 20, 16, 20));

        JPanel titleBox = new JPanel(new GridLayout(2, 1, 0, 4));
        titleBox.setOpaque(false);
        JLabel title = new JLabel("Session Message History");
        title.setFont(Theme.FONT_HEADER);
        title.setForeground(Theme.FOREST_GREEN);
        JLabel subtitle = new JLabel("Audit log of all encrypted and decrypted messages exchanged during this session (in-memory only).");
        subtitle.setFont(Theme.FONT_SMALL);
        subtitle.setForeground(Theme.EARTH_BROWN);
        titleBox.add(title);
        titleBox.add(subtitle);

        Theme.RoundedButton refreshBtn = Theme.secondaryButton("Refresh", null);
        refreshBtn.addActionListener(e -> refreshHistory());

        headerCard.add(titleBox, BorderLayout.CENTER);
        headerCard.add(refreshBtn, BorderLayout.EAST);
        add(headerCard, BorderLayout.NORTH);

        // Table Card
        Theme.RoundedPanel tableCard = new Theme.RoundedPanel(14, Color.WHITE, Theme.SAGE_GREEN);
        tableCard.setLayout(new BorderLayout(0, 12));
        tableCard.setBorder(new EmptyBorder(16, 18, 16, 18));

        table = new JTable(tableModel);
        table.setBackground(Color.WHITE);
        table.setForeground(Theme.TEXT_PRIMARY);
        table.setGridColor(Theme.SAGE_GREEN);
        table.setRowHeight(32);
        table.setFont(Theme.FONT_BODY);
        table.setSelectionBackground(Theme.BG_CARD_ALT);
        table.setSelectionForeground(Theme.FOREST_GREEN);
        table.getTableHeader().setBackground(Theme.FOREST_GREEN);
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setFont(Theme.FONT_BODY_BOLD);

        table.getColumnModel().getColumn(4).setCellRenderer(new StatusCellRenderer());
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showSelectedDetails();
            }
        });

        JScrollPane tableScroll = Theme.createStyledScrollPane(table);
        tableCard.add(tableScroll, BorderLayout.CENTER);

        // Inspector at bottom
        JPanel inspectorBox = new JPanel(new BorderLayout(0, 6));
        inspectorBox.setOpaque(false);
        JLabel inspLabel = new JLabel("Selected Message Envelope / Details:");
        inspLabel.setFont(Theme.FONT_SMALL);
        inspLabel.setForeground(Theme.EARTH_BROWN);

        inspectorArea = Theme.createStyledTextArea(false, Theme.FONT_MONO);
        JScrollPane inspScroll = Theme.createStyledScrollPane(inspectorArea);
        inspScroll.setPreferredSize(new Dimension(400, 110));

        inspectorBox.add(inspLabel, BorderLayout.NORTH);
        inspectorBox.add(inspScroll, BorderLayout.CENTER);
        tableCard.add(inspectorBox, BorderLayout.SOUTH);

        add(tableCard, BorderLayout.CENTER);
    }

    public void refreshHistory() {
        tableModel.setMessages(store.getAllMessages());
        if (tableModel.getRowCount() > 0 && table.getSelectedRow() == -1) {
            table.setRowSelectionInterval(0, 0);
        } else if (tableModel.getRowCount() == 0) {
            inspectorArea.setText("No messages exchanged yet in this session.");
        }
    }

    private void showSelectedDetails() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        Message m = tableModel.getMessageAt(row);
        if (m == null) return;

        StringBuilder sb = new StringBuilder();
        sb.append("Message ID: #").append(m.getId())
          .append("  |  From: ").append(m.getSenderName())
          .append("  ->  To: ").append(m.getReceiverName())
          .append("  |  Time: ").append(m.getFormattedTimestamp())
          .append("  |  Status: ").append(m.getStatus().getLabel()).append("\n");
        if (m.getStatus() == Message.Status.DECRYPTED && m.getDecryptedPlaintext() != null) {
            sb.append("Decrypted Plaintext: ").append(m.getDecryptedPlaintext()).append("\n");
        }
        sb.append("Encrypted Packet: ").append(m.getFormattedEncryptedPacket());
        inspectorArea.setText(sb.toString());
    }

    private static class HistoryTableModel extends AbstractTableModel {
        private final String[] columns = {"ID", "Sender", "Receiver", "Date & Time", "Status", "Message Preview"};
        private List<Message> messages = List.of();

        void setMessages(List<Message> messages) {
            this.messages = messages;
            fireTableDataChanged();
        }

        Message getMessageAt(int row) {
            if (row >= 0 && row < messages.size()) {
                return messages.get(row);
            }
            return null;
        }

        @Override
        public int getRowCount() { return messages.size(); }

        @Override
        public int getColumnCount() { return columns.length; }

        @Override
        public String getColumnName(int col) { return columns[col]; }

        @Override
        public Object getValueAt(int row, int col) {
            Message m = messages.get(row);
            return switch (col) {
                case 0 -> "#" + m.getId();
                case 1 -> m.getSenderName();
                case 2 -> m.getReceiverName();
                case 3 -> m.getFormattedTimestamp();
                case 4 -> m.getStatus().getLabel();
                case 5 -> {
                    if (m.getStatus() == Message.Status.DECRYPTED && m.getDecryptedPlaintext() != null) {
                        yield m.getDecryptedPlaintext();
                    }
                    yield "[Encrypted — AES-256-GCM + RSA-2048]";
                }
                default -> "";
            };
        }
    }

    private static class StatusCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            String text = value != null ? value.toString() : "";
            setFont(Theme.FONT_BODY_BOLD);
            if ("Decrypted".equals(text)) {
                c.setForeground(Theme.FOREST_GREEN);
            } else if ("Decryption Failed".equals(text)) {
                c.setForeground(Theme.DANGER);
            } else {
                c.setForeground(Theme.EARTH_BROWN);
            }
            return c;
        }
    }
}
