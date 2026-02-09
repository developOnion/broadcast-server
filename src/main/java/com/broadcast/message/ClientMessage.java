package com.broadcast.message;

public class ClientMessage extends Message {

	private final String content;

	public ClientMessage(String sender, String content) {

		super(sender);
		this.content = validateAndTrimContent(content);
	}

	@Override
	public String getFormatedContent() {
		return "[" + getTimestamp() + "] " + getSender() + ": " + content + "\n";
	}
}