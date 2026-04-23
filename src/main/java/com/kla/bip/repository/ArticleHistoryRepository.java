package com.kla.bip.repository;

import com.kla.bip.entity.ArticleHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ArticleHistoryRepository extends JpaRepository<ArticleHistory, Long> {
    List<ArticleHistory> findAllByOrderByTimestampDesc();
    List<ArticleHistory> findByArticleIdOrderByTimestampDesc(Long articleId);
}
