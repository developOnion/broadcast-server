package com.broadcast.cli;

import com.broadcast.server.BroadcastServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.ServerSocket;

public class StartServerCommand implements CliCommand {

	@Override
	public void execute(String[] args) throws IOException {

		int port = 6767;

		// parse port if provided
		if (args.length == 3) {
			try {
				port = Integer.parseInt(args[2]);

				if (port <= 0 || port > 65535) {
					System.out.println("Port number must be between 1 and 65535.");
					return;
				}
			} catch (NumberFormatException e) {
				System.out.println("Invalid port number. Please provide a valid integer.");
			}
		}


		// init server socket
		try (ServerSocket serverSocket = new ServerSocket(port)) {
			BroadcastServer broadcastServer = new BroadcastServer(serverSocket);

			// Add shutdown hook to close server socket gracefully
			Runtime.getRuntime().addShutdownHook(new Thread(() -> {
				System.out.println("\nShutting down server gracefully...");
				broadcastServer.stop();
				broadcastServer.closeServerSocket();
				System.out.println("Server stopped.");
			}));

			// Start the server
			broadcastServer.startServer();
		} catch (IOException e) {
			System.out.println("Could not start server on port " + port + ": " + e.getMessage());
		}
	}
}
