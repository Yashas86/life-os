package com.lifeos.inbox;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "inbox_items")
public class InboxItem {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "title", nullable = false, length = 255)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(name = "space", nullable = false, length = 50)
    private InboxSpace space;

    @Enumerated(EnumType.STRING)
    @Column(name = "source_type", nullable = false, length = 50)
    private InboxSourceType sourceType;

    @Column(name = "raw_content", nullable = false, columnDefinition = "TEXT")
    private String rawContent;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private InboxStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected InboxItem() {
        // Required by JPA/Hibernate to instantiate rows read from PostgreSQL
    }

    public InboxItem(String title, InboxSpace space, InboxSourceType sourceType, String rawContent) {
        this.title = title;
        this.space = (space != null) ? space : InboxSpace.PERSONAL;
        this.sourceType = sourceType;
        this.rawContent = rawContent;
        this.status = InboxStatus.CAPTURED;
    }

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
        if (this.space == null) {
            this.space = InboxSpace.PERSONAL;
        }
        if (this.status == null) {
            this.status = InboxStatus.CAPTURED;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public InboxSpace getSpace() {
        return space;
    }

    public InboxSourceType getSourceType() {
        return sourceType;
    }

    public String getRawContent() {
        return rawContent;
    }

    public InboxStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
    public void markUnderstood() {
        this.status = InboxStatus.UNDERSTOOD;
    }
}