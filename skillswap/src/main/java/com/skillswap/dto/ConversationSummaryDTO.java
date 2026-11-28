package com.skillswap.dto;

import com.skillswap.entity.Exchange;
import com.skillswap.entity.Message;
import com.skillswap.entity.User;

public class ConversationSummaryDTO {

    private Exchange exchange;
    private User partner;
    private Message lastMessage;
    private long unreadCount;

    public Exchange getExchange() { return exchange; }
    public void setExchange(Exchange exchange) { this.exchange = exchange; }

    public User getPartner() { return partner; }
    public void setPartner(User partner) { this.partner = partner; }

    public Message getLastMessage() { return lastMessage; }
    public void setLastMessage(Message lastMessage) { this.lastMessage = lastMessage; }

    public long getUnreadCount() { return unreadCount; }
    public void setUnreadCount(long unreadCount) { this.unreadCount = unreadCount; }
}
