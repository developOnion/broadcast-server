package com.broadcast.server;

import com.broadcast.message.EventType;
import com.broadcast.message.Message;
import com.broadcast.message.SystemMessage;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

public class ClientHandler implements Runnable {

	private final Socket socket;
	private final BroadcastServer broadcastServer;
	private final ObjectInputStream inputStream;
	private final ObjectOutputStream outputStream;
	private String clientName;

	public ClientHandler(Socket socket,
						 BroadcastServer broadcastServer
	) throws IOException {

		this.socket = socket;
		this.broadcastServer = broadcastServer;
		this.outputStream = new ObjectOutputStream(socket.getOutputStream());
		outputStream.flush();
		this.inputStream = new ObjectInputStream(socket.getInputStream());
	}

	public void sendMessage(Message message) throws IOException {

		outputStream.writeObject(message);
		outputStream.flush();
	}

	@Override
	public void run() {

		try {
			broadcastServer.addClientHandler(this);

			// start listening for messages from client
			Message inCommingMessage;

			while (socket.isConnected()) {

				inCommingMessage = (Message) inputStream.readObject();

				if (inCommingMessage != null && clientName == null) {
					this.clientName = inCommingMessage.getSenderName();

					Message joinSystemMessage = new SystemMessage(EventType.USER_JOINED, clientName);
					broadcastServer.broadcast(joinSystemMessage);
				} else {
					broadcastServer.broadcast(inCommingMessage);
				}
			}
		} catch (IOException | ClassNotFoundException e) {
			closeConnections(true);
		}
	}

	public void closeConnections(boolean shouldBroadcast) {

		// remove this handler from server's list
		broadcastServer.removeClientHandler(this);

		if (!shouldBroadcast)
			return;

		// notify others that this client has left

		if (clientName != null) {
			Message message = new SystemMessage(EventType.USER_LEFT, clientName);
			broadcastServer.broadcast(message);
		}

		try {

			if (inputStream != null)
				inputStream.close();

			if (outputStream != null)
				outputStream.close();

			if (socket != null)
				socket.close();
		} catch (IOException e) {
			System.out.println("Something went wrong: " + e.getMessage());
		}
	}
}
