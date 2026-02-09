package com.broadcast.client;

import com.broadcast.message.ClientMessage;
import com.broadcast.message.EventType;
import com.broadcast.message.Message;
import com.broadcast.message.SystemMessage;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

public class BroadcastClient {

	private final String host;
	private final int port;
	private final String clientName;

	private Socket socket;
	private ObjectOutputStream outputStream;
	private ObjectInputStream inputStream;
	private Thread listeningThread;

	public BroadcastClient(
			String host,
			int port,
			String clientName
	) {

		this.host = host;
		this.port = port;
		this.clientName = clientName;
	}

	// method to send message to server
	public void sendMessage(Message message) {

		try {
			outputStream.writeObject(message);
			outputStream.flush();
		} catch (IOException e) {
			System.out.println("Error sending message: " + e.getMessage());
		}
	}

	public void connect() throws IOException {

		socket = new Socket(host, port);

		outputStream = new ObjectOutputStream(socket.getOutputStream());
		outputStream.flush();
		System.out.println("Successfully connected to the server at " + host + ":" + port);

		Message joinMessage = new ClientMessage(clientName, "has joined the chat");
		sendMessage(joinMessage);

		inputStream = new ObjectInputStream(socket.getInputStream());

		listeningThread = new Thread(new ServerListener(this, inputStream));
		listeningThread.start();
	}

	public void disconnect() {

		try {
			if (socket != null && !socket.isClosed()) {
				socket.close();
			}
		} catch (IOException e) {
			System.out.println("Error during disconnection: " + e.getMessage());
		}
	}
}

class ServerListener implements Runnable {

	private final BroadcastClient broadcastClient;
	private final ObjectInputStream inputStream;

	public ServerListener(
			BroadcastClient broadcastClient,
			ObjectInputStream inputStream
	) {

		this.broadcastClient = broadcastClient;
		this.inputStream = inputStream;
	}

	@Override
	public void run() {

		try {
			while (true) {
				Message message = (Message) inputStream.readObject();
				System.out.println(message.getFormatedContent());
				System.out.print("> ");
			}
		} catch (IOException | ClassNotFoundException e) {
			System.out.println("\nDisconnected from server: " + e.getMessage());
			System.exit(0);
		}
	}
}
