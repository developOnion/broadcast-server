package com.broadcast.cli;

import com.broadcast.client.BroadcastClient;
import com.broadcast.message.ClientMessage;
import com.broadcast.message.Message;

import java.io.IOException;
import java.util.Scanner;

public class ConnectClientCommand implements CliCommand {

	@Override
	public void execute(String[] args) throws IOException {

		int port = 6767;
		String host = "localhost";

		if (args.length >= 3) {
			host = args[2];
		}

		if (args.length >= 4) {
			try {
				port = Integer.parseInt(args[3]);

				if (port <= 0 || port > 65535) {
					System.out.println("Port number must be between 1 and 65535.");
					return;
				}
			} catch (NumberFormatException e) {
				System.out.println("Invalid port number. Please provide a valid integer.");
			}
		}

		Scanner scanner = new Scanner(System.in);

		String clientName;
		do {
			System.out.print("Enter username: ");
			clientName = scanner.nextLine().trim();
		} while (clientName.isEmpty());

		BroadcastClient client =
				new BroadcastClient(host, port, clientName);
		client.connect();

		System.out.println("Type your message and press Enter (/quit to exit):");
		while (true) {
			String messageBody = scanner.nextLine();

			// logout condition
			if (messageBody.equalsIgnoreCase("/quit")) {
				break;
			}

			// Send the message to the server
			try {
				Message message = new ClientMessage(clientName, messageBody);
				client.sendMessage(message);
			} catch (IllegalArgumentException e) {
				System.err.println("Invalid message: " + e.getMessage());
				System.out.println("Please try again.");
			}
		}

		System.out.println("Disconnecting from the server. Goodbye!");
		client.disconnect();
		System.exit(0);
	}
}
