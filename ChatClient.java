import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ChatClient {
    public static void main(String[] args) {
        String host = args.length > 0 ? args[0] : "127.0.0.1";
        int port = args.length > 1 ? Integer.parseInt(args[1]) : 5000;

        try (
            Socket socket = new Socket(host, port);
            BufferedReader serverIn = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter serverOut = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader userIn = new BufferedReader(new InputStreamReader(System.in))
        ) {
            Thread readerThread = new Thread(() -> {
                try {
                    String incoming;
                    while ((incoming = serverIn.readLine()) != null) {
                        System.out.println(incoming);
                    }
                } catch (IOException e) {
                    System.out.println("Disconnected from server.");
                }
            }, "ServerReader");
            readerThread.setDaemon(true);
            readerThread.start();

            String input;
            while ((input = userIn.readLine()) != null) {
                serverOut.println(input);
                if (input.trim().equalsIgnoreCase("/quit")) {
                    break;
                }
            }
        } catch (IOException e) {
            System.err.println("Unable to connect to " + host + ":" + port + " -> " + e.getMessage());
        }
    }
}
