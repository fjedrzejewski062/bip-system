package com.kla.bip.admin;

import com.kla.bip.entity.Section;
import com.kla.bip.entity.User;
import com.kla.bip.service.SectionService;
import com.kla.bip.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    public AdminController(UserService userService, SectionService sectionService, PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/dashboard")
    public String adminDashboard() {
        return "admin/adminDashboard";
    }

    @GetMapping("/dashboard/myprofile")
    public String showProfile(Model model,
                              @AuthenticationPrincipal org.springframework.security.core.userdetails.User currentUser) {
        String email = currentUser.getUsername();
        User user = userService.findByEmail(email).orElse(null);
        model.addAttribute("user", user);
        return "admin/adminMyProfile.html";
    }

    @GetMapping("/dashboard/users")
    public String showUserView(Model model) {
        List<User> users = userService.findAll();
        model.addAttribute("users", users);
        return "admin/adminUserView.html";
    }

    @GetMapping("/dashboard/users/details/{id}")
    public String showUserDetails(@PathVariable Long id, Model model) {
        User user = userService.findById(id).orElse(null);
        if (user == null) {
            return "redirect:/admin/dashboard/users";
        }
        model.addAttribute("user", user);
        return "admin/adminUserDetails.html";
    }

    @GetMapping("/dashboard/users/advanced/{id}")
    public String showUserAdvanced(@PathVariable Long id,
                                   @AuthenticationPrincipal org.springframework.security.core.userdetails.User currentUser,
                                   Model model,
                                   RedirectAttributes redirectAttributes) {
        User user = userService.findById(id).orElse(null);
        if (user == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Nie znaleziono użytkownika.");
            return "redirect:/admin/dashboard/users";
        }

        if (user.getEmail().equals(currentUser.getUsername())) {
            redirectAttributes.addFlashAttribute("errorMessage", "Nie możesz używać opcji zaawansowanych do własnego konta jako administrator.");
            return "redirect:/admin/dashboard/users/details/" + id + "?error=self-edit";
        }

        model.addAttribute("user", user);
        return "admin/adminUserAdvanced.html";
    }

    @PostMapping("/dashboard/users/advanced/{id}")
    public String updateAdvancedOptions(@PathVariable Long id,
                                        @RequestParam("role") String role,
                                        @RequestParam(value = "ban", required = false) boolean ban,
                                        @AuthenticationPrincipal org.springframework.security.core.userdetails.User currentUser,
                                        RedirectAttributes redirectAttributes) {
        User actingUser = userService.findByEmail(currentUser.getUsername()).orElse(null);

        if (actingUser != null && actingUser.getId().equals(id)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Nie możesz używać opcji zaawansowanych do własnego konta jako administrator.");
            return "redirect:/admin/dashboard/users/details/" + id;
        }

        User user = userService.findById(id).orElse(null);
        if (user == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Nie znaleziono użytkownika.");
            return "redirect:/admin/dashboard/users";
        }

        if (!user.getRole().equals(role)) {
            userService.changeRole(user, role, actingUser);
        }

        if (ban && !user.isBanned()) {
            userService.banUser(user, actingUser);
        } else if (!ban && user.isBanned()) {
            userService.unbanUser(user, actingUser);
        }

        redirectAttributes.addFlashAttribute("successMessage", "Zaktualizowano ustawienia użytkownika.");
        return "redirect:/admin/dashboard/users/details/" + id;
    }


    @GetMapping("/dashboard/users/create")
    public String showCreateForm(Model model) {
        model.addAttribute("user", new User());
        return "admin/adminUserCreateForm.html";
    }

    @PostMapping("/dashboard/users/create")
    public String saveUser(@ModelAttribute User user,
                           BindingResult result,
                           @AuthenticationPrincipal org.springframework.security.core.userdetails.User currentUser) {
        if (result.hasErrors()) {
            return "admin/adminUserCreateForm.html";
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        User actingUser = userService.findByEmail(currentUser.getUsername()).orElse(null);

        userService.create(user, actingUser);

        return "redirect:/admin/dashboard/users";
    }


    @GetMapping("/dashboard/users/edit/{id}")
    public String showEditForm(@PathVariable Long id,
                               @AuthenticationPrincipal org.springframework.security.core.userdetails.User currentUser,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        User user = userService.findById(id).orElse(null);

        if (user == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Nie znaleziono użytkownika.");
            return "redirect:/admin/dashboard/users";
        }

        if (user.getEmail().equals(currentUser.getUsername())) {
            redirectAttributes.addFlashAttribute("errorMessage", "Nie możesz edytować własnego konta jako administrator.");
            return "redirect:/admin/dashboard/users/details/" + id + "?error=self-edit";
        }

        model.addAttribute("user", user);
        return "admin/adminUserEditForm.html";
    }

    @PostMapping("/dashboard/users/edit/{id}")
    public String updateUser(@PathVariable Long id,
                             @ModelAttribute("user") User user,
                             BindingResult result,
                             @AuthenticationPrincipal org.springframework.security.core.userdetails.User currentUser,
                             RedirectAttributes redirectAttributes) {

        User actingUser = userService.findByEmail(currentUser.getUsername()).orElse(null);

        if (user.getEmail().equals(currentUser.getUsername())) {
            redirectAttributes.addFlashAttribute("errorMessage", "Nie możesz edytować własnego konta jako administrator.");
            return "redirect:/admin/dashboard/users/details/" + id + "?error=self-edit";
        }

        if (result.hasErrors()) {
            return "admin/adminUserEditForm.html";
        }

        user.setId(id);
        userService.update(user, actingUser);

        redirectAttributes.addFlashAttribute("successMessage", "Dane użytkownika zostały zaktualizowane.");
        return "redirect:/admin/dashboard/users/details/" + id;
    }




    @GetMapping("/dashboard/users/changepassword/{id}")
    public String showChangePasswordForm(@PathVariable Long id,
                                         @AuthenticationPrincipal org.springframework.security.core.userdetails.User currentUser,
                                         Model model,
                                         RedirectAttributes redirectAttributes) {
        User user = userService.findById(id).orElse(null);
        if (user == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Nie znaleziono użytkownika.");
            return "redirect:/admin/dashboard/users";
        }

        if (user.getEmail().equals(currentUser.getUsername())) {
            redirectAttributes.addFlashAttribute("errorMessage", "Nie możesz zmienić własnego hasła jako administrator.");
            return "redirect:/admin/dashboard/users/details/" + id;
        }

        model.addAttribute("user", user);
        return "admin/adminUserChangePasswordForm.html";
    }

    @PostMapping("/dashboard/users/changepassword/{id}")
    public String changePassword(@PathVariable Long id,
                                 @RequestParam("newPassword") String newPassword,
                                 @AuthenticationPrincipal org.springframework.security.core.userdetails.User currentUser,
                                 RedirectAttributes redirectAttributes) {
        User user = userService.findById(id).orElse(null);
        User actingUser = userService.findByEmail(currentUser.getUsername()).orElse(null);

        if (user == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Nie znaleziono użytkownika.");
            return "redirect:/admin/dashboard/users";
        }

        if (user.getEmail().equals(currentUser.getUsername())) {
            redirectAttributes.addFlashAttribute("errorMessage", "Nie możesz zmienić własnego hasła jako administrator.");
            return "redirect:/admin/dashboard/users/details/" + id;
        }

        if (newPassword == null || newPassword.isBlank() || newPassword.length() < 8) {
            redirectAttributes.addFlashAttribute("errorMessage", "Hasło musi zawierać co najmniej 8 znaków.");
            return "redirect:/admin/dashboard/users/changepassword/" + id;
        }

        userService.changePassword(user, newPassword, actingUser);
        redirectAttributes.addFlashAttribute("successMessage", "Hasło użytkownika zostało zmienione.");
        return "redirect:/admin/dashboard/users/details/" + id;
    }

    @PostMapping("/dashboard/users/delete/{id}")
    public String deleteUser(@PathVariable Long id,
                             @AuthenticationPrincipal org.springframework.security.core.userdetails.User currentUser,
                             RedirectAttributes redirectAttributes) {
        User actingUser = userService.findByEmail(currentUser.getUsername()).orElse(null);

        if (actingUser != null && actingUser.getId().equals(id)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Nie możesz usunąć własnego konta jako administrator.");
            return "redirect:/admin/dashboard/users/details/" + id;
        }

        User user = userService.findById(id).orElse(null);
        if (user != null) {
            userService.softDelete(user, actingUser);
            redirectAttributes.addFlashAttribute("successMessage", "Użytkownik został oznaczony jako usunięty.");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Nie znaleziono użytkownika.");
        }

        return "redirect:/admin/dashboard/users";
    }
}
