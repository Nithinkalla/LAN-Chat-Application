import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

/**
 * Chat server with a small Swing UI.
 * - Start server on chosen port.
 * - Shows server IP, port, connected users and message log.
 * - Accepts clients which send their name as the first line after connecting.
 * - Broadcasts "name: message" to all connected clients.
 */
public class ChatServerGUI {
    private JFrame frame;
    private JTextArea logArea;
    private DefaultListModel<String> usersListModel;
    private JButton startBtn, stopBtn;
    private JTextField portField;
    private JLabel ipLabel;

    private ServerSocket serverSocket;
    private ExecutorService acceptPool;
    private final Set<ClientHandler> clients = ConcurrentHashMap.newKeySet();

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ChatServerGUI().buildAndShow());
    }

    private void buildAndShow() {
        frame = new JFrame("Chat Server");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(700, 500);
        frame.setLayout(new BorderLayout(8, 8));

        // Top panel: controls
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        top.add(new JLabel("Port:"));
        portField = new JTextField("12345", 6);
        top.add(portField);
        startBtn = new JButton("Start Server");
        stopBtn = new JButton("Stop Server");
        stopBtn.setEnabled(false);
        top.add(startBtn);
        top.add(stopBtn);
        ipLabel = new JLabel("Server IP: -");
        top.add(ipLabel);

        // Center: log area
        logArea = new JTextArea();
        logArea.setEditable(false);
        JScrollPane logScroll = new JScrollPane(logArea);

        // Right: users list
        usersListModel = new DefaultListModel<>();
        JList<String> usersList = new JList<>(usersListModel);
        usersList.setBorder(BorderFactory.createTitledBorder("Connected Users"));
        usersList.setPreferredSize(new Dimension(180, 0));
        JScrollPane usersScroll = new JScrollPane(usersList);

        frame.add(top, BorderLayout.NORTH);
        frame.add(logScroll, BorderLayout.CENTER);
        frame.add(usersScroll, BorderLayout.EAST);

        // Actions
        startBtn.addActionListener(e -> startServer());
        stopBtn.addActionListener(e -> stopServer());

        frame.setVisible(true);
        log("Ready. Enter port and click Start Server.");
    }

    private void startServer() {
        int port;
        try {
            port = Integer.parseInt(portField.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(frame, "Invalid port number");
            return;
        }

        try {
            serverSocket = new ServerSocket(port);
            acceptPool = Executors.newCachedThreadPool();
            acceptPool.submit(this::acceptLoop);
            startBtn.setEnabled(false);
            stopBtn.setEnabled(true);
            ipLabel.setText("Server IP: " + InetAddress.getLocalHost().getHostAddress() + "   Port: " + port);
            log("Server started on port " + port);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(frame, "Could not start server: " + ex.getMessage());
            log("Failed to start server: " + ex.getMessage());
        }
    }

    private void stopServer() {
        try {
            if (serverSocket != null && !serverSocket.isClosed())
                serverSocket.close();
            if (acceptPool != null)
                acceptPool.shutdownNow();
            // close all clients
            for (ClientHandler ch : clients)
                ch.close();
            clients.clear();
            SwingUtilities.invokeLater(() -> usersListModel.clear());
            startBtn.setEnabled(true);
            stopBtn.setEnabled(false);
            ipLabel.setText("Server IP: -");
            log("Server stopped.");
        } catch (IOException ex) {
            log("Error stopping server: " + ex.getMessage());
        }
    }

    private void acceptLoop() {
        try {
            while (!serverSocket.isClosed()) {
                Socket socket = serverSocket.accept();
                ClientHandler ch = new ClientHandler(socket);
                clients.add(ch);
                acceptPool.submit(ch);
            }
        } catch (IOException ex) {
            log("Accept loop ended: " + ex.getMessage());
        }
    }

    private void broadcast(String msg, ClientHandler exclude) {
        log("Broadcast: " + msg);
        for (ClientHandler ch : clients) {
            if (ch != exclude)
                ch.send(msg);
        }
    }

    private void addUserName(String name) {
        SwingUtilities.invokeLater(() -> usersListModel.addElement(name));
    }

    private void removeUserName(String name) {
        SwingUtilities.invokeLater(() -> usersListModel.removeElement(name));
    }

    private void log(String text) {
        SwingUtilities.invokeLater(() -> {
            logArea.append(text + "\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }

    // Client handler
    private class ClientHandler implements Runnable {
        private Socket socket;
        private PrintWriter out;
        private BufferedReader in;
        private String name;

        ClientHandler(Socket socket) {
            this.socket = socket;
        }

        public void run() {
            try (Socket s = socket) {
                in = new BufferedReader(new InputStreamReader(s.getInputStream()));
                out = new PrintWriter(s.getOutputStream(), true);

                // first line should be client's name
                name = in.readLine();
                if (name == null || name.trim().isEmpty()) {
                    close();
                    return;
                }
                name = name.trim();
                log(name + " connected from " + s.getRemoteSocketAddress());
                addUserName(name);
                broadcast("[System] " + name + " joined the chat.", this);

                // read lines and broadcast
                String line;
                while ((line = in.readLine()) != null) {
                    String msg = name + ": " + line;
                    broadcast(msg, this); // broadcast to others
                }
            } catch (IOException e) {
                log("Connection lost for " + name);
            } finally {
                close();
            }
        }

        void send(String msg) {
            if (out != null)
                out.println(msg);
        }

        void close() {
            try {
                if (socket != null && !socket.isClosed())
                    socket.close();
            } catch (IOException ignored) {
            }
            clients.remove(this);
            if (name != null) {
                removeUserName(name);
                broadcast("[System] " + name + " left the chat.", this);
            }
        }
    }
}
