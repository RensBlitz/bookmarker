package com.example.bookmarkintel.service;

import com.example.bookmarkintel.model.*;
import com.example.bookmarkintel.repo.BookmarkAnalysisRepository;
import com.example.bookmarkintel.repo.BookmarkEnrichmentRepository;
import com.example.bookmarkintel.repo.BookmarkRepository;
import com.example.bookmarkintel.util.UrlNormalizer;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class BookmarkService {

    private final BookmarkRepository bookmarkRepository;
    private final BookmarkAnalysisRepository analysisRepository;
    private final BookmarkEnrichmentRepository enrichmentRepository;
    private final MockAnalysisService analysisService;
    private final MockEnrichmentService enrichmentService;

    public BookmarkService(BookmarkRepository bookmarkRepository,
                           BookmarkAnalysisRepository analysisRepository,
                           BookmarkEnrichmentRepository enrichmentRepository,
                           MockAnalysisService analysisService,
                           MockEnrichmentService enrichmentService) {
        this.bookmarkRepository = bookmarkRepository;
        this.analysisRepository = analysisRepository;
        this.enrichmentRepository = enrichmentRepository;
        this.analysisService = analysisService;
        this.enrichmentService = enrichmentService;
    }

    @Transactional
    public Bookmark share(String url, String title, String sourceApp) {
        String normalized = UrlNormalizer.normalize(url);
        String domain = UrlNormalizer.extractDomain(normalized);
        Bookmark bookmark = bookmarkRepository.findByUrlNormalized(normalized)
                .orElseGet(() -> {
                    Bookmark b = new Bookmark();
                    b.setUrl(url);
                    b.setUrlNormalized(normalized);
                    b.setDomain(domain);
                    b.setTitle(title);
                    b.setSourceApp(sourceApp);
                    b.setStatus(BookmarkStatus.RECEIVED);
                    return b;
                });
        // If existing, update fields that might change
        bookmark.setUrl(url);
        if (title != null && !title.isBlank()) {
            bookmark.setTitle(title);
        }
        if (sourceApp != null && !sourceApp.isBlank()) {
            bookmark.setSourceApp(sourceApp);
        }
        bookmark = bookmarkRepository.save(bookmark);

        // Analysis upsert
        BookmarkAnalysis analysisExisting = analysisRepository.findById(bookmark.getId()).orElse(null);
        BookmarkAnalysis analysis = (analysisExisting != null) ? analysisExisting : new BookmarkAnalysis();
        BookmarkAnalysis generated = analysisService.analyze(bookmark);
        analysis.setBookmark(bookmark);
        analysis.setSummary(generated.getSummary());
        analysis.setTopic(generated.getTopic());
        analysis.setEntitiesJson(generated.getEntitiesJson());
        analysis.setCategoriesJson(generated.getCategoriesJson());
        analysis.setSuggestedTagsJson(generated.getSuggestedTagsJson());
        analysis.setLanguage(generated.getLanguage());
        analysis.setConfidence(generated.getConfidence());
        analysis.setRawJson(generated.getRawJson());
        analysisRepository.save(analysis);
        bookmark.setStatus(BookmarkStatus.ANALYZED);
        bookmarkRepository.save(bookmark);

        // Enrichment: replace existing
        enrichmentRepository.deleteAll(enrichmentRepository.findByBookmarkIdOrderByRankAsc(bookmark.getId()));
        List<String> entities = parseArray(analysis.getEntitiesJson());
        List<BookmarkEnrichment> enrichments = enrichmentService.enrich(bookmark, analysis.getTopic(), entities);
        enrichmentRepository.saveAll(enrichments);
        bookmark.setStatus(BookmarkStatus.ENRICHED);
        bookmarkRepository.save(bookmark);

        return bookmark;
    }

    private List<String> parseArray(String jsonArray) {
        if (jsonArray == null || jsonArray.isBlank()) return Collections.emptyList();
        String trimmed = jsonArray.trim();
        if (!trimmed.startsWith("[") || !trimmed.endsWith("]")) return Collections.emptyList();
        String body = trimmed.substring(1, trimmed.length() - 1).trim();
        if (body.isEmpty()) return Collections.emptyList();
        String[] parts = body.split(",");
        List<String> list = new ArrayList<>();
        for (String part : parts) {
            String p = part.trim();
            if (p.startsWith("\"") && p.endsWith("\"")) {
                p = p.substring(1, p.length() - 1);
            }
            list.add(p);
        }
        return list;
    }
}