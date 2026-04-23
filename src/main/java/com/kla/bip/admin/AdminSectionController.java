package com.kla.bip.admin;

import com.kla.bip.entity.Section;
import com.kla.bip.entity.User;
import com.kla.bip.service.SectionService;
import com.kla.bip.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminSectionController {
    private final UserService userService;
    private final SectionService sectionService;

    public AdminSectionController(UserService userService, SectionService sectionService) {
        this.userService = userService;
        this.sectionService = sectionService;
    }

    @GetMapping("/dashboard/sections")
    public String showSectionView(Model model) {
        List<Section> sections = sectionService.findAll();
        model.addAttribute("sections", sections);
        return "admin/adminSectionView.html";
    }

    @GetMapping("/dashboard/sections/create")
    public String showCreateSectionForm(Model model) {
        model.addAttribute("section", new Section());
        return "admin/adminSectionCreateForm.html";
    }

    @PostMapping("/dashboard/sections/create")
    public String createSection(@ModelAttribute("section") Section section,
                                BindingResult result,
                                @AuthenticationPrincipal org.springframework.security.core.userdetails.User currentUser,
                                RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            return "admin/adminSectionCreateForm.html";
        }

        User creator = userService.findByEmail(currentUser.getUsername()).orElse(null);

        if (creator == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Nie można przypisać autora sekcji.");
            return "redirect:/admin/dashboard/sections";
        }

        sectionService.createSection(section, creator);

        redirectAttributes.addFlashAttribute("successMessage", "Sekcja została utworzona.");
        return "redirect:/admin/dashboard/sections";
    }

    @GetMapping("/dashboard/sections/edit/{id}")
    public String showEditSectionForm(@PathVariable Long id,
                                      Model model,
                                      RedirectAttributes redirectAttributes) {
        Section section = sectionService.findById(id).orElse(null);

        if (section == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Nie znaleziono sekcji.");
            return "redirect:/admin/dashboard/sections";
        }

        model.addAttribute("section", section);
        return "admin/adminSectionEditForm.html";
    }

    @PostMapping("/dashboard/sections/edit/{id}")
    public String updateSection(@PathVariable Long id,
                                @ModelAttribute("section") Section section,
                                BindingResult result,
                                @AuthenticationPrincipal org.springframework.security.core.userdetails.User currentUser,
                                RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            return "admin/adminSectionEditForm.html";
        }

        Section existingSection = sectionService.findById(id).orElse(null);
        if (existingSection == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Nie znaleziono sekcji.");
            return "redirect:/admin/dashboard/sections";
        }

        User actingUser = userService.findByEmail(currentUser.getUsername()).orElse(null);

        sectionService.update(id, section, actingUser);

        redirectAttributes.addFlashAttribute("successMessage", "Sekcja została zaktualizowana.");
        return "redirect:/admin/dashboard/sections/details/" + id;
    }

    @GetMapping("/dashboard/sections/details/{id}")
    public String showSectionDetails(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Section section = sectionService.findById(id).orElse(null);

        if (section == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Nie znaleziono sekcji.");
            return "redirect:/admin/dashboard/sections";
        }

        model.addAttribute("section", section);
        return "admin/adminSectionDetails.html";
    }

    @GetMapping("/dashboard/sections/delete/{id}")
    public String deleteSection(@PathVariable Long id,
                                @AuthenticationPrincipal org.springframework.security.core.userdetails.User currentUser,
                                RedirectAttributes redirectAttributes) {
        Section section = sectionService.findById(id).orElse(null);

        if (section == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Nie znaleziono sekcji.");
            return "redirect:/admin/dashboard/sections";
        }

        User actingUser = userService.findByEmail(currentUser.getUsername()).orElse(null);

        sectionService.deleteById(id, actingUser);

        redirectAttributes.addFlashAttribute("successMessage", "Sekcja została usunięta.");
        return "redirect:/admin/dashboard/sections";
    }
}
