package com.kla.bip.admin;

import com.kla.bip.entity.Article;
import com.kla.bip.entity.Document;
import com.kla.bip.entity.User;
import com.kla.bip.service.AuditLogService;
import com.kla.bip.service.DocumentService;
import com.kla.bip.service.UserService;
import org.springframework.core.io.*;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/admin")
public class AdminDocumentController {
    private final DocumentService documentService;
    private final UserService userService;
    private final AuditLogService auditLogService;

    public AdminDocumentController(DocumentService documentService, UserService userService, AuditLogService auditLogService) {
        this.documentService = documentService;
        this.userService = userService;
        this.auditLogService = auditLogService;
    }

    @GetMapping("/dashboard/documents")
    public String showDocumentView(Model model){
        List<Document> documents = documentService.findAll();
        model.addAttribute("documents", documents);
        return "admin/adminDocumentView.html";
    }

    @GetMapping("/dashboard/documents/details/{id}")
    public String showDocumentDetails(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Document document = documentService.findById(id).orElse(null);

        if (document == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Nie znaleziono dokumentu.");
            return "redirect:/admin/dashboard/documents";
        }

        model.addAttribute("document", document);
        return "admin/adminDocumentDetails.html";
    }

    @GetMapping("/dashboard/documents/delete/{id}")
    public String deleteDocument(@PathVariable Long id,
                                 @AuthenticationPrincipal org.springframework.security.core.userdetails.User currentUser,
                                 RedirectAttributes redirectAttributes) {

        User actingUser = userService.findByEmail(currentUser.getUsername()).orElse(null);

        Document document = documentService.findById(id).orElse(null);

        if (document == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Nie znaleziono dokumentu do usunięcia.");
            return "redirect:/admin/dashboard/documents";
        }

        try {
            try {
                Files.deleteIfExists(Path.of(document.getStoragePath()));
            } catch (IOException e) {
                System.out.println("❌ Błąd przy usuwaniu pliku: " + document.getStoragePath());
            }

            documentService.deleteById(id, actingUser, auditLogService);

            redirectAttributes.addFlashAttribute("successMessage", "Dokument został pomyślnie usunięty.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Wystąpił błąd podczas usuwania dokumentu.");
        }

        return "redirect:/admin/dashboard/documents";
    }


    @GetMapping("/dashboard/documents/download/{id}")
    @ResponseBody
    public ResponseEntity<Resource> downloadDocument(@PathVariable Long id) {
        Document document = documentService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("❌ Nie znaleziono pliku"));

        try {
            String storagePath = document.getStoragePath().startsWith("/")
                    ? document.getStoragePath().substring(1)
                    : document.getStoragePath();

            Path filePath = Path.of(System.getProperty("user.dir")).resolve(storagePath);
            Resource resource = new FileSystemResource(filePath);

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
