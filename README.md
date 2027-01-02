# Java Socket Programming – Real-Time Chat Application

A real-time, multi-client chat application built with **Java Socket Programming, TCP/IP networking, and Multithreading**. This project demonstrates how multiple clients can communicate through a centralized server, exchange messages in real time, and handle simultaneous connections using Java's networking and concurrency features.

---

## 📌 Table of Contents

1. [Project Overview](#-project-overview)
2. [Project Objectives](#-project-objectives)
3. [Features](#-features)
4. [Technologies Used](#-technologies-used)
5. [System Architecture](#-system-architecture)
6. [How the Application Works](#-how-the-application-works)
7. [Project Structure](#-project-structure)
8. [Prerequisites](#-prerequisites)
9. [Installation and Setup](#-installation-and-setup)
10. [Running the Application](#-running-the-application)
11. [Communication Protocol](#-communication-protocol)
12. [Multithreading Implementation](#-multithreading-implementation)
13. [Example Usage](#-example-usage)
14. [Error Handling](#-error-handling)
15. [Testing](#-testing)
16. [Current Limitations](#-current-limitations)
17. [Future Improvements](#-future-improvements)
18. [Learning Outcomes](#-learning-outcomes)
19. [Contributing](#-contributing)
20. [Author](#-author)

---

## 🚀 Project Overview

The Java Socket Programming Chat Application is a client-server-based messaging system that allows multiple users to connect to a central server and exchange text messages in real time.

The application uses **TCP (Transmission Control Protocol)** to establish reliable communication between the server and connected clients.

Unlike applications that rely on repeated requests to exchange information, this project maintains persistent socket connections. Once a client connects to the server, it can continuously send and receive messages until the connection is closed.

The server listens for incoming connections and creates a separate thread to handle each connected client. When a client sends a message, the server receives it and broadcasts it to the other connected clients.

This project provides a practical demonstration of:

- Java network programming.
- Client-server architecture.
- TCP socket communication.
- Multithreaded application development.
- Concurrent client management.
- Real-time message broadcasting.
- Connection management and resource cleanup.

## 🎯 Project Objectives

The main objectives of this project are:

- Understand how client-server communication works.
- Implement TCP communication using Java sockets.
- Develop a server capable of accepting multiple client connections.
- Use multithreading to handle multiple clients simultaneously.
- Implement real-time message broadcasting.
- Manage client connections and disconnections.
- Handle network-related exceptions.
- Understand the importance of concurrent programming in network applications.

## ✨ Features

### 1. Multiple Client Connections

The server can accept connections from multiple clients simultaneously.

Each client establishes an independent TCP socket connection with the server.

### 2. Real-Time Message Broadcasting

Messages sent by a client are received by the server and forwarded to the other connected clients.

The sender's own connection is excluded from the broadcast.

### 3. Multithreaded Server

The server creates a separate `ClientHandler` thread for every incoming client connection.

This allows the server to continue accepting new clients while existing clients communicate.

### 4. Username Identification

When a client connects, the server requests a username.

Messages are displayed with the sender's username so participants can identify who sent each message.

### 5. Join Notifications

When a client successfully completes the username entry process, the server broadcasts a notification informing other connected clients that a new user has joined.

The notification also includes the current online connection count.

### 6. Leave Notifications

When a client disconnects, the server removes its handler from the active client collection and broadcasts a notification.

### 7. Graceful Disconnection

Clients can type `/quit` to leave the chat.

The server detects the command and performs connection cleanup.

### 8. Unexpected Disconnection Handling

The server handles socket-related exceptions when a client unexpectedly loses its connection.

The corresponding client handler is removed, and the server continues running.

---

## 🛠️ Technologies Used

| Technology | Purpose |
|---|---|
| Java | Main programming language |
| TCP/IP | Reliable network communication |
| `java.net.Socket` | Client-side connection |
| `java.net.ServerSocket` | Server-side connection listener |
| `java.io.BufferedReader` | Reading incoming messages |
| `java.io.PrintWriter` | Sending messages |
| Java Threads | Concurrent client handling |
| `Runnable` | Client handler execution |
| `ConcurrentHashMap` | Thread-safe client collection |
| Git & GitHub | Version control and project hosting |

No external libraries or frameworks are required.

---

## 🏗️ System Architecture

The application follows a centralized client-server architecture.

All clients connect to a single server. Clients do not communicate directly with each other. Instead, the server receives messages and distributes them to the other connected clients.

### Architecture Diagram

```text
             CLIENT-SERVER ARCHITECTURE

       +-------------+       +-------------+
       |   Client 1  |       |   Client 2  |
       |   Abebe   |         |   Belay      |
       +------+------+       +------+------+
              |                     |
              |                     |
              +----------+----------+
                         |
                    TCP Socket
                         |
                         v
               +-------------------+
               |    ChatServer     |
               |                   |
               |   ServerSocket    |
               |    Port: 5000     |
               +---------+---------+
                         |
              Accept Incoming Clients
                         |
              +----------+----------+
              |                     |
              v                     v
       +-------------+       +-------------+
       | Client      |       | Client      |
       | Handler 1   |       | Handler 2   |
       | Thread      |       | Thread      |
       +------+------+       +------+------+
              |                     |
              +----------+----------+
                         |
                         v
              +--------------------+
              | Active Client Set  |
              | ConcurrentHashMap |
              +--------------------+
                         |
                         v
               Message Broadcasting
                         |
                +--------+--------+
                |                 |
                v                 v
             Client 1          Client 2
```

### Architecture Components

**1. ChatServer**

The main server component is responsible for:

- Creating a `ServerSocket`.
- Listening for incoming connections.
- Accepting client connections.
- Creating client handler objects.
- Starting a new thread for each client.
- Managing the collection of connected clients.
- Broadcasting messages and system notifications.

**2. ClientHandler**

The `ClientHandler` is an inner class implementing the `Runnable` interface.

Each instance handles an individual client connection.

Its responsibilities include:

- Reading messages from the connected client.
- Receiving the client's username.
- Formatting messages.
- Forwarding messages to the server's broadcasting method.
- Detecting `/quit`.
- Handling connection errors.
- Cleaning up disconnected clients.

**3. ChatClient**

The client application connects to the server using a TCP socket.

It is responsible for:

- Establishing the server connection.
- Sending user messages.
- Receiving messages from the server.
- Displaying incoming messages.
- Sending the disconnection command.

---

## 🔄 How the Application Works

The application follows a continuous communication process.

### Step 1: Server Initialization

The server starts by creating a `ServerSocket` on the specified port.

By default, the application uses port `5000`.

```java
ServerSocket serverSocket = new ServerSocket(port);
```

The server then waits for incoming client connections.

### Step 2: Client Connection

When a client starts, it creates a socket connection using the server's IP address and port.

```java
Socket socket = new Socket(host, port);
```

For local testing, the host is `127.0.0.1`.

### Step 3: Accepting Connections

The server continuously executes:

```java
Socket clientSocket = serverSocket.accept();
```

The `accept()` method blocks until a new client connects.

Once a connection is established, the server creates a new `ClientHandler` and starts its thread.

### Step 4: Username Registration

The server sends a username prompt to the newly connected client.

The client enters a username, which is then used to identify its messages.

### Step 5: Sending Messages

The client reads messages entered through the terminal and sends them to the server using `PrintWriter`.

```java
serverOut.println(input);
```

### Step 6: Broadcasting Messages

The server receives the message and formats it with the sender's username.

For example:

```text
[Abebe]: Hello everyone!
```

The server then forwards the formatted message to all other connected clients.

### Step 7: Receiving Messages

Each client has a dedicated reader thread that continuously listens for incoming messages from the server.

This allows messages to appear even while the user is typing.

### Step 8: Disconnecting

When a user enters `/quit`, the client sends the command to the server and exits its input loop.

The server detects the command, removes the client handler, closes the socket, and notifies the remaining clients.

---

## 📁 Project Structure

```text
java-socket-chat-app/
│
├── ChatServer.java
│
├── ChatClient.java
│
├── README.md
│
└── .gitignore
```

### File Descriptions

| File | Description |
|---|---|
| `ChatServer.java` | Main server implementation. Accepts connections and manages client communication. |
| `ChatClient.java` | Client implementation. Connects to the server and sends/receives messages. |
| `README.md` | Project documentation. |
| `.gitignore` | Excludes unnecessary files from Git tracking. |

---

## 💻 Prerequisites

Before running the project, make sure you have:

- Java Development Kit (JDK) installed.
- Java compiler (`javac`) available.
- Java Runtime Environment available.
- A terminal or command prompt.
- Git installed (optional, for cloning the repository).

### Verify Java Installation

Open your terminal and execute:

```bash
java -version
```

Check the Java compiler:

```bash
javac -version
```

The project uses standard Java APIs and does not require external dependencies.

---

## 📥 Installation and Setup

### 1. Clone the Repository

```bash
git clone https://github.com/K41-coder/java-socket-chat-app.git
```

### 2. Navigate to the Project Directory

```bash
cd java-socket-chat-app
```

### 3. Verify Project Files

Make sure the following files are present:

```text
ChatServer.java
ChatClient.java
README.md
```

---

## ▶️ Running the Application

The application requires the server to start before clients connect.

### Step 1: Compile the Source Files

From the project root directory, execute:

```bash
javac ChatServer.java ChatClient.java
```

This compiles both Java source files and generates their corresponding `.class` files.

### Step 2: Start the Server

Open your first terminal and execute:

```bash
java ChatServer
```

The default server port is `5000`.

You can also specify a different port:

```bash
java ChatServer 6000
```

### Step 3: Start the First Client

Open another terminal:

```bash
java ChatClient
```

By default, the client connects to:

```text
Host: 127.0.0.1
Port: 5000
```

### Step 4: Start Additional Clients

Open more terminals and execute:

```bash
java ChatClient
```

Each terminal represents a separate user.

### Step 5: Enter Usernames

When prompted, enter a username.

For example:

```text
Enter your username:
Abebe
```

Repeat this process for the other clients.

### Step 6: Start Chatting

Type a message and press Enter.

The server broadcasts the message to the other connected clients.

### Step 7: Leave the Chat

Enter:

```text
/quit
```

The client disconnects from the server.

---

## 🌐 Connecting Through a Local Network (LAN)

The application can also be used by clients running on different computers within the same local network.

Instead of using `127.0.0.1`, clients must connect using the server computer's local IP address.

For example:

```bash
java ChatClient 192.168.1.10 5000
```

Here:

- `192.168.1.10` represents the server computer's local IP address.
- `5000` represents the server port.

The computers must be able to communicate over the network, and the server port must be reachable.

---

## 📡 Communication Protocol

The application uses TCP as its transport protocol.

TCP provides reliable, ordered delivery of data between connected endpoints.

### Communication Process

```text
Client A                Server                Client B
   |                       |                      |
   |------ Connect ------->|                      |
   |<----- Username -------|                      |
   |------ Abebe --------->|                      |
   |                       |<------ Connect ------|
   |                       |------ Username ----->|
   |                       |<------- Belay ---------|
   |                       |                      |
   |---- Hello everyone -->|                      |
   |                       |---- Message -------->|
   |                       |                      |
   |------ /quit --------->|                      |
   |                       |---- Leave Notice --->|
```

### Message Format

The server formats messages using the sender's username.

Example:

```text
[Abebe]: Hello everyone!
[Belay]: Hi Abebe!
[Chala]: Welcome everyone!
```

### System Notification Format

The server sends notifications using the following format:

```text
[SERVER] Abebe joined the chat. (Online: 2)
```

When a client disconnects:

```text
[SERVER] Abebe left the chat. (Online: 1)
```

---

## 🧵 Multithreading Implementation

Multithreading is one of the most important concepts demonstrated by this project.

Without multithreading, the server could become blocked while communicating with one client, preventing it from efficiently handling other incoming connections.

This project solves that problem by creating an independent thread for each client connection.

### Server-Side Multithreading

The server creates a new thread whenever a client connects.

```java
ClientHandler handler = new ClientHandler(clientSocket);

clients.add(handler);

new Thread(handler).start();
```

The main server thread continues accepting new connections while individual handler threads manage their clients.

### Client-Side Multithreading

The client also uses a separate thread to receive incoming messages.

```java
Thread readerThread = new Thread(() -> {
    try {
        String incoming;

        while ((incoming = serverIn.readLine()) != null) {
            System.out.println(incoming);
        }

    } catch (IOException e) {
        System.out.println("Disconnected from server.");
    }
});
```

This prevents the application from having to wait for a server message before accepting keyboard input.

### Thread Responsibilities

| Thread | Responsibility |
|---|---|
| Main Server Thread | Accepts new client connections |
| Client Handler Thread | Handles communication with an individual client |
| Client Main Thread | Reads keyboard input and sends messages |
| Client Reader Thread | Receives and displays incoming messages |

### Thread-Safe Client Management

The server uses:

```java
private static final Set<ClientHandler> clients =
    ConcurrentHashMap.newKeySet();
```

A concurrent set allows multiple threads to access and modify the active client collection safely.

This is important because several client handler threads may connect or disconnect at approximately the same time.

---

## 💬 Example Usage

Suppose three users connect to the server:

- Abebe
- Belay
- Chala

### Server Terminal

```text
Starting ChatServer on port 5000...
```

### Abebe's Client

```text
Enter your username:
Abebe

Hello everyone!
How are you?
```

### Belay's Client

```text
Enter your username:
Belay

[SERVER] Abebe joined the chat. (Online: 2)

[Abebe]: Hello everyone!
[Abebe]: How are you?
```

### Chala's Client

```text
Enter your username:
Chala

[SERVER] Chala joined the chat. (Online: 3)

[Abebe]: Hello everyone!
[Belay]: Hi everyone!
```

*Note: These are illustrative interactions showing the expected communication format.*

---

## ⚠️ Error Handling

The project includes basic error handling to improve connection reliability.

### 1. IOException

Handles general input/output problems during socket communication.

### 2. SocketException

Handles socket-related problems, including unexpected connection resets.

### 3. Unexpected Client Disconnection

If a client closes unexpectedly, the server's handler detects the connection problem and executes its cleanup process.

### 4. Connection Cleanup

The cleanup method:

- Removes the disconnected client from the active client collection.
- Closes the client socket.
- Broadcasts a departure notification if the client had joined.

### 5. Connection Failure

If a client cannot connect to the server, the application displays an error message containing the host, port, and connection error.

---

## 🧪 Testing

The following scenarios can be used to evaluate the application.

| Test Case | Action | Expected Result |
|---|---|---|
| Server Startup | Start the server | Server begins listening on port 5000 |
| Single Client | Connect one client | Client connects and receives username prompt |
| Multiple Clients | Connect several clients | Server accepts multiple connections |
| Username Entry | Enter a username | Username identifies subsequent messages |
| Message Broadcasting | Send a message | Other connected clients receive it |
| Join Notification | Connect another client | Existing clients receive a join notification |
| Graceful Disconnect | Enter `/quit` | Client is removed and leave notification is sent |
| Unexpected Disconnect | Close a client terminal | Server handles the disconnection and cleans up |
| Custom Port | Start server on port 6000 | Server listens on the specified port |

These are recommended manual test scenarios, not a claim that an automated test suite is included.

---

## ⚠️ Current Limitations

Although the application demonstrates important networking concepts, it has some limitations.

1. **No Authentication:** Users are not required to authenticate their identities.

2. **No Private Messaging:** Messages are broadcast to all other connected clients.

3. **No Persistent Chat History:** Messages are not stored in a database or permanent history file.

4. **No Encryption:** Communication is not encrypted, so messages should not be considered confidential.

5. **No Duplicate Username Validation:** The current implementation does not enforce unique usernames.

6. **Basic User Interface:** The application currently uses a command-line interface rather than a graphical interface.

7. **No Message Delivery Confirmation:** The application does not implement acknowledgments confirming that recipients have displayed a message.

---

## 🔮 Future Improvements

The project can be extended with additional functionality.

| Proposed Feature | Description |
|---|---|
| Graphical User Interface | Build a desktop interface using Java Swing or JavaFX. |
| Private Messaging | Allow users to send messages to specific recipients. |
| Online User List | Display all currently connected users. |
| User Authentication | Introduce login and registration functionality. |
| Unique Usernames | Prevent multiple connected users from choosing the same username. |
| Chat History | Store conversations in a database. |
| Message Timestamps | Display the time each message was sent. |
| Encryption | Implement secure communication using TLS. |
| File Sharing | Allow users to exchange files. |
| Improved Thread Management | Introduce a managed thread pool for client connections. |

These features are possible extensions and are not currently implemented.

---

## 🎓 Learning Outcomes

Developing this project provides practical experience with several important computer science and software engineering concepts.

### 1. Socket Programming

Understanding how Java sockets establish communication between different programs.

### 2. Client-Server Architecture

Learning how centralized servers manage communication between multiple clients.

### 3. TCP/IP Networking

Understanding reliable, connection-oriented communication.

### 4. Multithreading

Learning how multiple tasks can execute concurrently using Java threads.

### 5. Concurrent Collections

Understanding why thread-safe data structures are important in concurrent applications.

### 6. Input/Output Streams

Working with buffered input and output streams to exchange information over network connections.

### 7. Exception Handling

Handling network failures and unexpected client disconnections.

### 8. Resource Management

Learning how to close sockets and streams and release resources properly.

---

## 🤝 Contributing

Contributions and suggestions are welcome.

If you would like to improve this project:

1. Fork the repository.
2. Create a new branch.
3. Implement your changes.
4. Test your changes.
5. Submit a pull request.

You can also open an issue to report bugs or suggest improvements.

---

## 👨‍💻 Author

**K41-coder**

GitHub Profile:  
https://github.com/K41-coder

Project Repository:  
https://github.com/K41-coder/java-socket-chat-app

---

## 📄 License

No explicit license is currently documented in this repository. Check the repository's licensing information before redistributing or reusing the project.

---

