package com.kla.bip.repository;

import com.kla.bip.entity.Article;
import com.kla.bip.enums.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ArticleRepository extends JpaRepository<Article, Long> {

    List<Article> findByVisibleTrue();

    List<Article> findByStatus(Status status);

    List<Article> findByAuthor_Username(String username);

    List<Article> findBySubsection_Section_Slug(String slug);

    List<Article> findAll();

    List<Article> findByTitleContainingIgnoreCaseAndVisibleTrueAndStatus(String title, Status status);

}
