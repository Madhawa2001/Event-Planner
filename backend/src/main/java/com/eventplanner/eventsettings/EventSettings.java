package com.eventplanner.eventsettings;

import com.eventplanner.event.Event;
import com.eventplanner.event.EventType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "event_settings")
public class EventSettings {

    @Id
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id", nullable = false, unique = true)
    private Event event;

    @Enumerated(EnumType.STRING)
    @Column(name = "join_policy", nullable = false, length = 50)
    private JoinPolicy joinPolicy;

    @Enumerated(EnumType.STRING)
    @Column(name = "approval_policy", nullable = false, length = 50)
    private ApprovalPolicy approvalPolicy;

    @Column(name = "allow_guest_uploads", nullable = false)
    private boolean allowGuestUploads;

    @Column(name = "allow_guest_comments", nullable = false)
    private boolean allowGuestComments;

    @Column(name = "allow_guest_invites", nullable = false)
    private boolean allowGuestInvites;

    @Column(name = "show_guest_list", nullable = false)
    private boolean showGuestList;

    @Column(name = "enable_rsvp", nullable = false)
    private boolean enableRsvp;

    @Column(name = "enable_agenda", nullable = false)
    private boolean enableAgenda;

    @Column(name = "enable_announcements", nullable = false)
    private boolean enableAnnouncements;

    @Column(name = "enable_photo_gallery", nullable = false)
    private boolean enablePhotoGallery;

    @Column(name = "enable_photo_contest", nullable = false)
    private boolean enablePhotoContest;

    @Column(name = "enable_polls", nullable = false)
    private boolean enablePolls;

    @Column(name = "enable_song_requests", nullable = false)
    private boolean enableSongRequests;

    @Column(name = "enable_guestbook", nullable = false)
    private boolean enableGuestbook;

    @Column(name = "enable_check_in", nullable = false)
    private boolean enableCheckIn;

    @Column(name = "enable_feedback_form", nullable = false)
    private boolean enableFeedbackForm;

    @Column(name = "enable_dress_code", nullable = false)
    private boolean enableDressCode;

    @Column(name = "enable_gift_registry", nullable = false)
    private boolean enableGiftRegistry;

    @Column(name = "enable_meal_preference", nullable = false)
    private boolean enableMealPreference;

    @Column(name = "enable_plus_one", nullable = false)
    private boolean enablePlusOne;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected EventSettings() {
    }

    private EventSettings(Event event) {
        this.id = UUID.randomUUID();
        this.event = event;
    }

    public static EventSettings fromPreset(Event event) {
        EventSettings settings = new EventSettings(event);
        settings.applyPreset(event.getType());
        return settings;
    }

    public void applyPreset(EventType eventType) {
        switch (eventType) {
            case WEDDING -> applyWeddingPreset();
            case BIRTHDAY -> applyBirthdayPreset();
            case PARTY -> applyPartyPreset();
            case CORPORATE -> applyCorporatePreset();
            case CONFERENCE -> {
                applyCorporatePreset();
                showGuestList = true;
                allowGuestComments = true;
                enablePhotoGallery = true;
            }
            case WORKSHOP -> {
                applyCorporatePreset();
                allowGuestComments = true;
                enablePhotoGallery = true;
            }
            case GRADUATION -> {
                applyPartyPreset();
                allowGuestInvites = false;
                enableGuestbook = true;
                enableGiftRegistry = true;
            }
            case RELIGIOUS -> {
                applyWeddingPreset();
                enableGiftRegistry = false;
                enablePhotoContest = false;
                enableSongRequests = false;
            }
            case SPORTS -> {
                applyPartyPreset();
                enableSongRequests = false;
                enableCheckIn = true;
                enablePhotoContest = true;
            }
            case COMMUNITY -> applyCommunityPreset();
            case MEETUP -> {
                applyCommunityPreset();
                enablePhotoContest = true;
                showGuestList = true;
            }
            case CUSTOM -> applyCustomPreset();
        }
    }

