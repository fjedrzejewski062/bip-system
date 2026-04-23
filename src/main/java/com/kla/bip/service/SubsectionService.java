package com.kla.bip.service;

import com.kla.bip.entity.Section;
import com.kla.bip.entity.Subsection;
import com.kla.bip.entity.User;
import com.kla.bip.enums.Action;
import com.kla.bip.repository.SubsectionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class SubsectionService {
    private final SubsectionRepository subsectionRepository;
    private final AuditLogService auditLogService;
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public SubsectionService(SubsectionRepository subsectionRepository, AuditLogService auditLogService) {
        this.subsectionRepository = subsectionRepository;
        this.auditLogService = auditLogService;
    }

    public List<Subsection> findAll() {
        List<Subsection> subsections = subsectionRepository.findAll();
        subsections.sort(
                Comparator.comparing((Subsection s) -> s.getSection().getSortOrder())
                        .thenComparingInt(Subsection::getSortOrder)
        );
        return subsections;
    }

    public Optional<Subsection> findById(Long id) {
        return subsectionRepository.findById(id);
    }

    public Subsection findBySlug(String slug) {
        return subsectionRepository.findBySlug(slug);
    }

    @Transactional
    public Subsection createSubsection(Subsection subsection, Section section, User creator) {
        subsection.setSection(section);
        subsection.setCreatedBy(creator);
        subsection.setCreatedAt(LocalDateTime.now());

        if (subsection.getArticles() == null) {
            subsection.setArticles(new HashSet<>());
        }

        if (subsection.getSlug() == null || subsection.getSlug().isBlank()) {
            subsection.setSlug(generateSlug(subsection.getName()));
        }

        if (subsection.getSortOrder() <= 0) {
            Integer maxOrder = subsectionRepository.findAll().stream()
                    .filter(s -> Objects.equals(s.getSection().getId(), section.getId()))
                    .map(Subsection::getSortOrder)
                    .max(Integer::compareTo)
                    .orElse(0);
            subsection.setSortOrder(maxOrder + 1);
        } else {
            shiftOnCreate(section, subsection.getSortOrder());
        }

        Subsection saved = subsectionRepository.save(subsection);

        auditLogService.log(creator, Action.CREATE, "Subsection", saved.getId(),
                "Dodano podsekcję o ID: " + saved.getId() +
                        "\n\nSzczegóły:\n" + subsectionDetails(saved));

        return saved;
    }

    @Transactional
    public Optional<Subsection> update(Long id, Subsection updatedSubsection, User actingUser) {
        return subsectionRepository.findById(id).map(existing -> {
            String beforeUpdate = subsectionDetails(existing);

            int oldOrder = existing.getSortOrder();
            Section oldSection = existing.getSection();
            Section newSection = updatedSubsection.getSection() != null ? updatedSubsection.getSection() : oldSection;
            int newOrder = updatedSubsection.getSortOrder();

            existing.setName(updatedSubsection.getName());
            existing.setSlug(generateSlug(updatedSubsection.getName()));

            if (!Objects.equals(oldSection.getId(), newSection.getId())) {
                subsectionRepository.findAll().stream()
                        .filter(s -> Objects.equals(s.getSection().getId(), oldSection.getId()))
                        .filter(s -> !Objects.equals(s.getId(), existing.getId()))
                        .filter(s -> s.getSortOrder() > oldOrder)
                        .forEach(s -> {
                            s.setSortOrder(s.getSortOrder() - 1);
                            subsectionRepository.save(s);
                        });

                shiftOnCreate(newSection, newOrder);
                existing.setSection(newSection);
                existing.setSortOrder(newOrder);
            } else {
                if (newOrder != oldOrder) {
                    shiftOnUpdate(oldSection, oldOrder, newOrder, existing.getId());
                    existing.setSortOrder(newOrder);
                }
            }

            existing.setUpdatedAt(LocalDateTime.now());
            Subsection saved = subsectionRepository.save(existing);

            String afterUpdate = subsectionDetails(saved);

            auditLogService.log(actingUser, Action.UPDATE, "Subsection", saved.getId(),
                    "Aktualizacja podsekcji o ID: " + saved.getId() +
                            "\n\nStan przed:\n" + beforeUpdate +
                            "\n\nStan po:\n" + afterUpdate);

            return saved;
        });
    }

    @Transactional
    public void deleteById(Long id, User actingUser) {
        subsectionRepository.findById(id).ifPresent(subsection -> {
            String beforeDelete = subsectionDetails(subsection);

            Section parent = subsection.getSection();
            int deletedOrder = subsection.getSortOrder();

            parent.getSubsections().remove(subsection);
            subsectionRepository.delete(subsection);
            subsectionRepository.flush();

            subsectionRepository.findAll().stream()
                    .filter(s -> Objects.equals(s.getSection().getId(), parent.getId()))
                    .filter(s -> s.getSortOrder() > deletedOrder)
                    .forEach(s -> {
                        s.setSortOrder(s.getSortOrder() - 1);
                        subsectionRepository.save(s);
                    });

            auditLogService.log(actingUser, Action.DELETE, "Subsection", subsection.getId(),
                    "Usunięto podsekcję o ID: " + subsection.getId() +
                            "\n\nStan przed usunięciem:\n" + beforeDelete);
        });
    }

    public List<Subsection> searchByName(String query) {
        return subsectionRepository.findByNameContainingIgnoreCase(query);
    }

    public String generateSlug(String name) {
        String normalized = name
                .replace("ą", "a").replace("ć", "c").replace("ę", "e").replace("ł", "l")
                .replace("ń", "n").replace("ó", "o").replace("ś", "s").replace("ź", "z").replace("ż", "z")
                .replace("Ą", "a").replace("Ć", "c").replace("Ę", "e").replace("Ł", "l")
                .replace("Ń", "n").replace("Ó", "o").replace("Ś", "s").replace("Ź", "z").replace("Ż", "z");

        return normalized.toLowerCase()
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");
    }

    @Transactional
    protected void shiftOnCreate(Section section, int givenOrder) {
        subsectionRepository.findAll().stream()
                .filter(s -> Objects.equals(s.getSection().getId(), section.getId()))
                .filter(s -> s.getSortOrder() >= givenOrder)
                .forEach(s -> {
                    s.setSortOrder(s.getSortOrder() + 1);
                    subsectionRepository.save(s);
                });
    }

    @Transactional
    protected void shiftOnUpdate(Section section, int oldOrder, int newOrder, Long ignoreId) {
        List<Subsection> subsections = subsectionRepository.findAll().stream()
                .filter(s -> Objects.equals(s.getSection().getId(), section.getId()))
                .toList();

        if (newOrder > oldOrder) {
            for (Subsection s : subsections) {
                if (ignoreId != null && Objects.equals(s.getId(), ignoreId)) continue;
                if (s.getSortOrder() > oldOrder && s.getSortOrder() <= newOrder) {
                    s.setSortOrder(s.getSortOrder() - 1);
                    subsectionRepository.save(s);
                }
            }
        } else if (newOrder < oldOrder) {
            for (Subsection s : subsections) {
                if (ignoreId != null && Objects.equals(s.getId(), ignoreId)) continue;
                if (s.getSortOrder() >= newOrder && s.getSortOrder() < oldOrder) {
                    s.setSortOrder(s.getSortOrder() + 1);
                    subsectionRepository.save(s);
                }
            }
        }
    }

    private String subsectionDetails(Subsection s) {
        if (s == null) return "Brak danych podsekcji";
        String createdAt = s.getCreatedAt() != null ? s.getCreatedAt().format(formatter) : "-";
        String updatedAt = s.getUpdatedAt() != null ? s.getUpdatedAt().format(formatter) : "-";

        return "ID: " + s.getId() + "\n" +
                "Nazwa: " + s.getName() + "\n" +
                "Slug: " + s.getSlug() + "\n" +
                "Sort order: " + s.getSortOrder() + "\n" +
                "Sekcja nadrzędna ID: " + (s.getSection() != null ? s.getSection().getId() : "-") + "\n" +
                "Utworzono przez (ID użytkownika): " + (s.getCreatedBy() != null ? s.getCreatedBy().getId() : "-") + "\n" +
                "Data utworzenia: " + createdAt + "\n" +
                "Data aktualizacji: " + updatedAt;
    }
}
