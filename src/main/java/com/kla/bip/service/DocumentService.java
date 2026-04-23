package com.kla.bip.service;

import com.kla.bip.entity.Article;
import com.kla.bip.entity.Document;
import com.kla.bip.entity.User;
import com.kla.bip.enums.Action;
import com.kla.bip.repository.DocumentRepository;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Service
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public DocumentService(DocumentRepository documentRepository) {
        this.documentRepository = documentRepository;
    }

    public List<Document> findAll() {
        List<Document> documents = documentRepository.findAll();
        System.out.println("DocumentService: znaleziono dokumentów: " + documents.size());
        return documents;
    }

    public List<Document> findByArticleId(Long articleId) {
        return documentRepository.findByArticle_Id(articleId);
    }

    public List<Document> findByFileType(String fileType) {
        return documentRepository.findByFileType(fileType);
    }

    public List<Document> searchByFileName(String keyword) {
        return documentRepository.findByFileNameContainingIgnoreCase(keyword);
    }

    public Optional<Document> findById(Long id) {
        return documentRepository.findById(id);
    }

    private String documentDetails(Document doc) {
        if (doc == null) return "Brak danych dokumentu";

        return "ID: " + doc.getId() + "\n" +
                "Nazwa pliku: " + doc.getFileName() + "\n" +
                "Typ pliku: " + (doc.getFileType() != null ? doc.getFileType() : "-") + "\n" +
                "Ścieżka przechowywania: " + doc.getStoragePath() + "\n" +
                "Data dodania: " + (doc.getUploadedAt() != null ? doc.getUploadedAt().format(formatter) : "-") + "\n" +
                "Powiązany artykuł ID: " + (doc.getArticle() != null ? doc.getArticle().getId() : "-") + "\n" +
                "Powiązany artykuł Tytuł: " + (doc.getArticle() != null ? doc.getArticle().getTitle() : "-");
    }

    public void deleteById(Long id, User actingUser, AuditLogService auditLogService) {
        documentRepository.findById(id).ifPresent(doc -> {
            String details = documentDetails(doc);

            documentRepository.delete(doc);

            auditLogService.log(actingUser, Action.DOCUMENT_DELETED, "Document", doc.getId(),
                    "Usunięto dokument o ID: " + doc.getId() + ".\n\nSzczegóły dokumentu:\n" + details);
        });
    }

    public Optional<ResponseEntity<Resource>> downloadDocument(Long id) {
        return documentRepository.findById(id).map(document -> {
            try {
                String relativePath = document.getStoragePath();

                Resource resource = new ClassPathResource("static/" + relativePath);

                if (!resource.exists() || !resource.isReadable()) {
                    System.out.println("❌ Plik nie istnieje lub jest nieczytelny: " + relativePath);
                    return ResponseEntity.notFound().build();
                }

                MediaType mediaType = MediaType.APPLICATION_OCTET_STREAM;
                if (document.getFileType() != null) {
                    try {
                        mediaType = MediaType.parseMediaType(document.getFileType());
                    } catch (Exception ignored) {}
                }

                return ResponseEntity.ok()
                        .header(HttpHeaders.CONTENT_DISPOSITION,
                                "attachment; filename=\"" + document.getFileName() + "\"")
                        .contentType(mediaType)
                        .body(resource);

            } catch (Exception e) {
                e.printStackTrace();
                return ResponseEntity.internalServerError().build();
            }
        });
    }

}