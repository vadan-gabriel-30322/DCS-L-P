import java.io.*;
import java.net.*;

public class SimpleServer {
    public static void main(String[] args) {
        ServerSocket serverSocket = null;
        Socket clientSocket = null;

        try {
            // Create server socket listening on port 1900
            serverSocket = new ServerSocket(1900);
            System.out.println("Server started. Waiting for a client...");

            // Wait (block) until a client connects
            clientSocket = serverSocket.accept();
            System.out.println("Client connected: " + clientSocket.getInetAddress());

            // Set up input and output streams
            BufferedReader in = new BufferedReader(
                    new InputStreamReader(clientSocket.getInputStream())
            );
            PrintWriter out = new PrintWriter(
                    new BufferedWriter(
                            new OutputStreamWriter(clientSocket.getOutputStream())
                    ), true
            );

            String message;
            while ((message = in.readLine()) != null) {
                System.out.println("Received: " + message);

                // Stop condition
                if (message.equalsIgnoreCase("END")) {
                    System.out.println("Client requested termination.");
                    break;
                }

                // Send response to client
                out.println("Server received -> " + message);
            }

        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                if (clientSocket != null) clientSocket.close();
                if (serverSocket != null) serverSocket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
            System.out.println("Server stopped.");
        }
    }
}
