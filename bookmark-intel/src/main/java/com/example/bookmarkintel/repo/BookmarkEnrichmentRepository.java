package com.example.bookmarkintel.repo;

import com.example.bookmarkintel.model.BookmarkEnrichment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookmarkEnrichmentRepository extends JpaRepository<BookmarkEnrichment, Long> {
    List<BookmarkEnrichment> findByBookmarkIdOrderByRankAsc(Long bookmarkId);
}