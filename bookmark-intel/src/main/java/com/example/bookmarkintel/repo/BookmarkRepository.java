package com.example.bookmarkintel.repo;

import com.example.bookmarkintel.model.Bookmark;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BookmarkRepository extends JpaRepository<Bookmark, Long> {
    Optional<Bookmark> findByUrlNormalized(String urlNormalized);
}