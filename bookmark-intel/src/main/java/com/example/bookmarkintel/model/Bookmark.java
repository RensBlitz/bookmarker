package com.example.bookmarkintel.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "bookmarks", indexes = {
        @Index(name = "idx_bookmark_url_norm", columnList = "url_normalized", unique = true),
        @Index(name = "idx_bookmark_domain", columnList = "domain")
})
public class Bookmark {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 2048)
    private String url;

    @Column(name = "url_normalized", nullable = false, length = 2048, unique = true)
    private String urlNormalized;

    @Column(nullable = false, length = 255)
    private String domain;

    @Column(length = 512)
    private String title;

    @Column(length = 128)
    private String sourceApp;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private BookmarkStatus status = BookmarkStatus.RECEIVED;

    @Column(nullable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    @PrePersist
    public void prePersist() {
        Instant now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = Instant.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }

    public String getUrlNormalized() { return urlNormalized; }
    public void setUrlNormalized(String urlNormalized) { this.urlNormalized = urlNormalized; }

    public String getDomain() { return domain; }
    public void setDomain(String domain) { this.domain = domain; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getSourceApp() { return sourceApp; }
    public void setSourceApp(String sourceApp) { this.sourceApp = sourceApp; }

    public BookmarkStatus getStatus() { return status; }
    public void setStatus(BookmarkStatus status) { this.status = status; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}