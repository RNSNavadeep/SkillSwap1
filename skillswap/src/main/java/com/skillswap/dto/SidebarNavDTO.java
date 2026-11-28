package com.skillswap.dto;

public class SidebarNavDTO {
    private long pendingRequestsCount;
    private long activeExchangesCount;
    private long awaitingConfirmationCount;
    private long completedExchangesCount;
    private long unreadNotificationsCount;
    private long unreadMessagesCount;

    public long getPendingRequestsCount() { return pendingRequestsCount; }
    public void setPendingRequestsCount(long pendingRequestsCount) { this.pendingRequestsCount = pendingRequestsCount; }

    public long getActiveExchangesCount() { return activeExchangesCount; }
    public void setActiveExchangesCount(long activeExchangesCount) { this.activeExchangesCount = activeExchangesCount; }

    public long getAwaitingConfirmationCount() { return awaitingConfirmationCount; }
    public void setAwaitingConfirmationCount(long awaitingConfirmationCount) { this.awaitingConfirmationCount = awaitingConfirmationCount; }

    public long getCompletedExchangesCount() { return completedExchangesCount; }
    public void setCompletedExchangesCount(long completedExchangesCount) { this.completedExchangesCount = completedExchangesCount; }

    public long getUnreadNotificationsCount() { return unreadNotificationsCount; }
    public void setUnreadNotificationsCount(long unreadNotificationsCount) { this.unreadNotificationsCount = unreadNotificationsCount; }

    public long getUnreadMessagesCount() { return unreadMessagesCount; }
    public void setUnreadMessagesCount(long unreadMessagesCount) { this.unreadMessagesCount = unreadMessagesCount; }
}
