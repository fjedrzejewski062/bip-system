package com.kla.bip.editor;

import com.kla.bip.entity.User;
import com.kla.bip.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/editor")
public class EditorController {
    private final UserService userService;

    public EditorController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/dashboard")
    public String editorDashboard() {
        return "editor/editorDashboard";
    }
}