    private void applyWeddingPreset() {
        joinPolicy = JoinPolicy.LOGIN_REQUIRED;
        approvalPolicy = ApprovalPolicy.HOST_APPROVAL_REQUIRED;
        allowGuestUploads = true;
        allowGuestComments = true;
        allowGuestInvites = false;
        showGuestList = false;
        enableRsvp = true;
        enableAgenda = true;
        enableAnnouncements = true;
        enablePhotoGallery = true;
        enablePhotoContest = false;
        enablePolls = false;
        enableSongRequests = false;
        enableGuestbook = true;
        enableCheckIn = false;
        enableFeedbackForm = false;
        enableDressCode = true;
        enableGiftRegistry = true;
        enableMealPreference = true;
        enablePlusOne = true;
    }

    private void applyBirthdayPreset() {
        joinPolicy = JoinPolicy.GUEST_MODE_ALLOWED;
        approvalPolicy = ApprovalPolicy.AUTO_APPROVE;
        allowGuestUploads = true;
        allowGuestComments = true;
        allowGuestInvites = true;
        showGuestList = true;
        enableRsvp = true;
        enableAgenda = true;
        enableAnnouncements = true;
        enablePhotoGallery = true;
        enablePhotoContest = true;
        enablePolls = true;
        enableSongRequests = true;
        enableGuestbook = true;
        enableCheckIn = false;
        enableFeedbackForm = false;
        enableDressCode = false;
        enableGiftRegistry = false;
        enableMealPreference = false;
        enablePlusOne = true;
    }

    private void applyPartyPreset() {
        applyBirthdayPreset();
        enableGuestbook = false;
        enableDressCode = true;
    }

    private void applyCorporatePreset() {
        joinPolicy = JoinPolicy.LOGIN_REQUIRED;
        approvalPolicy = ApprovalPolicy.HOST_APPROVAL_REQUIRED;
        allowGuestUploads = false;
        allowGuestComments = false;
        allowGuestInvites = false;
        showGuestList = false;
        enableRsvp = true;
        enableAgenda = true;
        enableAnnouncements = true;
        enablePhotoGallery = false;
        enablePhotoContest = false;
        enablePolls = true;
        enableSongRequests = false;
        enableGuestbook = false;
        enableCheckIn = true;
        enableFeedbackForm = true;
        enableDressCode = false;
        enableGiftRegistry = false;
        enableMealPreference = true;
        enablePlusOne = false;
    }

    private void applyCommunityPreset() {
        joinPolicy = JoinPolicy.GUEST_MODE_ALLOWED;
        approvalPolicy = ApprovalPolicy.AUTO_APPROVE;
        allowGuestUploads = true;
        allowGuestComments = true;
        allowGuestInvites = true;
        showGuestList = true;
        enableRsvp = true;
        enableAgenda = true;
        enableAnnouncements = true;
        enablePhotoGallery = true;
        enablePhotoContest = false;
        enablePolls = true;
        enableSongRequests = false;
        enableGuestbook = false;
        enableCheckIn = true;
        enableFeedbackForm = true;
        enableDressCode = false;
        enableGiftRegistry = false;
        enableMealPreference = false;
        enablePlusOne = false;
    }

