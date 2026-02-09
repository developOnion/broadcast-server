package com.broadcast.message;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public abstract class Message implements Serializable {

	private final String sender;
	private final LocalDateTime timestamp;
	private final UUID messageId;
	private static final int MAX_CONTENT_LENGTH = 255;

	public Message(String sender) {

		if (sender == null || sender.trim().isEmpty()) {
			throw new IllegalArgumentException("Sender cannot be null or empty");
		}

		this.sender = sender.trim();
		this.timestamp = LocalDateTime.now();
		this.messageId = UUID.randomUUID();
	}

	public abstract String getFormatedContent();

	public String getSender() {
		return sender;
	}

	public String getTimestamp() {
		return DateTimeFormatter.ofPattern("HH:mm").format(timestamp);
	}

	public UUID getMessageId() {
		return messageId;
	}

	protected String validateAndTrimContent(String content) {

		if (content == null || content.trim().isEmpty()) {
			throw new IllegalArgumentException("Content cannot be null or empty");
		}
		if (content.trim().length() > MAX_CONTENT_LENGTH) {
			throw new IllegalArgumentException("Content cannot exceed " + MAX_CONTENT_LENGTH + " characters");
		}

		return content.trim();
	}

	public String getSenderName() {
		return sender;
	}
}