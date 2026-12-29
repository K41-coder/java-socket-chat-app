import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.text.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.awt.image.BufferedImage;

public class ChatClientGUI extends JFrame {
    private static final Color BG_DARK = new Color(0x1E, 0x1F, 0x22);
    private static final Color PANEL_DARK = new Color(0x2B, 0x2D, 0x31);
    private static final Color INPUT_DARK = new Color(0x38, 0x3A, 0x40);
    private static final Color TEXT_PRIMARY = new Color(0xF2, 0xF3, 0xF5);
    private static final Color TEXT_MUTED = new Color(0x94, 0x9B, 0xA4);
    private static final Color ACCENT = new Color(0x58, 0x65, 0xF2);
    private static final Color JOIN_COLOR = new Color(0x3B, 0xA5, 0x5D);
    private static final Color LEAVE_COLOR = new Color(0xED, 0x42, 0x45);

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");

    private final JTextPane chatPane = new JTextPane();
    private final StyledDocument doc = chatPane.getStyledDocument();
    private final DefaultListModel<String> usersModel = new DefaultListModel<>();
    private final JList<String> usersList = new JList<>(usersModel);
    private final JLabel rosterTitle = new JLabel("ONLINE EMPLOYEES (0)");
    private final Map<String, ImageIcon> avatarCache = new HashMap<>();

    private final JTextField hostField = new JTextField("127.0.0.1", 9);
    private final JTextField portField = new JTextField("5000", 5);
    private final JTextField usernameField = new JTextField(10);
    private final JButton connectButton = new JButton("Connect");

    private final JTextField messageField = new JTextField();
    private final JButton sendButton = new JButton("Send");
    private final JLabel statusLabel = new JLabel("Disconnected");

    private Socket socket;
    private PrintWriter serverOut;
    private volatile boolean connected = false;

