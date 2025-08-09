package com.example.bookmarkintel.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "bookmark_enrichment", indexes = {
        @Index(name = "idx_enrichment_bookmark", columnList = "bookmark_id"),
        @Index(name = "idx_enrichment_provider", columnList = "provider")
})
public class BookmarkEnrichment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bookmark_id", nullable = false)
    private Bookmark bookmark;

    @Column(nullable = false, length = 32)
    private String provider;

    private int rank;

    @Column(nullable = false, length = 512)
    private String title;

    @Column(nullable = false, length = 2048)
    private String url;

    @Column(columnDefinition = "TEXT")
    private String snippet;

    private Instant publishedAt;

    @Column(columnDefinition = "TEXT")
    private String rawJson;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Bookmark getBookmark() { return bookmark; }
    public void setBookmark(Bookmark bookmark) { this.bookmark = bookmark; }

    public String getProvider() { return provider; }
    public void setProvider(String provider) { this.provider = provider; }

    public int getRank() { return rank; }
    public void setRank(int rank) { this.rank = rank; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }

    public String getSnippet() { return snippet; }
    public void setSnippet(String snippet) { this.snippet = snippet; }

    public Instant getPublishedAt() { return publishedAt; }
    public void setPublishedAt(Instant publishedAt) { this.publishedAt = publishedAt; }

    public String getRawJson() { return rawJson; }
    public void setRawJson(String rawJson) { this.rawJson = rawJson; }
}