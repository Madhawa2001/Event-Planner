package com.eventplanner.poll;

import com.eventplanner.event.Event;
import com.eventplanner.user.User;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "polls")
public class Poll {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by", nullable = false)
    private User createdBy;

    @Column(nullable = false, length = 300)
    private String question;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private PollStatus status;

    @Column(name = "allow_multiple_choices", nullable = false)
    private boolean allowMultipleChoices;

    @Column(name = "anonymous_results", nullable = false)
    private boolean anonymousResults;

    @Column(name = "closes_at")
    private Instant closesAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @OneToMany(mappedBy = "poll", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PollOption> options = new ArrayList<>();

    protected Poll() {
    }

    public Poll(
            Event event,
            User createdBy,
            String question,
            String description,
            PollStatus status,
            boolean allowMultipleChoices,
            boolean anonymousResults,
            Instant closesAt
    ) {
        this.id = UUID.randomUUID();
        this.event = event;
        this.createdBy = createdBy;
        this.question = question;
        this.description = description;
        this.status = status == null ? PollStatus.DRAFT : status;
        this.allowMultipleChoices = allowMultipleChoices;
        this.anonymousResults = anonymousResults;
        this.closesAt = closesAt;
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

    public void addOption(PollOption option) {
        options.add(option);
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

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public PollStatus getStatus() {
        return status;
    }

    public void setStatus(PollStatus status) {
        this.status = status;
    }

    public boolean isAllowMultipleChoices() {
        return allowMultipleChoices;
    }

    public void setAllowMultipleChoices(boolean allowMultipleChoices) {
        this.allowMultipleChoices = allowMultipleChoices;
    }

    public boolean isAnonymousResults() {
        return anonymousResults;
    }

    public void setAnonymousResults(boolean anonymousResults) {
        this.anonymousResults = anonymousResults;
    }

    public Instant getClosesAt() {
        return closesAt;
    }

    public void setClosesAt(Instant closesAt) {
        this.closesAt = closesAt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public List<PollOption> getOptions() {
        return options;
    }
}
