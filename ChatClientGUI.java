import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;

/**
 * Chat client with Swing UI.
 * - Ask for server IP, port and username (in fields on top).
 * - Connect / Disconnect.
 * - Sends name first after connecting.
 * - Messages shown with sender names. "Me: ..." appears locally for your
 * messages.
 */
public class ChatClientGUI {
    private JFrame frame;
    private JTextArea chatArea;
    private JTextField messageField;
    private JTextField ipField, portField, nameField;
    private JButton connectBtn, disconnectBtn, sendBtn;

    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private Thread readerThread;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ChatClientGUI().buildUI());
    }

    private void buildUI() {
        frame = new JFrame("LAN Chat Client");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(650, 520);
        frame.setLayout(new BorderLayout(8, 8));

        // Top panel: server details + name
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        ipField = new JTextField("Enter server IP", 12);
        portField = new JTextField("12345", 6);
        nameField = new JTextField("YourName", 10);
        connectBtn = new JButton("Connect");
        disconnectBtn = new JButton("Disconnect");
        disconnectBtn.setEnabled(false);
        top.add(new JLabel("Server IP:"));
        top.add(ipField);
        top.add(new JLabel("Port:"));
        top.add(portField);
        top.add(new JLabel("Name:"));
        top.add(nameField);
        top.add(connectBtn);
        top.add(disconnectBtn);

        // Center: chat area
        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setLineWrap(true);
        chatArea.setFont(new Font("SansSerif", Font.PLAIN, 14));
        JScrollPane chatScroll = new JScrollPane(chatArea);
        chatScroll.setBorder(new EmptyBorder(8, 8, 8, 8));

        // Bottom: message field and send button
        JPanel bottom = new JPanel(new BorderLayout(6, 6));
        messageField = new JTextField();
        sendBtn = new JButton("Send");
        sendBtn.setEnabled(false);
        bottom.add(messageField, BorderLayout.CENTER);
        bottom.add(sendBtn, BorderLayout.EAST);

        frame.add(top, BorderLayout.NORTH);
        frame.add(chatScroll, BorderLayout.CENTER);
        frame.add(bottom, BorderLayout.SOUTH);

        // Actions
        connectBtn.addActionListener(e -> connect());
        disconnectBtn.addActionListener(e -> disconnect());
        sendBtn.addActionListener(e -> sendMessage());
        messageField.addActionListener(e -> sendMessage());

        frame.setVisible(true);
    }

    private void connect() {
        String ip = ipField.getText().trim();
        int port;
        try {
            port = Integer.parseInt(portField.getText().trim());
        } catch (NumberFormatException ex) {
            showError("Invalid port");
            return;
        }

        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            showError("Enter your name");
            return;
        }

        try {
            socket = new Socket(ip, port);
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            // Send name first
            out.println(name);

            chatArea.append("[System] Connected to " + ip + ":" + port + "\n");
            setConnectedState(true);

            // reader thread
            readerThread = new Thread(() -> {
                try {
                    String line;
                    while ((line = in.readLine()) != null) {
                        final String msg = line;
                        SwingUtilities.invokeLater(() -> chatArea.append(msg + "\n"));
                    }
                } catch (IOException e) {
                    SwingUtilities.invokeLater(() -> chatArea.append("[System] Connection lost\n"));
                } finally {
                    SwingUtilities.invokeLater(() -> setConnectedState(false));
                    cleanup();
                }
            });
            readerThread.start();

        } catch (IOException e) {
            showError("Could not connect: " + e.getMessage());
            cleanup();
        }
    }

    private void disconnect() {
        if (out != null) {
            out.println("/quit"); // optional
        }
        cleanup();
        chatArea.append("[System] Disconnected\n");
        setConnectedState(false);
    }

    private void sendMessage() {
        if (out == null)
            return;
        String text = messageField.getText().trim();
        if (text.isEmpty())
            return;
        out.println(text);
        chatArea.append("Me: " + text + "\n");
        messageField.setText("");
    }

    private void setConnectedState(boolean connected) {
        connectBtn.setEnabled(!connected);
        disconnectBtn.setEnabled(connected);
        sendBtn.setEnabled(connected);
        messageField.setEnabled(connected);
        ipField.setEnabled(!connected);
        portField.setEnabled(!connected);
        nameField.setEnabled(!connected);
    }

    private void cleanup() {
        try {
            if (socket != null && !socket.isClosed())
                socket.close();
        } catch (IOException ignored) {
        }
        try {
            if (in != null)
                in.close();
        } catch (IOException ignored) {
        }
        try {
            if (out != null)
                out.close();
        } catch (Exception ignored) {
        }
        socket = null;
        in = null;
        out = null;
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(frame, msg);
    }
}
