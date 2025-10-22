import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.*;
import java.net.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
public class CalculatorClient extends JFrame {
    private JTextField display;
    private String currentInput = "";
    private String operation = "";
    private double firstNumber = 0;
    private boolean operationPressed = false;
    private boolean calculationComplete = false;
    
    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;

    public CalculatorClient() {
        initializeGUI();
        connectToServer();
    }

    private void initializeGUI() {
        setTitle("Network Calculator Client");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        setResizable(false);

        // Display field
        display = new JTextField("0");
        display.setHorizontalAlignment(JTextField.RIGHT);
        display.setFont(new Font("Arial", Font.BOLD, 24));
        display.setEditable(false);
        display.setBackground(Color.WHITE);
        add(display, BorderLayout.NORTH);

        // Button panel
        JPanel buttonPanel = new JPanel(new GridLayout(5, 4, 5, 5));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Button labels
        String[] buttonLabels = {
            "C", "CE", "⌫", "÷",
            "7", "8", "9", "×",
            "4", "5", "6", "-",
            "1", "2", "3", "+",
            "0", ".", "=", "^"
        };

        // Create and add buttons
        for (String label : buttonLabels) {
            JButton button = createButton(label);
            buttonPanel.add(button);
        }

        add(buttonPanel, BorderLayout.CENTER);

        // Status panel
        JPanel statusPanel = new JPanel(new FlowLayout());
        JLabel statusLabel = new JLabel("Status: Disconnected");
        statusPanel.add(statusLabel);
        add(statusPanel, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);
    }

    private JButton createButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 18));
        button.setPreferredSize(new Dimension(80, 60));
        
        // Color coding
        if (text.matches("[0-9.]")) {
            button.setBackground(new Color(240, 240, 240));
        } else if (text.equals("=")) {
            button.setBackground(new Color(0, 120, 215));
            button.setForeground(Color.WHITE);
        } else if (text.matches("[+\\-×÷^]")) {
            button.setBackground(new Color(255, 159, 10));
            button.setForeground(Color.WHITE);
        } else {
            button.setBackground(new Color(200, 200, 200));
        }

        button.addActionListener(new ButtonClickListener());
        return button;
    }

    private class ButtonClickListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String command = e.getActionCommand();
            
            switch (command) {
                case "C":
                    clearAll();
                    break;
                case "CE":
                    clearEntry();
                    break;
                case "⌫":
                    backspace();
                    break;
                case "=":
                    calculate();
                    break;
                case ".":
                    addDecimalPoint();
                    break;
                default:
                    if (command.matches("[0-9]")) {
                        addNumber(command);
                    } else if (command.matches("[+\\-×÷^]")) {
                        setOperation(command);
                    }
                    break;
            }
        }
    }

    private void addNumber(String number) {
        if (calculationComplete) {
            clearAll();
        }
        
        if (operationPressed) {
            currentInput = "";
            operationPressed = false;
        }
        
        if (currentInput.equals("0")) {
            currentInput = number;
        } else {
            currentInput += number;
        }
        
        display.setText(currentInput);
    }

    private void addDecimalPoint() {
        if (calculationComplete) {
            clearAll();
        }
        
        if (operationPressed) {
            currentInput = "0";
            operationPressed = false;
        }
        
        if (!currentInput.contains(".")) {
            if (currentInput.isEmpty()) {
                currentInput = "0.";
            } else {
                currentInput += ".";
            }
            display.setText(currentInput);
        }
    }

    private void setOperation(String op) {
        if (!currentInput.isEmpty() && !operationPressed) {
            if (!operation.isEmpty()) {
                calculate();
            } else {
                firstNumber = Double.parseDouble(currentInput);
            }
        }
        
        operation = op;
        operationPressed = true;
        calculationComplete = false;
    }

    private void calculate() {
        if (operation.isEmpty() || currentInput.isEmpty()) {
            return;
        }

        try {
            double secondNumber = Double.parseDouble(currentInput);
            String expression = firstNumber + " " + operation + " " + secondNumber;
            
            // Convert display symbols to server symbols
            expression = expression.replace("×", "*").replace("÷", "/");
            
            System.out.println("Sending calculation: " + expression);
            
            // Send to server
            if (out != null) {
                out.println(expression);
                
                // Read result from server
                if (in != null) {
                    String result = in.readLine();
                    System.out.println("Received result: " + result);
                    
                    if (result.startsWith("ERROR:")) {
                        display.setText("Error");
                        JOptionPane.showMessageDialog(this, result, "Calculation Error", JOptionPane.ERROR_MESSAGE);
                    } else {
                        display.setText(result);
                        firstNumber = Double.parseDouble(result);
                    }
                }
            } else {
                display.setText("No connection");
            }
            
        } catch (Exception ex) {
            display.setText("Error");
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
        
        operation = "";
        operationPressed = true;
        calculationComplete = true;
    }

    private void clearAll() {
        currentInput = "";
        operation = "";
        firstNumber = 0;
        operationPressed = false;
        calculationComplete = false;
        display.setText("0");
    }

    private void clearEntry() {
        currentInput = "";
        display.setText("0");
    }

    private void backspace() {
        if (!currentInput.isEmpty()) {
            currentInput = currentInput.substring(0, currentInput.length() - 1);
            if (currentInput.isEmpty()) {
                display.setText("0");
            } else {
                display.setText(currentInput);
            }
        }
    }

    private void connectToServer() {
        try {
            InetAddress address = InetAddress.getByName("localhost");
            socket = new Socket(address, 1900);
            
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(new BufferedWriter(new OutputStreamWriter(socket.getOutputStream())), true);
            
            System.out.println("Connected to Calculator Server");
            
            // Update status
            JPanel statusPanel = (JPanel) getContentPane().getComponent(2);
            JLabel statusLabel = (JLabel) statusPanel.getComponent(0);
            statusLabel.setText("Status: Connected to Server");
            statusLabel.setForeground(Color.GREEN);
            
        } catch (Exception e) {
            System.err.println("Failed to connect to server: " + e.getMessage());
            JOptionPane.showMessageDialog(this, 
                "Failed to connect to server.\nPlease make sure the Calculator Server is running.", 
                "Connection Error", 
                JOptionPane.ERROR_MESSAGE);
            
            // Update status
            JPanel statusPanel = (JPanel) getContentPane().getComponent(2);
            JLabel statusLabel = (JLabel) statusPanel.getComponent(0);
            statusLabel.setText("Status: Connection Failed");
            statusLabel.setForeground(Color.RED);
        }
    }

    @Override
    protected void processWindowEvent(java.awt.event.WindowEvent e) {
        if (e.getID() == java.awt.event.WindowEvent.WINDOW_CLOSING) {
            try {
                if (out != null) {
                    out.println("END");
                }
                if (socket != null) {
                    socket.close();
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
        super.processWindowEvent(e);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new CalculatorClient().setVisible(true);
        });
    }
}
