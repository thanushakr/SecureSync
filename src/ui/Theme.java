package ui;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.GeneralPath;
import java.awt.geom.RoundRectangle2D;

/**
 * Centralized Light Theme design system for SecureSync using the exact four-color palette:
 * Forest Green (#2D6A4F), Sage Green (#95D5B2), Cream (#F8F9FA), and Earth Brown (#774936).
 */
public final class Theme {

    private Theme() {}

    // Exact 4-Color Palette
    public static final Color FOREST_GREEN   = new Color(0x2D, 0x6A, 0x4F); // #2D6A4F
    public static final Color SAGE_GREEN     = new Color(0x95, 0xD5, 0xB2); // #95D5B2
    public static final Color CREAM          = new Color(0xF8, 0xF9, 0xFA); // #F8F9FA
    public static final Color EARTH_BROWN    = new Color(0x77, 0x49, 0x36); // #774936

    // Semantic Light-Theme Roles
    public static final Color BG_DARK        = CREAM;                       // Main background (#F8F9FA)
    public static final Color BG_SIDEBAR     = FOREST_GREEN;                // Sidebar (#2D6A4F)
    public static final Color BG_HEADER      = CREAM;                       // Top header (#F8F9FA)
    public static final Color BG_CARD        = Color.WHITE;                 // Elevated cards
    public static final Color BG_CARD_ALT    = new Color(236, 247, 241);    // Soft sage-tinted selection
    public static final Color BG_INPUT       = Color.WHITE;                 // Input fields
    public static final Color BORDER_SUBTLE  = SAGE_GREEN;                  // Subtle Sage Green borders

    public static final Color ACCENT_BLUE    = FOREST_GREEN;                // Primary accent
    public static final Color ACCENT_LIGHT   = SAGE_GREEN;                  // Secondary accent
    public static final Color ACCENT_CYAN    = EARTH_BROWN;                 // Supporting / decorative accent

    public static final Color TEXT_PRIMARY   = new Color(33, 37, 41);       // Dark readable text (#212529)
    public static final Color TEXT_HEADING   = FOREST_GREEN;                // Main & card headings (#2D6A4F)
    public static final Color TEXT_SECONDARY = EARTH_BROWN;                 // Supporting labels (#774936)
    public static final Color TEXT_MUTED     = new Color(108, 117, 125);    // Muted text

    public static final Color SUCCESS        = FOREST_GREEN;
    public static final Color WARNING        = EARTH_BROWN;
    public static final Color DANGER         = new Color(185, 45, 50);

    // Typography
    public static final Font FONT_TITLE      = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font FONT_SUBTITLE   = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_HEADER     = new Font("Segoe UI", Font.BOLD, 17);
    public static final Font FONT_SECTION    = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_BODY       = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BODY_BOLD  = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_SMALL      = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_MONO       = new Font("Consolas", Font.PLAIN, 12);

    /**
     * Configures global Swing defaults for the Cream & Forest Green light theme.
     */
    public static void applyGlobalDefaults() {
        UIManager.put("Panel.background", CREAM);
        UIManager.put("OptionPane.background", CREAM);
        UIManager.put("OptionPane.messageForeground", TEXT_PRIMARY);
        UIManager.put("Button.background", FOREST_GREEN);
        UIManager.put("Button.foreground", Color.WHITE);
        UIManager.put("TextField.background", Color.WHITE);
        UIManager.put("TextField.foreground", TEXT_PRIMARY);
        UIManager.put("TextField.caretForeground", FOREST_GREEN);
        UIManager.put("TextArea.background", Color.WHITE);
        UIManager.put("TextArea.foreground", TEXT_PRIMARY);
        UIManager.put("TextArea.caretForeground", FOREST_GREEN);
        UIManager.put("ComboBox.background", Color.WHITE);
        UIManager.put("ComboBox.foreground", TEXT_PRIMARY);
        UIManager.put("ComboBox.selectionBackground", SAGE_GREEN);
        UIManager.put("ComboBox.selectionForeground", FOREST_GREEN);
        UIManager.put("ScrollPane.background", Color.WHITE);
        UIManager.put("ToolTip.background", FOREST_GREEN);
        UIManager.put("ToolTip.foreground", Color.WHITE);
        UIManager.put("ToolTip.border", BorderFactory.createLineBorder(SAGE_GREEN));
    }

