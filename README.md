# Broadcast Server

A multithreaded Java chat application implementing a broadcast messaging system using socket programming. This project demonstrates object-oriented programming principles, network communication, and concurrent thread management.

## Features

- **Multi-client Support**: Multiple clients can connect simultaneously
- **Real-time Broadcasting**: Messages are instantly broadcast to all connected clients
- **System Notifications**: Automatic notifications when users join or leave
- **Message Validation**: Input validation with 255-character limit
- **Graceful Shutdown**: Proper resource cleanup and connection management
- **Thread-safe Operations**: Concurrent client handling using `CopyOnWriteArrayList`

## Project Structure

```
broadcast-server/
├── src/main/java/com/broadcast/
│   ├── Application.java              # Main entry point with CLI
│   ├── cli/
│   │   ├── CliCommand.java           # Command interface
│   │   ├── StartServerCommand.java   # Server startup command
│   │   └── ConnectClientCommand.java # Client connection command
│   ├── server/
│   │   ├── BroadcastServer.java      # Server management
│   │   └── ClientHandler.java        # Individual client thread handler
│   ├── client/
│   │   └── BroadcastClient.java      # Client connection & messaging
│   ├── message/
│   │   ├── Message.java              # Abstract message base class
│   │   ├── ClientMessage.java        # User messages
│   │   ├── SystemMessage.java        # System notifications
│   │   └── EventType.java            # System event types enum
│   └── resources/
│       └── META-INF/MANIFEST.MF
└── pom.xml
```

## Architecture

### Design Patterns

- **Command Pattern**: CLI commands implement `CliCommand` interface
- **Template Method**: Abstract `Message` class with concrete implementations
- **Observer Pattern**: Server broadcasts messages to all connected clients
- **Thread-per-Client**: Each client connection runs in a separate thread

### Key Components

#### BroadcastServer
- Manages all client connections
- Broadcasts messages to all connected clients
- Handles graceful shutdown and resource cleanup

#### ClientHandler
- Runs in a separate thread for each client
- Receives messages from individual clients
- Manages client join/leave events

#### Message Hierarchy
- `Message` (abstract): Base class with validation and formatting
- `ClientMessage`: User-sent messages
- `SystemMessage`: Server notifications (join, leave, alerts)

## Prerequisites

- Java 11 or higher
- Maven 3.6 or higher

## Building the Project

```bash
# Compile the project
mvn clean compile

# Create executable JAR
mvn clean package
```

## Usage

### Starting the Server

```bash
# Start server on default port (6767)
java -jar target/broadcast-server.jar broadcast-server start

# Start server on custom port
java -jar target/broadcast-server.jar broadcast-server start 8080
```

Or using Maven:
```bash
mvn exec:java -Dexec.mainClass="com.broadcast.Application" -Dexec.args="broadcast-server start 6767"
```

### Connecting as a Client

```bash
# Connect to default host (localhost:6767)
java -jar target/broadcast-server.jar broadcast-server connect

# Connect to custom host and port
java -jar target/broadcast-server.jar broadcast-server connect 192.168.1.100 8080
```

Or using Maven:
```bash
mvn exec:java -Dexec.mainClass="com.broadcast.Application" -Dexec.args="broadcast-server connect localhost 6767"
```

### Client Commands

- Type any message and press Enter to send
- Type `/quit` to disconnect from the server

## Example Session

### Server Terminal
```
Broadcast started. Waiting for connections...
```

### Client 1 Terminal
```
Enter username: Alice
Successfully connected to the server at localhost:6767
Type your message and press Enter (/quit to exit):
> 
*** SYSTEM [14:30]: User 'Alice' has joined the chat. ***
> Hello everyone!
[14:30] Alice: Hello everyone!
> 
*** SYSTEM [14:31]: User 'Bob' has joined the chat. ***
> 
[14:31] Bob: Hi Alice!
```

### Client 2 Terminal
```
Enter username: Bob
Successfully connected to the server at localhost:6767
Type your message and press Enter (/quit to exit):
> 
*** SYSTEM [14:31]: User 'Bob' has joined the chat. ***
> Hi Alice!
[14:31] Bob: Hi Alice!
```

## Technical Implementation

### Threading Model
- **Main Thread**: Accepts incoming client connections
- **Client Handler Threads**: One per connected client, handles message reception
- **Server Listener Thread**: Each client has a listener for incoming messages from server

### Message Flow
1. Client sends message via `ObjectOutputStream`
2. Server's `ClientHandler` receives message via `ObjectInputStream`
3. Server broadcasts message to all connected clients
4. Each client's `ServerListener` receives and displays the message

### Error Handling
- Invalid port numbers are rejected
- Empty usernames are not allowed
- Messages exceeding 255 characters are rejected
- Disconnected clients are automatically removed
- Failed message sends trigger graceful client cleanup

### Thread Safety
- Uses `CopyOnWriteArrayList` for the client handler list
- Prevents concurrent modification during iteration
- Synchronized add/remove operations for client handlers

## Message Format

### Client Messages
```
[HH:mm] Username: message content
```

### System Messages
```
*** SYSTEM [HH:mm]: User 'Username' has joined the chat. ***
*** SYSTEM [HH:mm]: User 'Username' has left the chat. ***
```

## Validation Rules

- **Username**: Cannot be null or empty
- **Message Content**: Cannot be null, empty, or exceed 255 characters
- **Port Number**: Must be between 1 and 65535

## OOP Principles Demonstrated

1. **Encapsulation**: Private fields with controlled access
2. **Inheritance**: Message hierarchy with abstract base class
3. **Polymorphism**: Different message types with custom formatting
4. **Abstraction**: Command and Message interfaces
5. **Single Responsibility**: Each class has one clear purpose
6. **Dependency Injection**: Server socket passed to BroadcastServer

## Future Enhancements

- [ ] Private messaging between users
- [ ] User authentication
- [ ] Message history/persistence
- [ ] File transfer support
- [ ] Encryption for secure communication
- [ ] GUI client interface
- [ ] User list display
- [ ] Typing indicators
- [ ] Message timestamps with date

## Troubleshooting

### Port Already in Use
```
Error: Address already in use
```
**Solution**: Either use a different port or wait a few minutes for the OS to release the port.

### Connection Refused
```
Error: Connection refused
```
**Solution**: Ensure the server is running before connecting clients.

### Client Disconnection Issues
If a client doesn't disconnect properly, the server will detect the broken connection and clean up automatically.

## License

This project is created for educational purposes as part of a Java OOP course.

## Author

Nou Reaksmey
