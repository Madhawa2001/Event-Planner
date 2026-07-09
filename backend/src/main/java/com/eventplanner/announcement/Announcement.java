package com.eventplanner.announcement;

import com.eventplanner.event.Event;
import com.eventplanner.guestgroup.GuestGroup;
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
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "announcements")
public class Announcement {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by", nullable = false)
    private User createdBy;

    @Column(length = 200)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private AnnouncementPriority priority;

    @Column(name = "is_pinned", nullable = false)
    private boolean pinned;

    @Enumerated(EnumType.STRING)
    @Column(name = "target_type", nullable = false, length = 30)
    private AnnouncementTargetType targetType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "target_group_id")
    private GuestGroup targetGroup;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Announcement() {
    }

    public Announcement(
            Event event,
            User createdBy,
            String title,
            String message,
            AnnouncementPriority priority,
            boolean pinned,
            AnnouncementTargetType targetType,
            GuestGroup targetGroup
    ) {
        this.id = UUID.randomUUID();
        this.event = event;
        this.createdBy = createdBy;
        this.title = title;
        this.message = message;
        this.priority = priority == null ? AnnouncementPriority.NORMAL : priority;
        this.pinned = pinned;
        this.targetType = targetType == null ? AnnouncementTargetType.ALL : targetType;
        this.targetGroup = targetGroup;
    }

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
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

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public AnnouncementPriority getPriority() {
        return priority;
    }

    public void setPriority(AnnouncementPriority priority) {
        this.priority = priority;
    }

    public boolean isPinned() {
        return pinned;
    }

    public void setPinned(boolean pinned) {
        this.pinned = pinned;
    }

    public AnnouncementTargetType getTargetType() {
        return targetType;
    }

    public void setTargetType(AnnouncementTargetType targetType) {
        this.targetType = targetType;
    }

    public GuestGroup getTargetGroup() {
        return targetGroup;
    }

    public void setTargetGroup(GuestGroup targetGroup) {
        this.targetGroup = targetGroup;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
