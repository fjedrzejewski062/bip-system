package com.kla.bip.controller;

import com.kla.bip.entity.Section;
import com.kla.bip.service.SectionService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.List;

@Controller
public class LayoutController {

    private final SectionService sectionService;

    public LayoutController(SectionService sectionService) {
        this.sectionService = sectionService;
    }

    @ModelAttribute("sections")
    public List<Section> sections() {
        List<Section> list = sectionService.findAll();
        System.out.println("Wywołano LayoutController.sections(), liczba sekcji: " + list.size());
        return list;
    }
}
