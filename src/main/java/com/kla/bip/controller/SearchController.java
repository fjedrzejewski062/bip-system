package com.kla.bip.controller;

import com.kla.bip.entity.Article;
import com.kla.bip.entity.Subsection;
import com.kla.bip.service.ArticleService;
import com.kla.bip.service.SubsectionService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class SearchController {

    private final ArticleService articleService;
    private final SubsectionService subsectionService;

    public SearchController(ArticleService articleService, SubsectionService subsectionService) {
        this.articleService = articleService;
        this.subsectionService = subsectionService;
    }

    @GetMapping("/search")
    public String search(@RequestParam("query") String query, Model model) {
        List<Article> articles = articleService.searchPublishedVisibleArticles(query);
        List<Subsection> subsections = subsectionService.searchByName(query);
        model.addAttribute("query", query);
        model.addAttribute("articles", articles);
        model.addAttribute("subsections", subsections);
        return "search";
    }


}