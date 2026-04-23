package com.kla.bip.service;

import com.kla.bip.entity.HomePageContent;
import com.kla.bip.entity.HomePageContentHistory;
import com.kla.bip.entity.User;
import com.kla.bip.enums.Action;
import com.kla.bip.repository.HomePageContentHistoryRepository;
import com.kla.bip.repository.HomePageContentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

@Service
public class HomePageContentService {

    private final HomePageContentRepository repository;
    private final HomePageContentHistoryRepository homePageContentHistoryRepository;
    private final AuditLogService auditLogService;
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public HomePageContentService(HomePageContentRepository repository,
                                  HomePageContentHistoryRepository homePageContentHistoryRepository,
                                  AuditLogService auditLogService) {
        this.repository = repository;
        this.homePageContentHistoryRepository = homePageContentHistoryRepository;
        this.auditLogService = auditLogService;
    }

    public Optional<HomePageContent> getContent() {
        return repository.findAll().stream().findFirst();
    }

    @Transactional
    public HomePageContent save(String content, User actingUser) {
        HomePageContent existing = repository.findAll().stream().findFirst().orElse(new HomePageContent());

        if (existing.getId() != null) {
            HomePageContentHistory history = new HomePageContentHistory();
            history.setHomePageContentId(existing.getId());
            history.setContent(existing.getContent());
            history.setUser(actingUser);
            history.setTimestamp(LocalDateTime.now());
            homePageContentHistoryRepository.save(history);
        }

        existing.setContent(content);
        existing.setUpdatedAt(LocalDateTime.now());
        HomePageContent saved = repository.save(existing);

        auditLogService.log(actingUser, Action.UPDATE, "HomePageContent", saved.getId(), "Zaktualizowano treść strony głównej.");

        return saved;
    }


    private String trimLongContent(String text) {
        if (text == null) return "(null)";
        int maxLength = 1000;
        return text.length() > maxLength
                ? text.substring(0, maxLength) + "... [obcięto]"
                : text;
    }
}
