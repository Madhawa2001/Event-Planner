package com.eventplanner.rsvp;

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
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "rsvps",
        uniqueConstraints = @UniqueConstraint(name = "uk_rsvps_event_user", columnNames = {"event_id", "user_id"})
)
public class Rsvp {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private RsvpStatus status;

    @Column(name = "plus_one_count", nullable = false)
    private int plusOneCount;

    @Column(name = "meal_preference", length = 100)
    private String mealPreference;

    @Column(columnDefinition = "TEXT")
    private String note;

    @Column(name = "responded_at", nullable = false, updatable = false)
    private Instant respondedAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Rsvp() {
    }

    public Rsvp(
            Event event,
            User user,
            RsvpStatus status,
            int plusOneCount,
            String mealPreference,
            String note
    ) {
        this.id = UUID.randomUUID();
        this.event = event;
        this.user = user;
        this.status = status;
        this.plusOneCount = plusOneCount;
        this.mealPreference = mealPreference;
        this.note = note;
    }

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        respondedAt = now;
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

    public User getUser() {
        return user;
    }

    public RsvpStatus getStatus() {
        return status;
    }

    public void setStatus(RsvpStatus status) {
        this.status = status;
    }

    public int getPlusOneCount() {
        return plusOneCount;
    }

    public void setPlusOneCount(int plusOneCount) {
        this.plusOneCount = plusOneCount;
    }

    public String getMealPreference() {
        return mealPreference;
    }

    public void setMealPreference(String mealPreference) {
        this.mealPreference = mealPreference;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public Instant getRespondedAt() {
        return respondedAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
