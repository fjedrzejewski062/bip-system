package com.kla.bip.admin;

import com.kla.bip.entity.Article;
import com.kla.bip.entity.Document;
import com.kla.bip.entity.Section;
import com.kla.bip.entity.User;
import com.kla.bip.enums.Status;
import com.kla.bip.service.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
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
@RequestMapping("/admin")
public class AdminArticleController {
    private final UserService userService;
    private final ArticleService articleService;
    private final SubsectionService subsectionService;
    private final SectionService sectionService;
    private final DocumentService documentService;

    public AdminArticleController(UserService userService,
                                  ArticleService articleService,
                                  SubsectionService subsectionService,
                                  SectionService sectionService,
                                  DocumentService documentService) {
        this.userService = userService;
        this.articleService = articleService;
        this.subsectionService = subsectionService;
        this.sectionService = sectionService;
        this.documentService = documentService;
    }

    @GetMapping("/dashboard/articles")
    public String showArticleView(Model model) {
        List<Article> articles = articleService.findAll();
        List<Section> sections = sectionService.findAll();
        model.addAttribute("articles", articles);
        model.addAttribute("sections", sections);
        return "admin/adminArticleView.html";
    }

    @GetMapping("/dashboard/articles/details/{id}")
    public String showArticleDetails(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Article article = articleService.findById(id).orElse(null);

        if (article == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Nie znaleziono artykułu.");
            return "redirect:/admin/dashboard/articles";
        }

        model.addAttribute("article", article);
        return "admin/adminArticleDetails.html";
    }

    @GetMapping("/dashboard/articles/create")
    public String showCreateArticleForm(Model model) {
        model.addAttribute("article", new Article());
        model.addAttribute("subsections", subsectionService.findAll());
        return "admin/adminArticleCreateForm.html";
    }

    @PostMapping("/dashboard/articles/create")
    public String createArticle(@ModelAttribute("article") Article article,
                                BindingResult result,
                                @AuthenticationPrincipal org.springframework.security.core.userdetails.User currentUser,
                                @RequestParam(value = "attachments", required = false) MultipartFile[] attachments,
                                RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Formularz zawiera błędy.");
            return "admin/adminArticleCreateForm.html";
        }

        try {
            User author = userService.findByEmail(currentUser.getUsername())
                    .orElseThrow(() -> new IllegalStateException("Nie znaleziono użytkownika: " + currentUser.getUsername()));

            boolean publishNow = article.getStatus() == Status.PUBLISHED;

            articleService.createArticle(article, author, article.getSubsection(), publishNow, attachments, author);

            redirectAttributes.addFlashAttribute("successMessage", "Artykuł został utworzony.");
            return "redirect:/admin/dashboard/articles";

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Błąd: " + e.getMessage());
            e.printStackTrace();
            return "admin/adminArticleCreateForm.html";
        }
    }



    @GetMapping("/dashboard/articles/edit/{id}")
    public String showEditArticleForm(@PathVariable Long id,
                                      Model model,
                                      RedirectAttributes redirectAttributes) {
        Article article = articleService.findById(id).orElse(null);

        if (article == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Nie znaleziono artykułu.");
            return "redirect:/admin/dashboard/articles";
        }

        model.addAttribute("article", article);
        model.addAttribute("subsections", subsectionService.findAll());
        return "admin/adminArticleEditForm.html";
    }

    @PostMapping("/dashboard/articles/edit/{id}")
    public String updateArticle(@PathVariable Long id,
                                @ModelAttribute("article") Article updatedArticle,
                                BindingResult result,
                                @AuthenticationPrincipal org.springframework.security.core.userdetails.User currentUser,
                                @RequestParam("attachments") MultipartFile[] attachments,
                                RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            return "admin/adminArticleEditForm.html";
        }

        Article existing = articleService.findById(id).orElse(null);
        if (existing == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Nie znaleziono artykułu.");
            return "redirect:/admin/dashboard/articles";
        }

        User actingUser = userService.findByEmail(currentUser.getUsername()).orElse(null);
        if (actingUser == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Nie znaleziono użytkownika.");
            return "redirect:/admin/dashboard/articles";
        }

        List<Document> newDocs = articleService.convertToDocuments(attachments, actingUser, existing);

        if (newDocs != null && !newDocs.isEmpty()) {
            existing.getDocuments().addAll(newDocs);
        }

        articleService.update(id, updatedArticle, actingUser);

        redirectAttributes.addFlashAttribute("successMessage", "Artykuł został zaktualizowany.");
        return "redirect:/admin/dashboard/articles/details/" + id;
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

        return "redirect:/admin/dashboard/articles/edit/" + articleId;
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

            redirectAttributes.addFlashAttribute("successMessage", "✅ Artykuł został usunięty.");
            return "redirect:/admin/dashboard/articles";

        }).orElseGet(() -> {
            redirectAttributes.addFlashAttribute("errorMessage", "❌ Nie znaleziono artykułu.");
            return "redirect:/admin/dashboard/articles";
        });
    }

    @GetMapping("/dashboard/articles/{articleId}/documents/{docId}/download")
    @ResponseBody
    public ResponseEntity<Resource> downloadDocument(@PathVariable Long articleId,
                                                     @PathVariable Long docId) {
        Document document = documentService.findById(docId)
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

        String fileUrl = "http://localhost:8080/uploads/" + fileName;

        return Map.of("location", fileUrl);
    }
}
