package com.example.bookmarkintel.repo;

import com.example.bookmarkintel.model.BookmarkAnalysis;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookmarkAnalysisRepository extends JpaRepository<BookmarkAnalysis, Long> {
}