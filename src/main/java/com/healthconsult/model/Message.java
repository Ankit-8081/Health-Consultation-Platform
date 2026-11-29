package com.healthconsult.model;

import java.time.LocalDateTime;

/** One chat message. Matches the {@code messages} table. */
public class Message {

    private int messageId;
    private final int senderId;
    private final int recipientId;
    private final String body;
    private final LocalDateTime sentAt;
    private LocalDateTime readAt;
    /** Filled by the service for display only: sent by the viewer, and the ready-made "dd MMM, HH:mm" time. */
    private boolean mine;
    private String timeLabel;

    public Message(int messageId, int senderId, int recipientId, String body, LocalDateTime sentAt, LocalDateTime readAt) {
        this.messageId = messageId;
        this.senderId = senderId;
        this.recipientId = recipientId;
        this.body = body;
        this.sentAt = sentAt;
        this.readAt = readAt;
    }

    public int getMessageId() { return messageId; }
    public void setMessageId(int messageId) { this.messageId = messageId; }
    public int getSenderId() { return senderId; }
    public int getRecipientId() { return recipientId; }
    public String getBody() { return body; }
    public LocalDateTime getSentAt() { return sentAt; }
    public LocalDateTime getReadAt() { return readAt; }
    public void setReadAt(LocalDateTime readAt) { this.readAt = readAt; }
    public boolean isMine() { return mine; }
    public void setMine(boolean mine) { this.mine = mine; }
    public String getTimeLabel() { return timeLabel; }
    public void setTimeLabel(String timeLabel) { this.timeLabel = timeLabel; }
}
