package com.kla.bip.controller;

import com.kla.bip.entity.Section;
import com.kla.bip.service.SectionService;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;

@ControllerAdvice
public class GlobalModelAttributes {

    private final SectionService sectionService;

    public GlobalModelAttributes(SectionService sectionService) {
        this.sectionService = sectionService;
    }

    @ModelAttribute("sections")
    public List<Section> sections() {
        List<Section> list = sectionService.findAll();
        System.out.println("GlobalModelAttributes: liczba sekcji = " + list.size());
        return list;
    }

    @ModelAttribute("todayDate")
    public String todayDate() {
        LocalDate today = LocalDate.now();
        String dayName = today.getDayOfWeek().getDisplayName(TextStyle.FULL, new Locale("pl"));
        String monthName = today.getMonth().getDisplayName(TextStyle.FULL, new Locale("pl"));
        return String.format("%s, %02d. %s %d r.", dayName, today.getDayOfMonth(), monthName, today.getYear());
    }
}

