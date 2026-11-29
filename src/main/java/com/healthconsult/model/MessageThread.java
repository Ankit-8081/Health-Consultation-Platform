package com.healthconsult.model;

import java.util.List;

/** An opened conversation: the other person plus the most recent messages, oldest first. */
public class MessageThread {

    private final int partnerId;
    private final String partnerName;
    private final List<Message> messages;
    /** True when older messages exist that are not shown. */
    private final boolean truncated;

    public MessageThread(int partnerId, String partnerName, List<Message> messages, boolean truncated) {
        this.partnerId = partnerId;
        this.partnerName = partnerName;
        this.messages = messages;
        this.truncated = truncated;
    }

    public int getPartnerId() { return partnerId; }
    public String getPartnerName() { return partnerName; }
    public List<Message> getMessages() { return messages; }
    public boolean isTruncated() { return truncated; }
}
