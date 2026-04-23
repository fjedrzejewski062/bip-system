package com.kla.bip.controller;

import com.kla.bip.entity.Article;
import com.kla.bip.service.ArticleService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class ArticleController {

    private final ArticleService articleService;

    public ArticleController(ArticleService articleService) {
        this.articleService = articleService;
    }

    @GetMapping("/articles/{id}")
    public String showArticle(@PathVariable Long id, Model model) {
        Article article = articleService.findById(id).orElseThrow(() -> new IllegalArgumentException("Nie znaleziono artykułu"));
        model.addAttribute("article", article);
        return "article";
    }
}
