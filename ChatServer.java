import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class ChatServer {
    private static final int DEFAULT_PORT = 5000;
    private static final Set<ClientHandler> clients = ConcurrentHashMap.newKeySet();

    public static void main(String[] args) {
        int port = DEFAULT_PORT;
        if (args.length > 0) {
            port = Integer.parseInt(args[0]);
        }

        System.out.println("Starting ChatServer on port " + port + "...");

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            while (true) {
                Socket clientSocket = serverSocket.accept();
                ClientHandler handler = new ClientHandler(clientSocket);
                clients.add(handler);
                new Thread(handler, "ClientHandler-" + clientSocket.getPort()).start();
            }
        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
        }
    }

    static void broadcast(String message, ClientHandler sender) {
        for (ClientHandler client : clients) {
            if (client != sender) {
                client.sendMessage(message);
            }
        }
    }

    static void broadcastSystem(String message) {
        System.out.println("[SYSTEM] " + message);
        for (ClientHandler client : clients) {
            client.sendMessage("[SERVER] " + message);
        }
    }

    static void removeClient(ClientHandler client) {
        clients.remove(client);
    }

    private static class ClientHandler implements Runnable {
        private final Socket socket;
        private PrintWriter out;
        private String username = "Anonymous";
        private boolean announcedJoin = false;

        ClientHandler(Socket socket) {
            this.socket = socket;
        }

        void sendMessage(String message) {
            if (out != null) {
                out.println(message);
            }
        }

        @Override
        public void run() {
            try (
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                PrintWriter writer = new PrintWriter(socket.getOutputStream(), true)
            ) {
                this.out = writer;

                out.println("Enter your username:");
                String requestedName = in.readLine();
                if (requestedName != null && !requestedName.isBlank()) {
                    username = requestedName.trim();
                }

                announcedJoin = true;
                broadcastSystem(username + " joined the chat. (Online: " + clients.size() + ")");

                String line;
                while ((line = in.readLine()) != null) {
                    String trimmed = line.trim();
                    if (trimmed.isEmpty()) {
                        continue;
                    }
                    if (trimmed.equalsIgnoreCase("/quit")) {
                        break;
                    }
                    String formatted = "[" + username + "]: " + trimmed;
                    System.out.println(formatted);
                    broadcast(formatted, this);
                }
            } catch (SocketException e) {
                System.out.println("Connection reset for " + username + ": " + e.getMessage());
            } catch (IOException e) {
                System.out.println("I/O error with " + username + ": " + e.getMessage());
            } finally {
                cleanup();
            }
        }

        private void cleanup() {
            removeClient(this);
            try {
                socket.close();
            } catch (IOException ignored) {
            }
            if (announcedJoin) {
                broadcastSystem(username + " left the chat. (Online: " + clients.size() + ")");
            }
        }
    }
}
