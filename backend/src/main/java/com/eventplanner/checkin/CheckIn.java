package com.eventplanner.checkin;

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
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "check_ins",
        uniqueConstraints = @UniqueConstraint(name = "uk_check_ins_event_user", columnNames = {"event_id", "user_id"})
)
public class CheckIn {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "checked_in_by")
    private User checkedInBy;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private CheckInMethod method;

    @Column(name = "checked_in_at", nullable = false, updatable = false)
    private Instant checkedInAt;

    @Column(columnDefinition = "TEXT")
    private String note;

    protected CheckIn() {
    }

    public CheckIn(Event event, User user, User checkedInBy, CheckInMethod method, String note) {
        this.id = UUID.randomUUID();
        this.event = event;
        this.user = user;
        this.checkedInBy = checkedInBy;
        this.method = method;
        this.note = note;
    }

    @PrePersist
    void onCreate() {
        checkedInAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public Event getEvent() {
        return event;
    }

    public User getUser() {
        return user;
    }

    public User getCheckedInBy() {
        return checkedInBy;
    }

    public CheckInMethod getMethod() {
        return method;
    }

    public Instant getCheckedInAt() {
        return checkedInAt;
    }

    public String getNote() {
        return note;
    }
}
