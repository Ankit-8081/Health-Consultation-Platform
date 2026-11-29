package com.healthconsult.model;

import java.time.LocalDateTime;

/** One row of the inbox: a conversation partner, the newest message of the pair and the viewer's unread count. */
public class Conversation {

    private final int partnerId;
    private final String partnerName;
    /** First 60 characters of the newest message. */
    private final String preview;
    private final LocalDateTime lastSentAt;
    /** Ready-made "dd MMM, HH:mm" of the newest message. */
    private final String timeLabel;
    /** True if the viewer wrote the newest message. */
    private final boolean lastFromMe;
    private final int unread;

    public Conversation(int partnerId, String partnerName, String preview, LocalDateTime lastSentAt,
                        String timeLabel, boolean lastFromMe, int unread) {
        this.partnerId = partnerId;
        this.partnerName = partnerName;
        this.preview = preview;
        this.lastSentAt = lastSentAt;
        this.timeLabel = timeLabel;
        this.lastFromMe = lastFromMe;
        this.unread = unread;
    }

    public int getPartnerId() { return partnerId; }
    public String getPartnerName() { return partnerName; }
    public String getPreview() { return preview; }
    public LocalDateTime getLastSentAt() { return lastSentAt; }
    public String getTimeLabel() { return timeLabel; }
    public boolean isLastFromMe() { return lastFromMe; }
    public int getUnread() { return unread; }
}
