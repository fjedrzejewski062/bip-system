package com.kla.bip.editor;

import com.kla.bip.entity.Article;
import com.kla.bip.entity.Document;
import com.kla.bip.entity.User;
import com.kla.bip.enums.Status;
import com.kla.bip.service.ArticleService;
import com.kla.bip.service.DocumentService;
import com.kla.bip.service.SubsectionService;
import com.kla.bip.service.UserService;
import jakarta.validation.Valid;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Controller
@RequestMapping("/editor")
public class EditorArticleController {

    private final ArticleService articleService;
    private final SubsectionService subsectionService;
    private final UserService userService;
    private final DocumentService documentService;

    public EditorArticleController(ArticleService articleService,
                                   SubsectionService subsectionService,
                                   UserService userService,
                                   DocumentService documentService) {
        this.articleService = articleService;
        this.subsectionService = subsectionService;
        this.userService = userService;
        this.documentService = documentService;
    }

    @GetMapping("/dashboard/articles")
    public String listArticles(Model model) {
        List<Article> articles = articleService.findAll();
        model.addAttribute("articles", articles);
        return "editor/editorArticleView.html";
    }

    @GetMapping("/dashboard/articles/details/{id}")
    public String articleDetails(@PathVariable Long id,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        return articleService.findById(id).map(article -> {
            model.addAttribute("article", article);
            return "editor/editorArticleDetails.html";
        }).orElseGet(() -> {
            redirectAttributes.addFlashAttribute("errorMessage", "Nie znaleziono artykułu.");
            return "redirect:/editor/dashboard/articles";
        });
    }

    @GetMapping("/dashboard/articles/create")
    public String createForm(Model model) {
        model.addAttribute("article", new Article());
        model.addAttribute("subsections", subsectionService.findAll());
        return "editor/editorArticleCreateForm.html";
    }

    @PostMapping("/dashboard/articles/create")
    public String createArticle(@Valid @ModelAttribute("article") Article article,
                                BindingResult result,
                                @AuthenticationPrincipal org.springframework.security.core.userdetails.User currentUser,
                                @RequestParam(value = "attachments", required = false) MultipartFile[] attachments,
                                RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            return "editor/editorArticleCreateForm.html";
        }

