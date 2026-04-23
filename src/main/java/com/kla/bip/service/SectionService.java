package com.kla.bip.service;

import com.kla.bip.entity.Section;
import com.kla.bip.entity.Subsection;
import com.kla.bip.entity.User;
import com.kla.bip.enums.Action;
import com.kla.bip.repository.SectionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class SectionService {

    private final SectionRepository sectionRepository;
    private final AuditLogService auditLogService;
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");


    public SectionService(SectionRepository sectionRepository,
                          AuditLogService auditLogService) {
        this.sectionRepository = sectionRepository;
        this.auditLogService = auditLogService;
    }

    public List<Section> findAll() {
        List<Section> sections = sectionRepository.findAll();
        sections.sort(Comparator.comparingInt(Section::getSortOrder));

        sections.forEach(s -> {
            List<Subsection> sortedSubs = s.getSubsections().stream()
                    .sorted(Comparator.comparingInt(Subsection::getSortOrder))
                    .toList();
        });

        return sections;
    }

    public Optional<Section> findById(Long id) {
        return sectionRepository.findById(id);
    }

    public Section findBySlug(String slug) {
        return sectionRepository.findBySlug(slug);
    }

    @Transactional
    public Section createSection(Section section, User createdBy) {
        section.setCreatedBy(createdBy);
        section.setCreatedAt(LocalDateTime.now());

        if (section.getSlug() == null || section.getSlug().isBlank()) {
            section.setSlug(generateSlug(section.getName()));
        }

        if (section.getSortOrder() <= 0) {
            Integer maxOrder = sectionRepository.findAll().stream()
                    .map(Section::getSortOrder)
                    .max(Integer::compareTo)
                    .orElse(0);
            section.setSortOrder(maxOrder + 1);
        } else {
            shiftOnCreate(section.getSortOrder());
        }

        Section saved = sectionRepository.save(section);

        auditLogService.log(createdBy, Action.CREATE, "Section", saved.getId(),
                "Dodano sekcję o ID: " + saved.getId() + "." +
                        "\n\nSzczegóły sekcji:\n" + sectionDetails(saved));

        return saved;
    }

    @Transactional
    public Optional<Section> update(Long id, Section updatedSection, User actingUser) {
        return sectionRepository.findById(id).map(existing -> {
            String beforeUpdate = sectionDetails(existing);

            int oldOrder = existing.getSortOrder();
            int newOrder = updatedSection.getSortOrder();

            existing.setName(updatedSection.getName());
            existing.setSlug(generateSlug(updatedSection.getName()));

            if (newOrder != oldOrder) {
                shiftOnUpdate(oldOrder, newOrder, id);
                existing.setSortOrder(newOrder);
            }

            existing.setUpdatedAt(LocalDateTime.now());

            Section saved = sectionRepository.save(existing);

            String afterUpdate = sectionDetails(saved);

            auditLogService.log(actingUser, Action.UPDATE, "Section", saved.getId(),
                    "Aktualizacja sekcji o ID: " + saved.getId() + "." +
                            "\n\nStan przed:\n" + beforeUpdate +
                            "\n\nStan po:\n" + afterUpdate);

            return saved;
        });
    }

    @Transactional
    public void deleteById(Long id, User actingUser) {
        sectionRepository.findById(id).ifPresent(section -> {
            String beforeDelete = sectionDetails(section);

            int deletedOrder = section.getSortOrder();

            sectionRepository.delete(section);

            List<Section> sections = sectionRepository.findAll();
            for (Section s : sections) {
                if (s.getSortOrder() > deletedOrder) {
                    s.setSortOrder(s.getSortOrder() - 1);
                    sectionRepository.save(s);
                }
            }

            auditLogService.log(actingUser, Action.DELETE, "Section", section.getId(),
                    "Usunięto sekcję o ID: " + section.getId() + "." +
                            "\n\nStan przed usunięciem:\n" + beforeDelete);
        });
    }

    public String generateSlug(String name) {
        return name
                .replace("ą", "a").replace("ć", "c").replace("ę", "e").replace("ł", "l")
                .replace("ń", "n").replace("ó", "o").replace("ś", "s").replace("ź", "z").replace("ż", "z")
                .replace("Ą", "a").replace("Ć", "c").replace("Ę", "e").replace("Ł", "l")
                .replace("Ń", "n").replace("Ó", "o").replace("Ś", "s").replace("Ź", "z").replace("Ż", "z")
                .toLowerCase()
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");
    }

    @Transactional
    protected void shiftOnCreate(int givenOrder) {
        List<Section> sections = sectionRepository.findAll();
        for (Section s : sections) {
            if (s.getSortOrder() >= givenOrder) {
                s.setSortOrder(s.getSortOrder() + 1);
                sectionRepository.save(s);
            }
        }
    }

    @Transactional
    protected void shiftOnUpdate(int oldOrder, int newOrder, Long ignoreId) {
        List<Section> sections = sectionRepository.findAll();

        if (newOrder > oldOrder) {
            for (Section s : sections) {
                if (ignoreId != null && s.getId().equals(ignoreId)) continue;
                if (s.getSortOrder() > oldOrder && s.getSortOrder() <= newOrder) {
                    s.setSortOrder(s.getSortOrder() - 1);
                    sectionRepository.save(s);
                }
            }
        } else if (newOrder < oldOrder) {
            for (Section s : sections) {
                if (ignoreId != null && s.getId().equals(ignoreId)) continue;
                if (s.getSortOrder() >= newOrder && s.getSortOrder() < oldOrder) {
                    s.setSortOrder(s.getSortOrder() + 1);
                    sectionRepository.save(s);
                }
            }
        }
    }
    private String sectionDetails(Section section) {
        if (section == null) return "Brak danych sekcji";

        String createdAt = section.getCreatedAt() != null ? section.getCreatedAt().format(formatter) : "-";
        String updatedAt = section.getUpdatedAt() != null ? section.getUpdatedAt().format(formatter) : "-";

        return "ID: " + section.getId() + "\n" +
                "Nazwa: " + section.getName() + "\n" +
                "Slug: " + section.getSlug() + "\n" +
                "Sort order: " + section.getSortOrder() + "\n" +
                "Utworzono przez (ID użytkownika): " + (section.getCreatedBy() != null ? section.getCreatedBy().getId() : "-") + "\n" +
                "Data utworzenia: " + createdAt + "\n" +
                "Data aktualizacji: " + updatedAt;
    }
}
