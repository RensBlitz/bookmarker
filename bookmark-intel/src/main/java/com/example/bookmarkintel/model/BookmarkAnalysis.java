package com.example.bookmarkintel.model;

import jakarta.persistence.*;

@Entity
@Table(name = "bookmark_analysis")
public class BookmarkAnalysis {

    @Id
    @Column(name = "bookmark_id")
    private Long bookmarkId;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "bookmark_id")
    private Bookmark bookmark;

    @Column(columnDefinition = "TEXT")
    private String summary;

    @Column(length = 255)
    private String topic;

    @Column(columnDefinition = "TEXT")
    private String entitiesJson;

    @Column(columnDefinition = "TEXT")
    private String categoriesJson;

    @Column(columnDefinition = "TEXT")
    private String suggestedTagsJson;

    @Column(length = 32)
    private String language;

    private double confidence;

    @Column(columnDefinition = "TEXT")
    private String rawJson;

    public Long getBookmarkId() { return bookmarkId; }
    public void setBookmarkId(Long bookmarkId) { this.bookmarkId = bookmarkId; }

    public Bookmark getBookmark() { return bookmark; }
    public void setBookmark(Bookmark bookmark) { this.bookmark = bookmark; }

    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }

    public String getTopic() { return topic; }
    public void setTopic(String topic) { this.topic = topic; }

    public String getEntitiesJson() { return entitiesJson; }
    public void setEntitiesJson(String entitiesJson) { this.entitiesJson = entitiesJson; }

    public String getCategoriesJson() { return categoriesJson; }
    public void setCategoriesJson(String categoriesJson) { this.categoriesJson = categoriesJson; }

    public String getSuggestedTagsJson() { return suggestedTagsJson; }
    public void setSuggestedTagsJson(String suggestedTagsJson) { this.suggestedTagsJson = suggestedTagsJson; }

    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }

    public double getConfidence() { return confidence; }
    public void setConfidence(double confidence) { this.confidence = confidence; }

    public String getRawJson() { return rawJson; }
    public void setRawJson(String rawJson) { this.rawJson = rawJson; }
}