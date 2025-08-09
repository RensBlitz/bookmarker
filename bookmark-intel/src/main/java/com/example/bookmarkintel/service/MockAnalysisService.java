package com.example.bookmarkintel.service;

import com.example.bookmarkintel.config.FeatureProperties;
import com.example.bookmarkintel.model.Bookmark;
import com.example.bookmarkintel.model.BookmarkAnalysis;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;

@Service
public class MockAnalysisService {

    private final FeatureProperties featureProperties;

    public MockAnalysisService(FeatureProperties featureProperties) {
        this.featureProperties = featureProperties;
    }

    public BookmarkAnalysis analyze(Bookmark bookmark) {
        if (featureProperties.getAi().isEnabled()) {
            throw new IllegalStateException("AI feature flag enabled but no real AI client configured");
        }
        String seed = bookmark.getUrlNormalized() + "|" + Optional.ofNullable(bookmark.getTitle()).orElse("");
        int hash = Math.abs(Arrays.hashCode(sha256(seed)));
        String topic = pickTopic(hash);
        List<String> entities = Arrays.asList(
                (bookmark.getDomain() + "-entityA").toLowerCase(Locale.ROOT),
                (bookmark.getDomain() + "-entityB").toLowerCase(Locale.ROOT)
        );
        List<String> categories = Arrays.asList("general", topic.toLowerCase(Locale.ROOT));
        List<String> tags = Arrays.asList(topic.toLowerCase(Locale.ROOT), bookmark.getDomain());
        String language = "en";
        double confidence = ((hash % 50) + 50) / 100.0; // 0.5 - 0.99
        String summary = "Summary for " + bookmark.getUrlNormalized() + " about " + topic;

        BookmarkAnalysis analysis = new BookmarkAnalysis();
        analysis.setBookmark(bookmark);
        analysis.setSummary(summary);
        analysis.setTopic(topic);
        analysis.setEntitiesJson(toJsonArray(entities));
        analysis.setCategoriesJson(toJsonArray(categories));
        analysis.setSuggestedTagsJson(toJsonArray(tags));
        analysis.setLanguage(language);
        analysis.setConfidence(confidence);
        analysis.setRawJson("{\"mock\":true,\"seed\":" + hash + "}");
        return analysis;
    }

    private byte[] sha256(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return md.digest(input.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException e) {
            return input.getBytes(StandardCharsets.UTF_8);
        }
    }

    private String pickTopic(int hash) {
        String[] topics = {"Technology","Science","Finance","Health","Art","Sports","Politics"};
        return topics[hash % topics.length];
    }

    private String toJsonArray(List<String> items) {
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append("\"").append(items.get(i).replace("\"","\\\"")).append("\"");
        }
        sb.append("]");
        return sb.toString();
    }
}