    public ChatClientGUI() {
        super("Workspace LAN Chat");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(720, 480);
        setLocationByPlatform(true);
        getContentPane().setBackground(BG_DARK);

        // Top bar
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        topBar.setBackground(PANEL_DARK);
        topBar.add(styledLabel("Host:"));
        styleField(hostField);
        topBar.add(hostField);
        topBar.add(styledLabel("Port:"));
        styleField(portField);
        topBar.add(portField);
        topBar.add(styledLabel("Employee:"));
        styleField(usernameField);
        topBar.add(usernameField);
        styleButton(connectButton, ACCENT);
        topBar.add(connectButton);

        // Chat area
        chatPane.setEditable(false);
        chatPane.setBackground(BG_DARK);
        chatPane.setBorder(new EmptyBorder(10, 12, 10, 12));
        JScrollPane chatScroll = new JScrollPane(chatPane);
        chatScroll.setBorder(null);

        // Online sidebar
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(175, 0));
        sidebar.setBackground(PANEL_DARK);
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, new Color(0x3F, 0x41, 0x47)));

        rosterTitle.setFont(new Font("SansSerif", Font.BOLD, 11));
        rosterTitle.setForeground(TEXT_MUTED);
        rosterTitle.setBorder(new EmptyBorder(10, 12, 8, 12));
        sidebar.add(rosterTitle, BorderLayout.NORTH);

        usersList.setBackground(PANEL_DARK);
        usersList.setForeground(TEXT_PRIMARY);
        usersList.setFont(new Font("SansSerif", Font.PLAIN, 13));
        usersList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        usersList.setBorder(new EmptyBorder(0, 12, 10, 12));
        usersList.setCellRenderer(new UserAvatarRenderer());
        sidebar.add(usersList, BorderLayout.CENTER);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, chatScroll, sidebar);
        splitPane.setResizeWeight(1.0);
        splitPane.setDividerSize(1);
        splitPane.setBorder(null);

        // Bottom bar
        JPanel inputRow = new JPanel(new BorderLayout(8, 0));
        inputRow.setBackground(PANEL_DARK);
        inputRow.setBorder(new EmptyBorder(8, 10, 4, 10));
        styleField(messageField);
        styleButton(sendButton, ACCENT);
        inputRow.add(messageField, BorderLayout.CENTER);
        inputRow.add(sendButton, BorderLayout.EAST);

        statusLabel.setForeground(TEXT_MUTED);
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        statusLabel.setBorder(new EmptyBorder(0, 12, 8, 12));

        JPanel southPanel = new JPanel(new BorderLayout());
        southPanel.setBackground(PANEL_DARK);
        southPanel.add(inputRow, BorderLayout.CENTER);
        southPanel.add(statusLabel, BorderLayout.SOUTH);

        add(topBar, BorderLayout.NORTH);
        add(splitPane, BorderLayout.CENTER);
        add(southPanel, BorderLayout.SOUTH);

        setChatEnabled(false);

        connectButton.addActionListener(e -> {
            if (!connected) connect();
            else disconnect();
        });
        sendButton.addActionListener(e -> sendMessage());
        messageField.addActionListener(e -> sendMessage());

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                disconnect();
            }
        });
    }

    private void connect() {
        String host = hostField.getText().trim();
        String username = usernameField.getText().trim();
        int port;
        try {
            port = Integer.parseInt(portField.getText().trim());
        } catch (NumberFormatException ex) {
            appendSystem("Invalid port number.", LEAVE_COLOR);
            return;
        }
        if (username.isEmpty()) {
            appendSystem("Enter your employee name first.", LEAVE_COLOR);
            return;
        }

        connectButton.setEnabled(false);
        statusLabel.setText("Connecting...");

        new Thread(() -> {
            try {
                socket = new Socket(host, port);
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                serverOut = new PrintWriter(socket.getOutputStream(), true);

                String prompt = in.readLine();
                if (prompt != null) {
                    serverOut.println(username);
                }

                connected = true;
                SwingUtilities.invokeLater(() -> {
                    setTitle("Workspace LAN Chat — " + username);
                    hostField.setEnabled(false);
                    portField.setEnabled(false);
                    usernameField.setEnabled(false);
                    connectButton.setText("Disconnect");
                    connectButton.setEnabled(true);
                    setChatEnabled(true);
                    statusLabel.setText("Connected to " + host + ":" + port);
                    statusLabel.setForeground(JOIN_COLOR);
                    messageField.requestFocusInWindow();
                });

                String line;
                while ((line = in.readLine()) != null) {
                    if (line.startsWith("/USERS ")) {
                        updateRoster(line.substring(7));
                    } else if (line.startsWith("[SERVER] ")) {
                        String body = line.substring(9);
                        Color color = body.contains("left the chat") ? LEAVE_COLOR : JOIN_COLOR;
                        appendSystem(body, color);
                    } else {
                        appendChat(line, TEXT_PRIMARY);
                    }
                }
            } catch (IOException ex) {
                if (connected) {
                    appendSystem("Disconnected from server.", LEAVE_COLOR);
                } else {
                    appendSystem("Connection failed: " + ex.getMessage(), LEAVE_COLOR);
                }
            } finally {
                cleanupUI();
            }
        }, "GuiReader").start();
    }

    private void sendMessage() {
        String text = messageField.getText().trim();
        if (text.isEmpty() || !connected || serverOut == null) return;
        if (text.equalsIgnoreCase("/quit")) {
            disconnect();
            return;
        }
        serverOut.println(text);
        appendChat("[You]: " + text, new Color(0x9A, 0xA5, 0xFF));
        messageField.setText("");
    }

    private void disconnect() {
        if (!connected) return;
        connected = false;
        try {
            if (serverOut != null) {
                serverOut.println("/quit");
                serverOut.flush();
            }
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException ignored) {
        }
        appendSystem("You left the chat.", TEXT_MUTED);
        cleanupUI();
    }

    private void cleanupUI() {
        connected = false;
        SwingUtilities.invokeLater(() -> {
            setTitle("Workspace LAN Chat");
            hostField.setEnabled(true);
            portField.setEnabled(true);
            usernameField.setEnabled(true);
            connectButton.setText("Connect");
            connectButton.setEnabled(true);
            setChatEnabled(false);
            usersModel.clear();
            rosterTitle.setText("ONLINE EMPLOYEES (0)");
            statusLabel.setText("Disconnected");
            statusLabel.setForeground(TEXT_MUTED);
        });
    }

    private void updateRoster(String csv) {
        SwingUtilities.invokeLater(() -> {
            usersModel.clear();
            if (!csv.isBlank()) {
                for (String name : csv.split(",")) {
                    String trimmedName = name.trim();
                    if (!trimmedName.isEmpty()) {
                        usersModel.addElement(trimmedName);
                    }
                }
            }
            rosterTitle.setText("ONLINE EMPLOYEES (" + usersModel.size() + ")");
        });
    }

    private void setChatEnabled(boolean enabled) {
        messageField.setEnabled(enabled);
        sendButton.setEnabled(enabled);
    }

    private void appendChat(String text, Color textColor) {
        int separator = text.startsWith("[") ? text.indexOf("]: ") : -1;
        if (separator > 1) {
            String sender = text.substring(1, separator);
            String message = text.substring(separator + 3);
            appendUserMessage(sender, message, textColor);
        } else {
            appendStyled(LocalTime.now().format(TIME_FMT) + "  ", TEXT_MUTED, false,
                    text + "\n", textColor, false);
        }
    }

    private void appendSystem(String text, Color color) {
        appendStyled(LocalTime.now().format(TIME_FMT) + "  ", TEXT_MUTED, false,
                text + "\n", color, true);
    }

    private void appendUserMessage(String sender, String message, Color messageColor) {
        SwingUtilities.invokeLater(() -> {
            try {
                SimpleAttributeSet timestampStyle = textStyle(TEXT_MUTED, 11, false);
                SimpleAttributeSet avatarStyle = new SimpleAttributeSet();
                StyleConstants.setIcon(avatarStyle, avatarFor(sender, 22));
                SimpleAttributeSet senderStyle = textStyle(messageColor, 13, false);
                SimpleAttributeSet messageStyle = textStyle(TEXT_PRIMARY, 13, false);

                doc.insertString(doc.getLength(), LocalTime.now().format(TIME_FMT) + "  ", timestampStyle);
                doc.insertString(doc.getLength(), "\uFFFC", avatarStyle);
                doc.insertString(doc.getLength(), "  " + sender + ": ", senderStyle);
                doc.insertString(doc.getLength(), message + "\n", messageStyle);
                scrollChatToBottom();
            } catch (BadLocationException ignored) {
            }
        });
    }

    private void appendStyled(String prefix, Color prefixColor, boolean prefixItalic,
                              String body, Color bodyColor, boolean bodyItalic) {
        SwingUtilities.invokeLater(() -> {
            try {
                doc.insertString(doc.getLength(), prefix, textStyle(prefixColor, 11, prefixItalic));
                doc.insertString(doc.getLength(), body, textStyle(bodyColor, 13, bodyItalic));
                scrollChatToBottom();
            } catch (BadLocationException ignored) {
            }
        });
    }

    private SimpleAttributeSet textStyle(Color color, int size, boolean italic) {
        SimpleAttributeSet style = new SimpleAttributeSet();
        StyleConstants.setForeground(style, color);
        StyleConstants.setFontFamily(style, "SansSerif");
        StyleConstants.setFontSize(style, size);
        StyleConstants.setItalic(style, italic);
        return style;
    }

    private void scrollChatToBottom() {
        chatPane.revalidate();
        chatPane.repaint();
        JScrollBar vBar = ((JScrollPane) chatPane.getParent().getParent()).getVerticalScrollBar();
        SwingUtilities.invokeLater(() -> vBar.setValue(vBar.getMaximum()));
    }

    private ImageIcon avatarFor(String username, int size) {
        String key = username.toLowerCase(Locale.ROOT) + ":" + size;
        return avatarCache.computeIfAbsent(key, ignored -> {
            BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
            Graphics2D graphics = image.createGraphics();
            graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int hueValue = Math.floorMod(username.toLowerCase(Locale.ROOT).hashCode(), 360);
            graphics.setColor(Color.getHSBColor(hueValue / 360.0f, 0.58f, 0.78f));
            graphics.fillOval(0, 0, size - 1, size - 1);
            graphics.setColor(Color.WHITE);
            graphics.setFont(new Font("SansSerif", Font.BOLD, Math.max(10, size / 2)));
            FontMetrics metrics = graphics.getFontMetrics();
            String initials = initialsFor(username);
            int x = (size - metrics.stringWidth(initials)) / 2;
            int y = (size - metrics.getHeight()) / 2 + metrics.getAscent();
            graphics.drawString(initials, x, y);
            graphics.dispose();
            return new ImageIcon(image);
        });
    }

    private String initialsFor(String username) {
        String trimmed = username.trim();
        if (trimmed.isEmpty()) {
            return "?";
        }
        String[] parts = trimmed.split("\\s+");
        int firstCodePoint = parts[0].codePointAt(0);
        String first = new String(Character.toChars(firstCodePoint));
        String initials;
        if (parts.length > 1) {
            int secondCodePoint = parts[1].codePointAt(0);
            initials = first + new String(Character.toChars(secondCodePoint));
        } else {
            int nextIndex = Character.charCount(firstCodePoint);
            initials = first + (nextIndex < parts[0].length()
                    ? new String(Character.toChars(parts[0].codePointAt(nextIndex))) : "");
        }
        return initials.toUpperCase(Locale.ROOT);
    }

    private class UserAvatarRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                      boolean isSelected, boolean cellHasFocus) {
            JLabel label = (JLabel) super.getListCellRendererComponent(
                    list, value, index, isSelected, cellHasFocus);
            String username = String.valueOf(value);
            label.setText(username);
            label.setIcon(avatarFor(username, 28));
            label.setIconTextGap(10);
            label.setBorder(new EmptyBorder(6, 4, 6, 4));
            label.setForeground(TEXT_PRIMARY);
            label.setBackground(isSelected ? ACCENT : PANEL_DARK);
            return label;
        }
    }

    private JLabel styledLabel(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(TEXT_MUTED);
        l.setFont(new Font("SansSerif", Font.PLAIN, 12));
        return l;
    }

    private void styleField(JTextField field) {
        field.setBackground(INPUT_DARK);
        field.setForeground(TEXT_PRIMARY);
        field.setCaretColor(TEXT_PRIMARY);
        field.setFont(new Font("SansSerif", Font.PLAIN, 13));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0x4A, 0x4D, 0x55)),
                new EmptyBorder(5, 8, 5, 8)
        ));
    }

    private void styleButton(JButton button, Color bg) {
        button.setBackground(bg);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setFont(new Font("SansSerif", Font.BOLD, 12));
        button.setBorder(new EmptyBorder(6, 12, 6, 12));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ChatClientGUI().setVisible(true));
    }
}