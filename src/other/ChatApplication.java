package other;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;
import java.util.*;
import java.util.List;
import javax.swing.filechooser.FileNameExtensionFilter;

public class ChatApplication {
    // Server classa
    static class Server {
        private ServerSocket serverSocket;
        private List<ClientHandler> clients = new ArrayList<>();
        private Set<String> clientNames = new HashSet<>();

        public Server(int port) {
            try {
                serverSocket = new ServerSocket(port);
                System.out.println("Server started on port " + port);

                while (true) {
                    Socket clientSocket = serverSocket.accept();
                    System.out.println("New client connected: " + clientSocket);

                    ClientHandler clientHandler = new ClientHandler(clientSocket);
                    new Thread(clientHandler).start();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        private class ClientHandler implements Runnable {
            private Socket socket;
            private DataOutputStream out;
            private DataInputStream in;
            private String clientName;

            public ClientHandler(Socket socket) {
                this.socket = socket;
                try {
                    out = new DataOutputStream(socket.getOutputStream());
                    in = new DataInputStream(socket.getInputStream());
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void run() {
                try {
                    // Get client name
                    clientName = in.readUTF();
                    synchronized (clientNames) {
                        if (clientNames.contains(clientName)) {
                            out.writeUTF("error");
                            out.writeUTF("Name already taken. Please reconnect with a different name.");
                            out.flush();
                            socket.close();
                            return;
                        }
                        clientNames.add(clientName);
                    }
                    clients.add(this);
                    broadcast("message", clientName + " has joined the chat!");

                    while (true) {
                        String type = in.readUTF();
                        if (type.equals("message")) {
                            String message = in.readUTF();
                            if (message.equals("exit")) {
                                break;
                            }
                            broadcast("message", clientName + ": " + message);
                        } else if (type.equals("file")) {
                            String fileName = in.readUTF();
                            long fileSize = in.readLong();
                            broadcastFile(clientName, fileName, fileSize, in);
                        }
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                } finally {
                    try {
                        synchronized (clientNames) {
                            clientNames.remove(clientName);
                        }
                        clients.remove(this);
                        broadcast("message", clientName + " has left the chat!");
                        socket.close();
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            }

            private void broadcast(String type, String message) {
                synchronized (clients) {
                    for (ClientHandler client : clients) {
                        try {
                            client.out.writeUTF(type);
                            client.out.writeUTF(message);
                            client.out.flush();
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                    }
                }
            }

            private void broadcastFile(String sender, String fileName, long fileSize, DataInputStream in) {
                synchronized (clients) {
                    for (ClientHandler client : clients) {
                        try {
                            client.out.writeUTF("file");
                            client.out.writeUTF(sender + " sent file: " + fileName);
                            client.out.writeLong(fileSize);
                            byte[] buffer = new byte[4096];
                            long bytesRead = 0;
                            while (bytesRead < fileSize) {
                                int read = in.read(buffer);
                                client.out.write(buffer, 0, read);
                                bytesRead += read;
                            }
                            client.out.flush();
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                    }
                }
            }
        }
    }

    // Client class with enhanced Swing GUI
    public static class Client {
        private Socket socket;
        private DataOutputStream out;
        private DataInputStream in;
        private String name;
        private JFrame frame;
        private JTextArea chatArea;
        private JTextField messageField;
        private JButton sendButton;
        private JButton fileButton;

        public Client(String host, int port, String name) {
            this.name = name;
            try {
                socket = new Socket(host, port);
                out = new DataOutputStream(socket.getOutputStream());
                in = new DataInputStream(socket.getInputStream());

                // Send client name to server
                out.writeUTF(name);
                out.flush();

                // Check for server response
                String response = in.readUTF();
                if (response.equals("error")) {
                    String errorMessage = in.readUTF();
                    JOptionPane.showMessageDialog(null, errorMessage, "Error", JOptionPane.ERROR_MESSAGE);
                    socket.close();
                    return;
                }

                // Initialize GUI
                initGUI();

                // Start a thread to receive messages and files
                new Thread(this::receiveMessages).start();
            } catch (IOException e) {
                JOptionPane.showMessageDialog(null, "Failed to connect to server: " + e.getMessage(), "Connection Error", JOptionPane.ERROR_MESSAGE);
            }
        }

        private void initGUI() {
            // Set Nimbus Look and Feel
            try {
                for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                    if ("Nimbus".equals(info.getName())) {
                        UIManager.setLookAndFeel(info.getClassName());
                        break;
                    }
                }
            } catch (Exception e) {
                try {
                    UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }

            frame = new JFrame("Chat Client - " + name);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(450, 350);
            frame.setMinimumSize(new Dimension(400, 300));
            frame.setLayout(new BorderLayout(10, 10));
            frame.getContentPane().setBackground(new Color(240, 240, 240));
            frame.setLocationRelativeTo(null);

            // Chat area
            chatArea = new JTextArea();
            chatArea.setEditable(false);
            chatArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            chatArea.setLineWrap(true);
            chatArea.setWrapStyleWord(true);
            chatArea.setBackground(new Color(255, 255, 255));
            chatArea.setBorder(new LineBorder(new Color(200, 200, 200), 1, true));
            JScrollPane scrollPane = new JScrollPane(chatArea);
            scrollPane.setBorder(new EmptyBorder(10, 10, 10, 10));
            frame.add(scrollPane, BorderLayout.CENTER);

            // Bottom panel
            JPanel bottomPanel = new JPanel(new BorderLayout(5, 5));
            bottomPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
            bottomPanel.setBackground(new Color(240, 240, 240));

            // Message field
            messageField = new JTextField();
            messageField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            messageField.setBorder(new LineBorder(new Color(200, 200, 200), 1, true));
            bottomPanel.add(messageField, BorderLayout.CENTER);

            // Buttons panel
            JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 5, 0));
            buttonPanel.setBackground(new Color(240, 240, 240));

            // Send button
            sendButton = new JButton("Send");
            sendButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
            sendButton.setBackground(new Color(0, 123, 255));
            sendButton.setForeground(Color.WHITE);
            sendButton.setFocusPainted(false);
            sendButton.setBorder(new LineBorder(new Color(0, 105, 217), 1, true));
            sendButton.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    sendButton.setBackground(new Color(0, 105, 217));
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    sendButton.setBackground(new Color(0, 123, 255));
                }
            });
            buttonPanel.add(sendButton);

            // File button
            fileButton = new JButton("Send File");
            fileButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
            fileButton.setBackground(new Color(108, 117, 125));
            fileButton.setForeground(Color.WHITE);
            fileButton.setFocusPainted(false);
            fileButton.setBorder(new LineBorder(new Color(90, 98, 105), 1, true));
            fileButton.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    fileButton.setBackground(new Color(90, 98, 105));
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    fileButton.setBackground(new Color(108, 117, 125));
                }
            });
            buttonPanel.add(fileButton);

            bottomPanel.add(buttonPanel, BorderLayout.EAST);
            frame.add(bottomPanel, BorderLayout.SOUTH);

            // Action listeners
            sendButton.addActionListener(e -> sendMessage());
            messageField.addActionListener(e -> sendMessage());
            fileButton.addActionListener(e -> sendFile());

            frame.setVisible(true);
        }

        private void sendMessage() {
            String message = messageField.getText().trim();
            if (!message.isEmpty()) {
                try {
                    out.writeUTF("message");
                    out.writeUTF(message);
                    out.flush();
                    messageField.setText("");
                    if (message.equals("exit")) {
                        socket.close();
                        frame.dispose();
                    }
                } catch (IOException e) {
                    chatArea.append("Error sending message: " + e.getMessage() + "\n");
                }
            }
        }

        private void sendFile() {
            JFileChooser fileChooser = new JFileChooser();
            FileNameExtensionFilter filter = new FileNameExtensionFilter("All files", "*.*");
            fileChooser.setFileFilter(filter);
            int result = fileChooser.showOpenDialog(frame);
            if (result == JFileChooser.APPROVE_OPTION) {
                File file = fileChooser.getSelectedFile();
                try {
                    out.writeUTF("file");
                    out.writeUTF(file.getName());
                    out.writeLong(file.length());
                    FileInputStream fis = new FileInputStream(file);
                    byte[] buffer = new byte[4096];
                    int bytesRead;
                    while ((bytesRead = fis.read(buffer)) != -1) {
                        out.write(buffer, 0, bytesRead);
                    }
                    fis.close();
                    out.flush();
                    chatArea.append("You sent file: " + file.getName() + "\n");
                } catch (IOException e) {
                    chatArea.append("Error sending file: " + e.getMessage() + "\n");
                }
            }
        }

        private void receiveMessages() {
            try {
                while (true) {
                    String type = in.readUTF();
                    if (type.equals("message")) {
                        String message = in.readUTF();
                        SwingUtilities.invokeLater(() -> chatArea.append(message + "\n"));
                    } else if (type.equals("file")) {
                        String fileInfo = in.readUTF();
                        long fileSize = in.readLong();
                        SwingUtilities.invokeLater(() -> chatArea.append(fileInfo + "\n"));
                        // Skip file content (not saving to disk in this example)
                        byte[] buffer = new byte[4096];
                        long bytesRead = 0;
                        while (bytesRead < fileSize) {
                            int read = in.read(buffer);
                            bytesRead += read;
                        }
                    }
                }
            } catch (IOException e) {
                SwingUtilities.invokeLater(() -> chatArea.append("Connection lost: " + e.getMessage() + "\n"));
            }
        }
    }

    public static void main(String[] args) {
        // Start server in a separate thread
        new Thread(() -> new Server(5001)).start();

        // Wait a moment to ensure server is up
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        // Start two clients with user-input names
        String name1 = JOptionPane.showInputDialog(null, "Enter name for Client 1:", "Client Name", JOptionPane.PLAIN_MESSAGE);
        if (name1 != null && !name1.trim().isEmpty()) {
            new Thread(() -> new Client("localhost", 5001, name1.trim())).start();
        }

        String name2 = JOptionPane.showInputDialog(null, "Enter name for Client 2:", "Client Name", JOptionPane.PLAIN_MESSAGE);
        if (name2 != null && !name2.trim().isEmpty()) {
            new Thread(() -> new Client("localhost", 5001, name2.trim())).start();
        }
    }
}