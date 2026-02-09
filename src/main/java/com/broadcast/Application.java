package com.broadcast;

import com.broadcast.cli.CliCommand;
import com.broadcast.cli.ConnectClientCommand;
import com.broadcast.cli.StartServerCommand;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class Application {

	private static final Map<String, CliCommand> COMMANDS = new HashMap<>();

	static {
		COMMANDS.put("start", new StartServerCommand());
		COMMANDS.put("connect", new ConnectClientCommand());
	}

	public static void main(String[] args) {

		if (args.length < 2 || !args[0].equals("broadcast-server")) {
			System.out.println("Usage: broadcast-server [start|connect]");
			return;
		}

		String subCommand = args[1];
		CliCommand command = COMMANDS.get(subCommand);

		if (command == null) {
			System.out.println("Unknown command: " + subCommand);
			printUsage();
			return;
		}

		try	{
			command.execute(args);
		} catch (IOException e) {
			System.err.println("An error occurred during execution: " + e.getMessage());
		}
	}

	private static void printUsage() {
		System.out.println("Usage:");
		System.out.println("  broadcast-server start [port]");
		System.out.println("  broadcast-server connect [host] [port]");
	}
}