    /**
     * Styles a JTextArea with white background, dark text, padding, and word wrap.
     */
    public static JTextArea createStyledTextArea(boolean editable, Font font) {
        JTextArea area = new JTextArea();
        area.setEditable(editable);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(font);
        area.setBackground(Color.WHITE);
        area.setForeground(TEXT_PRIMARY);
        area.setCaretColor(FOREST_GREEN);
        area.setSelectionColor(SAGE_GREEN);
        area.setSelectedTextColor(FOREST_GREEN);
        area.setBorder(new EmptyBorder(10, 12, 10, 12));
        return area;
    }

    /**
     * Wraps a component in a JScrollPane with subtle Sage Green border and
     * Forest Green focus border when the inner view gains focus.
     */
    public static JScrollPane createStyledScrollPane(Component view) {
        JScrollPane scroll = new JScrollPane(view);
        scroll.setBackground(Color.WHITE);
        scroll.getViewport().setBackground(Color.WHITE);
        Border normalBorder = BorderFactory.createLineBorder(SAGE_GREEN, 1);
        Border focusBorder = BorderFactory.createLineBorder(FOREST_GREEN, 2);
        scroll.setBorder(normalBorder);

        if (view != null) {
            view.addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) {
                    scroll.setBorder(focusBorder);
                }

                @Override
                public void focusLost(FocusEvent e) {
                    scroll.setBorder(normalBorder);
                }
            });
        }
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        return scroll;
    }

    /**
     * Applies Sage Green normal border and Forest Green focus border to a JComponent.
     */
    public static void applyFocusBorder(JComponent comp, int padV, int padH) {
        Border normal = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(SAGE_GREEN, 1),
                new EmptyBorder(padV, padH, padV, padH)
        );
        Border focused = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(FOREST_GREEN, 2),
                new EmptyBorder(Math.max(0, padV - 1), Math.max(0, padH - 1), Math.max(0, padV - 1), Math.max(0, padH - 1))
        );
        comp.setBorder(normal);
        comp.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                comp.setBorder(focused);
            }

            @Override
            public void focusLost(FocusEvent e) {
                comp.setBorder(normal);
            }
        });
    }

    /**
     * A JPanel with anti-aliased rounded corners and optional subtle border.
     */
    public static class RoundedPanel extends JPanel {
        private final int radius;
        private Color borderColor = SAGE_GREEN;
        private int borderThickness = 1;

        public RoundedPanel(int radius, Color bgColor) {
            this.radius = radius;
            setBackground(bgColor);
            setOpaque(false);
        }

        public RoundedPanel(int radius, Color bgColor, Color borderColor) {
            this(radius, bgColor);
            this.borderColor = borderColor;
        }

        public void setBorderColor(Color borderColor) {
            this.borderColor = borderColor;
            repaint();
        }

        public void setBorderThickness(int borderThickness) {
            this.borderThickness = borderThickness;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            g2.setColor(getBackground());
            g2.fill(new RoundRectangle2D.Float(0, 0, w - 1, h - 1, radius, radius));
            if (borderColor != null && borderThickness > 0) {
                g2.setColor(borderColor);
                g2.setStroke(new BasicStroke(borderThickness));
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, w - 2, h - 2, radius, radius));
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Modern rounded button with hover/pressed states and dynamic foreground color support.
     */
    public static class RoundedButton extends JButton {
        private Color normalBg;
        private Color hoverBg;
        private Color pressedBg;
        private Color borderColor;
        private Color normalFg;
        private Color hoverFg;
        private final int radius = 12;
        private boolean hovered = false;
        private boolean pressed = false;

        public RoundedButton(String text, Icon icon, Color normalBg, Color hoverBg, Color borderColor, Color normalFg, Color hoverFg) {
            super(text, icon);
            this.normalBg = normalBg;
            this.hoverBg = hoverBg;
            this.pressedBg = hoverBg;
            this.borderColor = borderColor;
            this.normalFg = normalFg;
            this.hoverFg = hoverFg;
            setFont(FONT_BODY_BOLD);
            setForeground(normalFg);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(10, 18, 10, 18));
            setIconTextGap(8);

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    if (isEnabled()) {
                        hovered = true;
                        setForeground(RoundedButton.this.hoverFg);
                        repaint();
                    }
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    pressed = false;
                    setForeground(RoundedButton.this.normalFg);
                    repaint();
                }

                @Override
                public void mousePressed(MouseEvent e) {
                    if (isEnabled()) {
                        pressed = true;
                        setForeground(RoundedButton.this.hoverFg);
                        repaint();
                    }
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    pressed = false;
                    setForeground(hovered ? RoundedButton.this.hoverFg : RoundedButton.this.normalFg);
                    repaint();
                }
            });
        }

        public void setColors(Color normalBg, Color hoverBg, Color borderColor, Color normalFg, Color hoverFg) {
            this.normalBg = normalBg;
            this.hoverBg = hoverBg;
            this.pressedBg = hoverBg;
            this.borderColor = borderColor;
            this.normalFg = normalFg;
            this.hoverFg = hoverFg;
            setForeground(hovered ? hoverFg : normalFg);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color bg = normalBg;
            if (!isEnabled()) {
                bg = new Color(normalBg.getRed(), normalBg.getGreen(), normalBg.getBlue(), 110);
            } else if (pressed) {
                bg = pressedBg;
            } else if (hovered) {
                bg = hoverBg;
            }

            g2.setColor(bg);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, radius, radius));

            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.setStroke(new BasicStroke(1.2f));
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 2, getHeight() - 2, radius, radius));
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Primary button: Forest Green (#2D6A4F) with White text; Sage Green (#95D5B2) hover/pressed with Forest Green text.
     */
    public static RoundedButton primaryButton(String text, Icon icon) {
        return new RoundedButton(text, icon, FOREST_GREEN, SAGE_GREEN, FOREST_GREEN, Color.WHITE, FOREST_GREEN);
    }

    /**
     * Secondary button: Sage Green (#95D5B2) with Forest Green (#2D6A4F) text.
     */
    public static RoundedButton secondaryButton(String text, Icon icon) {
        return new RoundedButton(text, icon, SAGE_GREEN, new Color(172, 224, 196), FOREST_GREEN, FOREST_GREEN, FOREST_GREEN);
    }

    /**
     * Success / Action button: Forest Green (#2D6A4F) with White text and Sage hover.
     */
    public static RoundedButton successButton(String text, Icon icon) {
        return primaryButton(text, icon);
    }

    /**
     * Accent / Earth Brown button: Earth Brown (#774936) with White text.
     */
    public static RoundedButton dangerButton(String text, Icon icon) {
        return new RoundedButton(text, icon, EARTH_BROWN, new Color(145, 92, 70), EARTH_BROWN, Color.WHITE, Color.WHITE);
    }

    // ==================== VECTOR ICONS ====================

    public enum IconType {
        SHIELD, LOCK, KEY, SEND, INBOX, HISTORY, BOOK, USER, SWITCH, COPY, ALERT, CHECK
    }

    public static Icon icon(IconType type, int size, Color color) {
        return new VectorIcon(type, size, color);
    }

    /**
     * SecureSync shield logo rendered with Forest Green & Sage Green gradient.
     */
    public static class ShieldLogoIcon implements Icon {
        private final int size;

        public ShieldLogoIcon(int size) {
            this.size = size;
        }

        @Override
        public int getIconWidth() { return size; }

        @Override
        public int getIconHeight() { return size; }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.translate(x, y);

            float s = size;
            GeneralPath shield = new GeneralPath();
            shield.moveTo(s * 0.50f, s * 0.06f);
            shield.lineTo(s * 0.90f, s * 0.22f);
            shield.curveTo(s * 0.90f, s * 0.56f, s * 0.74f, s * 0.80f, s * 0.50f, s * 0.94f);
            shield.curveTo(s * 0.26f, s * 0.80f, s * 0.10f, s * 0.56f, s * 0.10f, s * 0.22f);
            shield.closePath();

            GradientPaint gp = new GradientPaint(0, 0, FOREST_GREEN, s, s, SAGE_GREEN);
            g2.setPaint(gp);
            g2.fill(shield);

            g2.setColor(CREAM);
            g2.setStroke(new BasicStroke(Math.max(1.5f, s * 0.04f)));
            g2.draw(shield);

            // Inner padlock
            g2.setColor(Color.WHITE);
            float lw = s * 0.32f;
            float lh = s * 0.24f;
            float lx = (s - lw) / 2f;
            float ly = s * 0.46f;
            g2.fill(new RoundRectangle2D.Float(lx, ly, lw, lh, s * 0.07f, s * 0.07f));

            g2.setStroke(new BasicStroke(Math.max(1.8f, s * 0.06f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            float arcW = lw * 0.62f;
            float arcH = s * 0.20f;
            g2.drawArc(
                    Math.round((s - arcW) / 2f),
                    Math.round(ly - arcH * 0.55f),
                    Math.round(arcW),
                    Math.round(arcH),
                    0, 180
            );
            g2.dispose();
        }
    }

    private static class VectorIcon implements Icon {
        private final IconType type;
        private final int size;
        private final Color color;

        VectorIcon(IconType type, int size, Color color) {
            this.type = type;
            this.size = size;
            this.color = color;
        }

        @Override
        public int getIconWidth() { return size; }

        @Override
        public int getIconHeight() { return size; }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.translate(x, y);
            g2.setColor(color);
            float s = size;
            g2.setStroke(new BasicStroke(Math.max(1.5f, s * 0.10f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            switch (type) {
                case SHIELD -> {
                    GeneralPath p = new GeneralPath();
                    p.moveTo(s * 0.5f, s * 0.1f);
                    p.lineTo(s * 0.85f, s * 0.25f);
                    p.curveTo(s * 0.85f, s * 0.58f, s * 0.7f, s * 0.8f, s * 0.5f, s * 0.9f);
                    p.curveTo(s * 0.3f, s * 0.8f, s * 0.15f, s * 0.58f, s * 0.15f, s * 0.25f);
                    p.closePath();
                    g2.draw(p);
                }
                case LOCK -> {
                    g2.draw(new RoundRectangle2D.Float(s * 0.2f, s * 0.45f, s * 0.6f, s * 0.42f, s * 0.12f, s * 0.12f));
                    g2.drawArc(Math.round(s * 0.3f), Math.round(s * 0.15f), Math.round(s * 0.4f), Math.round(s * 0.45f), 0, 180);
                }
                case KEY -> {
                    g2.drawOval(Math.round(s * 0.12f), Math.round(s * 0.32f), Math.round(s * 0.34f), Math.round(s * 0.34f));
                    g2.drawLine(Math.round(s * 0.46f), Math.round(s * 0.49f), Math.round(s * 0.88f), Math.round(s * 0.49f));
                    g2.drawLine(Math.round(s * 0.72f), Math.round(s * 0.49f), Math.round(s * 0.72f), Math.round(s * 0.66f));
                    g2.drawLine(Math.round(s * 0.86f), Math.round(s * 0.49f), Math.round(s * 0.86f), Math.round(s * 0.64f));
                }
                case SEND -> {
                    GeneralPath p = new GeneralPath();
                    p.moveTo(s * 0.12f, s * 0.48f);
                    p.lineTo(s * 0.88f, s * 0.14f);
                    p.lineTo(s * 0.60f, s * 0.86f);
                    p.lineTo(s * 0.44f, s * 0.56f);
                    p.closePath();
                    g2.draw(p);
                }
                case INBOX -> {
                    g2.draw(new RoundRectangle2D.Float(s * 0.12f, s * 0.20f, s * 0.76f, s * 0.60f, s * 0.12f, s * 0.12f));
                    g2.drawLine(Math.round(s * 0.14f), Math.round(s * 0.24f), Math.round(s * 0.50f), Math.round(s * 0.55f));
                    g2.drawLine(Math.round(s * 0.86f), Math.round(s * 0.24f), Math.round(s * 0.50f), Math.round(s * 0.55f));
                }
                case HISTORY -> {
                    g2.drawOval(Math.round(s * 0.15f), Math.round(s * 0.15f), Math.round(s * 0.70f), Math.round(s * 0.70f));
                    g2.drawLine(Math.round(s * 0.50f), Math.round(s * 0.28f), Math.round(s * 0.50f), Math.round(s * 0.52f));
                    g2.drawLine(Math.round(s * 0.50f), Math.round(s * 0.52f), Math.round(s * 0.68f), Math.round(s * 0.60f));
                }
                case BOOK -> {
                    g2.draw(new RoundRectangle2D.Float(s * 0.18f, s * 0.14f, s * 0.64f, s * 0.72f, s * 0.10f, s * 0.10f));
                    g2.drawLine(Math.round(s * 0.34f), Math.round(s * 0.14f), Math.round(s * 0.34f), Math.round(s * 0.86f));
                    g2.drawLine(Math.round(s * 0.45f), Math.round(s * 0.35f), Math.round(s * 0.70f), Math.round(s * 0.35f));
                    g2.drawLine(Math.round(s * 0.45f), Math.round(s * 0.52f), Math.round(s * 0.70f), Math.round(s * 0.52f));
                }
                case USER -> {
                    g2.drawOval(Math.round(s * 0.32f), Math.round(s * 0.15f), Math.round(s * 0.36f), Math.round(s * 0.36f));
                    g2.drawArc(Math.round(s * 0.16f), Math.round(s * 0.55f), Math.round(s * 0.68f), Math.round(s * 0.45f), 0, 180);
                }
                case SWITCH -> {
                    g2.drawLine(Math.round(s * 0.16f), Math.round(s * 0.34f), Math.round(s * 0.84f), Math.round(s * 0.34f));
                    g2.drawLine(Math.round(s * 0.68f), Math.round(s * 0.18f), Math.round(s * 0.84f), Math.round(s * 0.34f));
                    g2.drawLine(Math.round(s * 0.84f), Math.round(s * 0.66f), Math.round(s * 0.16f), Math.round(s * 0.66f));
                    g2.drawLine(Math.round(s * 0.32f), Math.round(s * 0.82f), Math.round(s * 0.16f), Math.round(s * 0.66f));
                }
                case COPY -> {
                    g2.draw(new RoundRectangle2D.Float(s * 0.30f, s * 0.30f, s * 0.54f, s * 0.56f, s * 0.08f, s * 0.08f));
                    g2.drawLine(Math.round(s * 0.16f), Math.round(s * 0.16f), Math.round(s * 0.64f), Math.round(s * 0.16f));
                    g2.drawLine(Math.round(s * 0.16f), Math.round(s * 0.16f), Math.round(s * 0.16f), Math.round(s * 0.68f));
                }
                case ALERT -> {
                    GeneralPath p = new GeneralPath();
                    p.moveTo(s * 0.5f, s * 0.12f);
                    p.lineTo(s * 0.88f, s * 0.84f);
                    p.lineTo(s * 0.12f, s * 0.84f);
                    p.closePath();
                    g2.draw(p);
                    g2.drawLine(Math.round(s * 0.5f), Math.round(s * 0.38f), Math.round(s * 0.5f), Math.round(s * 0.60f));
                    g2.fillOval(Math.round(s * 0.46f), Math.round(s * 0.68f), Math.round(s * 0.08f), Math.round(s * 0.08f));
                }
                case CHECK -> {
                    g2.drawLine(Math.round(s * 0.20f), Math.round(s * 0.52f), Math.round(s * 0.42f), Math.round(s * 0.74f));
                    g2.drawLine(Math.round(s * 0.42f), Math.round(s * 0.74f), Math.round(s * 0.82f), Math.round(s * 0.28f));
                }
            }
            g2.dispose();
        }
    }
}
