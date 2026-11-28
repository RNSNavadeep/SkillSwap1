package com.skillswap.entity;

import com.skillswap.enums.ExchangeStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

@Entity
@Table(name = "exchanges", uniqueConstraints = {
        @UniqueConstraint(name = "uk_exchanges_request_id", columnNames = "request_id")
})
public class Exchange {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "request_id", nullable = false, unique = true)
    private ExchangeRequest exchangeRequest;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "initiator_id", nullable = false)
    private User initiator;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "partner_id", nullable = false)
    private User partner;

    @Column(nullable = false, length = 100)
    private String initiatorTeachSkillName;

    @Column(nullable = false, length = 100)
    private String partnerTeachSkillName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ExchangeStatus status = ExchangeStatus.ACCEPTED;

    @Min(0)
    @Max(100)
    @Column(nullable = false)
    private int progressPercent = 0;

    @Size(max = 500)
    @Column(length = 500)
    private String progressNote;

    @Column(nullable = false)
    private boolean initiatorConfirmed = false;

    @Column(nullable = false)
    private boolean partnerConfirmed = false;

    private LocalDateTime startedAt;

    private LocalDateTime completedAt;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
    }

    public boolean isParticipant(Long userId) {
        if (userId == null) return false;
        return (initiator != null && userId.equals(initiator.getId()))
                || (partner != null && userId.equals(partner.getId()));
    }

    public boolean hasUserConfirmed(Long userId) {
        if (userId == null) return false;
        if (initiator != null && userId.equals(initiator.getId())) {
            return initiatorConfirmed;
        }
        if (partner != null && userId.equals(partner.getId())) {
            return partnerConfirmed;
        }
        return false;
    }

    public boolean isAwaitingConfirmation() {
        return status != ExchangeStatus.COMPLETED
                && status != ExchangeStatus.CANCELLED
                && (initiatorConfirmed ^ partnerConfirmed);
    }

    public User getOtherParticipant(Long currentUserId) {
        if (initiator != null && initiator.getId().equals(currentUserId)) {
            return partner;
        }
        return initiator;
    }

    public String getSkillTaughtBy(Long currentUserId) {
        if (initiator != null && initiator.getId().equals(currentUserId)) {
            return initiatorTeachSkillName;
        }
        return partnerTeachSkillName;
    }

    public String getSkillLearnedBy(Long currentUserId) {
        if (initiator != null && initiator.getId().equals(currentUserId)) {
            return partnerTeachSkillName;
        }
        return initiatorTeachSkillName;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public ExchangeRequest getExchangeRequest() { return exchangeRequest; }
    public void setExchangeRequest(ExchangeRequest exchangeRequest) { this.exchangeRequest = exchangeRequest; }

    public User getInitiator() { return initiator; }
    public void setInitiator(User initiator) { this.initiator = initiator; }

    public User getPartner() { return partner; }
    public void setPartner(User partner) { this.partner = partner; }

    public String getInitiatorTeachSkillName() { return initiatorTeachSkillName; }
    public void setInitiatorTeachSkillName(String initiatorTeachSkillName) { this.initiatorTeachSkillName = initiatorTeachSkillName; }

    public String getPartnerTeachSkillName() { return partnerTeachSkillName; }
    public void setPartnerTeachSkillName(String partnerTeachSkillName) { this.partnerTeachSkillName = partnerTeachSkillName; }

    public ExchangeStatus getStatus() { return status; }
    public void setStatus(ExchangeStatus status) { this.status = status; }

    public int getProgressPercent() { return progressPercent; }
    public void setProgressPercent(int progressPercent) { this.progressPercent = progressPercent; }

    public String getProgressNote() { return progressNote; }
    public void setProgressNote(String progressNote) { this.progressNote = progressNote; }

    public boolean isInitiatorConfirmed() { return initiatorConfirmed; }
    public void setInitiatorConfirmed(boolean initiatorConfirmed) { this.initiatorConfirmed = initiatorConfirmed; }

    public boolean isPartnerConfirmed() { return partnerConfirmed; }
    public void setPartnerConfirmed(boolean partnerConfirmed) { this.partnerConfirmed = partnerConfirmed; }

    public LocalDateTime getStartedAt() { return startedAt; }
    public void setStartedAt(LocalDateTime startedAt) { this.startedAt = startedAt; }

    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
