package com.kla.bip.controller;

import com.kla.bip.entity.Article;
import com.kla.bip.entity.Document;
import com.kla.bip.entity.Subsection;
import com.kla.bip.service.ArticleService;
import com.kla.bip.service.DocumentService;
import com.kla.bip.service.SubsectionService;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseBody;

import java.io.FileNotFoundException;
import java.nio.file.Path;
import java.nio.file.Paths;

@Controller
public class SubsectionController {

    private final SubsectionService subsectionService;
    private final ArticleService articleService;
    private final DocumentService documentService;

    public SubsectionController(SubsectionService subsectionService, ArticleService articleService, DocumentService documentService) {
        this.subsectionService = subsectionService;
        this.articleService = articleService;
        this.documentService = documentService;
    }

    @GetMapping("/sections/{sectionSlug}/{subSlug}")
    public String showSubsection(@PathVariable String sectionSlug,
                                 @PathVariable String subSlug,
                                 Model model) {
        Subsection subsection = subsectionService.findBySlug(subSlug);
        model.addAttribute("subsection", subsection);
        return "subsection";
    }

    @GetMapping("/sections/{sectionSlug}/{subSlug}/articles/{id}")
    public String showArticleInSubsection(@PathVariable String sectionSlug,
                                          @PathVariable String subSlug,
                                          @PathVariable Long id,
                                          Model model) {
        Article article = articleService.findById(id).orElseThrow(() -> new IllegalArgumentException("Nie znaleziono artykułu"));
        model.addAttribute("article", article);
        return "article";
    }

    @GetMapping("/sections/{sectionSlug}/{subSlug}/articles/{articleId}/files/{fileId}")
    @ResponseBody
    public ResponseEntity<Resource> downloadFile(@PathVariable Long fileId) {
        Document document = documentService.findById(fileId)
                .orElseThrow(() -> new IllegalArgumentException("❌ Nie znaleziono pliku"));

        try {
            String storagePath = document.getStoragePath().startsWith("/")
                    ? document.getStoragePath().substring(1)
                    : document.getStoragePath();

            Path filePath = Path.of(System.getProperty("user.dir")).resolve(storagePath);
            Resource resource = new org.springframework.core.io.FileSystemResource(filePath);

            if (!resource.exists() || !resource.isReadable()) {
                System.out.println("❌ Plik nie istnieje lub nieczytelny: " + filePath);
                return ResponseEntity.notFound().build();
            }

            MediaType mediaType;
            try {
                mediaType = MediaType.parseMediaType(document.getFileType());
            } catch (Exception e) {
                mediaType = MediaType.APPLICATION_OCTET_STREAM;
            }

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\"" + document.getFileName() + "\"")
                    .contentType(mediaType)
                    .body(resource);

        } catch (Exception e) {
            throw new RuntimeException("Błąd podczas pobierania pliku", e);
        }
    }
}


