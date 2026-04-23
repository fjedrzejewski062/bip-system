package com.kla.bip.controller;

import com.kla.bip.entity.Section;
import com.kla.bip.service.SectionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

public class LayoutControllerTest {

    private SectionService sectionService;

    private LayoutController layoutController;

    @BeforeEach
    void setup() {
        sectionService = Mockito.mock(SectionService.class);

        layoutController = new LayoutController(sectionService);
    }

    private List<Section> mockSections() {
        Section s1 = new Section();
        s1.setId(1L);

        Section s2 = new Section();
        s2.setId(2L);

        return Arrays.asList(s1, s2);
    }

    @Test
    @DisplayName("sections() should return list from service")
    public void testSectionsModelAttribute() {

        when(sectionService.findAll())
                .thenReturn(mockSections());

        List<Section> result = layoutController.sections();

        assertEquals(2, result.size());
        assertEquals(1L, result.get(0).getId());
        assertEquals(2L, result.get(1).getId());
    }
}