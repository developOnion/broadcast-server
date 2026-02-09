package com.broadcast.message;

public class SystemMessage extends Message {

	private final EventType eventType;
	private final String targetUser;

	public SystemMessage(EventType eventType) {
		this(eventType, null);
	}

	public SystemMessage(EventType eventType, String targetUser) {

		super("SYSTEM");

		this.eventType = eventType;
		this.targetUser = targetUser;
	}

	@Override
	public String getFormatedContent() {

		String content = switch (eventType) {
			case USER_JOINED -> "User '" + targetUser + "' has joined the chat.";
			case USER_LEFT -> "User '" + targetUser + "' has left the chat.";
			case SYSTEM_ALERT -> "A system alert has been triggered!";
			case SYSTEM_UP -> "The system is now up and running.";
			case SYSTEM_DOWN -> "The system is currently down.";
		};

		return "*** SYSTEM [" + getTimestamp() + "]: " + content + " ***" + "\n";
	}
}
