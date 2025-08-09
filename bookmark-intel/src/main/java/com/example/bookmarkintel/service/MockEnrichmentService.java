package com.example.bookmarkintel.service;

import com.example.bookmarkintel.config.FeatureProperties;
import com.example.bookmarkintel.model.Bookmark;
import com.example.bookmarkintel.model.BookmarkEnrichment;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
public class MockEnrichmentService {

    private final FeatureProperties featureProperties;

    public MockEnrichmentService(FeatureProperties featureProperties) {
        this.featureProperties = featureProperties;
    }

    public List<BookmarkEnrichment> enrich(Bookmark bookmark, String topic, List<String> entities) {
        if (featureProperties.getExa().isEnabled()) {
            throw new IllegalStateException("EXA feature flag enabled but no real client configured");
        }
        List<BookmarkEnrichment> results = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            BookmarkEnrichment e = new BookmarkEnrichment();
            e.setBookmark(bookmark);
            e.setProvider("exa");
            e.setRank(i);
            String entitySeed = entities.isEmpty() ? topic : entities.get(i % entities.size());
            e.setTitle("Related " + topic + " #" + i + " - " + entitySeed);
            e.setUrl("https://example.com/" + topic.toLowerCase(Locale.ROOT) + "/" + i);
            e.setSnippet("Snippet about " + topic + " using " + entitySeed);
            e.setPublishedAt(Instant.now().minus(i, ChronoUnit.DAYS));
            e.setRawJson("{\"mock\":true,\"rank\":" + i + "}");
            results.add(e);
        }
        return results;
    }
}