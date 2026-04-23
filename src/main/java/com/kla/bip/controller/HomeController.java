package com.kla.bip.controller;

import com.kla.bip.entity.HomePageContent;
import com.kla.bip.service.HomePageContentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final HomePageContentService homePageContentService;

    public HomeController(HomePageContentService homePageContentService) {
        this.homePageContentService = homePageContentService;
    }

    @GetMapping("/")
    public String home(Model model) {
        HomePageContent content = homePageContentService.getContent()
                .orElse(new HomePageContent());
        model.addAttribute("homePageContent", content);
        return "home";
    }
}
