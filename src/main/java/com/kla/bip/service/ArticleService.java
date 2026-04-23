package com.kla.bip.service;

import com.kla.bip.entity.*;
import com.kla.bip.enums.Action;
import com.kla.bip.enums.Status;
import com.kla.bip.repository.ArticleHistoryRepository;
import com.kla.bip.repository.ArticleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class ArticleService {

    private final ArticleRepository articleRepository;
    private final ArticleHistoryRepository articleHistoryRepository;
    private final AuditLogService auditLogService;
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public ArticleService(ArticleRepository articleRepository,
                          ArticleHistoryRepository articleHistoryRepository,
                          AuditLogService auditLogService) {
        this.articleRepository = articleRepository;
        this.articleHistoryRepository = articleHistoryRepository;
        this.auditLogService = auditLogService;
    }

    public List<Article> findAll() {
        List<Article> articles = articleRepository.findAll();
        System.out.println("ArticleService: znaleziono artykułów: " + articles.size());
        return articles;
    }

    public List<Article> findVisible() {
        return articleRepository.findByVisibleTrue();
    }

    public List<Article> findByStatus(Status status) {
        return articleRepository.findByStatus(status);
    }

    public List<Article> findByAuthorUsername(String username) {
        return articleRepository.findByAuthor_Username(username);
    }

    public List<Article> findBySectionSlug(String sectionSlug) {
        return articleRepository.findBySubsection_Section_Slug(sectionSlug);
    }

    public Optional<Article> findById(Long id) {
        return articleRepository.findById(id);
    }

    public void logAction(User user, Action action, String entity, Long entityId, String description) {
        auditLogService.log(user, action, entity, entityId, description);
    }

    @Transactional
    public Article createArticle(Article article,
                                 User author,
                                 Subsection subsection,
                                 boolean publishNow,
                                 MultipartFile[] attachments,
                                 User actingUser) throws IOException {

        article.setAuthor(author);
        article.setSubsection(subsection);
        article.setPublishedAt(LocalDateTime.now());
        article.setVisible(true);
        article.setStatus(publishNow ? Status.PUBLISHED : Status.DRAFT);

        Article savedArticle = articleRepository.save(article);

        List<Document> docs = new ArrayList<>();
        if (attachments != null && attachments.length > 0) {
            String uploadDir = "uploads/articles";
            Files.createDirectories(Path.of(uploadDir));

            for (MultipartFile file : attachments) {
                if (file == null || file.isEmpty()) continue;

                String originalName = file.getOriginalFilename();
                String safeName = UUID.randomUUID() + "_" + System.currentTimeMillis() + "_" + originalName;
                Path filePath = Path.of(uploadDir, safeName);
                Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

                Document doc = new Document();
                doc.setFileName(originalName);
                doc.setFileType(file.getContentType());
                doc.setStoragePath("/uploads/articles/" + safeName);
                doc.setUploadedAt(LocalDateTime.now());
                doc.setArticle(savedArticle);

                docs.add(doc);
            }

            if (!docs.isEmpty()) {
                savedArticle.setDocuments(new HashSet<>(docs));
                savedArticle = articleRepository.save(savedArticle);

                for (Document newDoc : savedArticle.getDocuments()) {
                    auditLogService.log(
                            actingUser,
                            Action.DOCUMENT_ADDED,
                            "Article",
                            savedArticle.getId(),
                            "Dodano dokument '" + newDoc.getFileName() + "' o ID: " + newDoc.getId() +
                                    " do artykułu o ID: " + savedArticle.getId()
                    );
                }
            }
        }

        String articleInfo = articleDetails(savedArticle);
        auditLogService.log(actingUser, Action.CREATE, "Article", savedArticle.getId(),
                "Dodano artykuł o ID: " + savedArticle.getId() + ". \n\nSzczegóły:\n" + articleInfo);

        return savedArticle;
    }

    @Transactional
    public Optional<Article> update(Long id, Article updatedArticle, User actingUser) {
        return articleRepository.findById(id).map(existing -> {
            ArticleHistory history = new ArticleHistory();
            history.setArticleId(existing.getId());
            history.setTitle(existing.getTitle());
            history.setContent(existing.getContent());
            history.setStatus(existing.getStatus());
            history.setVisible(existing.isVisible());
            history.setPublishedAt(existing.getPublishedAt());
            history.setUpdatedAt(existing.getUpdatedAt());
            history.setAuthor(existing.getAuthor());
            history.setUser(actingUser);

            articleHistoryRepository.save(history);

            existing.setTitle(updatedArticle.getTitle());
            existing.setContent(updatedArticle.getContent());
            existing.setStatus(updatedArticle.getStatus());
            existing.setVisible(updatedArticle.isVisible());
            existing.setSubsection(updatedArticle.getSubsection());
            existing.setUpdatedAt(LocalDateTime.now());

            Article saved = articleRepository.save(existing);

            auditLogService.log(actingUser, Action.UPDATE, "Article", saved.getId(),
                    "Aktualizacja artykułu o ID: " + saved.getId());

            return saved;
        });
    }

    @Transactional
    public void deleteById(Long id, User actingUser) {
        articleRepository.findById(id).ifPresent(article -> {

            ArticleHistory history = new ArticleHistory();
            history.setArticleId(article.getId());
            history.setTitle(article.getTitle());
            history.setContent(article.getContent());
            history.setStatus(article.getStatus());
            history.setVisible(article.isVisible());
            history.setPublishedAt(article.getPublishedAt());
            history.setUpdatedAt(article.getUpdatedAt());
            history.setAuthor(article.getAuthor());
            history.setUser(actingUser);
            history.setTimestamp(LocalDateTime.now());

            articleHistoryRepository.save(history);

            String beforeDelete = articleDetails(article);

            articleRepository.delete(article);

            auditLogService.log(actingUser, Action.DELETE, "Article", article.getId(),
                    "Usunięto artykuł o ID: " + article.getId() + "." +
                            "\n\nStan przed usunięciem:\n" + beforeDelete);
        });
    }

    @Transactional
    public List<Document> convertToDocuments(MultipartFile[] attachments, User actingUser, Article article) {
        if (attachments == null || attachments.length == 0) {
            return article.getDocuments() != null ? new ArrayList<>(article.getDocuments()) : new ArrayList<>();
        }

        String uploadDir = "uploads/articles";
        File dir = new File(uploadDir);
        if (!dir.exists()) dir.mkdirs();

        List<Document> newlyAddedDocs = new ArrayList<>();

        for (MultipartFile file : attachments) {
            if (file == null || file.isEmpty()) continue;

            try {
                String originalName = file.getOriginalFilename();
                String safeName = UUID.randomUUID() + "_" + System.currentTimeMillis() + "_" + originalName;
                Path filePath = Path.of(uploadDir, safeName);
                Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

                Document doc = new Document();
                doc.setFileName(originalName);
                doc.setFileType(file.getContentType());
                doc.setStoragePath("/uploads/articles/" + safeName);
                doc.setUploadedAt(LocalDateTime.now());
                doc.setArticle(article);

                newlyAddedDocs.add(doc);

            } catch (IOException e) {
                System.out.println("❌ Błąd zapisu pliku: " + file.getOriginalFilename());
                e.printStackTrace();
            }
        }

        if (!newlyAddedDocs.isEmpty()) {
            if (article.getDocuments() == null) {
                article.setDocuments(new HashSet<>());
            }

            article.getDocuments().addAll(newlyAddedDocs);

            Article savedArticle = articleRepository.save(article);

            for (Document newDoc : newlyAddedDocs) {
                savedArticle.getDocuments().stream()
                        .filter(d -> d.getFileName().equals(newDoc.getFileName()) &&
                                d.getUploadedAt().equals(newDoc.getUploadedAt()))
                        .findFirst()
                        .ifPresent(d -> auditLogService.log(
                                actingUser,
                                Action.DOCUMENT_ADDED,
                                "Article",
                                savedArticle.getId(),
                                "Dodano dokument '" + d.getFileName() + "' o ID: " + d.getId() +
                                        " do artykułu o ID: " + savedArticle.getId()
                        ));
            }

            return new ArrayList<>(savedArticle.getDocuments());
        }

        return article.getDocuments() != null ? new ArrayList<>(article.getDocuments()) : new ArrayList<>();
    }



    @Transactional
    public boolean deleteDocumentFromArticle(Long articleId, Long docId, User actingUser) {
        Optional<Article> articleOpt = articleRepository.findById(articleId);
        if (articleOpt.isEmpty()) return false;

        Article article = articleOpt.get();
        Document toRemove = article.getDocuments().stream()
                .filter(doc -> doc.getId().equals(docId))
                .findFirst()
                .orElse(null);

        if (toRemove == null) return false;

        article.getDocuments().remove(toRemove);
        try {
            Files.deleteIfExists(Path.of(toRemove.getStoragePath()));
        } catch (IOException e) {
            System.out.println("❌ Błąd przy usuwaniu pliku: " + toRemove.getStoragePath());
        }

        articleRepository.save(article);

        auditLogService.log(actingUser, Action.DOCUMENT_DELETED, "Article", article.getId(),
                "Usunięto dokument '" + toRemove.getFileName() + "' o ID: " + toRemove.getId() +
                        " z artykułu o ID: " + article.getId());

        return true;
    }

    private String articleDetails(Article article) {
        if (article == null) return "Brak danych artykułu";

        String published = article.getPublishedAt() != null ? article.getPublishedAt().format(formatter) : "-";
        String updated = article.getUpdatedAt() != null ? article.getUpdatedAt().format(formatter) : "-";

        return "ID: " + article.getId() + "\n" +
                "Tytuł: " + article.getTitle() + "\n" +
                "Status: " + (article.getStatus() != null ? article.getStatus() : "-") + "\n" +
                "Widoczny: " + article.isVisible() + "\n" +
                "Autor (ID): " + (article.getAuthor() != null ? article.getAuthor().getId() : "-") + "\n" +
                "Podsekcja (ID): " + (article.getSubsection() != null ? article.getSubsection().getId() : "-") + "\n" +
                "Data publikacji: " + published + "\n" +
                "Data aktualizacji: " + updated + "\n" +
                "Liczba dokumentów: " + (article.getDocuments() != null ? article.getDocuments().size() : 0);
    }

    public List<Article> searchPublishedVisibleArticles(String query) {
        return articleRepository.findByTitleContainingIgnoreCaseAndVisibleTrueAndStatus(query, Status.PUBLISHED);
    }
}
