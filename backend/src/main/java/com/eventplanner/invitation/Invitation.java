package com.eventplanner.invitation;

import com.eventplanner.event.Event;
import com.eventplanner.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "invitations")
public class Invitation {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by", nullable = false)
    private User createdBy;

    @Column(name = "invite_code", nullable = false, unique = true, length = 40)
    private String inviteCode;

    @Enumerated(EnumType.STRING)
    @Column(name = "invite_type", nullable = false, length = 30)
    private InvitationType inviteType;

    @Column(name = "expires_at")
    private Instant expiresAt;

    @Column(name = "max_uses")
    private Integer maxUses;

    @Column(name = "used_count", nullable = false)
    private int usedCount;

    @Column(name = "is_active", nullable = false)
    private boolean active;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Invitation() {
    }

    public Invitation(Event event, User createdBy, String inviteCode, InvitationType inviteType,
                      Instant expiresAt, Integer maxUses) {
        this.id = UUID.randomUUID();
        this.event = event;
        this.createdBy = createdBy;
        this.inviteCode = inviteCode;
        this.inviteType = inviteType;
        this.expiresAt = expiresAt;
        this.maxUses = maxUses;
        this.usedCount = 0;
        this.active = true;
    }

    @PrePersist
    void onCreate() {
        createdAt = Instant.now();
    }

    public void recordUse() {
        usedCount++;
    }

    public UUID getId() {
        return id;
    }

    public Event getEvent() {
        return event;
    }

    public User getCreatedBy() {
        return createdBy;
    }

    public String getInviteCode() {
        return inviteCode;
    }

    public InvitationType getInviteType() {
        return inviteType;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public Integer getMaxUses() {
        return maxUses;
    }

    public int getUsedCount() {
        return usedCount;
    }

    public boolean isActive() {
        return active;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
