import java.io.*;
import java.net.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
public class    CalculatorServer {
    public static void main(String[] args) {
        ServerSocket serverSocket = null;
        Socket clientSocket = null;

        try {
            // Create server socket listening on port 1900
            serverSocket = new ServerSocket(1900);
            System.out.println("Calculator Server started. Waiting for a client...");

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
                System.out.println("Received calculation: " + message);

                // Stop condition
                if (message.equalsIgnoreCase("END")) {
                    System.out.println("Client requested termination.");
                    break;
                }

                // Calculate the result
                String result = calculateResult(message);
                System.out.println("Sending result: " + result);
                
                // Send result back to client
                out.println(result);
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
            System.out.println("Calculator Server stopped.");
        }
    }

    private static String calculateResult(String expression) {
        try {
            // Parse the expression in format "number1 operation number2"
            String[] parts = expression.trim().split("\\s+");
            
            if (parts.length != 3) {
                return "ERROR: Invalid format. Use: number operation number";
            }

            double num1 = Double.parseDouble(parts[0]);
            String operation = parts[1];
            double num2 = Double.parseDouble(parts[2]);
            double result = 0;

            switch (operation) {
                case "+":
                    result = num1 + num2;
                    break;
                case "-":
                    result = num1 - num2;
                    break;
                case "*":
                    result = num1 * num2;
                    break;
                case "/":
                    if (num2 == 0) {
                        return "ERROR: Division by zero";
                    }
                    result = num1 / num2;
                    break;
                case "^":
                    result = Math.pow(num1, num2);
                    break;
                default:
                    return "ERROR: Unsupported operation. Use +, -, *, /, or ^";
            }

            // Format result to remove unnecessary decimal places
            if (result == (long) result) {
                return String.valueOf((long) result);
            } else {
                return String.valueOf(result);
            }

        } catch (NumberFormatException e) {
            return "ERROR: Invalid number format";
        } catch (Exception e) {
            return "ERROR: " + e.getMessage();
        }
    }
}
