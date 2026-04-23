package com.kla.bip.repository;

import com.kla.bip.entity.Document;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DocumentRepository extends JpaRepository<Document, Long> {

    List<Document> findByArticle_Id(Long articleId);

    List<Document> findByFileType(String fileType);

    List<Document> findByFileNameContainingIgnoreCase(String keyword);

    List<Document> findAll();
}