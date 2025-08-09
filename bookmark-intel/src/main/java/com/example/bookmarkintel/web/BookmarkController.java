package com.example.bookmarkintel.web;

import com.example.bookmarkintel.model.Bookmark;
import com.example.bookmarkintel.model.BookmarkAnalysis;
import com.example.bookmarkintel.model.BookmarkEnrichment;
import com.example.bookmarkintel.repo.BookmarkAnalysisRepository;
import com.example.bookmarkintel.repo.BookmarkEnrichmentRepository;
import com.example.bookmarkintel.repo.BookmarkRepository;
import com.example.bookmarkintel.service.BookmarkService;
import com.example.bookmarkintel.web.dto.ShareRequest;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@Controller
public class BookmarkController {

    private final BookmarkService bookmarkService;
    private final BookmarkRepository bookmarkRepository;
    private final BookmarkAnalysisRepository analysisRepository;
    private final BookmarkEnrichmentRepository enrichmentRepository;

    public BookmarkController(BookmarkService bookmarkService,
                              BookmarkRepository bookmarkRepository,
                              BookmarkAnalysisRepository analysisRepository,
                              BookmarkEnrichmentRepository enrichmentRepository) {
        this.bookmarkService = bookmarkService;
        this.bookmarkRepository = bookmarkRepository;
        this.analysisRepository = analysisRepository;
        this.enrichmentRepository = enrichmentRepository;
    }

    @PostMapping(path = "/api/bookmarks/share", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public Map<String, Object> share(@Valid @RequestBody ShareRequest request) {
        Bookmark b = bookmarkService.share(request.getUrl(), request.getTitle(), request.getSourceApp());
        return toBookmarkResponse(b);
    }

    @GetMapping(path = "/api/bookmarks/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public Map<String, Object> get(@PathVariable Long id) {
        Bookmark b = bookmarkRepository.findById(id).orElseThrow();
        return toBookmarkDetailResponse(b);
    }

    @GetMapping(path = "/api/bookmarks", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public List<Map<String, Object>> list() {
        List<Bookmark> all = bookmarkRepository.findAll();
        List<Map<String, Object>> resp = new ArrayList<>();
        for (Bookmark b : all) {
            Map<String, Object> item = toBookmarkResponse(b);
            resp.add(item);
        }
        return resp;
    }

    @PostMapping(path = "/share-target", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public String shareTarget(@RequestBody MultiValueMap<String, String> form, Model model) {
        String url = form.getFirst("url");
        String title = Optional.ofNullable(form.getFirst("title")).orElse(form.getFirst("text"));
        Bookmark b = bookmarkService.share(url, title, "pwa-share");
        return "redirect:/";
    }

    @GetMapping("/")
    public String home(Model model) {
        List<Bookmark> bookmarks = bookmarkRepository.findAll();
        Map<Long, BookmarkAnalysis> analyses = new HashMap<>();
        for (Bookmark b : bookmarks) {
            analysisRepository.findById(b.getId()).ifPresent(a -> analyses.put(b.getId(), a));
        }
        model.addAttribute("bookmarks", bookmarks);
        model.addAttribute("analyses", analyses);
        return "index";
    }

    private Map<String, Object> toBookmarkResponse(Bookmark b) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", b.getId());
        map.put("url", b.getUrl());
        map.put("urlNormalized", b.getUrlNormalized());
        map.put("domain", b.getDomain());
        map.put("title", b.getTitle());
        map.put("sourceApp", b.getSourceApp());
        map.put("status", b.getStatus().name());
        analysisRepository.findById(b.getId()).ifPresent(a -> map.put("summary", a.getSummary()));
        List<BookmarkEnrichment> enrich = enrichmentRepository.findByBookmarkIdOrderByRankAsc(b.getId());
        List<Map<String, Object>> top = new ArrayList<>();
        for (BookmarkEnrichment e : enrich) {
            Map<String, Object> em = new LinkedHashMap<>();
            em.put("rank", e.getRank());
            em.put("title", e.getTitle());
            em.put("url", e.getUrl());
            top.add(em);
            if (top.size() >= 3) break;
        }
        map.put("topEnrichments", top);
        return map;
    }

    private Map<String, Object> toBookmarkDetailResponse(Bookmark b) {
        Map<String, Object> map = toBookmarkResponse(b);
        analysisRepository.findById(b.getId()).ifPresent(a -> {
            map.put("analysis", Map.of(
                    "summary", a.getSummary(),
                    "topic", a.getTopic(),
                    "entitiesJson", a.getEntitiesJson(),
                    "categoriesJson", a.getCategoriesJson(),
                    "suggestedTagsJson", a.getSuggestedTagsJson(),
                    "language", a.getLanguage(),
                    "confidence", a.getConfidence(),
                    "rawJson", a.getRawJson()
            ));
        });
        List<BookmarkEnrichment> enrich = enrichmentRepository.findByBookmarkIdOrderByRankAsc(b.getId());
        List<Map<String, Object>> items = new ArrayList<>();
        for (BookmarkEnrichment e : enrich) {
            Map<String, Object> em = new LinkedHashMap<>();
            em.put("provider", e.getProvider());
            em.put("rank", e.getRank());
            em.put("title", e.getTitle());
            em.put("url", e.getUrl());
            em.put("snippet", e.getSnippet());
            em.put("publishedAt", e.getPublishedAt());
            em.put("rawJson", e.getRawJson());
            items.add(em);
        }
        map.put("enrichments", items);
        return map;
    }
}