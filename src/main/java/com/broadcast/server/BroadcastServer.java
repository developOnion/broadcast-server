package com.broadcast.server;

import com.broadcast.message.Message;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class BroadcastServer {

	private final List<ClientHandler> clientHandlers =
			new CopyOnWriteArrayList<>();
	private final ServerSocket serverSocket;

	public BroadcastServer(ServerSocket serverSocket) {
		this.serverSocket = serverSocket;
	}

	public void addClientHandler(ClientHandler clientHandler) {
		clientHandlers.add(clientHandler);
	}

	public void removeClientHandler(ClientHandler clientHandler) {
		clientHandlers.remove(clientHandler);
	}

	public void broadcast(Message message) {

		List<ClientHandler> toRemove = new ArrayList<>();

		for (ClientHandler clientHandler : clientHandlers) {

			try {
				clientHandler.sendMessage(message);
			} catch (IOException e) {
				toRemove.add(clientHandler);
			}
		}

		for (ClientHandler handler : toRemove) {
			handler.closeConnections(false);
		}
	}

	public void startServer() {

		System.out.println("Broadcast started. Waiting for connections...");

		while (!serverSocket.isClosed()) {

			try {
				Socket socket = serverSocket.accept();

				// If this line fails, we want the server to keep running for others
				ClientHandler clientHandler = new ClientHandler(socket, this);

				Thread thread = new Thread(clientHandler);
				thread.start();

			} catch (IOException e) {
				System.out.println("Error accepting a client connection: " + e.getMessage());
			}
		}
	}

	public void closeServerSocket() {

		try {
			if (serverSocket != null) {
				serverSocket.close();
			}
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	public void stop() {

		// 1. Stop accepting new connections
		closeServerSocket();

		// 2. Close all active client connections
		for (ClientHandler handler : clientHandlers) {
			handler.closeConnections(false);
		}

		// 3. Clear the list
		clientHandlers.clear();

		System.out.println("Server stopped gracefully");
	}
}