        try {
            User actingUser = userService.findByEmail(currentUser.getUsername())
                    .orElseThrow(() -> new IllegalStateException("Nie znaleziono użytkownika: " + currentUser.getUsername()));

            boolean publishNow = article.getStatus() == Status.PUBLISHED;

            articleService.createArticle(article, actingUser, article.getSubsection(), publishNow, attachments, actingUser);

            redirectAttributes.addFlashAttribute("successMessage", "Artykuł został dodany.");
            return "redirect:/editor/dashboard/articles";

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Błąd: " + e.getMessage());
            e.printStackTrace();
            return "editor/editorArticleCreateForm.html";
        }
    }


    @GetMapping("/dashboard/articles/edit/{id}")
    public String editForm(@PathVariable Long id,
                           Model model,
                           RedirectAttributes redirectAttributes) {
        return articleService.findById(id).map(article -> {
            model.addAttribute("article", article);
            model.addAttribute("subsections", subsectionService.findAll());
            return "editor/editorArticleEditForm.html";
        }).orElseGet(() -> {
            redirectAttributes.addFlashAttribute("errorMessage", "Nie znaleziono artykułu.");
            return "redirect:/editor/dashboard/articles";
        });
    }

    @PostMapping("/dashboard/articles/edit/{id}")
    public String updateArticle(@PathVariable Long id,
                                @ModelAttribute("article") Article updatedArticle,
                                BindingResult result,
                                @AuthenticationPrincipal org.springframework.security.core.userdetails.User currentUser,
                                @RequestParam("attachments") MultipartFile[] attachments,
                                RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            return "editor/editorArticleEditForm.html";
        }

        User actingUser = userService.findByEmail(currentUser.getUsername()).orElse(null);
        if (actingUser == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Nie znaleziono użytkownika.");
            return "redirect:/editor/dashboard/articles";
        }

        return articleService.findById(id).map(existing -> {
            List<Document> newDocs = articleService.convertToDocuments(attachments, actingUser, existing);
            if (newDocs != null && !newDocs.isEmpty()) {
                existing.getDocuments().addAll(newDocs);
            }

            articleService.update(id, updatedArticle, actingUser);

            redirectAttributes.addFlashAttribute("successMessage", "Artykuł został zaktualizowany.");
            return "redirect:/editor/dashboard/articles/details/" + id;
        }).orElseGet(() -> {
            redirectAttributes.addFlashAttribute("errorMessage", "Nie znaleziono artykułu.");
            return "redirect:/editor/dashboard/articles";
        });
    }

    @GetMapping("/dashboard/articles/delete/{id}")
    public String deleteArticle(@PathVariable Long id,
                                @AuthenticationPrincipal org.springframework.security.core.userdetails.User currentUser,
                                RedirectAttributes redirectAttributes) {

        User actingUser = userService.findByEmail(currentUser.getUsername()).orElse(null);

        return articleService.findById(id).map(article -> {
            if (article.getDocuments() != null) {
                article.getDocuments().forEach(doc -> {
                    try {
                        Files.deleteIfExists(Path.of(doc.getStoragePath()));
                    } catch (IOException e) {
                        System.out.println("❌ Błąd przy usuwaniu pliku: " + doc.getStoragePath());
                    }
                });
            }
            articleService.deleteById(id, actingUser);

            redirectAttributes.addFlashAttribute("successMessage", "Artykuł został usunięty.");
            return "redirect:/editor/dashboard/articles";
        }).orElseGet(() -> {
            redirectAttributes.addFlashAttribute("errorMessage", "Nie znaleziono artykułu.");
            return "redirect:/editor/dashboard/articles";
        });
    }

    @PostMapping("/dashboard/articles/{articleId}/documents/{docId}/delete")
    public String deleteDocument(@PathVariable Long articleId,
                                 @PathVariable Long docId,
                                 @AuthenticationPrincipal org.springframework.security.core.userdetails.User currentUser,
                                 RedirectAttributes redirectAttributes) {

        User actingUser = userService.findByEmail(currentUser.getUsername()).orElse(null);

        boolean deleted = articleService.deleteDocumentFromArticle(articleId, docId, actingUser);

        if (deleted) {
            redirectAttributes.addFlashAttribute("successMessage", "Załącznik został usunięty.");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Nie udało się usunąć załącznika.");
        }

        return "redirect:/editor/dashboard/articles/edit/" + articleId;
    }

    @PostMapping("/dashboard/articles/upload-image")
    @ResponseBody
    public Map<String, String> uploadImage(@RequestParam("file") MultipartFile file) throws IOException {
        Path uploadPath = Path.of("uploads");
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }
        String fileName = UUID.randomUUID() + "-" + file.getOriginalFilename();
        Path filePath = uploadPath.resolve(fileName);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
        return Map.of("location", "http://localhost:8080/uploads/" + fileName);
    }

    @GetMapping("/dashboard/articles/{articleId}/documents/{docId}/download")
    @ResponseBody
    public ResponseEntity<Resource> downloadDocument(@PathVariable Long articleId,
                                                     @PathVariable Long docId) {
        Document document = documentService.findById(docId)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono pliku"));

        try {
            Path filePath;
            if (document.getStoragePath().startsWith("/uploads/articles/")) {
                filePath = Path.of(document.getStoragePath());
            } else if (document.getStoragePath().startsWith("/static/files/")) {
                filePath = Path.of("src/main/resources" + document.getStoragePath());
            } else {
                return ResponseEntity.notFound().build();
            }

            Resource resource = new org.springframework.core.io.PathResource(filePath);

            if (!resource.exists() || !resource.isReadable()) {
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
