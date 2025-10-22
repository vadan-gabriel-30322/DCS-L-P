# Network Calculator Application

This is a Java network calculator application that implements a client-server architecture using TCP/IP sockets, similar to the SimpleClient and SimpleServer examples.

## Features

- **CalculatorServer**: Handles mathematical calculations on the server side
- **CalculatorClient**: Provides a Swing GUI calculator interface
- **Network Communication**: Uses TCP/IP sockets for client-server communication
- **Mathematical Operations**: Supports +, -, *, /, and ^ (power) operations

## How to Run

### Prerequisites
- Java Development Kit (JDK) installed
- Java compiler (javac) and runtime (java) available in PATH

### Step 1: Compile the Code
```bash
# Navigate to the src directory
cd src

# Compile both classes
javac CalculatorServer.java CalculatorClient.java
```

### Step 2: Run the Application

**Terminal 1 - Start the Server:**
```bash
java CalculatorServer
```
You should see: "Calculator Server started. Waiting for a client..."

**Terminal 2 - Start the Client:**
```bash
java CalculatorClient
```
This will open the calculator GUI window.

### Step 3: Use the Calculator

1. The calculator GUI will appear with:
   - Number buttons (0-9)
   - Operation buttons (+, -, ×, ÷, ^)
   - Clear buttons (C, CE, ⌫)
   - Equals button (=)
   - Decimal point (.)

2. **How to calculate:**
   - Enter the first number
   - Click an operation button (+, -, ×, ÷, ^)
   - Enter the second number
   - Click the equals (=) button
   - The result will be calculated on the server and displayed

3. **Example calculations:**
   - 5 + 3 = 8
   - 10 - 4 = 6
   - 3 × 7 = 21
   - 15 ÷ 3 = 5
   - 2 ^ 3 = 8

## Architecture

### CalculatorServer
- Listens on port 1900 (same as SimpleServer)
- Receives mathematical expressions in format: "number1 operation number2"
- Parses and calculates the result
- Sends the result back to the client
- Handles errors (division by zero, invalid operations, etc.)

### CalculatorClient
- Creates a Swing GUI with calculator buttons
- Connects to the server using TCP/IP sockets
- Sends calculation requests to the server
- Displays results received from the server
- Handles connection status and errors

## Error Handling

- **Division by zero**: Returns "ERROR: Division by zero"
- **Invalid operations**: Returns "ERROR: Unsupported operation"
- **Invalid number format**: Returns "ERROR: Invalid number format"
- **Connection issues**: Shows error dialog if server is not available

## GUI Features

- **Modern Calculator Interface**: Clean, button-based layout
- **Color-coded Buttons**: 
  - Numbers: Light gray
  - Operations: Orange
  - Equals: Blue
  - Clear functions: Dark gray
- **Status Indicator**: Shows connection status at the bottom
- **Error Dialogs**: User-friendly error messages
- **Keyboard Support**: Standard calculator behavior

## Network Protocol

The client and server communicate using a simple text-based protocol:
- Client sends: "number1 operation number2" (e.g., "5 + 3")
- Server responds: "result" (e.g., "8") or "ERROR: message"
- Connection ends when client sends "END"

This follows the same pattern as the SimpleClient and SimpleServer examples but with mathematical calculation functionality.
