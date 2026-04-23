package com.kla.bip.admin;

import com.kla.bip.entity.Section;
import com.kla.bip.entity.Subsection;
import com.kla.bip.entity.User;
import com.kla.bip.service.SectionService;
import com.kla.bip.service.SubsectionService;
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
public class AdminSubsectionController {
    private final UserService userService;
    private final SectionService sectionService;
    private final SubsectionService subsectionService;

    public AdminSubsectionController(UserService userService, SectionService sectionService, SubsectionService subsectionService) {
        this.userService = userService;
        this.sectionService = sectionService;
        this.subsectionService = subsectionService;
    }

    @GetMapping("/dashboard/subsections")
    public String showSubsectionView(Model model) {
        List<Section> sections = sectionService.findAll();
        List<Subsection> subsections = subsectionService.findAll();
        model.addAttribute("sections", sections);
        model.addAttribute("subsections", subsections);
        return "admin/adminSubsectionView.html";
    }

    @GetMapping("/dashboard/subsections/create")
    public String showCreateSubsectionForm(Model model) {
        model.addAttribute("subsection", new Subsection());
        model.addAttribute("sections", sectionService.findAll());
        return "admin/adminSubsectionCreateForm.html";
    }

    @PostMapping("/dashboard/subsections/create")
    public String createSubsection(@ModelAttribute("subsection") Subsection subsection,
                                   BindingResult result,
                                   @AuthenticationPrincipal org.springframework.security.core.userdetails.User currentUser,
                                   RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            return "admin/adminSubsectionCreateForm.html";
        }

        User creator = userService.findByEmail(currentUser.getUsername()).orElse(null);
        if (creator == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Nie można przypisać autora podsekcji.");
            return "redirect:/admin/dashboard/subsections";
        }

        Section section = sectionService.findById(subsection.getSection().getId()).orElse(null);
        if (section == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Nie znaleziono sekcji nadrzędnej.");
            return "redirect:/admin/dashboard/subsections";
        }

        subsectionService.createSubsection(subsection, section, creator);

        redirectAttributes.addFlashAttribute("successMessage", "Podsekcja została utworzona.");
        return "redirect:/admin/dashboard/subsections";
    }

    @GetMapping("/dashboard/subsections/edit/{id}")
    public String showEditSubsectionForm(@PathVariable Long id,
                                         Model model,
                                         RedirectAttributes redirectAttributes) {
        Subsection subsection = subsectionService.findById(id).orElse(null);
        if (subsection == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Nie znaleziono podsekcji.");
            return "redirect:/admin/dashboard/subsections";
        }

        model.addAttribute("subsection", subsection);
        model.addAttribute("sections", sectionService.findAll());
        return "admin/adminSubsectionEditForm.html";
    }

    @PostMapping("/dashboard/subsections/edit/{id}")
    public String updateSubsection(@PathVariable Long id,
                                   @RequestParam String name,
                                   @RequestParam Long sectionId,
                                   @RequestParam int sortOrder,
                                   @AuthenticationPrincipal org.springframework.security.core.userdetails.User currentUser,
                                   RedirectAttributes redirectAttributes) {

        Subsection existingSubsection = subsectionService.findById(id).orElse(null);
        if (existingSubsection == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Nie znaleziono podsekcji.");
            return "redirect:/admin/dashboard/subsections";
        }

        Section section = sectionService.findById(sectionId).orElse(null);
        if (section == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Nieprawidłowa sekcja nadrzędna.");
            return "redirect:/admin/dashboard/subsections/edit/" + id;
        }

        User actingUser = userService.findByEmail(currentUser.getUsername()).orElse(null);
        if (actingUser == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Nie można zidentyfikować użytkownika.");
            return "redirect:/admin/dashboard/subsections";
        }

        Subsection updated = new Subsection();
        updated.setName(name);
        updated.setSlug(subsectionService.generateSlug(name));
        updated.setSection(section);
        updated.setSortOrder(sortOrder);

        subsectionService.update(id, updated, actingUser);

        redirectAttributes.addFlashAttribute("successMessage", "Podsekcja została zaktualizowana.");
        return "redirect:/admin/dashboard/subsections/details/" + id;
    }

    @GetMapping("/dashboard/subsections/details/{id}")
    public String showSubsectionDetails(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Subsection subsection = subsectionService.findById(id).orElse(null);
        if (subsection == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Nie znaleziono podsekcji.");
            return "redirect:/admin/dashboard/subsections";
        }

        model.addAttribute("subsection", subsection);
        return "admin/adminSubsectionDetails.html";
    }

    @GetMapping("/dashboard/subsections/delete/{id}")
    public String deleteSubsection(@PathVariable Long id,
                                   @AuthenticationPrincipal org.springframework.security.core.userdetails.User currentUser,
                                   RedirectAttributes redirectAttributes) {
        Subsection subsection = subsectionService.findById(id).orElse(null);
        if (subsection == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Nie znaleziono podsekcji.");
            return "redirect:/admin/dashboard/subsections";
        }

        User actingUser = userService.findByEmail(currentUser.getUsername()).orElse(null);
        if (actingUser == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Nie można zidentyfikować użytkownika.");
            return "redirect:/admin/dashboard/subsections";
        }

        subsectionService.deleteById(id, actingUser);
        redirectAttributes.addFlashAttribute("successMessage", "Podsekcja została usunięta.");
        return "redirect:/admin/dashboard/subsections";
    }
}
