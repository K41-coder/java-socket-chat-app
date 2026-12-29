# Java Socket Programming – Real-Time Chat Application

A multithreaded TCP/IP client-server chat application built in Java.

## Features
- Server using `ServerSocket` accepting multiple simultaneous clients
- Multithreaded client handling (`Runnable` + `Thread` per connection)
- Client using `Socket` with a dedicated reader thread for real-time incoming messages
- Join/leave system notifications with online user count
- Safe handling of unexpected client disconnections (`SocketException` / cleanup)

## Compile & Run

1. **Compile both files:**
   ```bash
   javac ChatServer.java ChatClient.java
   ```

2. **Start the server:**
   ```bash
   java ChatServer 5000
   ```

3. **Connect clients (open 5+ terminals):**
   ```bash
   java ChatClient 127.0.0.1 5000
   ```
   *(On other machines in the same LAN, replace `127.0.0.1` with the server's local IP address.)*

4. **Commands:**
   - Type any message and press Enter to broadcast
   - Type `/quit` to leave cleanly
   - Press `Ctrl+C` in a client terminal to test unexpected disconnection handling