    private void applyCustomPreset() {
        joinPolicy = JoinPolicy.LOGIN_REQUIRED;
        approvalPolicy = ApprovalPolicy.AUTO_APPROVE;
        allowGuestUploads = true;
        allowGuestComments = true;
        allowGuestInvites = false;
        showGuestList = false;
        enableRsvp = true;
        enableAgenda = true;
        enableAnnouncements = true;
        enablePhotoGallery = true;
        enablePhotoContest = false;
        enablePolls = false;
        enableSongRequests = false;
        enableGuestbook = false;
        enableCheckIn = false;
        enableFeedbackForm = false;
        enableDressCode = false;
        enableGiftRegistry = false;
        enableMealPreference = false;
        enablePlusOne = false;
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

    public JoinPolicy getJoinPolicy() {
        return joinPolicy;
    }

    public void setJoinPolicy(JoinPolicy joinPolicy) {
        this.joinPolicy = joinPolicy;
    }

    public ApprovalPolicy getApprovalPolicy() {
        return approvalPolicy;
    }

    public void setApprovalPolicy(ApprovalPolicy approvalPolicy) {
        this.approvalPolicy = approvalPolicy;
    }

    public boolean isAllowGuestUploads() {
        return allowGuestUploads;
    }

    public void setAllowGuestUploads(boolean allowGuestUploads) {
        this.allowGuestUploads = allowGuestUploads;
    }

    public boolean isAllowGuestComments() {
        return allowGuestComments;
    }

    public void setAllowGuestComments(boolean allowGuestComments) {
        this.allowGuestComments = allowGuestComments;
    }

    public boolean isAllowGuestInvites() {
        return allowGuestInvites;
    }

    public void setAllowGuestInvites(boolean allowGuestInvites) {
        this.allowGuestInvites = allowGuestInvites;
    }

    public boolean isShowGuestList() {
        return showGuestList;
    }

    public void setShowGuestList(boolean showGuestList) {
        this.showGuestList = showGuestList;
    }

    public boolean isEnableRsvp() {
        return enableRsvp;
    }

    public void setEnableRsvp(boolean enableRsvp) {
        this.enableRsvp = enableRsvp;
    }

    public boolean isEnableAgenda() {
        return enableAgenda;
    }

    public void setEnableAgenda(boolean enableAgenda) {
        this.enableAgenda = enableAgenda;
    }

    public boolean isEnableAnnouncements() {
        return enableAnnouncements;
    }

    public void setEnableAnnouncements(boolean enableAnnouncements) {
        this.enableAnnouncements = enableAnnouncements;
    }

    public boolean isEnablePhotoGallery() {
        return enablePhotoGallery;
    }

    public void setEnablePhotoGallery(boolean enablePhotoGallery) {
        this.enablePhotoGallery = enablePhotoGallery;
    }

    public boolean isEnablePhotoContest() {
        return enablePhotoContest;
    }

    public void setEnablePhotoContest(boolean enablePhotoContest) {
        this.enablePhotoContest = enablePhotoContest;
    }

    public boolean isEnablePolls() {
        return enablePolls;
    }

    public void setEnablePolls(boolean enablePolls) {
        this.enablePolls = enablePolls;
    }

    public boolean isEnableSongRequests() {
        return enableSongRequests;
    }

    public void setEnableSongRequests(boolean enableSongRequests) {
        this.enableSongRequests = enableSongRequests;
    }

    public boolean isEnableGuestbook() {
        return enableGuestbook;
    }

    public void setEnableGuestbook(boolean enableGuestbook) {
        this.enableGuestbook = enableGuestbook;
    }

    public boolean isEnableCheckIn() {
        return enableCheckIn;
    }

    public void setEnableCheckIn(boolean enableCheckIn) {
        this.enableCheckIn = enableCheckIn;
    }

    public boolean isEnableFeedbackForm() {
        return enableFeedbackForm;
    }

    public void setEnableFeedbackForm(boolean enableFeedbackForm) {
        this.enableFeedbackForm = enableFeedbackForm;
    }

    public boolean isEnableDressCode() {
        return enableDressCode;
    }

    public void setEnableDressCode(boolean enableDressCode) {
        this.enableDressCode = enableDressCode;
    }

    public boolean isEnableGiftRegistry() {
        return enableGiftRegistry;
    }

    public void setEnableGiftRegistry(boolean enableGiftRegistry) {
        this.enableGiftRegistry = enableGiftRegistry;
    }

    public boolean isEnableMealPreference() {
        return enableMealPreference;
    }

    public void setEnableMealPreference(boolean enableMealPreference) {
        this.enableMealPreference = enableMealPreference;
    }

    public boolean isEnablePlusOne() {
        return enablePlusOne;
    }

    public void setEnablePlusOne(boolean enablePlusOne) {
        this.enablePlusOne = enablePlusOne;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
