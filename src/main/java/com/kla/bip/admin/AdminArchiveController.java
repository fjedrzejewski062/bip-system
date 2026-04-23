package com.kla.bip.admin;

import com.kla.bip.repository.ArticleHistoryRepository;
import com.kla.bip.repository.HomePageContentHistoryRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/admin/dashboard/archive")
public class AdminArchiveController {

    private final HomePageContentHistoryRepository homePageHistoryRepo;
    private final ArticleHistoryRepository articleHistoryRepo;

    public AdminArchiveController(HomePageContentHistoryRepository homePageHistoryRepo,
                                  ArticleHistoryRepository articleHistoryRepo) {
        this.homePageHistoryRepo = homePageHistoryRepo;
        this.articleHistoryRepo = articleHistoryRepo;
    }

    @GetMapping
    public String archiveHome(Model model) {
        model.addAttribute("entityTypes", List.of("homepagecontent", "article"));
        return "admin/adminArchive.html";
    }

    @GetMapping("/article")
    public String archiveArticleList(Model model) {
        model.addAttribute("history", articleHistoryRepo.findAllByOrderByTimestampDesc());
        model.addAttribute("entityType", "article");
        return "admin/adminArchiveArticleList.html";
    }

    @GetMapping("/article/details/{id}")
    public String archiveArticleDetails(@PathVariable Long id, Model model) {
        var optional = articleHistoryRepo.findById(id);
        if (optional.isEmpty()) {
            return "redirect:/admin/dashboard/archive/article";
        }

        model.addAttribute("item", optional.get());
        model.addAttribute("entityType", "article");
        return "admin/adminArchiveArticleDetails.html";
    }

    @GetMapping("/homepagecontent")
    public String archiveHomePageList(Model model) {
        model.addAttribute("history", homePageHistoryRepo.findAllByOrderByTimestampDesc());
        model.addAttribute("entityType", "homepagecontent");
        return "admin/adminArchiveHomePageContentList.html";
    }

    @GetMapping("/homepagecontent/details/{id}")
    public String archiveHomePageDetails(@PathVariable Long id, Model model) {
        var optional = homePageHistoryRepo.findById(id);
        if (optional.isEmpty()) {
            return "redirect:/admin/dashboard/archive/homepagecontent";
        }

        model.addAttribute("item", optional.get());
        model.addAttribute("entityType", "homepagecontent");
        return "admin/adminArchiveHomePageContentDetails.html";
    }
}
