package com.kla.bip.admin;

import com.kla.bip.entity.HomePageContent;
import com.kla.bip.entity.User;
import com.kla.bip.repository.UserRepository;
import com.kla.bip.service.HomePageContentService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/admin/dashboard/homepage")
public class AdminHomePageController {

    private static final String UPLOAD_DIR = "uploads/homepage/";

    private final HomePageContentService service;
    private final UserRepository userRepository;

    public AdminHomePageController(HomePageContentService service, UserRepository userRepository) {
        this.service = service;
        this.userRepository = userRepository;
    }

    @GetMapping("/edit")
    public String editHomePage(Model model) {
        HomePageContent content = service.getContent().orElse(new HomePageContent());
        model.addAttribute("content", content.getContent());
        return "admin/adminHomePageContentEdit.html";
    }

    @PostMapping("/edit")
    public String saveHomePage(@RequestParam("content") String content) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String email = auth.getName();

            User actingUser = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("Nie znaleziono użytkownika o adresie e-mail: " + email));

            service.save(content, actingUser);
            return "redirect:/admin/dashboard/homepage/edit/success";
        } catch (Exception e) {
            e.printStackTrace();
            return "redirect:/admin/dashboard/homepage/edit/cancel";
        }
    }

    @GetMapping("/edit/success")
    public String editSuccess() {
        return "admin/adminHomePageEditSuccess.html";
    }

    @GetMapping("/edit/cancel")
    public String editCancel() {
        return "admin/adminHomePageEditCancel.html";
    }

    @PostMapping("/upload-image")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> uploadImage(@RequestParam("file") MultipartFile file) {
        Map<String, Object> response = new HashMap<>();

        try {
            Path uploadPath = Paths.get(UPLOAD_DIR);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            String originalFileName = file.getOriginalFilename();
            String fileName = System.currentTimeMillis() + "_" + originalFileName;
            Path filePath = uploadPath.resolve(fileName);
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            String fileUrl = "/uploads/homepage/" + fileName;
            response.put("location", fileUrl);
            return ResponseEntity.ok(response);

        } catch (IOException e) {
            e.printStackTrace();
            response.put("error", "Nie udało się zapisać pliku");
            return ResponseEntity.internalServerError().body(response);
        }
    }
}
