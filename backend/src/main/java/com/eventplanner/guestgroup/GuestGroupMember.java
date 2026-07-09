package com.eventplanner.guestgroup;

import com.eventplanner.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "guest_group_members",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_guest_group_members_group_user",
                columnNames = {"guest_group_id", "user_id"}
        )
)
public class GuestGroupMember {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "guest_group_id", nullable = false)
    private GuestGroup guestGroup;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "added_by")
    private User addedBy;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected GuestGroupMember() {
    }

    public GuestGroupMember(GuestGroup guestGroup, User user, User addedBy) {
        this.id = UUID.randomUUID();
        this.guestGroup = guestGroup;
        this.user = user;
        this.addedBy = addedBy;
    }

    @PrePersist
    void onCreate() {
        createdAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public GuestGroup getGuestGroup() {
        return guestGroup;
    }

    public User getUser() {
        return user;
    }

    public User getAddedBy() {
        return addedBy;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
